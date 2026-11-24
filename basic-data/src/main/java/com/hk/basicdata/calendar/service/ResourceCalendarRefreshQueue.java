package com.hk.basicdata.calendar.service;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarRefreshTask;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.context.SecurityContextHolder;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.Limit;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.context.SmartLifecycle;
import org.springframework.data.domain.Range;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/**
 * 通过单一 Redis Stream 顺序消费全量及变更任务，失败记录后继续下一条。
 * Redisson 分布式锁保证多实例串行消费及租户内刷新互斥，业务代码不维护租约。
 *
 * @author hk
 * @date 2026-11-19 10:00:00
 */
@Component
public class ResourceCalendarRefreshQueue implements SmartLifecycle {

    /**
     * 队列运行日志，不输出业务快照内容。
     */
    private static final Logger LOG = LoggerFactory.getLogger(ResourceCalendarRefreshQueue.class);

    /**
     * 同槽 Redis 键前缀，保证集群模式下脚本涉及的键位于同一槽。
     */
    private static final String PREFIX = "hk:{resource-calendar-refresh}:";

    /**
     * 顺序任务流，已确认记录会被删除，未确认记录保留供重启恢复。
     */
    static final String STREAM = PREFIX + "tasks";

    /**
     * 全局消费锁，多个实例共用一个队列，领取、执行和确认必须连续串行。
     */
    private static final String CONSUMER_LOCK = PREFIX + "consumer-lock";

    /**
     * 保留最近失败信息的独立任务流。
     */
    static final String FAILURES = PREFIX + "failures";

    /**
     * 在持有消费锁时优先恢复最早未确认任务，不在脚本中维护执行锁。
     */
    private static final DefaultRedisScript<List> CLAIM = new DefaultRedisScript<>(String.join("\n",
            "redis.pcall('XGROUP', 'CREATE', KEYS[1], 'calendar', '0', 'MKSTREAM')",
            "local pending = redis.call('XPENDING', KEYS[1], 'calendar', '-', '+', 1)",
            "local rows",
            "if #pending > 0 then",
            "  rows = redis.call('XCLAIM', KEYS[1], 'calendar', 'worker', 0, pending[1][1])",
            "else",
            "  local result = redis.call('XREADGROUP', 'GROUP', 'calendar', 'worker', 'COUNT', 1, 'STREAMS', KEYS[1], '>')",
            "  if result then rows = result[1][2] end",
            "end",
            "if not rows or #rows == 0 then return {} end",
            "return {rows[1][1], rows[1][2][2]}"), List.class);

    /**
     * 记录失败并确认、删除队首；分布式锁由调用方统一在 finally 中释放。
     */
    private static final DefaultRedisScript<Long> COMPLETE = new DefaultRedisScript<>(String.join("\n",
            "if ARGV[3] ~= '' then",
            "  redis.call('XADD', KEYS[2], 'MAXLEN', '~', 1000, '*', 'taskId', ARGV[1], 'payload', ARGV[2], 'error', ARGV[3])",
            "end",
            "redis.call('XACK', KEYS[1], 'calendar', ARGV[1])",
            "redis.call('XDEL', KEYS[1], ARGV[1])",
            "return 1"), Long.class);

    private final StringRedisTemplate redis;
    private final RedissonClient locks;
    private final ObjectMapper json;
    private final ObjectProvider<IResourceCalendarInstanceService> services;

    /**
     * 消费线程只执行队列任务，锁维护交给 Redisson。
     */
    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "resource-calendar-queue");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * 是否启用通知驱动的自动消费，可在隔离测试中关闭。
     */
    @Value("${calendar.refresh.queue.enabled:true}")
    private boolean enabled = true;

    /**
     * 应用完成单例初始化后才启动消费，避免启动阶段将尚不可用的依赖视为任务失败。
     */
    private volatile boolean running;

    /**
     * 协调入队通知与消费者退出，避免队列刚被判空时丢失新的唤醒。
     */
    private final Object consumptionMonitor = new Object();

    /**
     * 是否已有消费线程正在执行或等待执行，保证本实例最多只有一个消费链。
     */
    private boolean consumptionScheduled;

    /**
     * 消费期间是否收到新的入队通知，用于退出前再次检查队列。
     */
    private boolean consumptionRequested;

    /**
     * 装配纯字符串 Redis 模板，避免公共模板的 JSON 值序列化影响 Stream 和脚本协议。
     *
     * @param connectionFactory Redis 连接工厂
     * @param locks 分布式锁客户端
     * @param json JSON 转换器
     * @param services 延迟获取的日历业务服务，避免循环依赖
     */
    public ResourceCalendarRefreshQueue(RedisConnectionFactory connectionFactory, RedissonClient locks, ObjectMapper json,
            ObjectProvider<IResourceCalendarInstanceService> services) {
        this.redis = new StringRedisTemplate(connectionFactory);
        this.locks = locks;
        this.json = json;
        this.services = services;
    }

    /**
     * 服务启动时唤醒一次消费者恢复遗留任务，后续由入队通知和上一任务完成驱动。
     */
    @Override
    public synchronized void start() {
        if (enabled && !running) {
            running = true;
            notifyConsumer();
        }
    }

    /**
     * 请求线程立即序列化快照，SQL 执行成功后直接追加任务，失败不重试。
     *
     * @param task 全量或变更刷新任务
     * @throws ServiceException 入队失败时提示业务已保存并要求操作人员手动全量刷新
     */
    public void enqueue(ResourceCalendarRefreshTask task) {
        try {
            String payload = json.writeValueAsString(task);
            redis.opsForStream().add(MapRecord.create(STREAM, Map.of("payload", payload)));
        } catch (RuntimeException exception) {
            LOG.error("业务已保存，资源日历刷新任务入队失败，请操作人员手动全量刷新", exception);
            throw new ServiceException("业务已保存，但资源日历刷新任务入队失败，请手动执行全量刷新");
        }
        wakeNextIfIdle();
    }

    /**
     * 空闲时直接执行页面刷新，当前租户已有任务或执行锁时追加到队尾等待。
     * 当前任务完成后释放锁并通知下一条任务，不由繁忙时的入队操作启动消费者。
     *
     * @param task 页面全量刷新参数
     * @return 直接执行完成返回 true，已入队等待返回 false
     * @throws ServiceException 入队失败或直接生成失败时抛出
     */
    public boolean refresh(ResourceCalendarRefreshTask task) {
        var lock = locks.getLock(executionLockKey(task.dataSourceKey()));
        if (!lock.tryLock()) {
            enqueue(task);
            return false;
        }
        try {
            var records = redis.opsForStream().range(STREAM, Range.unbounded());
            if (records != null && records.stream().anyMatch(record -> {
                var queued = json.readValue(record.getValue().get("payload").toString(), ResourceCalendarRefreshTask.class);
                return executionLockKey(queued.dataSourceKey()).equals(executionLockKey(task.dataSourceKey()));
            })) {
                enqueue(task);
                return false;
            }
            services.getObject().generateCalendars(task);
            return true;
        } finally {
            try {
                lock.unlock();
            } finally {
                wakeNextIfIdle();
            }
        }
    }

    /**
     * 按经过权限校验的租户数据源隔离执行锁，空数据源归入默认业务库。
     *
     * @param dataSourceKey 租户数据源标识
     * @return 租户日历执行锁名称
     */
    static String executionLockKey(String dataSourceKey) {
        String scope = dataSourceKey == null || dataSourceKey.isBlank() ? "default" : dataSourceKey;
        return PREFIX + "execution:" + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(scope.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 仅在队首没有执行者时启动消费链；繁忙时由上一任务结束后衔接。
     * 完成方释放锁后也调用本方法，覆盖队列判空与新任务入队的交接边界。
     */
    private void wakeNextIfIdle() {
        if (!running || locks.getLock(CONSUMER_LOCK).isLocked()) {
            return;
        }
        var records = redis.opsForStream().range(STREAM, Range.unbounded(), Limit.limit().count(1));
        if (records == null || records.isEmpty()) {
            return;
        }
        ResourceCalendarRefreshTask head;
        try {
            head = json.readValue(records.get(0).getValue().get("payload").toString(), ResourceCalendarRefreshTask.class);
        } catch (RuntimeException exception) {
            notifyConsumer();
            return;
        }
        if (head == null || !locks.getLock(executionLockKey(head.dataSourceKey())).isLocked()) {
            notifyConsumer();
        }
    }

    /**
     * 入队或启动后直接唤醒消费者，正在执行时仅记录通知，不额外创建消费线程。
     */
    private void notifyConsumer() {
        synchronized (consumptionMonitor) {
            if (!running) {
                return;
            }
            consumptionRequested = true;
            if (!consumptionScheduled) {
                consumptionScheduled = true;
                executor.execute(this::consumeAvailable);
            }
        }
    }

    /**
     * 上一条任务执行结束后立即继续下一条，队列为空即退出，不使用周期轮询或递归调用。
     * 判空到退出期间收到入队通知时继续消费，防止遗漏最后一次唤醒。
     */
    private void consumeAvailable() {
        while (running) {
            synchronized (consumptionMonitor) {
                consumptionRequested = false;
            }
            try {
                while (running && consumeNext()) {
                    /**
                     * 只有上一条完成或记录失败后才领取下一条，避免异步批次交叉执行。
                     */
                }
            } catch (RuntimeException exception) {
                LOG.error("资源日历队列暂时无法消费，未确认任务保留，等待后续入队或服务重启唤醒", exception);
            }
            synchronized (consumptionMonitor) {
                if (!running || !consumptionRequested) {
                    consumptionScheduled = false;
                    return;
                }
            }
        }
        synchronized (consumptionMonitor) {
            consumptionScheduled = false;
        }
    }

    /**
     * 同步完成一条队首任务，所有批次执行结束或发生异常后再确认，失败也允许下一条继续。
     *
     * @return 是否领取并处理过任务
     */
    public boolean consumeNext() {
        var consumerLock = locks.getLock(CONSUMER_LOCK);
        consumerLock.lock();
        try {
            List<?> record = redis.execute(CLAIM, List.of(STREAM));
            if (record == null || record.isEmpty()) {
                return false;
            }
            String id = record.get(0).toString();
            String payload = record.get(1).toString();
            ResourceCalendarRefreshTask task;
            try {
                task = json.readValue(payload, ResourceCalendarRefreshTask.class);
                if (task == null) {
                    throw new ServiceException("资源日历刷新任务不能为空");
                }
            } catch (RuntimeException exception) {
                redis.execute(COMPLETE, List.of(STREAM, FAILURES), id, payload, describeFailure(id, exception));
                return true;
            }
            var executionLock = locks.getLock(executionLockKey(task.dataSourceKey()));
            if (!executionLock.tryLock()) {
                return false;
            }
            try {
                String failure = "";
                boolean pushed = false;
                try {
                    if (task.dataSourceKey() != null && !task.dataSourceKey().isBlank()) {
                        DynamicDataSourceContextHolder.push(task.dataSourceKey());
                        pushed = true;
                    }
                    SecurityContextHolder.setUserName(task.operator());
                    services.getObject().generateCalendars(task);
                } catch (RuntimeException exception) {
                    failure = describeFailure(id, exception);
                } finally {
                    SecurityContextHolder.remove();
                    if (pushed) {
                        DynamicDataSourceContextHolder.poll();
                    }
                }
                redis.execute(COMPLETE, List.of(STREAM, FAILURES), id, payload, failure);
                return true;
            } finally {
                executionLock.unlock();
            }
        } finally {
            try {
                consumerLock.unlock();
            } finally {
                wakeNextIfIdle();
            }
        }
    }

    /**
     * 限制失败信息长度并记录日志，避免异常任务阻止后续任务处理。
     *
     * @param id 失败任务标识
     * @param exception 解析或生成异常
     * @return 可以写入失败流的异常摘要
     */
    private String describeFailure(String id, RuntimeException exception) {
        LOG.error("资源日历任务{}执行失败，保留已完成批次，记录后继续下一条", id, exception);
        String failure = exception.getClass().getSimpleName() + ": " + exception.getMessage();
        return failure.length() > 2000 ? failure.substring(0, 2000) : failure;
    }

    /**
     * 返回当前实例是否已经启动自动消费。
     *
     * @return 是否正在消费
     */
    @Override
    public boolean isRunning() {
        return running;
    }

    /**
     * 停止领取新任务，当前任务随已有执行退出。
     */
    @Override
    public void stop() {
        synchronized (consumptionMonitor) {
            running = false;
            executor.shutdown();
        }
    }

    /**
     * 销毁时关闭消费线程，遗留未确认任务由后续实例恢复。
     */
    @PreDestroy
    public void close() {
        stop();
    }
}

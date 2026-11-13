package com.hk.common.snapshot;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.trace.TraceContext;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.snapshot.model.BaseCalculationData;
import com.hk.common.snapshot.model.SnapshotContext;
import com.hk.common.snapshot.support.AggregateMetadata;
import com.hk.common.snapshot.support.AggregateMetadata.AggregatePlan;
import com.hk.common.snapshot.support.AggregateMetadata.SelectedRows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Supplier;

/**
 * 公共快照模板，统一获取整体、转换本地类型、采集标记数据并异步调用标准服务。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
public class SnapshotTemplate {

    /**
     * 快照日志，失败不改变已取得的计算输入。
     */
    private static final Logger log = LoggerFactory.getLogger(SnapshotTemplate.class);

    private final ObjectMapper objectMapper;

    private final AggregateMetadata metadata;

    private final ThreadPoolExecutor executor;

    private final DataSource dataSource;

    /**
     * 绑定公共组件，只允许有界且拒绝后抛错的专用线程池。
     *
     * @param objectMapper 项目统一JSON转换器
     * @param metadata 本地整体元数据
     * @param executor 专用有界执行器
     * @param dataSource 当前服务数据源
     * @throws IllegalArgumentException 执行器可能回退调用线程或队列无界时抛出
     */
    public SnapshotTemplate(ObjectMapper objectMapper, AggregateMetadata metadata,
                            ThreadPoolExecutor executor, DataSource dataSource) {
        if (!(executor.getRejectedExecutionHandler() instanceof ThreadPoolExecutor.AbortPolicy)
                || (long) executor.getQueue().remainingCapacity() + executor.getQueue().size() >= Integer.MAX_VALUE) {
            throw new IllegalArgumentException("快照必须使用有界队列和AbortPolicy，禁止调用线程回退");
        }
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.metadata = Objects.requireNonNull(metadata);
        this.executor = executor;
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    /**
     * 取得远程整体并触发存储，返回后修改原始数据不会影响已采集的独立快照。
     * 查询及返回对象JSON转换失败直接抛出；快照解析、队列拒绝和存储失败只记录日志。
     *
     * @param context 服务端可信计算上下文
     * @param dataType 消费方具体整体类型，仅在本地使用
     * @param queryAction 返回JSON整体的Feign调用或其他数据读取动作
     * @param <T> 消费方整体类型
     * @return 当次取得的整体数据
     * @throws ServiceException 远程响应失败或整体为空时抛出
     * @throws IllegalArgumentException 必要调用参数为空时抛出
     * @throws RuntimeException 取数动作或JSON转换失败时抛出
     */
    public final <T extends BaseCalculationData> T load(SnapshotContext context, Class<T> dataType,
                                                       Supplier<AjaxResult<JsonNode>> queryAction) {
        Objects.requireNonNull(context, "快照上下文不能为空");
        Objects.requireNonNull(queryAction, "整体读取动作不能为空");
        Objects.requireNonNull(dataType, "整体类型不能为空");
        AjaxResult<JsonNode> response = queryAction.get();
        if (response == null || !response.isSuccess()) {
            throw new ServiceException("基础数据获取失败");
        }
        JsonNode payload = response.getData();
        if (payload == null || !payload.isObject()) {
            throw new ServiceException("基础数据整体必须为非空JSON对象");
        }
        T aggregate = objectMapper.convertValue(payload, dataType);
        long capturedAt = System.currentTimeMillis();
        try {
            executor.execute(() -> {
                try {
                    AggregatePlan plan = metadata.requirePlan(dataType);
                    BaseCalculationData captured = objectMapper.convertValue(payload, dataType);
                    List<SelectedRows> selected = plan.readAndValidate(captured);
                    for (SelectedRows part : selected) {
                        if (part.rows().isEmpty()) {
                            continue;
                        }
                        try {
                            Runnable saveAction = part.binding().prepare(context, part.rows(), capturedAt);
                            executeSave(context, part.binding().code(), saveAction);
                        } catch (RuntimeException exception) {
                            log.error("快照准备失败，calcVersion={}，code={}",
                                    context.calcVersion(), part.binding().code(), exception);
                        }
                    }
                } catch (RuntimeException exception) {
                    log.error("快照解析失败，calcVersion={}，type={}",
                            context.calcVersion(), dataType.getName(), exception);
                }
            });
        } catch (RuntimeException exception) {
            log.error("快照派发失败，calcVersion={}，type={}",
                    context.calcVersion(), dataType.getName(), exception);
        }
        return aggregate;
    }

    /**
     * 恢复可信本地数据源和链路后调用Spring服务代理，失败后清理工作线程。
     *
     * @param context 采集时上下文
     * @param code 数据集编码
     * @param saveAction 标准服务批量保存动作
     */
    private void executeSave(SnapshotContext context, String code, Runnable saveAction) {
        try (TraceContext.Scope ignored = TraceContext.open(context.traceId())) {
            String key = context.dataSourceKey();
            if (!key.isEmpty() && (!(dataSource instanceof DynamicRoutingDataSource routing)
                    || !routing.getDataSources().containsKey(key))) {
                throw new IllegalArgumentException("快照目标数据源未加载，拒绝回退主库：" + key);
            }
            DynamicDataSourceContextHolder.push(key);
            try {
                saveAction.run();
            } finally {
                DynamicDataSourceContextHolder.poll();
            }
        } catch (RuntimeException exception) {
            log.error("快照保存失败，calcVersion={}，code={}", context.calcVersion(), code, exception);
        }
    }
}

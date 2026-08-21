package com.hk.algorithm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.algorithm.component.AlgorithmBusinessComponentRegistry;
import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.mapper.AlgorithmExecutionLogMapper;
import com.hk.algorithm.service.IAlgorithmExecutionService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.file.domain.FileDownloadResult;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 算法执行标准服务实现，统一管理执行日志、状态迁移、归档下载和临时文件操作。
 *
 * @author hk
 * @date 2026-07-31 09:45:00
 */
@Service
public class AlgorithmExecutionServiceImpl
        extends ServiceImpl<AlgorithmExecutionLogMapper, AlgorithmExecutionLog>
        implements IAlgorithmExecutionService {
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionProperties properties;

    /**
     * 算法业务组件注册中心延迟提供器。
     */
    private final ObjectProvider<AlgorithmBusinessComponentRegistry> componentRegistryProvider;

    /**
     * 创建算法执行标准服务实现。
     *
     * @param properties                算法执行配置
     * @param componentRegistryProvider 算法业务组件注册中心延迟提供器
     */
    public AlgorithmExecutionServiceImpl(
            AlgorithmExecutionProperties properties,
            ObjectProvider<AlgorithmBusinessComponentRegistry> componentRegistryProvider) {
        this.properties = properties;
        this.componentRegistryProvider = componentRegistryProvider;
    }

    /**
     * 创建新的算法执行日志。
     *
     * @param execution 待创建的算法执行日志
     */
    @Override
    public void create(AlgorithmExecutionLog execution) {
        if (baseMapper.insert(execution) != 1) {
            throw new ServiceException("算法执行日志创建失败: " + execution.getExecutionId());
        }
    }

    /**
     * 根据主键查询算法执行日志。
     *
     * @param executionId 执行日志主键
     * @return 算法执行日志
     */
    @Override
    public AlgorithmExecutionLog getRequired(Long executionId) {
        AlgorithmExecutionLog execution = baseMapper.selectById(executionId);
        if (execution == null) {
            throw new ServiceException("算法执行日志不存在: " + executionId);
        }
        return execution;
    }

    /**
     * 查询算法执行日志列表。
     *
     * @param query 查询条件
     * @return 算法执行日志列表
     */
    @Override
    public List<AlgorithmExecutionLog> list(AlgorithmExecutionLog query) {
        return baseMapper.selectList(new LambdaQueryWrapper<AlgorithmExecutionLog>()
                .eq(query.getExecutionId() != null, AlgorithmExecutionLog::getExecutionId, query.getExecutionId())
                .eq(query.getAlgorithmCode() != null, AlgorithmExecutionLog::getAlgorithmCode, query.getAlgorithmCode())
                .eq(query.getBusinessType() != null, AlgorithmExecutionLog::getBusinessType, query.getBusinessType())
                .eq(query.getExecutionStatus() != null, AlgorithmExecutionLog::getExecutionStatus,
                        query.getExecutionStatus())
                .orderByDesc(AlgorithmExecutionLog::getExecutionId));
    }

    /**
     * 锁定全局最早的等待执行日志。
     *
     * @return 可领取的执行日志，不存在时返回空
     */
    @Override
    public AlgorithmExecutionLog selectEligibleForUpdate() {
        return baseMapper.selectEligibleForUpdate();
    }

    /**
     * 将等待任务原子更新为运行状态并绑定执行节点。
     *
     * @param executionId     执行日志主键
     * @param workerId        执行节点标识
     * @param leaseExpireTime 执行租约到期时间
     * @return 是否领取成功
     */
    @Override
    public boolean claim(Long executionId,
                         String workerId,
                         LocalDateTime leaseExpireTime) {
        return baseMapper.claim(executionId, workerId, leaseExpireTime) == 1;
    }

    /**
     * 查询租约已经过期且尚未完成的算法执行日志。
     *
     * @param limit 最大返回数量
     * @return 过期执行日志列表
     */
    @Override
    public List<AlgorithmExecutionLog> selectExpired(int limit) {
        return baseMapper.selectExpiredExecutions(limit);
    }

    /**
     * 将已创建的执行日志原子迁移到输入数据组装阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否获得输入数据组装权
     */
    @Override
    public boolean beginAssembly(Long executionId) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.CREATED.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将已生成输入文件的执行日志迁移到等待调度阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    @Override
    public boolean queueAfterAssembly(Long executionId) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.QUEUED.name())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将输入组装异常的执行日志收口为已完成异常结果。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 输入组装异常说明
     */
    @Override
    public void completeAssemblyFailure(Long executionId, String errorMessage) {
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.CREATED.name(), AlgorithmExecutionStatus.ASSEMBLING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ABNORMAL.name())
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("version = version + 1")
                .setSql("update_time = now()"));
    }

    /**
     * 标记算法进程已经启动。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @param pid         算法进程标识
     * @return 是否更新成功
     */
    @Override
    public boolean markProcessStarted(Long executionId,
                                      String workerId,
                                      long pid) {
        LocalDateTime now = LocalDateTime.now();
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getPid, pid)
                .set(AlgorithmExecutionLog::getStartTime, now)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 保存状态文件中的最新运行状态并刷新租约。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @param progress    算法执行进度
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void observeStatus(Long executionId,
                              String workerId,
                              Integer progress) {
        LocalDateTime now = LocalDateTime.now();
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getHeartbeatTime, now)
                .set(AlgorithmExecutionLog::getLeaseExpireTime, now.plusSeconds(properties.getLeaseSeconds()))
                .setSql("version = version + 1")
                .setSql("update_time = now()"));
    }

    /**
     * 刷新运行任务的数据库租约，不改变算法状态文件内容。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void heartbeat(Long executionId, String workerId) {
        LocalDateTime leaseExpireTime = LocalDateTime.now().plusSeconds(properties.getLeaseSeconds());
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getWorkerId, workerId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RUNNING.name())
                .set(AlgorithmExecutionLog::getHeartbeatTime, LocalDateTime.now())
                .set(AlgorithmExecutionLog::getLeaseExpireTime, leaseExpireTime)
                .setSql("update_time = now()"));
    }

    /**
     * 查询当前节点需要监控的算法执行任务。
     *
     * @param workerId 执行节点标识
     * @return 需要监控的算法执行任务列表
     */
    @Override
    public List<AlgorithmExecutionLog> selectMonitored(String workerId) {
        return baseMapper.selectMonitoredExecutions(workerId);
    }

    /**
     * 原子进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    @Override
    public boolean beginFinalizing(Long executionId) {
        return baseMapper.beginFinalizing(executionId) == 1;
    }

    /**
     * 在租约仍然过期时进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否成功抢占异常收口权
     */
    @Override
    public boolean beginFinalizingExpired(Long executionId) {
        return baseMapper.beginFinalizingExpired(executionId) == 1;
    }

    /**
     * 将完成进程收口的任务标记为等待输出结果消费。
     *
     * @param execution 执行日志更新数据
     * @return 是否更新成功
     */
    @Override
    public boolean markResultPending(AlgorithmExecutionLog execution) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, execution.getExecutionId())
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.FINALIZING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getProgress, execution.getProgress())
                .set(AlgorithmExecutionLog::getErrorMessage, execution.getErrorMessage())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 原子获得算法输出结果消费权。
     *
     * @param executionId 执行日志主键
     * @return 是否获得结果消费权
     */
    @Override
    public boolean beginResultProcessing(Long executionId) {
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PROCESSING.name())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将结果处理中的任务更新为最终执行状态。
     *
     * @param executionId  执行日志主键
     * @param status       最终执行状态
     * @param errorMessage 结果或异常说明
     * @param progress     最终执行进度
     * @return 是否更新成功
     */
    @Override
    public boolean completeResult(Long executionId,
                                  AlgorithmExecutionStatus status,
                                  String errorMessage,
                                  Integer progress) {
        if (!isTerminal(status)) {
            throw new ServiceException("不允许使用非终态结束算法执行: " + status);
        }
        return baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .eq(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.RESULT_PROCESSING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, status.name())
                .set(progress != null, AlgorithmExecutionLog::getProgress, progress)
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("version = version + 1")
                .setSql("update_time = now()")) > 0;
    }

    /**
     * 将收口阶段的文件处理异常记录为最终异常状态。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 异常说明
     */
    @Override
    public void completeFinalizingFailure(Long executionId, String errorMessage) {
        baseMapper.update(null, new LambdaUpdateWrapper<AlgorithmExecutionLog>()
                .eq(AlgorithmExecutionLog::getExecutionId, executionId)
                .in(AlgorithmExecutionLog::getExecutionStatus,
                        AlgorithmExecutionStatus.FINALIZING.name(), AlgorithmExecutionStatus.RESULT_PENDING.name())
                .set(AlgorithmExecutionLog::getExecutionStatus, AlgorithmExecutionStatus.ABNORMAL.name())
                .set(AlgorithmExecutionLog::getErrorMessage, errorMessage)
                .set(AlgorithmExecutionLog::getCompleteTime, LocalDateTime.now())
                .setSql("version = version + 1")
                .setSql("update_time = now()"));
    }

    /**
     * 判断执行状态是否为不可继续流转的最终状态。
     *
     * @param status 执行状态
     * @return 是否为最终状态
     */
    @Override
    public boolean isTerminal(AlgorithmExecutionStatus status) {
        return status == AlgorithmExecutionStatus.SUCCESS
                || status == AlgorithmExecutionStatus.FAILED
                || status == AlgorithmExecutionStatus.CANCELLED
                || status == AlgorithmExecutionStatus.TIMEOUT
                || status == AlgorithmExecutionStatus.ABNORMAL;
    }

    /**
     * 请求终止尚未完成的算法执行。
     *
     * @param executionId 执行日志主键
     * @return 是否成功迁移到终止状态
     */
    @Override
    public boolean requestTermination(Long executionId) {
        return baseMapper.requestTermination(executionId) == 1;
    }

    /**
     * 判断算法执行是否正在终止。
     *
     * @param executionId 执行日志主键
     * @return 是否正在终止
     */
    @Override
    public boolean isTerminating(Long executionId) {
        return AlgorithmExecutionStatus.TERMINATING.name()
                .equals(getRequired(executionId).getExecutionStatus());
    }

    /**
     * 打开指定执行任务保存的最终归档。
     *
     * @param executionId 执行日志主键
     * @return 文件下载结果
     * @throws Exception 文件存储读取失败时抛出
     */
    @Override
    public FileDownloadResult openArchive(Long executionId) throws Exception {
        AlgorithmExecutionLog execution = getRequired(executionId);
        AlgorithmBusinessComponentRegistry componentRegistry =
                componentRegistryProvider.getIfAvailable();
        if (componentRegistry == null) {
            throw new ServiceException("算法业务组件注册中心不可用");
        }
        FileDownloadResult result = componentRegistry.getRequired(execution).fileHandler().openArchive(
                AlgorithmFileContext.builder()
                        .execution(execution)
                        .scene(AlgorithmFileScene.FINAL_ARCHIVE)
                        .build());
        if (result == null || (result.getInputStream() == null && isBlank(result.getDownloadUrl()))) {
            throw new ServiceException("hk-file未返回可下载的算法执行归档: " + executionId);
        }
        return result;
    }

    /**
     * 将目录中的普通文件压缩到指定ZIP文件并保留相对目录结构。
     *
     * @param sourceDirectory 待压缩目录
     * @param archivePath     ZIP文件路径
     * @throws IOException 目录遍历或压缩写入失败时抛出
     */
    @Override
    public void createArchive(Path sourceDirectory, Path archivePath) throws IOException {
        Path source = sourceDirectory.toAbsolutePath().normalize();
        if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS)) {
            throw new ServiceException("待压缩算法目录不存在: " + source);
        }
        Path archive = archivePath.toAbsolutePath().normalize();
        Files.createDirectories(archive.getParent());
        try (Stream<Path> paths = Files.walk(source);
             ZipOutputStream outputStream = new ZipOutputStream(
                     new BufferedOutputStream(Files.newOutputStream(archive)), StandardCharsets.UTF_8)) {
            Iterator<Path> iterator = paths.iterator();
            while (iterator.hasNext()) {
                Path file = iterator.next().toAbsolutePath().normalize();
                if (!file.startsWith(source) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                    continue;
                }
                String entryName = source.relativize(file).toString().replace('\\', '/');
                if (entryName.isBlank() || entryName.startsWith("../")) {
                    continue;
                }
                outputStream.putNextEntry(new ZipEntry(entryName));
                Files.copy(file, outputStream);
                outputStream.closeEntry();
            }
            outputStream.finish();
        }
    }

    /**
     * 将ZIP文件安全解压到指定目录，拒绝越过目标目录的条目。
     *
     * @param archivePath     ZIP文件路径
     * @param targetDirectory 目标目录
     * @throws IOException ZIP读取或文件写入失败时抛出
     */
    @Override
    public void extractArchive(Path archivePath, Path targetDirectory) throws IOException {
        Path target = targetDirectory.toAbsolutePath().normalize();
        Files.createDirectories(target);
        try (ZipInputStream inputStream = new ZipInputStream(
                new BufferedInputStream(Files.newInputStream(archivePath)), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = inputStream.getNextEntry()) != null) {
                Path destination = target.resolve(entry.getName()).normalize();
                if (!destination.startsWith(target)) {
                    throw new ServiceException("算法归档包含非法路径: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
                }
                inputStream.closeEntry();
            }
        }
    }

    /**
     * 递归删除受控临时目录，不跟随符号链接。
     *
     * @param directory 待删除目录
     * @throws IOException 目录遍历或删除失败时抛出
     */
    @Override
    public void deleteDirectory(Path directory) throws IOException {
        Path target = directory.toAbsolutePath().normalize();
        if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(target)) {
            Iterator<Path> iterator = paths.sorted(Comparator.reverseOrder()).iterator();
            while (iterator.hasNext()) {
                Files.deleteIfExists(iterator.next());
            }
        }
    }

    /**
     * 判断文本是否为空。
     *
     * @param value 待判断文本
     * @return 文本是否为空
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

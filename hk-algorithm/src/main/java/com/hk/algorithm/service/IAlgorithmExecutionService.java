package com.hk.algorithm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.dto.AlgorithmExecutionLogDTO;
import com.hk.algorithm.domain.enums.AlgorithmExecutionStatus;
import com.hk.common.file.domain.FileDownloadResult;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 算法执行标准服务接口，统一定义执行日志、状态迁移、归档下载和临时文件操作。
 *
 * @author hk
 * @date 2026-07-31 09:45:00
 */
public interface IAlgorithmExecutionService extends IService<AlgorithmExecutionLog> {

    /**
     * 创建新的算法执行日志。
     *
     * @param execution 待创建的算法执行日志
     */
    void create(AlgorithmExecutionLog execution);

    /**
     * 根据主键查询算法执行日志，不存在时抛出异常。
     *
     * @param executionId 执行日志主键
     * @return 算法执行日志
     */
    AlgorithmExecutionLog getRequired(Long executionId);

    /**
     * 根据查询条件查询算法执行日志列表。
     *
     * @param query 查询条件
     * @return 算法执行日志列表
     */
    List<AlgorithmExecutionLog> list(AlgorithmExecutionLogDTO query);

    /**
     * 锁定全局最早的等待执行日志。
     *
     * @return 可领取的执行日志，不存在时返回空
     */
    AlgorithmExecutionLog selectEligibleForUpdate();

    /**
     * 将等待任务原子更新为运行状态并绑定执行节点。
     *
     * @param executionId     执行日志主键
     * @param workerId        执行节点标识
     * @param leaseExpireTime 执行租约到期时间
     * @return 是否领取成功
     */
    boolean claim(Long executionId, String workerId, LocalDateTime leaseExpireTime);

    /**
     * 查询租约已经过期且尚未完成的算法执行日志。
     *
     * @param limit 最大返回数量
     * @return 过期执行日志列表
     */
    List<AlgorithmExecutionLog> selectExpired(int limit);

    /**
     * 将已创建的执行日志原子迁移到输入数据组装阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否获得输入数据组装权
     */
    boolean beginAssembly(Long executionId);

    /**
     * 将已生成输入文件的执行日志迁移到等待调度阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    boolean queueAfterAssembly(Long executionId);

    /**
     * 将输入组装异常的执行日志收口为已完成异常结果。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 输入组装异常说明
     */
    void completeAssemblyFailure(Long executionId, String errorMessage);

    /**
     * 标记算法进程已经启动。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @param pid         算法进程标识
     * @return 是否更新成功
     */
    boolean markProcessStarted(Long executionId, String workerId, long pid);

    /**
     * 保存状态文件中的最新运行状态并刷新租约。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     * @param progress    算法执行进度
     */
    void observeStatus(Long executionId, String workerId, Integer progress);

    /**
     * 刷新运行任务的数据库租约，不改变算法状态文件内容。
     *
     * @param executionId 执行日志主键
     * @param workerId    执行节点标识
     */
    void heartbeat(Long executionId, String workerId);

    /**
     * 查询当前节点需要监控的算法执行任务。
     *
     * @param workerId 执行节点标识
     * @return 需要监控的算法执行任务列表
     */
    List<AlgorithmExecutionLog> selectMonitored(String workerId);

    /**
     * 原子进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否更新成功
     */
    boolean beginFinalizing(Long executionId);

    /**
     * 在租约仍然过期时进入执行结果收口阶段。
     *
     * @param executionId 执行日志主键
     * @return 是否成功抢占异常收口权
     */
    boolean beginFinalizingExpired(Long executionId);

    /**
     * 将完成进程收口的任务标记为等待输出结果消费。
     *
     * @param execution 执行日志更新数据
     * @return 是否更新成功
     */
    boolean markResultPending(AlgorithmExecutionLog execution);

    /**
     * 原子获得算法输出结果消费权。
     *
     * @param executionId 执行日志主键
     * @return 是否获得结果消费权
     */
    boolean beginResultProcessing(Long executionId);

    /**
     * 将结果处理中的任务更新为最终执行状态。
     *
     * @param executionId  执行日志主键
     * @param status       最终执行状态
     * @param errorMessage 结果或异常说明
     * @param progress     最终执行进度
     * @return 是否更新成功
     */
    boolean completeResult(Long executionId, AlgorithmExecutionStatus status, String errorMessage, Integer progress);

    /**
     * 将收口阶段的文件处理异常记录为最终异常状态。
     *
     * @param executionId  执行日志主键
     * @param errorMessage 异常说明
     */
    void completeFinalizingFailure(Long executionId, String errorMessage);

    /**
     * 判断执行状态是否为不可继续流转的最终状态。
     *
     * @param status 执行状态
     * @return 是否为最终状态
     */
    boolean isTerminal(AlgorithmExecutionStatus status);

    /**
     * 请求终止尚未完成的算法执行。
     *
     * @param executionId 执行日志主键
     * @return 是否成功迁移到终止状态
     */
    boolean requestTermination(Long executionId);

    /**
     * 判断算法执行是否正在终止。
     *
     * @param executionId 执行日志主键
     * @return 是否正在终止
     */
    boolean isTerminating(Long executionId);

    /**
     * 打开指定执行任务保存的最终归档。
     *
     * @param executionId 执行日志主键
     * @return 文件下载结果
     * @throws Exception 文件存储读取失败时抛出
     */
    FileDownloadResult openArchive(Long executionId) throws Exception;

    /**
     * 将目录中的普通文件压缩到指定ZIP文件并保留相对目录结构。
     *
     * @param sourceDirectory 待压缩目录
     * @param archivePath     ZIP文件路径
     * @throws IOException 目录遍历或压缩写入失败时抛出
     */
    void createArchive(Path sourceDirectory, Path archivePath) throws IOException;

    /**
     * 将ZIP文件安全解压到指定目录，拒绝越过目标目录的条目。
     *
     * @param archivePath     ZIP文件路径
     * @param targetDirectory 目标目录
     * @throws IOException ZIP读取或文件写入失败时抛出
     */
    void extractArchive(Path archivePath, Path targetDirectory) throws IOException;

    /**
     * 递归删除受控临时目录，不跟随符号链接。
     *
     * @param directory 待删除目录
     * @throws IOException 目录遍历或删除失败时抛出
     */
    void deleteDirectory(Path directory) throws IOException;
}

package com.hk.algorithm.config;

import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.common.core.exception.ServiceException;
import com.hk.message.core.enums.MessageChannelType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 算法执行配置属性。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@ConfigurationProperties(prefix = "hk.algorithm")
@Getter
@Setter
public class AlgorithmExecutionProperties {

    /**
     * 算法脚本受控根目录。
     */
    private Path scriptRoot = Path.of("algorithm-scripts");
    /**
     * 集群可同时运行的算法进程数量。
     */
    private int maxConcurrent = 2;
    /**
     * 算法进程启动线程数量。
     */
    private int launcherThreads = 4;
    /**
     * 执行领取租约秒数。
     */
    private long leaseSeconds = 60L;
    /**
     * 状态文件监控间隔毫秒数。
     */
    private long monitorIntervalMillis = 3000L;
    /**
     * 定时调度扫描间隔毫秒数。
     */
    private long pollingIntervalMillis = 30000L;
    /**
     * 进程退出后等待终态状态文件的宽限秒数。
     */
    private long processExitGraceSeconds = 10L;
    /**
     * 单次扫描允许处理的过期执行数量。
     */
    private int pollingBatchSize = 100;
    /**
     * 业务类型执行策略映射。
     */
    private Map<String, BusinessPolicy> businessTypes = new HashMap<>();

    /**
     * 算法定义映射。
     */
    private Map<String, Definition> definitions = new HashMap<>();

    /**
     * 获取指定业务类型的执行策略。
     *
     * @param businessType 业务类型
     * @return 业务类型执行策略
     * @throws ServiceException 业务类型执行策略不存在时抛出
     */
    public BusinessPolicy getRequiredBusinessPolicy(String businessType) {
        BusinessPolicy policy = businessTypes.get(businessType);
        if (policy == null) {
            throw new ServiceException("未配置算法业务类型执行策略: " + businessType);
        }
        if (policy.getMessageChannel() == null) {
            throw new ServiceException("未配置算法业务类型消息通道: " + businessType);
        }
        if (policy.getMessageChannel() != MessageChannelType.LOCAL
                && (policy.getMessageSendType() == null || policy.getMessageSendType().isBlank())) {
            throw new ServiceException("未配置算法业务类型次级消息发送类型: " + businessType);
        }
        return policy;
    }

    /**
     * 获取指定编码的算法定义。
     *
     * @param algorithmCode 算法编码
     * @return 算法定义
     * @throws ServiceException 算法定义不存在时抛出
     */
    public Definition getRequiredDefinition(String algorithmCode) {
        Definition definition = definitions.get(algorithmCode);
        if (definition == null) {
            throw new ServiceException("未配置算法定义: " + algorithmCode);
        }
        return definition;
    }

    /**
     * 单个业务类型的算法执行策略。
     *
     * @author hk
     * @date 2026-07-29 16:20:00
     */
    @Getter
    @Setter
    public static class BusinessPolicy {
        /**
         * 业务类型对应的算法编码。
         */
        private String algorithmCode;

        /**
         * 算法内部事件发送通道。
         */
        private MessageChannelType messageChannel;

        /**
         * 一级消息通道下的次级发送类型。
         */
        private String messageSendType;

        /**
         * 是否在业务结果解析完成后写入系统提示消息。
         */
        private boolean notifyEnabled;

        /**
         * 默认系统消息提示类型。
         */
        private AlgorithmMessagePromptType messagePromptType = AlgorithmMessagePromptType.AUTO;
    }

    /**
     * 单个算法的运行协议定义。
     *
     * @author hk
     * @date 2026-07-27 17:30:00
     */
    @Getter
    @Setter
    public static class Definition {

        /**
         * Windows 系统命令模板。
         */
        private List<String> windowsCommand = new ArrayList<>();
        /**
         * Linux 系统命令模板。
         */
        private List<String> linuxCommand = new ArrayList<>();
        /**
         * 单次运行最大持续秒数。
         */
        private long timeoutSeconds = 3600L;
        /**
         * 算法终态状态编码列表。
         */
        private List<String> terminalStatusCodes = new ArrayList<>(List.of("SUCCESS", "FAILED", "CANCELLED"));
        /**
         * 算法成功状态编码列表。
         */
        private List<String> successStatusCodes = new ArrayList<>(List.of("SUCCESS"));

    }
}

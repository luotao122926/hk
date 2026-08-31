package com.hk.algorithm.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.enums.AlgorithmMessagePromptType;
import com.hk.algorithm.mapper.AlgorithmExecutionConfigMapper;
import com.hk.algorithm.service.IAlgorithmExecutionConfigService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.message.core.enums.MessageChannelType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * 算法执行配置服务实现，统一完成配置定位和运行前校验。
 *
 * @author hk
 * @date 2026-08-28 10:45:00
 */
@Service
public class AlgorithmExecutionConfigServiceImpl
        extends BatchServiceImpl<AlgorithmExecutionConfigMapper, AlgorithmExecutionConfig>
        implements IAlgorithmExecutionConfigService {

    /**
     * 根据业务类型和输入类型查询唯一启用配置。
     *
     * @param businessType 算法业务类型
     * @param inputType 算法输入类型
     * @return 启用的算法执行配置
     */
    @Override
    public AlgorithmExecutionConfig getRequired(AlgorithmBusinessType businessType,
                                                AlgorithmInputType inputType) {
        if (businessType == null || inputType == null) {
            throw new ServiceException("算法业务类型和输入类型不能为空");
        }
        List<AlgorithmExecutionConfig> configs = baseMapper.selectList(
                Wrappers.<AlgorithmExecutionConfig>lambdaQuery()
                        .eq(AlgorithmExecutionConfig::getBusinessType, businessType.getCode())
                        .eq(AlgorithmExecutionConfig::getInputType, inputType.getCode())
                        .eq(AlgorithmExecutionConfig::getStatus, "0"));
        if (configs.isEmpty()) {
            throw new ServiceException("未配置启用的算法执行参数: "
                    + businessType.getCode() + ":" + inputType.getCode());
        }
        if (configs.size() > 1) {
            throw new ServiceException("算法执行配置不唯一: "
                    + businessType.getCode() + ":" + inputType.getCode());
        }
        AlgorithmExecutionConfig config = configs.get(0);
        validate(config);
        return config;
    }

    /**
     * 根据执行日志查询对应的唯一启用配置。
     *
     * @param execution 算法执行日志
     * @return 启用的算法执行配置
     */
    @Override
    public AlgorithmExecutionConfig getRequired(AlgorithmExecutionLog execution) {
        if (execution == null) {
            throw new ServiceException("算法执行日志不能为空");
        }
        AlgorithmExecutionConfig config = execution.getConfigId() == null
                ? getRequired(AlgorithmBusinessType.fromCode(execution.getBusinessType()),
                        AlgorithmInputType.fromCode(execution.getInputType()))
                : baseMapper.selectById(execution.getConfigId());
        if (config == null) {
            throw new ServiceException("算法执行配置不存在: " + execution.getConfigId());
        }
        validate(config);
        if (!execution.getBusinessType().equals(config.getBusinessType())
                || !execution.getInputType().equals(config.getInputType())) {
            throw new ServiceException("算法执行配置与执行记录的业务类型或输入类型不一致: "
                    + execution.getExecutionId());
        }
        if (execution.getAlgorithmCode() != null
                && !execution.getAlgorithmCode().equals(config.getAlgorithmCode())) {
            throw new ServiceException("算法执行配置已变更，算法编码与执行记录不一致: "
                    + execution.getExecutionId());
        }
        return config;
    }

    /**
     * 校验数据库配置是否满足算法执行要求。
     *
     * @param config 待校验算法执行配置
     */
    private void validate(AlgorithmExecutionConfig config) {
        if (isBlank(config.getAlgorithmCode())) {
            throw new ServiceException("算法执行配置缺少算法编码: " + config.getConfigId());
        }
        if (config.getFileStorageType() == null) {
            throw new ServiceException("算法执行配置缺少文件存储类型: " + config.getConfigId());
        }
        if (config.getTimeoutSeconds() == null || config.getTimeoutSeconds() <= 0) {
            throw new ServiceException("算法执行配置的超时时间必须大于0: " + config.getConfigId());
        }
        if (isEmpty(config.getWindowsCommand()) && isEmpty(config.getLinuxCommand())) {
            throw new ServiceException("算法执行配置至少需要一个操作系统命令: " + config.getConfigId());
        }
        if (isEmpty(config.getTerminalStatusCodes()) || isEmpty(config.getSuccessStatusCodes())) {
            throw new ServiceException("算法执行配置缺少终态或成功状态编码: " + config.getConfigId());
        }
        MessageChannelType channelType;
        try {
            channelType = MessageChannelType.valueOf(
                    config.getMessageChannel().trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException exception) {
            throw new ServiceException("算法执行配置的消息通道无效: " + config.getMessageChannel());
        }
        if (channelType != MessageChannelType.LOCAL && isBlank(config.getMessageSendType())) {
            throw new ServiceException("算法执行配置缺少次级消息发送类型: " + config.getConfigId());
        }
        if (!isBlank(config.getMessagePromptType())) {
            try {
                AlgorithmMessagePromptType.valueOf(
                        config.getMessagePromptType().trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new ServiceException("算法执行配置的消息提示类型无效: "
                        + config.getMessagePromptType());
            }
        }
    }

    /**
     * 判断字符串是否为空。
     *
     * @param value 待判断字符串
     * @return 字符串是否为空
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 判断字符串列表是否为空。
     *
     * @param values 待判断字符串列表
     * @return 字符串列表是否为空
     */
    private boolean isEmpty(List<String> values) {
        return values == null || values.isEmpty();
    }
}

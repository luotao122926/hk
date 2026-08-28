package com.hk.algorithm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.file.enums.FileStorageType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 算法执行配置实体，按业务类型和输入类型定义算法运行及消息参数。
 *
 * @author hk
 * @date 2026-08-28 10:45:00
 */
@Getter
@Setter
@TableName(value = "algorithm_execution_config", autoResultMap = true)
public class AlgorithmExecutionConfig extends BaseEntity {

    /**
     * 配置主键。
     */
    @TableId(value = "config_id", type = IdType.ASSIGN_ID)
    private Long configId;

    /**
     * 算法业务类型。
     */
    private String businessType;

    /**
     * 算法输入类型。
     */
    private String inputType;

    /**
     * 算法编码。
     */
    private String algorithmCode;

    /**
     * 算法文件上传和下载使用的存储类型。
     */
    private FileStorageType fileStorageType;

    /**
     * Windows系统命令参数列表。
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> windowsCommand;

    /**
     * Linux系统命令参数列表。
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> linuxCommand;

    /**
     * 单次运行最大持续秒数。
     */
    private Long timeoutSeconds;

    /**
     * 算法终态状态编码列表。
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> terminalStatusCodes;

    /**
     * 算法成功状态编码列表。
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> successStatusCodes;

    /**
     * 算法内部事件消息通道。
     */
    private String messageChannel;

    /**
     * 一级消息通道下的次级发送类型。
     */
    private String messageSendType;

    /**
     * 是否在业务结果解析完成后写入系统提示消息。
     */
    private Boolean notifyEnabled;

    /**
     * 默认系统消息提示类型。
     */
    private String messagePromptType;

    /**
     * 配置状态，0表示启用，1表示停用。
     */
    private String status;
}

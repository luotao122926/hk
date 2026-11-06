package com.hk.system.configuration.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 参数配置表 sys_config
 *
 * @author hk
 */
@Getter
@Setter
public class ConfigVO extends BaseVO {

    /**
     * 参数主键
     */
    private Long id;

    /**
     * 参数名称
     */
    private String configName;

    /**
     * 参数键名
     */
    private String configKey;

    /**
     * 参数键值
     */
    private String configValue;

    /**
     * 系统内置
     */
    private String configType;

}

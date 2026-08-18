package com.hk.system.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 文件数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class FileDTO extends BaseDTO {
    /**
     * 文件名称。
     */
    private String name;

    /**
     * 文件访问地址。
     */
    private String url;
}

package com.hk.common.file.log.domain;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 文件操作日志查询条件。
 *
 * @author hk
 * @date 2026-08-31 11:40:00
 */
@Getter
@Setter
public class FileOperationLogQuery extends BaseQueryDTO {

    /**
     * 业务类型。
     */
    private String businessType;

    /**
     * 文件操作类型。
     */
    private String operationType;

    /**
     * 文件存储方式。
     */
    private String storageType;

}

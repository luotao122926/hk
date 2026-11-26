package com.hk.mps.process.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 工艺段数据库实体。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Getter
@Setter
@TableName("process_segment")
public class ProcessSegment extends BaseEntity {

    /**
     * 所属生产组织的技术主键快照。
     */
    private Long orgId;

    /**
     * 所属生产组织编码。
     */
    private String orgCode;

    /**
     * 所属生产组织名称快照。
     */
    private String orgName;

    /**
     * 全局唯一的工艺段编码。
     */
    private String processSegmentCode;

    /**
     * 工艺段名称。
     */
    private String processSegmentName;
}

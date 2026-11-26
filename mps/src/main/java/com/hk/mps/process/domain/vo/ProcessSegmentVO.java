package com.hk.mps.process.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工艺段接口响应。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Getter
@Setter
public class ProcessSegmentVO extends BaseVO {

    /**
     * 默认技术主键。
     */
    private Long id;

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

    /**
     * 公共启停状态。
     */
    private String status;
}

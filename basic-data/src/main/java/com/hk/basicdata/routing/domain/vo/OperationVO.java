package com.hk.basicdata.routing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 工序接口响应数据。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Getter
@Setter
public class OperationVO extends BaseVO {

    /**
     * 工序内部标识。
     */
    private Long id;

    /**
     * 工序编码。
     */
    private String operationCode;

    /**
     * 工序名称。
     */
    private String operationName;

    /**
     * 工序序号，可空，填写时必须为正整数。
     */
    private Integer seqNo;

    /**
     * 统一启停状态。
     */
    private String status;

    /**
     * 当前工序关联的资源池及主备优先级信息。
     */
    private List<OperationResourcePoolVO> operationResourcePoolList = List.of();
}

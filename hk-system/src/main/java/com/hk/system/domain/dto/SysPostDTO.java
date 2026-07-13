package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 岗位表 sys_post
 *
 * @author hk
 */
@Getter
@Setter
public class SysPostDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 岗位序号
     */
    private Long postId;

    /**
     * 岗位编码
     */
    private String postCode;

    /**
     * 岗位名称
     */
    private String postName;

    /**
     * 岗位排序
     */
    private Integer postSort;

    /**
     * 状态
     */
    private String status;

    /**
     * 用户是否存在此岗位标识
     */
    private boolean flag = false;

}

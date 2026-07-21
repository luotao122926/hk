package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * SysDeptVO
 */
@Getter
@Setter
public class SysDeptVO extends BaseVO {
    private static final long serialVersionUID = 1L;

    /**
    * 閮ㄩ棬ID
    */
    private Long deptId;

    /**
    * 鐖堕儴闂↖D
    */
    private Long parentId;

    /**
    * 绁栫骇鍒楄〃
    */
    private String ancestors;

    private String deptName;

    private Integer orderNum;

    /**
    * 璐熻矗浜?     */
    private String leader;

    private String phone;

    private String email;

    /**
    * 閮ㄩ棬鐘舵€?     */
    private String status;

    /**
    * 鍒犻櫎鏍囧織
    */
    private String delFlag;

    /**
    * 鐖堕儴闂ㄥ悕绉?     */
    private String parentName;

    /**
    * 瀛愰儴闂?     */
    private List<SysDeptVO> children = new ArrayList<SysDeptVO>();
}

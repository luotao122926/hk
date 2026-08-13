package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.SysRoleResourceGrant;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * SysRoleDTO
 */
@Getter
@Setter
public class SysRoleDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private String remark;

    private Long roleId;

    private String roleName;

    private String roleKey;

    private Integer roleSort;

    private String dataScope;

    /**
     * 鑿滃崟鏍戦€夋嫨椤规槸鍚﹀叧鑱旀樉绀?
     */
    private boolean menuCheckStrictly;

    /**
     * 閮ㄩ棬鏍戦€夋嫨椤规槸鍚﹀叧鑱旀樉绀?
     */
    private boolean deptCheckStrictly;

    private String status;

    /**
     * 鍒犻櫎鏍囧織
     */
    private String delFlag;

    /**
     * 鐢ㄦ埛鏄惁瀛樺湪姝よ鑹叉爣璇?
     */
    private boolean flag = false;

    /**
     * 鑿滃崟缁?
     */
    private Long[] menuIds;

    private Long[] systemIds;

    private Long[] pageIds;

    private Long[] btnIds;

    private Long[] columnIds;

    /**
     * 角色允许访问的租户标识集合。
     */
    private Long[] tenantIds;

    private List<SysRoleResourceGrant> resourceGrants;

    /**
     * 閮ㄩ棬缁?
     */
    private Long[] deptIds;

    /**
     * 瑙掕壊鑿滃崟鏉冮檺
     */
}

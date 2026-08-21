package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;


/**
 * RoleVO
 */
@Getter
@Setter
public class RoleVO extends BaseVO {

    private static final long serialVersionUID = 1L;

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

    /**
     * Authorized column identifiers.
     */
    private Long[] columnIds;

    /**
     * 角色允许访问的租户标识集合。
     */
    private Long[] tenantIds;

    /**
     * 閮ㄩ棬缁?
     */
    private Long[] deptIds;

    /**
     * 瑙掕壊鑿滃崟鏉冮檺
     */
}

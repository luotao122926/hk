package com.hk.system.api.domain;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Role permissions scoped to one system/menu/page path.
 */
@Getter
@Setter
public class SysRoleResourceGrant implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long systemId;
    private Long menuId;
    private Long pageId;
    private List<Long> btnIds = new ArrayList<>();
    private List<Long> columnIds = new ArrayList<>();
}

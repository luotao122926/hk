package com.hk.system.domain.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysUserOnlineVO {
    private String tokenId;
    private String userName;
    private String ipaddr;
    private String loginLocation;
    private String browser;
    private String os;
    private Long loginTime;
}

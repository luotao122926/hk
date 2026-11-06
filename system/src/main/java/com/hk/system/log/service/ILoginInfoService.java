package com.hk.system.log.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.vo.LoginInfoVO;
import com.hk.system.log.domain.LoginInfo;

import java.util.List;

/**
 * 系统访问日志情况信息 服务层
 *
 * @author hk
 * @date 2026-11-02 10:30:00
 */
public interface ILoginInfoService extends IService<LoginInfo> {

    /**
     * 查询系统登录日志集合
     *
     * @param query 登录日志查询条件
     * @return 登录记录集合
     */
    List<LoginInfoVO> selectLoginInfoList(LoginInfoDTO query);

    /**
     * 保存登录记录，以访问账号记录审计人员，审计时间由公共处理器填充。
     *
     * @param request 登录记录数据
     * @return 保存成功时返回真
     */
    boolean saveLoginInfo(LoginInfoDTO request);

    /**
     * 清空系统登录日志
     */
    void cleanLoginInfo();
}

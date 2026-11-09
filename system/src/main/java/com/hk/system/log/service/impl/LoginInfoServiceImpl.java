package com.hk.system.log.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.DateUtils;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.vo.LoginInfoVO;
import com.hk.system.log.domain.LoginInfo;
import com.hk.system.log.convert.LoginInfoConvert;
import com.hk.system.log.mapper.LoginInfoMapper;
import com.hk.system.log.service.ILoginInfoService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统访问日志情况信息 服务层处理
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class LoginInfoServiceImpl extends BaseServiceImpl<LoginInfoMapper, LoginInfo, LoginInfoVO> implements ILoginInfoService {

    @Resource
    private LoginInfoMapper loginInfoMapper;

    @Resource
    private LoginInfoConvert loginInfoConvert;

    /**
     * 按当前页面字段值权限查询登录日志，保留数据库分页信息。
     *
     * @param query 登录日志查询条件
     * @return 登录记录集合
     */
    @Override
    public List<LoginInfoVO> selectLoginInfoList(LoginInfoDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectLoginInfoList",
                () -> loginInfoMapper.selectLoginInfoList(query));
    }

    /**
     * 保存登录日志，使用访问账号作为审计人员，复用公共处理器生成审计时间。
     *
     * @param request 登录记录数据
     * @return 保存成功时返回真
     */
    @Override
    public boolean saveLoginInfo(LoginInfoDTO request) {
        LoginInfo loginInfo = loginInfoConvert.toEntity(request);
        loginInfo.setId(null);
        loginInfo.setCreateBy(loginInfo.getUserName());
        loginInfo.setUpdateBy(loginInfo.getUserName());
        loginInfo.setCreateTime(null);
        loginInfo.setUpdateTime(null);
        if (loginInfo.getAccessTime() == null) {
            loginInfo.setAccessTime(DateUtils.getNowDate());
        }
        return save(loginInfo);
    }

    /**
     * 清空系统登录日志
     */
    @Override
    public void cleanLoginInfo() {
        loginInfoMapper.cleanLoginInfo();
    }
}


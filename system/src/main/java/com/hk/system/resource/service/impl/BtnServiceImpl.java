package com.hk.system.resource.service.impl;

import com.hk.system.resource.domain.dto.BtnDTO;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.system.resource.domain.Btn;
import com.hk.system.resource.domain.vo.BtnVO;
import com.hk.system.resource.mapper.BtnMapper;
import com.hk.system.resource.mapper.PageBtnMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.resource.service.IBtnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 页面按钮管理服务实现。
 *
 * @author hk
 * @date 2026-08-19 10:50:00
 */
@Service
public class BtnServiceImpl extends BaseServiceImpl<BtnMapper, Btn, BtnVO> implements IBtnService {


    @Resource
    private BtnMapper btnMapper;

    @Resource
    private RoleBtnMapper roleBtnMapper;

    @Resource
    private PageBtnMapper pageBtnMapper;

    public List<Btn> selectBtnList(BtnDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectBtnList",
                () -> btnMapper.selectBtnList(query));
    }

    public List<Btn> selectBtnAll() {
        return btnMapper.selectBtnAll();
    }

    public Btn selectBtnById(Long btnId) {
        return btnMapper.selectById(btnId);
    }

    public int insertBtn(Btn btn) {
        return btnMapper.insert(btn);
    }

    public int updateBtn(Btn btn) {
        return btnMapper.updateById(btn);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<Btn> list) {
        return list == null || list.isEmpty() ? 0 : btnMapper.batchInsert(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<Btn> list) {
        return list == null || list.isEmpty() ? 0 : btnMapper.batchUpdate(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int deleteBtnByIds(Long[] btnIds) {
        if (btnIds == null || btnIds.length == 0) {
            return 0;
        }
        roleBtnMapper.deleteByBtnIds(btnIds);
        pageBtnMapper.deleteByBtnIds(btnIds);
        return btnMapper.deleteByIds(Arrays.asList(btnIds));
    }


}

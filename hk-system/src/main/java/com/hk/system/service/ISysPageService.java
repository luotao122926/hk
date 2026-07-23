package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysPage;

import java.util.List;

public interface ISysPageService extends IService<SysPage> {
    List<SysPage> selectPageList(SysPage query);

    List<SysPage> selectPageAll();

    SysPage selectPageById(Long pageId, Long systemId);

    int insertPage(SysPage page);

    int batchInsert(List<SysPage> list);

    int updatePage(SysPage page);

    int batchUpdate(List<SysPage> list);

    int deletePageByIds(Long[] pageIds);
}

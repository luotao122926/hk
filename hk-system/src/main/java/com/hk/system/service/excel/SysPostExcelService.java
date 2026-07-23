package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.SysPost;
import com.hk.system.service.ISysPostService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysPostExcelService extends AbstractExcelService<SysPost, ISysPostService> {

    public String getBusinessType() {
        return "post";
    }

    public Class<SysPost> getEntityClass() {
        return SysPost.class;
    }

    public List<SysPost> selectExportData(SysPost query) {
        return service.selectPostList(query);
    }

}

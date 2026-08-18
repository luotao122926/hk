package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.Post;
import com.hk.system.service.IPostService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostExcelService extends AbstractExcelService<Post, IPostService> {

    public String getBusinessType() {
        return "post";
    }

    public Class<Post> getEntityClass() {
        return Post.class;
    }

    public List<Post> selectExportData(Post query) {
        return service.selectPostList(query);
    }

}

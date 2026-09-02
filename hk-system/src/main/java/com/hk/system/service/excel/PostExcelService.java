package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Post;
import com.hk.system.service.IPostService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostExcelService extends AbstractExcelService<Post, IPostService> {

    /**
     * 岗位服务。
     */
    @Resource
    private IPostService postService;

    @Override
    protected IPostService getService() {
        return postService;
    }

    public String getBusinessType() {
        return "post";
    }

    /**
     * 获取岗位数据工作表名称。
     *
     * @return 岗位数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "岗位数据";
    }

    public Class<Post> getEntityClass() {
        return Post.class;
    }

    public List<Post> selectExportData(Post query) {
        return getService().selectPostList(query);
    }

}

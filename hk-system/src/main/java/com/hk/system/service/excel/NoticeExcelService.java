package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.domain.Notice;
import com.hk.system.service.INoticeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 通知公告 Excel 导出服务。
 *
 * @author hk
 * @date 2026-08-25 09:45:00
 */
@Service
public class NoticeExcelService extends AbstractExcelService<Notice, INoticeService> {

    /**
     * 通知公告服务。
     */
    @Resource
    private INoticeService noticeService;

    @Override
    protected INoticeService getService() {
        return noticeService;
    }

    /**
     * 获取通知公告业务类型。
     *
     * @return 通知公告业务类型
     */
    @Override
    public String getBusinessType() {
        return "notice";
    }

    /**
     * 获取通知公告工作表名称。
     *
     * @return 通知公告工作表名称
     */
    @Override
    public String getSheetName() {
        return "通知公告";
    }

    /**
     * 获取通知公告实体类型。
     *
     * @return 通知公告实体类型
     */
    @Override
    public Class<Notice> getEntityClass() {
        return Notice.class;
    }

    /**
     * 查询符合条件的通知公告导出数据。
     *
     * @param query 通知公告查询条件
     * @return 通知公告导出数据
     */
    public List<Notice> selectExportData(Notice query) {
        return getService().selectNoticeList(query);
    }
}

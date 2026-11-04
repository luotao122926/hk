package com.hk.basicdata.planning.controller;

import com.hk.basicdata.planning.domain.dto.TransferPathDTO;
import com.hk.basicdata.planning.domain.vo.TransferPathVO;
import com.hk.basicdata.planning.service.ITransferPathService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 转运路径管理接口。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@RestController
@RequestMapping("/transferPath")
public class TransferPathController extends BaseController {

    @Resource
    private ITransferPathService service;

    /**
     * 分页查询转运路径。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody TransferPathDTO query) {
        startPage();
        List<TransferPathVO> rows = service.selectTransferPathList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询应用页面数据权限的详情。
     *
     * @param id 记录标识
     * @return 业务详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<TransferPathVO> getInfo(@PathVariable Long id) {
        TransferPathDTO query = new TransferPathDTO();
        query.setId(id);
        List<TransferPathVO> rows = service.selectTransferPathList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增转运路径，关联填充与字段校验由业务层统一执行。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "转运路径", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@RequestBody TransferPathDTO dto) {
        return toAjax(service.insertTransferPath(dto));
    }

    /**
     * 更新转运路径。
     *
     * @param dto 业务数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "转运路径", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@RequestBody TransferPathDTO dto) {
        return toAjax(service.updateTransferPath(dto));
    }

    /**
     * 删除指定转运路径。
     *
     * @param ids 记录标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "转运路径", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(service.removeBatchByIds(Arrays.asList(ids)));
    }
}


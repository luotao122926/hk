package com.hk.demand.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.demand.domain.Customer;
import com.hk.demand.domain.dto.CustomerDTO;
import com.hk.demand.domain.vo.CustomerVO;
import com.hk.demand.service.ICustomerService;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.model.LabelValuePage;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.enums.CommonStatus;
import java.util.Arrays;
import java.util.List;

/**
 * 客户信息管理接口。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@RestController
@RequestMapping("/customer")
public class CustomerController extends BaseController {

    @Resource
    private ICustomerService customerService;

    /**
     * 分页查询客户信息。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @GetMapping("/list")
    public TableDataInfo list(CustomerDTO query) {
        startPage();
        List<CustomerVO> rows = customerService.selectCustomerList(query);
        return getDataTable(rows, rows);
    }

    /**
     * 查询经过页面数据权限过滤的客户信息详情。
     *
     * @param id 客户信息标识
     * @return 客户信息详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<CustomerVO> getInfo(@PathVariable Long id) {
        CustomerDTO query = new CustomerDTO();
        query.setId(id);
        List<CustomerVO> rows = customerService.selectCustomerList(query);
        return success(rows.isEmpty() ? null : rows.get(0));
    }

    /**
     * 新增客户信息。
     *
     * @param dto 客户信息数据
     * @return 操作结果
     */
    @PostMapping("/add")
    @Log(title = "客户信息", businessType = BusinessType.INSERT)
    public AjaxResult<Integer> add(@Validated @RequestBody CustomerDTO dto) {
        return toAjax(customerService.saveCustomer(dto, false));
    }

    /**
     * 修改客户信息。
     *
     * @param dto 客户信息数据
     * @return 操作结果
     */
    @PutMapping("/edit")
    @Log(title = "客户信息", businessType = BusinessType.UPDATE)
    public AjaxResult<Integer> edit(@Validated @RequestBody CustomerDTO dto) {
        return toAjax(customerService.saveCustomer(dto, true));
    }

    /**
     * 删除客户信息。
     *
     * @param ids 客户信息标识数组
     * @return 操作结果
     */
    @DeleteMapping("/remove/{ids}")
    @Log(title = "客户信息", businessType = BusinessType.DELETE)
    public AjaxResult<Integer> remove(@PathVariable Long[] ids) {
        return toAjax(customerService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 复用公共枚举提供中文存储值的启用选项。
     *
     * @return 启用状态选项
     */
    @GetMapping("/enabledFlagOptions")
    public AjaxResult<List<LabelValue<String>>> enabledFlagOptions() {
        return success(Arrays.stream(YesOrNo.values())
                .map(value -> new LabelValue<>(value.getValue(), value.getValue())).toList());
    }

    /**
     * 分页获取启用客户选项，每页十条。
     *
     * @param pageNum 页码
     * @return 客户编码及名称选项
     */
    @GetMapping("/labelValueOptions")
    public AjaxResult<LabelValuePage<String>> labelValueOptions(@RequestParam(defaultValue = "1") Integer pageNum) {
        int currentPage = startOptionPage(pageNum);
        List<Customer> rows = customerService.list(Wrappers.<Customer>lambdaQuery()
                .eq(Customer::getEnabledFlag, YesOrNo.YES.getValue())
                .eq(Customer::getStatus, CommonStatus.ENABLED.getCode()));
        return success(getLabelValuePage(rows, currentPage,
                row -> new LabelValue<>(row.getCustomerName() + "（" + row.getCustomerCode() + "）", row.getCustomerCode())));
    }
}

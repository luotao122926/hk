package com.hk.basicdata.controller;

import com.hk.basicdata.convert.CustomerConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.service.ICustomerService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 客户信息管理接口。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
@RestController
@RequestMapping("/customer")
public class CustomerController extends BaseController {

    /**
     * 客户信息服务。
     */
    @Resource
    private ICustomerService customerService;

    /**
     * 客户信息模型转换器。
     */
    @Resource
    private CustomerConvert customerConvert;

    /**
     * 分页查询客户信息。
     *
     * @param query 查询条件
     * @return 分页客户信息
     */
    @GetMapping("/list")
    public TableDataInfo list(CustomerDTO query) {
        Customer customer = customerConvert.toEntity(query);
        startPage();
        List<Customer> list = customerService.selectCustomerList(customer);
        return getDataTable(list, customerConvert.toVoList(list));
    }

    /**
     * 查询客户详情。
     *
     * @param id 客户标识
     * @return 客户详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(customerConvert.toVo(customerService.getById(id)));
    }

    /**
     * 新增客户信息。
     *
     * @param dto 客户信息
     * @return 操作结果
     */
    @Log(title = "客户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody CustomerDTO dto) {
        Customer customer = customerConvert.toEntity(dto);
        if (!customerService.checkCustomerCodeUnique(customer)) {
            return error("新增客户'" + customer.getCustomerName() + "'失败，客户编码已存在");
        }
        customer.setCreateBy(SecurityUtils.getUsername());
        return toAjax(customerService.save(customer));
    }

    /**
     * 修改客户信息。
     *
     * @param dto 客户信息
     * @return 操作结果
     */
    @Log(title = "客户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody CustomerDTO dto) {
        Customer customer = customerConvert.toEntity(dto);
        if (!customerService.checkCustomerCodeUnique(customer)) {
            return error("修改客户'" + customer.getCustomerName() + "'失败，客户编码已存在");
        }
        customer.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(customerService.updateById(customer));
    }

    /**
     * 批量删除客户信息。
     *
     * @param ids 客户标识数组
     * @return 操作结果
     */
    @Log(title = "客户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(customerService.deleteCustomerByIds(ids));
    }
}

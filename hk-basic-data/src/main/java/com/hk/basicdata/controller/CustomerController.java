package com.hk.basicdata.controller;

import com.hk.basicdata.convert.CustomerConvert;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.vo.CustomerVO;
import com.hk.basicdata.service.ICustomerService;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 客户管理接口。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@RestController
@RequestMapping("/customer")
public class CustomerController extends BaseController {

    @Resource
    private ICustomerService customerService;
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
        startPage();
        List<CustomerVO> list = customerService.selectCustomerList(query);
        return getDataTable(list, list);
    }

    /**
     * 查询客户详情。
     *
     * @param id 客户标识
     * @return 客户详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<?> getInfo(@PathVariable Long id) {
        return success(customerConvert.toVo(customerService.getById(id)));
    }

    /**
     * 新增客户信息。
     *
     * @param dto 客户信息
     * @return 操作结果
     */
    @Log(title = "客户管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<?> add(@Validated @RequestBody CustomerDTO dto) {
        Customer customer = customerConvert.toEntity(dto);
        if (!customerService.checkCustomerCodeUnique(dto.getCustomerCode())) {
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
    @PutMapping("/edit")
    public AjaxResult<?> edit(@Validated @RequestBody CustomerDTO dto) {
        Customer customer = customerConvert.toEntity(dto);
        Customer original = dto.getId() == null ? null
                : customerService.getById(dto.getId());
        if (original == null) {
            return error("待修改的数据不存在");
        }
        if (!Objects.equals(original.getCustomerCode(), dto.getCustomerCode())
                && !customerService.checkCustomerCodeUnique(dto.getCustomerCode())) {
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
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<?> remove(@PathVariable Long[] ids) {
        return toAjax(customerService.deleteCustomerByIds(ids));
    }
}

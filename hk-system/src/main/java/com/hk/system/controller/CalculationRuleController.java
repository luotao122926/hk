package com.hk.system.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.convert.CalculationRuleConvert;
import com.hk.system.domain.CalculationRule;
import com.hk.system.domain.dto.CalculationRuleDTO;
import com.hk.system.domain.dto.CalculationRuleExecuteDTO;
import com.hk.system.domain.dto.CalculationRuleTestDTO;
import com.hk.system.domain.vo.CalculationRuleValidationVO;
import com.hk.system.domain.vo.CalculationRuleVO;
import com.hk.system.service.ICalculationRuleService;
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
 * 计算规则管理接口。
 *
 * @author hk
 * @date 2026-08-19 14:00:00
 */
@RestController
@RequestMapping("/calculationRule")
public class CalculationRuleController extends BaseController {

    /**
     * 计算规则服务。
     */
    @Resource
    private ICalculationRuleService calculationRuleService;

    /**
     * 计算规则模型转换器。
     */
    @Resource
    private CalculationRuleConvert calculationRuleConvert;

    /**
     * 分页查询计算规则。
     *
     * @param query 查询条件
     * @return 分页计算规则
     */
    @GetMapping("/list")
    public TableDataInfo list(CalculationRuleDTO query) {
        CalculationRule rule = calculationRuleConvert.toEntity(query);
        startPage();
        List<CalculationRule> list = calculationRuleService.selectCalculationRuleList(rule);
        List<CalculationRuleVO> voList = calculationRuleService.assembleCalculationRuleVos(list);
        return getDataTable(list, voList);
    }

    /**
     * 查询计算规则详情。
     *
     * @param ruleId 计算规则标识
     * @return 计算规则详情
     */
    @GetMapping("/{ruleId}")
    public AjaxResult getInfo(@PathVariable Long ruleId) {
        return success(calculationRuleService.selectCalculationRuleById(ruleId));
    }

    /**
     * 新增计算规则。
     *
     * @param request 计算规则
     * @return 操作结果
     */
    @Log(title = "计算规则", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody CalculationRuleDTO request) {
        CalculationRule rule = calculationRuleConvert.toEntity(request);
        if (!calculationRuleService.checkRuleCodeUnique(rule)) {
            return error("新增规则'" + rule.getRuleName() + "'失败，规则编码已存在");
        }
        calculationRuleService.validateRule(request);
        return toAjax(calculationRuleService.saveCalculationRule(request, SecurityUtils.getUsername()));
    }

    /**
     * 修改计算规则。
     *
     * @param request 计算规则
     * @return 操作结果
     */
    @Log(title = "计算规则", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody CalculationRuleDTO request) {
        CalculationRule rule = calculationRuleConvert.toEntity(request);
        if (!calculationRuleService.checkRuleCodeUnique(rule)) {
            return error("修改规则'" + rule.getRuleName() + "'失败，规则编码已存在");
        }
        calculationRuleService.validateRule(request);
        return toAjax(calculationRuleService.updateCalculationRule(request, SecurityUtils.getUsername()));
    }

    /**
     * 删除计算规则。
     *
     * @param ruleIds 计算规则标识数组
     * @return 操作结果
     */
    @Log(title = "计算规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ruleIds}")
    public AjaxResult remove(@PathVariable Long[] ruleIds) {
        return toAjax(calculationRuleService.deleteCalculationRuleByIds(ruleIds));
    }

    /**
     * 校验计算规则表达式。
     *
     * @param request 计算规则
     * @return 校验结果
     */
    @PostMapping("/validate")
    public AjaxResult validate(@Validated @RequestBody CalculationRuleDTO request) {
        calculationRuleService.validateRule(request);
        CalculationRuleValidationVO result = new CalculationRuleValidationVO();
        result.setValid(Boolean.TRUE);
        result.setMessage("公式校验通过");
        return success(result);
    }

    /**
     * 使用未保存的规则执行在线测试。
     *
     * @param request 测试请求
     * @return 计算结果
     */
    @PostMapping("/test")
    public AjaxResult test(@Validated @RequestBody CalculationRuleTestDTO request) {
        return success(calculationRuleService.testRule(request));
    }

    /**
     * 根据规则编码执行计算。
     *
     * @param ruleCode 规则编码
     * @param request 执行请求
     * @return 计算结果
     */
    @PostMapping("/execute/{ruleCode}")
    public AjaxResult execute(@PathVariable String ruleCode,
                              @Validated @RequestBody CalculationRuleExecuteDTO request) {
        return success(calculationRuleService.executeRule(ruleCode, request.getInput()));
    }
}

package com.hk.basicdata.period.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.basicdata.period.domain.dto.PlanPeriodDTO;
import com.hk.basicdata.period.domain.vo.PlanPeriodVO;
import com.hk.basicdata.period.service.IPlanPeriodService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 全局计划周期配置接口。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
@RestController
@RequestMapping("/planPeriod")
public class PlanPeriodController extends BaseController {

    @Resource
    private IPlanPeriodService service;

    /**
     * 获取当前计划周期。
     *
     * @return 当前周期，未配置时数据为空
     */
    @GetMapping("/current")
    public AjaxResult<PlanPeriodVO> current() {
        return success(service.getCurrentPeriod());
    }

    /**
     * 预览配置对应的冻结区和展望区。
     *
     * @param dto 配置参数
     * @return 计算后的周期
     */
    @PostMapping("/preview")
    public AjaxResult<PlanPeriodVO> preview(@Validated @RequestBody PlanPeriodDTO dto) {
        return success(service.previewPeriod(dto));
    }

    /**
     * 保存唯一的计划周期配置。
     *
     * @param dto 配置参数
     * @return 保存后的周期
     */
    @PutMapping("/save")
    @Log(title = "计划周期", businessType = BusinessType.UPDATE)
    public AjaxResult<PlanPeriodVO> save(@Validated @RequestBody PlanPeriodDTO dto) {
        return success(service.savePeriod(dto));
    }
}

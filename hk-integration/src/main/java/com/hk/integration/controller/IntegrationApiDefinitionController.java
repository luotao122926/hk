package com.hk.integration.controller;

import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.log.annotation.Log;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.integration.convert.IntegrationApiDefinitionConvert;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.service.IntegrationApiDefinitionService;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 第三方接口配置管理控制器。
 *
 * @author hk
 * @date 2026-08-04 21:00:00
 */
@RestController
@RequestMapping("/integration/api")
public class IntegrationApiDefinitionController extends BaseController {

    /**
     * 第三方接口定义服务。
     */
    private final IntegrationApiDefinitionService apiDefinitionService;

    /**
     * 第三方接口定义数据对象转换器。
     */
    private final IntegrationApiDefinitionConvert apiDefinitionConvert;

    /**
     * 创建第三方接口配置管理控制器。
     *
     * @param apiDefinitionService 第三方接口定义服务
     * @param apiDefinitionConvert 第三方接口定义数据对象转换器
     */
    public IntegrationApiDefinitionController(IntegrationApiDefinitionService apiDefinitionService,
                                              IntegrationApiDefinitionConvert apiDefinitionConvert) {
        this.apiDefinitionService = apiDefinitionService;
        this.apiDefinitionConvert = apiDefinitionConvert;
    }

    /**
     * 分页查询第三方接口配置。
     *
     * @param request 查询条件
     * @return 分页接口配置
     */
    @GetMapping("/list")
    public TableDataInfo list(IntegrationApiDefinitionDTO request) {
        startPage();
        List<IntegrationApiDefinition> list = apiDefinitionService.selectIntegrationApiDefinitionList(request);
        return getDataTable(list, apiDefinitionConvert.toVoList(list));
    }

    /**
     * 查询第三方接口配置详情。
     *
     * @param id 接口配置标识
     * @return 接口配置详情
     */
    @GetMapping("/getInfo/{id}")
    public AjaxResult<Object> getInfo(@PathVariable Long id) {
        return success(apiDefinitionConvert.toVo(apiDefinitionService.getById(id)));
    }

    /**
     * 新增第三方接口配置。
     *
     * @param request 接口配置
     * @return 新增结果
     */
    @Log(title = "第三方接口配置", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult<Object> add(@Validated @RequestBody IntegrationApiDefinitionDTO request) {
        IntegrationApiDefinition definition = apiDefinitionConvert.toEntity(request);
        String validationError = validateDefinition(definition);
        if (validationError != null) {
            return error(validationError);
        }
        if (existsSameDefinition(definition)) {
            return error("第三方系统、接口编码、方向和操作类型组合已存在");
        }
        definition.setCreateBy(SecurityUtils.getUsername());
        return toAjax(apiDefinitionService.save(definition));
    }

    /**
     * 修改第三方接口配置。
     *
     * @param request 接口配置
     * @return 修改结果
     */
    @Log(title = "第三方接口配置", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public AjaxResult<Object> edit(@Validated @RequestBody IntegrationApiDefinitionDTO request) {
        IntegrationApiDefinition definition = apiDefinitionConvert.toEntity(request);
        if (definition.getId() == null) {
            return error("接口配置标识不能为空");
        }
        String validationError = validateDefinition(definition);
        if (validationError != null) {
            return error(validationError);
        }
        if (existsSameDefinition(definition)) {
            return error("第三方系统、接口编码、方向和操作类型组合已存在");
        }
        definition.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(apiDefinitionService.updateById(definition));
    }

    /**
     * 删除第三方接口配置。
     *
     * @param ids 接口配置标识集合
     * @return 删除结果
     */
    @Log(title = "第三方接口配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove/{ids}")
    public AjaxResult<Object> remove(@PathVariable Long[] ids) {
        return toAjax(apiDefinitionService.removeBatchByIds(Arrays.asList(ids)));
    }

    /**
     * 校验接口配置必填字段。
     *
     * @param definition 接口配置
     * @return 校验错误，通过时返回空
     */
    private String validateDefinition(IntegrationApiDefinition definition) {
        if (!StringUtils.hasText(definition.getChannelCode())) {
            return "第三方系统编码不能为空";
        }
        if (!StringUtils.hasText(definition.getApiCode())) {
            return "接口编码不能为空";
        }
        if (definition.getDirection() == null) {
            return "接口方向不能为空";
        }
        if (definition.getOperationType() == null) {
            return "操作类型不能为空";
        }
        return null;
    }

    /**
     * 判断相同维度的接口配置是否已经存在。
     *
     * @param definition 接口配置
     * @return 是否存在重复配置
     */
    private boolean existsSameDefinition(IntegrationApiDefinition definition) {
        return apiDefinitionService.lambdaQuery()
                .eq(IntegrationApiDefinition::getChannelCode, definition.getChannelCode())
                .eq(IntegrationApiDefinition::getApiCode, definition.getApiCode())
                .eq(IntegrationApiDefinition::getDirection, definition.getDirection())
                .eq(IntegrationApiDefinition::getOperationType, definition.getOperationType())
                .ne(definition.getId() != null, IntegrationApiDefinition::getId, definition.getId())
                .exists();
    }
}

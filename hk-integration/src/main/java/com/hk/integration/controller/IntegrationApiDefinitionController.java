package com.hk.integration.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hk.common.core.web.controller.BaseController;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.web.page.TableDataInfo;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.integration.model.IntegrationApiDefinition;
import com.hk.integration.model.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.convert.IntegrationApiDefinitionConvert;
import com.hk.integration.service.IntegrationApiDefinitionService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        IntegrationApiDefinition query = apiDefinitionConvert.toEntity(request);
        startPage();
        LambdaQueryWrapper<IntegrationApiDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getChannelCode()),
                        IntegrationApiDefinition::getChannelCode, query.getChannelCode())
                .like(StringUtils.hasText(query.getApiCode()),
                        IntegrationApiDefinition::getApiCode, query.getApiCode())
                .eq(query.getDirection() != null,
                        IntegrationApiDefinition::getDirection, query.getDirection())
                .eq(query.getOperationType() != null,
                        IntegrationApiDefinition::getOperationType, query.getOperationType())
                .orderByAsc(IntegrationApiDefinition::getSortOrder)
                .orderByDesc(IntegrationApiDefinition::getId);
        List<IntegrationApiDefinition> list = apiDefinitionService.list(wrapper);
        return getDataTable(list);
    }

    /**
     * 查询第三方接口配置详情。
     *
     * @param id 接口配置标识
     * @return 接口配置详情
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(apiDefinitionService.getById(id));
    }

    /**
     * 新增第三方接口配置。
     *
     * @param request 接口配置
     * @return 新增结果
     */
    @PostMapping
    public AjaxResult add(@RequestBody IntegrationApiDefinitionDTO request) {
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
    @PutMapping
    public AjaxResult edit(@RequestBody IntegrationApiDefinitionDTO request) {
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
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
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

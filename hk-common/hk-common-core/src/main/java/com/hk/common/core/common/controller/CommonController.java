package com.hk.common.core.common.controller;

import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.importer.model.ImportResult;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.importer.strategy.ImportStrategyRegistry;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 公共接口
 */
@RestController
@RequestMapping("/common")
public class CommonController {

    @Resource
    private ImportStrategyRegistry importStrategyRegistry;

    @Resource
    private CommonEnumFactory commonEnumFactory;

    @PostMapping("/import/data/{businessType}")
    public AjaxResult importData(@PathVariable String businessType,
                                 @RequestParam("file") MultipartFile file,
                                 @RequestParam(value = "updateSupport", defaultValue = "false")
                                 boolean updateSupport) throws IOException {
        ImportStrategy<?> strategy = importStrategyRegistry.getStrategy(businessType);
        String operName = SecurityContextHolder.getUserName();
        if (StringUtils.isEmpty(operName)) {
            operName = "system";
        }
        ImportResult result = strategy.importData(file, updateSupport, operName);
        return AjaxResult.success(result.getMessage(), result);
    }

    @PostMapping("/import/template/{businessType}")
    public void importTemplate(@PathVariable String businessType,
                               HttpServletResponse response) throws IOException {
        importStrategyRegistry.getStrategy(businessType).importTemplate(response);
    }

    @GetMapping("/enums")
    public AjaxResult enums() {
        return AjaxResult.success(commonEnumFactory.getEnumTypes());
    }

    @GetMapping("/enums/{name}")
    public AjaxResult getEnumByName(@PathVariable String name) {
        List<BaseCodeEnum> enums = commonEnumFactory.getByName(name);
        if (enums.isEmpty()) {
            return AjaxResult.error("未找到对应的枚举: " + name);
        }
        List<Map<String, String>> result = new ArrayList<>();
        for (BaseCodeEnum item : enums) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("code", item.getCode());
            row.put("value", item.getValue());
            row.put("valueType", item.getValueType());
            result.add(row);
        }
        return AjaxResult.success(result);
    }

    @GetMapping("/enums/cache")
    public AjaxResult enumCache() {
        return AjaxResult.success(commonEnumFactory.getAll());
    }
}

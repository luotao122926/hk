package com.hk.common.core.common.controller;

import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.importer.model.ImportResult;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.excel.strategy.ExcelStrategy;
import com.hk.common.core.excel.strategy.ExcelStrategyRegistry;
import com.hk.common.core.exporter.strategy.ExportStrategy;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 公共接口
 */
@RestController
@RequestMapping("/common")
@ConditionalOnBean(ExcelStrategyRegistry.class)
public class CommonController {

    @Resource
    private ExcelStrategyRegistry excelStrategyRegistry;

    @Resource
    private CommonEnumFactory commonEnumFactory;

    @PostMapping("/import/data/{businessType}")
    public AjaxResult importData(@PathVariable String businessType,
                                 @RequestParam("file") MultipartFile file,
                                 @RequestParam(value = "updateSupport", defaultValue = "false")
                                 boolean updateSupport) throws IOException {
        ImportStrategy<?> strategy = requireImportStrategy(businessType);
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
        requireImportStrategy(businessType).importTemplate(response);
    }

    @PostMapping("/export/data/{businessType}")
    public void export(@PathVariable String businessType,
                       HttpServletRequest request,
                       HttpServletResponse response) {
        ExportStrategy<?> strategy = requireExportStrategy(businessType);
        Object query = BeanUtils.instantiateClass(strategy.getEntityClass());
        ServletRequestDataBinder binder = new ServletRequestDataBinder(query, "query");
        binder.bind(request);
        export(response, strategy, query);
    }

    private <T> void export(HttpServletResponse response, ExportStrategy<T> strategy, Object query) {
        T typedQuery = strategy.getEntityClass().cast(query);
        List<T> data = strategy.selectExportData(typedQuery);
        strategy.export(response, data);
    }

    @PostMapping("/export/template/{businessType}")
    public void exportTemplate(@PathVariable String businessType, HttpServletResponse response) {
        requireExportStrategy(businessType).exportTemplate(response);
    }

    private ImportStrategy<?> requireImportStrategy(String businessType) {
        ExcelStrategy strategy = excelStrategyRegistry.getStrategy(businessType);
        if (strategy instanceof ImportStrategy<?> importStrategy) {
            return importStrategy;
        }
        throw new IllegalStateException("Excel strategy does not support import: " + businessType);
    }

    private ExportStrategy<?> requireExportStrategy(String businessType) {
        ExcelStrategy strategy = excelStrategyRegistry.getStrategy(businessType);
        if (strategy instanceof ExportStrategy<?> exportStrategy) {
            return exportStrategy;
        }
        throw new IllegalStateException("Excel strategy does not support export: " + businessType);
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

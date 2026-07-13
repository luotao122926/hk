package com.hk.common.core.importer.controller;

import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.importer.model.ImportResult;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.importer.strategy.ImportStrategyRegistry;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.domain.AjaxResult;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 公共导入接口
 */
@RestController
@RequestMapping("/common/import")
public class CommonImportController {

    private final ImportStrategyRegistry importStrategyRegistry;

    public CommonImportController(ImportStrategyRegistry importStrategyRegistry) {
        this.importStrategyRegistry = importStrategyRegistry;
    }

    @PostMapping("/data/{businessType}")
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

    @PostMapping("/template/{businessType}")
    public void importTemplate(@PathVariable String businessType,
                               HttpServletResponse response) throws IOException {
        importStrategyRegistry.getStrategy(businessType).importTemplate(response);
    }
}

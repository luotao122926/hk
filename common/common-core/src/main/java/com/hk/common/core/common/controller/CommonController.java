package com.hk.common.core.common.controller;

import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.common.service.CommonService;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.excel.ExcelStrategyRegistry;
import com.hk.common.core.excel.export.ExportStrategy;
import com.hk.common.core.excel.importer.model.ImportResult;
import com.hk.common.core.excel.importer.strategy.ImportStrategy;
import com.hk.common.core.model.LabelValue;
import com.hk.common.core.utils.PageUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.web.domain.AjaxResult;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Date;
import java.beans.PropertyEditorSupport;

/**
 * 公共接口，统一承载跨业务模块复用的基础能力。
 *
 * @author hk
 * @date 2026-08-18 12:00:00
 */
@RestController
@RequestMapping("/common")
public class CommonController {

    @Resource
    private ObjectProvider<CommonService> commonServiceProvider;

    @Resource
    private ExcelStrategyRegistry excelStrategyRegistry;

    @Resource
    private CommonEnumFactory commonEnumFactory;

    @Resource
    private ObjectMapper objectMapper;

    /**
     * 检查当前服务是否能够响应请求，不检查数据库及其他外部依赖。
     *
     * @return 当前服务可响应时返回真
     */
    @GetMapping("/heartbeat")
    public AjaxResult<Boolean> heartbeat() {
        return AjaxResult.success(Boolean.TRUE);
    }

    /**
     * 通过公共 Excel 策略导入文件数据。
     *
     * @param businessType  Excel 业务类型
     * @param file          导入文件
     * @param updateSupport 是否支持更新
     * @return 导入结果
     * @throws IOException 文件读取失败时抛出
     */
    @PostMapping(value = "/importData/{businessType}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AjaxResult<?> importData(@PathVariable String businessType,
                                    @RequestParam("file") MultipartFile file,
                                    @RequestParam(value = "updateSupport", defaultValue = "false")
                                    boolean updateSupport) throws IOException {
        ImportStrategy<?> strategy = excelStrategyRegistry.requireImportStrategy(businessType);
        ImportResult result = strategy.importData(file, updateSupport, resolveOperName());
        return AjaxResult.success(result.getMessage(), result);
    }

    /**
     * 通过公共导入策略直接导入实体集合。
     *
     * @param businessType  导入业务类型
     * @param dataList      导入实体数据
     * @param updateSupport 是否支持更新
     * @return 导入结果
     */
    @PostMapping(value = "/import/data/{businessType}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public AjaxResult<?> importEntityData(@PathVariable String businessType,
                                          @RequestBody List<Object> dataList,
                                          @RequestParam(value = "updateSupport", defaultValue = "false") boolean updateSupport) {
        ImportStrategy<?> strategy = excelStrategyRegistry.requireImportStrategy(businessType);
        List<?> excelData = dataList == null ? List.of() : dataList.stream()
                .map(item -> objectMapper.convertValue(item, strategy.getEntityClass()))
                .toList();
        ImportResult result = importExcelData(strategy, excelData, updateSupport);
        return AjaxResult.success(result.getMessage(), result);
    }

    /**
     * 调用指定Excel模型策略执行集合导入。
     *
     * @param strategy      Excel导入策略
     * @param excelData     Excel模型集合
     * @param updateSupport 是否支持更新
     * @return 导入结果
     */
    @SuppressWarnings({"rawtypes"})
    private ImportResult importExcelData(ImportStrategy<?> strategy, List<?> excelData,
                                         boolean updateSupport) {
        return ((ImportStrategy) strategy).importData(excelData, updateSupport, resolveOperName());
    }

    /**
     * 下载公共导入模板。
     *
     * @param businessType Excel 业务类型
     * @param response     HTTP 响应
     * @throws IOException 模板写入失败时抛出
     */
    @PostMapping("/importTemplate/{businessType}")
    public void importTemplate(@PathVariable String businessType,
                               HttpServletResponse response) throws IOException {
        excelStrategyRegistry.requireImportStrategy(businessType).importTemplate(response);
    }

    /**
     * 通过公共 Excel 策略导出业务数据。
     *
     * @param businessType Excel 业务类型
     * @param exportScope  导出范围，CURRENT 表示当前页，ALL 表示全部查询结果
     * @param request      HTTP 请求
     * @param response     HTTP 响应
     */
    @PostMapping("/export/{businessType}")
    public void export(@PathVariable String businessType,
                       @RequestParam(value = "exportScope", defaultValue = "ALL") String exportScope,
                       HttpServletRequest request,
                       HttpServletResponse response) throws IOException {
        ExportStrategy<?> strategy = excelStrategyRegistry.requireExportStrategy(businessType);
        Object query = BeanUtils.instantiateClass(strategy.getQueryClass());
        ServletRequestDataBinder binder = new ServletRequestDataBinder(query, "query");
        binder.setDisallowedFields("skipDataPermission", "*.skipDataPermission");
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {

            /**
             * 解析公共导出中的单值日期及 DTO 日期范围参数。
             *
             * @param text 日期或日期时间文本
             */
            @Override
            public void setAsText(String text) {
                Date value = DateUtils.parseDate((Object) text);
                if (text != null && !text.isBlank() && value == null) {
                    throw new IllegalArgumentException("日期格式不正确");
                }
                setValue(value);
            }
        });
        binder.bind(request);
        if (binder.getBindingResult().hasErrors()) {
            throw new ServiceException("导出查询条件格式不正确");
        }
        export(response, strategy, query, "CURRENT".equalsIgnoreCase(exportScope));
    }

    /**
     * 执行公共 Excel 数据导出。
     *
     * @param response    HTTP 响应
     * @param strategy    Excel 导出策略
     * @param query       策略声明的查询对象
     * @param currentPage 是否仅导出当前页
     * @param <T>         Excel模型类型
     */
    private <T> void export(HttpServletResponse response, ExportStrategy<T> strategy, Object query,
                            boolean currentPage) throws IOException {
        try {
            if (currentPage) {
                PageUtils.startPage();
            }
            List<T> data = strategy.selectExportDataByQuery(query);
            strategy.export(response, data);
        } finally {
            PageUtils.clearPage();
        }
    }

    /**
     * 获取当前操作人，未登录时使用系统操作人。
     *
     * @return 当前操作人
     */
    private String resolveOperName() {
        String operName = SecurityContextHolder.getUserName();
        return StringUtils.isEmpty(operName) ? "system" : operName;
    }

    /**
     * 下载公共导出模板。
     *
     * @param businessType Excel 业务类型
     * @param response     HTTP 响应
     */
    @PostMapping("/exportTemplate/{businessType}")
    public void exportTemplate(@PathVariable String businessType, HttpServletResponse response) throws IOException {
        excelStrategyRegistry.requireExportStrategy(businessType).exportTemplate(response);
    }

    /**
     * 查询公共枚举类型下拉选项。
     *
     * @return 公共枚举类型选项
     */
    @GetMapping("/enums")
    public AjaxResult<?> enums() {
        List<LabelValue<String>> options = commonEnumFactory.getEnumTypes().stream()
                .map(enumType -> new LabelValue<>(enumType, enumType))
                .toList();
        return AjaxResult.success(options);
    }

    /**
     * 根据枚举缓存键查询统一格式的下拉选项。
     *
     * @param name 枚举缓存键
     * @return 枚举下拉选项
     */
    @GetMapping("/getEnumByName/{name}")
    public AjaxResult<?> getEnumByName(@PathVariable String name) {
        List<BaseCodeEnum> enums = commonEnumFactory.getByName(name);
        if (enums.isEmpty()) {
            return AjaxResult.error("未找到对应的枚举: " + name);
        }
        List<LabelValue<String>> options = enums.stream()
                .map(item -> new LabelValue<>(item.getValue(), item.getCode()))
                .toList();
        return AjaxResult.success(options);
    }

    /**
     * 查询全部公共枚举缓存。
     *
     * @return 全部公共枚举缓存
     */
    @GetMapping("/enumCache")
    public AjaxResult<?> enumCache() {
        return AjaxResult.success(commonEnumFactory.getAll());
    }

    /**
     * 根据 DTO 查询对象集合。
     *
     * @param objectClass DTO 类型
     * @param query       DTO 查询参数
     * @return VO 集合
     */
    @PostMapping("/queryByDto")
    public <V> AjaxResult<List<V>> queryByDto(@RequestParam("objectClass") Class<?> objectClass,
                                              @RequestBody Object query) {
        return requireCommonService().queryByDto(objectClass, query);
    }

    /**
     * 根据 Map 查询对象集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return VO 集合
     */
    @PostMapping("/queryByMap")
    public <V> AjaxResult<List<V>> queryByMap(@RequestParam("objectClass") Class<?> objectClass,
                                              @RequestBody Map<String, Object> query) {
        return requireCommonService().queryByMap(objectClass, query);
    }

    /**
     * 根据 Map 查询原始对象集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return 原始对象 Map 集合
     */
    @PostMapping("/queryMapRaw")
    public AjaxResult<List<Map<String, Object>>> queryMapRaw(
            @RequestParam("objectClass") Class<?> objectClass,
            @RequestBody Map<String, Object> query) {
        return requireCommonService().queryMapRaw(objectClass, query);
    }

    /**
     * 根据主键查询对象详情。
     *
     * @param objectClass DTO 或实体类型
     * @param id          主键
     * @return VO 对象
     */
    @PostMapping("/getById")
    public <V> AjaxResult<V> getById(@RequestParam("objectClass") Class<?> objectClass,
                                     @RequestParam("id") Long id) {
        return requireCommonService().getById(objectClass, id);
    }

    /**
     * 根据 DTO 新增业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      新增 DTO
     * @return 是否新增成功
     */
    @PostMapping("/add")
    public <T> AjaxResult<Boolean> add(@RequestParam("objectClass") Class<T> objectClass,
                                       @RequestBody T object) {
        return requireCommonService().add(objectClass, object);
    }

    /**
     * 根据 DTO 修改业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      修改 DTO
     * @return 是否修改成功
     */
    @PostMapping("/edit")
    public <T> AjaxResult<Boolean> edit(@RequestParam("objectClass") Class<T> objectClass,
                                        @RequestBody T object) {
        return requireCommonService().edit(objectClass, object);
    }

    /**
     * 根据主键数组批量删除业务对象。
     *
     * @param objectClass DTO 或实体类型
     * @param ids         主键数组
     * @return 是否删除成功
     */
    @PostMapping("/remove")
    public AjaxResult<Boolean> remove(@RequestParam("objectClass") Class<?> objectClass,
                                      @RequestBody Long[] ids) {
        return requireCommonService().remove(objectClass, ids);
    }

    /**
     * 获取当前业务模块提供的通用对象服务。
     *
     * @return 通用对象服务
     */
    private CommonService requireCommonService() {
        CommonService service = commonServiceProvider.getIfAvailable();
        if (service == null) {
            throw new IllegalStateException("当前服务未提供通用对象处理能力");
        }
        return service;
    }
}

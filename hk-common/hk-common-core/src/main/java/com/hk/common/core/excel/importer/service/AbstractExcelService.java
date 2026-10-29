package com.hk.common.core.excel.importer.service;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.excel.export.ExportStrategy;
import com.hk.common.core.excel.importer.model.ImportResult;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.strategy.ImportStrategy;
import com.hk.common.core.excel.processor.ExcelFieldDefinition;
import com.hk.common.core.excel.processor.ExcelProcessor;
import com.hk.common.core.excel.processor.ExcelProcessorType;
import com.hk.common.core.excel.processor.UseExcelProcessor;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.bean.BeanValidators;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Stream;

/**
 * 公共 Excel 导入导出抽象服务。
 *
 * @param <E> Excel导入导出模型类型
 * @param <P> 数据库持久化实体类型
 * @param <M> 数据库实体服务类型
 * @author hk
 * @date 2026-08-26 16:44:59
 */
@Service
public abstract class AbstractExcelService<E, P, M extends IService<P>>
        implements ImportStrategy<E>, ExportStrategy<E> {

    /**
     * 当前导入批次统一使用的重复校验索引名称。
     */
    private static final String BATCH_UNIQUE_CACHE_KEY = "batch_unique";

    @Resource
    protected Validator validator;

    @Resource
    protected ImportLogService importLogService;

    @Resource
    private List<ExcelProcessor> excelProcessors;

    /**
     * 获取业务实体服务。
     *
     * @return 业务实体服务
     */
    protected abstract M getService();

    /**
     * 将Excel模型转换为持久化实体。
     *
     * @param source Excel模型
     * @return 持久化实体
     */
    protected abstract P convertToPersistence(E source);

    /**
     * 将持久化实体转换为Excel模型。
     *
     * @param source 持久化实体
     * @return Excel模型
     */
    protected abstract E convertToExcel(P source);

    /**
     * 获取持久化实体类型。
     *
     * @return 持久化实体类型
     */
    protected abstract Class<P> getPersistenceClass();

    /**
     * 查询数据库导出数据。
     *
     * @param query 持久化查询对象
     * @return 持久化实体集合
     */
    protected abstract List<P> selectPersistenceData(P query);

    /**
     * 获取Excel导入导出模型类型。
     *
     * @return Excel模型类型
     */
    @Override
    public abstract Class<E> getEntityClass();

    /**
     * 查询并转换导出数据。
     *
     * @param query Excel查询模型
     * @return Excel模型集合
     */
    @Override
    public List<E> selectExportData(E query) {
        P persistenceQuery = convertToPersistence(query);
        return selectPersistenceData(persistenceQuery).stream()
                .map(this::convertToExcel)
                .toList();
    }

    /**
     * 字段合法性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateFieldLegal(P item, ImportValidationContext<P> context, List<String> errors) {
    }

    /**
     * 外键有效性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateForeignKey(P item, ImportValidationContext<P> context, List<String> errors) {
    }

    /**
     * 校验当前导入批次内的数据重复性。
     *
     * @param item    待校验的数据
     * @param context 导入校验上下文
     * @param errors  当前行错误集合
     */
    protected final void validateBatchUnique(P item, ImportValidationContext<P> context, List<String> errors) {
        Object uniqueValue = getBatchUniqueValue(item, context);
        if (uniqueValue == null || String.valueOf(uniqueValue).isEmpty()) {
            return;
        }
        Map<Object, Integer> uniqueCache = context.getUniqueCache(BATCH_UNIQUE_CACHE_KEY);
        Integer firstRowNum = uniqueCache.putIfAbsent(uniqueValue, context.rowNum());
        if (firstRowNum != null) {
            errors.add(getBatchUniqueLabel() + "重复，首次出现于第" + firstRowNum + "行");
        }
    }

    /**
     * 提供业务唯一性校验值，默认不启用批内重复校验。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 校验值，不参与校验时为空
     */
    protected Object getBatchUniqueValue(P item, ImportValidationContext<P> context) {
        return null;
    }

    /**
     * 提供重复错误中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    protected String getBatchUniqueLabel() {
        return "数据";
    }

    /**
     * 数据唯一性校验
     *
     * @param item    导入数据
     * @param context 校验上下文
     * @param errors  错误列表
     */
    protected void validateUniqueness(P item, ImportValidationContext<P> context, List<String> errors) {
    }

    /**
     * 在逐行校验前准备批次级校验数据。
     *
     * <p>子类应在此处一次性加载唯一性和外键校验所需的数据，逐行校验阶段只允许读取上下文，
     * 不应再次访问数据库。</p>
     *
     * @param dataList       导入数据集合
     * @param updateSupport  是否支持更新
     * @param operName       操作人
     * @param validationData 本批次校验数据
     */
    protected void prepareValidation(List<P> dataList, boolean updateSupport, String operName,
                                     ValidationData validationData) {
    }

    /**
     * 导入前置处理
     *
     * @param dataList      导入数据
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     */
    protected void beforeImport(List<P> dataList, boolean updateSupport, String operName) {
    }

    /**
     * 导入后置处理
     *
     * @param result 导入结果
     */
    protected void afterImport(ImportResult result) {
    }

    /**
     * 从 Excel 文件解析实体并委托集合导入流程。
     *
     * @param file          导入文件
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     * @throws IOException 文件读取失败时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importData(MultipartFile file, boolean updateSupport, String operName) throws IOException {
        List<ExcelFieldDefinition> fields = resolveExcelFields(Set.of(), Excel.Type.IMPORT);
        List<E> excelData = getExcelProcessor().importExcel(
                file.getInputStream(), getEntityClass(), fields);
        List<P> dataList = excelData.stream().map(this::convertToPersistence).toList();
        return processImport(dataList, updateSupport, operName);
    }

    /**
     * 直接导入已经由文件或其他数据源转换完成的实体集合。
     *
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importData(List<E> excelData, boolean updateSupport, String operName) {
        List<P> dataList = excelData.stream().map(this::convertToPersistence).toList();
        return processImport(dataList, updateSupport, operName);
    }

    /**
     * 执行持久化实体集合的导入校验与保存。
     *
     * @param dataList      持久化实体集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     */
    private ImportResult processImport(List<P> dataList, boolean updateSupport, String operName) {
        if (dataList == null || dataList.isEmpty()) {
            throw new ServiceException("导入数据不能为空");
        }
        beforeImport(dataList, updateSupport, operName);
        ImportResult result = new ImportResult();
        result.setBusinessType(getBusinessType());
        result.setTotalCount(dataList.size());
        result.setSuccessCount(0);
        result.setErrorCount(0);

        StringBuilder errorBuilder = new StringBuilder();
        ValidationData validationData = new ValidationData();
        prepareValidation(dataList, updateSupport, operName, validationData);
        List<P> validData = new ArrayList<>();
        for (int i = 0; i < dataList.size(); i++) {
            P item = dataList.get(i);
            int rowNum = i + 2;
            ImportValidationContext<P> context =
                    new ImportValidationContext<>(rowNum, updateSupport, operName, dataList, validationData);
            List<String> errors = new ArrayList<>();
            if (item == null) {
                errors.add("导入实体不能为空");
            } else {
                try {
                    BeanValidators.validateWithException(validator, item);
                } catch (Exception ex) {
                    errors.add(resolveErrorMessage(ex));
                }
                validateFieldLegal(item, context, errors);
                validateBatchUnique(item, context, errors);
                validateForeignKey(item, context, errors);
                validateUniqueness(item, context, errors);
            }
            if (!errors.isEmpty()) {
                if (!errorBuilder.isEmpty()) {
                    errorBuilder.append("\n");
                }
                errorBuilder.append("第").append(rowNum).append("行: ").append(String.join("；", errors));
                result.setErrorCount(result.getErrorCount() + 1);
                continue;
            }
            validData.add(item);
        }
        if (!validData.isEmpty()) {
            try {
                saveData(validData, updateSupport, operName);
                result.setSuccessCount(validData.size());
            } catch (Exception ex) {
                if (!errorBuilder.isEmpty()) {
                    errorBuilder.append("\n");
                }
                errorBuilder.append("批量保存失败: ").append(resolveErrorMessage(ex));
                result.setErrorCount(result.getErrorCount() + validData.size());
            }
        }
        result.setErrorLog(errorBuilder.toString());
        result.setMessage("导入完成，共" + result.getTotalCount() + "条，成功" + result.getSuccessCount()
                + "条，失败" + result.getErrorCount() + "条");
        importLogService.save(result, operName);
        afterImport(result);
        return result;
    }

    /**
     * 输出当前业务的导入模板。
     *
     * @param response HTTP 响应
     * @throws IOException 模板写入失败时抛出
     */
    @Override
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<ExcelFieldDefinition> fields = resolveExcelFields(Set.of(), Excel.Type.EXPORT);
        getExcelProcessor().exportTemplate(response, getEntityClass(), getSheetName(), fields);
    }

    /**
     * 导出指定业务实体集合。
     *
     * @param response HTTP 响应
     * @param data     Excel导出模型集合
     */
    @Override
    public void export(HttpServletResponse response, List<E> data) throws IOException {
        List<ExcelFieldDefinition> fields = resolveExportFields();
        List<E> excelData = data == null ? List.of() : data;
        getExcelProcessor().exportExcel(response, excelData, getEntityClass(),
                getSheetName(), fields);
    }

    /**
     * 输出当前业务的导出模板。
     *
     * @param response HTTP 响应
     */
    @Override
    public void exportTemplate(HttpServletResponse response) throws IOException {
        getExcelProcessor().exportTemplate(response, getEntityClass(), getSheetName(),
                resolveExportFields());
    }

    /**
     * 根据主键和更新开关批量新增或更新合法数据。
     *
     * @param dataList      合法实体集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     */
    protected void saveData(List<P> dataList, boolean updateSupport, String operName) {
        TableInfo tableInfo = TableInfoHelper.getTableInfo(getPersistenceClass());
        if (tableInfo == null || StringUtils.isEmpty(tableInfo.getKeyProperty())) {
            throw new ServiceException("数据库实体未配置主键: " + getPersistenceClass().getName());
        }
        List<P> inserts = new ArrayList<>();
        List<P> updates = new ArrayList<>();
        for (P item : dataList) {
            Object id = new BeanWrapperImpl(item).getPropertyValue(tableInfo.getKeyProperty());
            if (updateSupport && id != null) {
                setAuditUser(item, operName, false);
                updates.add(item);
            } else {
                setAuditUser(item, operName, true);
                inserts.add(item);
            }
        }
        if (!inserts.isEmpty()) {
            getService().saveBatch(inserts);
        }
        if (!updates.isEmpty()) {
            getService().updateBatchById(updates);
        }
    }

    /**
     * 获取当前Excel策略使用的文件处理器。
     *
     * @return Excel文件处理器
     */
    protected ExcelProcessor getExcelProcessor() {
        ExcelProcessorType processorType = ExcelProcessorType.POI;
        UseExcelProcessor annotation = getClass().getAnnotation(UseExcelProcessor.class);
        if (annotation != null) {
            processorType = annotation.value();
        }
        ExcelProcessorType selectedType = processorType;
        return excelProcessors.stream()
                .filter(processor -> processor.getType() == selectedType)
                .findFirst()
                .orElseThrow(() -> new ServiceException("未找到Excel文件处理器: " + selectedType));
    }

    /**
     * 获取当前页面允许导出的字段定义。
     *
     * @return 已完成权限过滤的Excel字段
     */
    protected List<ExcelFieldDefinition> resolveExportFields() {
        String scopeKey = requiredHeader("X-System-Id") + ":" + requiredHeader("X-Menu-Id") + ":" + requiredHeader("X-Page-Id");
        Map<String, Set<String>> scopes = SecurityContextHolder.get(
                SecurityConstants.COLUMN_PERMISSION_SCOPES, Map.class);
        Set<String> allowedCodes = scopes == null ? Set.of() : scopes.getOrDefault(scopeKey, Set.of());
        List<ExcelFieldDefinition> fields = resolveExcelFields(allowedCodes, Excel.Type.EXPORT);
        if (fields.isEmpty()) {
            throw new ServiceException("当前页面没有可导出的列权限");
        }
        return fields;
    }

    /**
     * 扫描Excel模型字段并完成字段权限过滤。
     *
     * @param allowedFields 允许使用的属性名称，空集合表示不进行权限过滤
     * @param operationType Excel字段使用类型
     * @return Excel字段定义
     */
    protected List<ExcelFieldDefinition> resolveExcelFields(
            Set<String> allowedFields, Excel.Type operationType) {
        List<ExcelFieldDefinition> definitions = new ArrayList<>();
        int defaultOrder = 0;
        for (Class<?> type = getEntityClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            Field[] declaredFields = type.getDeclaredFields();
            for (Field field : declaredFields) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!allowedFields.isEmpty() && !allowedFields.contains(field.getName())) {
                    continue;
                }
                Excel excel = field.getAnnotation(Excel.class);
                if (excel != null && excel.type() != Excel.Type.ALL
                        && excel.type() != operationType) {
                    continue;
                }
                String headerName = excel == null || StringUtils.isEmpty(excel.name())
                        ? field.getName() : excel.name();
                int order = excel == null || excel.sort() == Integer.MAX_VALUE
                        ? Integer.MAX_VALUE / 2 + defaultOrder : excel.sort();
                definitions.add(new ExcelFieldDefinition(
                        field.getName(), headerName, order, field, excel));
                defaultOrder++;
            }
        }
        definitions.sort(Comparator.comparingInt(ExcelFieldDefinition::order));
        return definitions;
    }

    /**
     * 设置新增或更新操作人。
     *
     * @param item     业务实体
     * @param operName 操作人
     * @param insert   是否为新增操作
     */
    private void setAuditUser(P item, String operName, boolean insert) {
        BeanWrapperImpl wrapper = new BeanWrapperImpl(item);
        String property = insert ? "createBy" : "updateBy";
        if (wrapper.isWritableProperty(property)) {
            wrapper.setPropertyValue(property, operName);
        }
    }

    /**
     * 获取并校验页面权限请求头。
     *
     * @param name 请求头名称
     * @return 标准化后的请求头值
     */
    private String requiredHeader(String name) {
        String value = Objects.requireNonNull(ServletUtils.getRequest()).getHeader(name);
        if (!StringUtils.hasText(value)) {
            throw new ServiceException("导出请求缺少页面权限上下文: " + name);
        }
        try {
            return Long.valueOf(value).toString();
        } catch (NumberFormatException ex) {
            throw new ServiceException("无效的页面权限上下文: " + name);
        }
    }

    /**
     * 获取可展示的异常消息。
     *
     * @param ex 导入异常
     * @return 异常消息
     */
    private String resolveErrorMessage(Exception ex) {
        String message = ex.getMessage();
        return StringUtils.isEmpty(message) ? "未知错误" : message;
    }

    /**
     * 每批导入独享的校验数据，子类直接填充索引并按类型读取。
     *
     * @author hk
     * @date 2026-10-29 12:00:00
     */
    public static final class ValidationData {

        /**
         * 按业务键索引的首个关联来源。
         */
        private final Map<Object, Object> sources = new HashMap<>();

        /**
         * 按业务唯一键索引的已有记录或主键。
         */
        private final Map<Object, Object> existing = new HashMap<>();

        /**
         * 按业务键索引的第二个关联来源。
         */
        private final Map<Object, Object> references = new HashMap<>();

        /**
         * 按业务键分组的关联候选数据。
         */
        private final Map<Object, List<Object>> sourceGroups = new HashMap<>();

        /**
         * 各唯一性规则对应的首次出现行号。
         */
        private final Map<String, Map<Object, Integer>> uniqueCaches = new HashMap<>();

        /**
         * 当前批次启用的字典值。
         */
        private Set<String> dictionaryValues = Set.of();

        /**
         * 获取首个关联来源索引。
         *
         * @return 当前批次关联来源
         */
        public Map<Object, Object> getSources() {
            return sources;
        }

        /**
         * 获取已有记录索引。
         *
         * @return 当前批次已有记录
         */
        public Map<Object, Object> getExisting() {
            return existing;
        }

        /**
         * 获取第二个关联来源索引。
         *
         * @return 当前批次关联来源
         */
        public Map<Object, Object> getReferences() {
            return references;
        }

        /**
         * 获取分组关联索引。
         *
         * @return 当前批次关联候选数据
         */
        public Map<Object, List<Object>> getSourceGroups() {
            return sourceGroups;
        }

        /**
         * 按指定类型读取首个关联来源，类型不匹配时直接报错。
         *
         * @param key 业务索引键
         * @param type 预期数据类型
         * @param <T> 数据类型
         * @return 匹配的数据，不存在时为空
         */
        public <T> T getSource(Object key, Class<T> type) {
            return type.cast(sources.get(key));
        }

        /**
         * 按指定类型读取已有记录，类型不匹配时直接报错。
         *
         * @param key 业务索引键
         * @param type 预期数据类型
         * @param <T> 数据类型
         * @return 匹配的数据，不存在时为空
         */
        public <T> T getExisting(Object key, Class<T> type) {
            return type.cast(existing.get(key));
        }

        /**
         * 按指定类型读取第二个关联来源，类型不匹配时直接报错。
         *
         * @param key 业务索引键
         * @param type 预期数据类型
         * @param <T> 数据类型
         * @return 匹配的数据，不存在时为空
         */
        public <T> T getReference(Object key, Class<T> type) {
            return type.cast(references.get(key));
        }

        /**
         * 按指定类型读取分组关联数据，保留组内顺序。
         *
         * @param key 业务分组键
         * @param type 预期数据类型
         * @param <T> 数据类型
         * @return 分组数据流，不存在时为空流
         */
        public <T> Stream<T> getSourceGroup(Object key, Class<T> type) {
            return sourceGroups.getOrDefault(key, List.of()).stream().map(type::cast);
        }

        /**
         * 获取本批次字典值。
         *
         * @return 启用的字典值
         */
        public Set<String> getDictionaryValues() {
            return dictionaryValues;
        }

        /**
         * 设置本批次字典值。
         *
         * @param values 启用的字典值
         */
        public void setDictionaryValues(Set<String> values) {
            dictionaryValues = Set.copyOf(values);
        }

        /**
         * 获取当前批次规则的重复行索引，批内校验按顺序执行。
         *
         * @param key 唯一性规则标识
         * @return 校验值与首次行号索引
         */
        public Map<Object, Integer> getUniqueCache(String key) {
            return uniqueCaches.computeIfAbsent(key, ignored -> new HashMap<>());
        }
    }
}

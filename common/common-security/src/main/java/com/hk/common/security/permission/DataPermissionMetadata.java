package com.hk.common.security.permission;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.enums.DataType;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.security.permission.enums.DataPermissionOperator;
import com.hk.common.security.permission.enums.DataPermissionValueType;
import org.apache.ibatis.session.Configuration;
import org.springframework.core.ResolvableType;
import org.springframework.util.ConcurrentReferenceHashMap;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * 根据 MyBatis 表元数据校验数据权限字段，不维护页面路由或业务字段清单。
 *
 * @author hk
 * @date 2026-10-15 10:00:00
 */
public final class DataPermissionMetadata {

    /**
     * 按会话配置隔离的表映射缓存，仅保存成功解析的静态元数据。
     */
    private static final ConcurrentMap<Configuration, ConcurrentMap<String, TableInfo>> TABLE_CACHE =
            new ConcurrentReferenceHashMap<>();

    /**
     * 按实体元数据实例隔离的只读属性映射，避免同名表或不同实体之间复用字段。
     */
    private static final ConcurrentMap<TableInfo, Map<String, String>> FIELD_CACHE = new ConcurrentReferenceHashMap<>();

    /**
     * 支持过滤的字段类型。
     */
    public static final Set<String> FILTERABLE_DATA_TYPES = Set.of(
            DataType.STRING.name(), DataType.NUMBER.name(), DataType.ENUM.name(), DataType.API.name(),
            DataType.BOOLEAN.name(), DataType.DATE.name(), DataType.DATETIME.name());

    /**
     * 部门归属属性。
     */
    private static final String DEPARTMENT_PROPERTY = "deptId";

    /**
     * 用户主键属性。
     */
    private static final String USER_PROPERTY = "id";

    /**
     * 用户实体对应的表名，用于区别其他同样使用 id 的业务实体。
     */
    private static final String USER_TABLE = "sys_user";

    /**
     * 创建者属性。
     */
    private static final String OWNER_PROPERTY = "createBy";

    /**
     * 允许作为业务字段的属性名格式。
     */
    private static final String PROPERTY_PATTERN = "[A-Za-z_][A-Za-z0-9_]*";

    /**
     * 固定值数量上限。
     */
    private static final int MAX_VALUES = 100;

    /**
     * 固定值长度上限。
     */
    private static final int MAX_VALUE_LENGTH = 500;

    /**
     * 普通运算符的值数量。
     */
    private static final int SINGLE_VALUE = 1;

    /**
     * 区间运算符的值数量。
     */
    private static final int RANGE_VALUES = 2;

    /**
     * 支持的布尔文本值。
     */
    private static final Set<String> BOOLEAN_TEXT_VALUES = Set.of("true", "false");

    /**
     * 支持的全部布尔值。
     */
    private static final Set<String> BOOLEAN_VALUES = Set.of("0", "1", "true", "false");

    /**
     * 数据库日期时间分隔符。
     */
    private static final char DATE_TIME_SEPARATOR = ' ';

    /**
     * ISO 日期时间分隔符。
     */
    private static final char ISO_DATE_TIME_SEPARATOR = 'T';


    /**
     * 禁止实例化元数据工具。
     */
    private DataPermissionMetadata() {
    }

    /**
     * 按当前会话配置缓存实体映射，同名表优先使用本会话注册的 Mapper 实体。
     *
     * @param configuration 当前会话配置
     * @param tableName 数据库表名
     * @return 表元数据，未注册时返回空
     * @throws ServiceException 同名表对应多个实体且无法唯一确定时抛出
     */
    public static TableInfo forTable(Configuration configuration, String tableName) {
        ConcurrentMap<String, TableInfo> tables = TABLE_CACHE.computeIfAbsent(configuration,
                key -> new ConcurrentHashMap<>());
        return tables.computeIfAbsent(tableName.toLowerCase(Locale.ROOT), key -> {
            List<TableInfo> candidates = TableInfoHelper.getTableInfos().stream()
                    .filter(table -> table.getTableName().equalsIgnoreCase(tableName)).toList();
            if (candidates.isEmpty()) {
                return null;
            }
            if (candidates.size() == 1) {
                return candidates.get(0);
            }
            Set<Class<?>> entities = configuration.getMapperRegistry().getMappers().stream()
                    .map(mapper -> ResolvableType.forClass(mapper).as(BaseMapper.class).getGeneric(0).resolve())
                    .filter(Objects::nonNull).collect(Collectors.toSet());
            List<TableInfo> local = candidates.stream().filter(table -> entities.contains(table.getEntityType())).toList();
            if (local.size() != 1) {
                throw new ServiceException("查询表存在多个实体映射，请显式指定主表实体：" + tableName);
            }
            return local.get(0);
        });
    }

    /**
     * 获取表的部门归属字段。
     *
     * @param table 表元数据
     * @return 部门字段，不支持时返回空
     */
    public static String departmentField(TableInfo table) {
        return fields(table).get(DEPARTMENT_PROPERTY);
    }

    /**
     * 判断是否按用户主键限定本人，其余实体按创建者限定。
     *
     * @param table 表元数据
     * @return 用户主键作为本人字段时返回真
     */
    public static boolean usesUserId(TableInfo table) {
        return USER_TABLE.equalsIgnoreCase(table.getTableName())
                && USER_PROPERTY.equals(table.getKeyProperty());
    }

    /**
     * 获取表的本人归属字段，缺少映射时拒绝执行。
     *
     * @param table 表元数据
     * @return 本人字段
     */
    public static String ownerField(TableInfo table) {
        return requiredField(table, usesUserId(table) ? USER_PROPERTY : OWNER_PROPERTY);
    }

    /**
     * 返回已注册实体中的属性与数据库字段映射。
     *
     * @param table 表元数据
     * @return 可信属性字段映射
     */
    public static Map<String, String> fields(TableInfo table) {
        return FIELD_CACHE.computeIfAbsent(table, metadata -> {
            Map<String, String> fields = new LinkedHashMap<>();
            if (metadata.havePK()) {
                fields.put(metadata.getKeyProperty(), metadata.getKeyColumn());
            }
            metadata.getFieldList().forEach(field -> fields.put(field.getProperty(), field.getColumn()));
            return Map.copyOf(fields);
        });
    }

    /**
     * 校验配置列的属性名，禁止使用表达式或带表别名的输入。
     *
     * @param property 业务属性名
     * @throws ServiceException 属性名不合法时抛出
     */
    public static void validateProperty(String property) {
        if (property == null || !property.matches(PROPERTY_PATTERN)) {
            throw new ServiceException("数据权限字段编码不合法");
        }
    }

    /**
     * 根据实际查询实体校验并取得数据库字段。
     *
     * @param table    表元数据
     * @param property 配置中的业务属性
     * @return 数据库字段
     * @throws ServiceException 属性没有对应数据库字段时抛出
     */
    public static String requiredField(TableInfo table, String property) {
        validateProperty(property);
        String field = fields(table).get(property);
        if (field == null) {
            throw new ServiceException("查询表不支持数据权限字段：" + property);
        }
        return field;
    }

    /**
     * 校验字段类型、操作符、值来源与固定值数量，保存和运行时共用。
     *
     * @param dataType  字段类型
     * @param operator  操作符
     * @param valueType 值来源
     * @param values    值集合
     */
    public static void validateValues(String dataType, String operator, String valueType, List<String> values) {
        DataPermissionOperator filterOperator = DataPermissionOperator.fromCode(operator);
        DataPermissionValueType source = DataPermissionValueType.fromCode(valueType);
        if (dataType == null || !FILTERABLE_DATA_TYPES.contains(dataType)) {
            throw new ServiceException("字段类型、运算符或值来源不受支持");
        }
        DataType fieldType = DataType.valueOf(dataType);
        if (filterOperator == DataPermissionOperator.LIKE && fieldType != DataType.STRING) {
            throw new ServiceException("模糊匹配仅支持文本字段");
        }
        if (Set.of(DataPermissionOperator.GT, DataPermissionOperator.GE, DataPermissionOperator.LT,
                DataPermissionOperator.LE, DataPermissionOperator.BETWEEN).contains(filterOperator)
                && !Set.of(DataType.NUMBER, DataType.DATE, DataType.DATETIME).contains(fieldType)) {
            throw new ServiceException("比较和区间匹配仅支持数字、日期字段");
        }
        if (filterOperator == DataPermissionOperator.IS_NULL || filterOperator == DataPermissionOperator.IS_NOT_NULL) {
            return;
        }
        if (source != DataPermissionValueType.FIXED) {
            if (!Set.of(DataPermissionOperator.EQ, DataPermissionOperator.NE,
                    DataPermissionOperator.IN, DataPermissionOperator.NOT_IN).contains(filterOperator)
                    || !Set.of(DataType.NUMBER, DataType.API).contains(fieldType)) {
                throw new ServiceException("当前用户/部门仅用于数值标识字段的等值匹配");
            }
            return;
        }
        if (values == null || values.isEmpty() || values.size() > MAX_VALUES
                || values.stream().anyMatch(value -> value == null || value.isBlank() || value.length() > MAX_VALUE_LENGTH)) {
            throw new ServiceException("请填写过滤值，最多 100 个值且每个值不超过 500 字符");
        }
        int count = filterOperator == DataPermissionOperator.BETWEEN ? RANGE_VALUES : SINGLE_VALUE;
        if (filterOperator != DataPermissionOperator.IN && filterOperator != DataPermissionOperator.NOT_IN
                && values.size() != count) {
            throw new ServiceException("当前运算符需要 " + count + " 个值");
        }
        try {
            for (String value : values) {
                if (fieldType == DataType.NUMBER) {
                    new BigDecimal(value);
                } else if (fieldType == DataType.DATE) {
                    LocalDate.parse(value);
                } else if (fieldType == DataType.DATETIME) {
                    LocalDateTime.parse(value.replace(DATE_TIME_SEPARATOR, ISO_DATE_TIME_SEPARATOR));
                } else if (fieldType == DataType.BOOLEAN && !BOOLEAN_VALUES.contains(value)) {
                    throw new IllegalArgumentException("布尔值无效");
                }
            }
            if (filterOperator == DataPermissionOperator.BETWEEN) {
                Comparable start = (Comparable) typedValue(dataType, values.get(0));
                if (start.compareTo(typedValue(dataType, values.get(1))) > 0) {
                    throw new IllegalArgumentException("开始值大于结束值");
                }
            }
        } catch (RuntimeException ex) {
            throw new ServiceException("过滤值格式或区间不合法");
        }
    }

    /**
     * 将值转换为可信类型，日期使用标准数据库格式。
     *
     * @param dataType 字段类型
     * @param value    输入值
     * @return 绑定值
     */
    public static Object typedValue(String dataType, String value) {
        return switch (DataType.valueOf(dataType)) {
            case NUMBER -> new BigDecimal(value);
            case DATE -> LocalDate.parse(value);
            case DATETIME -> LocalDateTime.parse(value.replace(DATE_TIME_SEPARATOR, ISO_DATE_TIME_SEPARATOR));
            case BOOLEAN -> BOOLEAN_TEXT_VALUES.contains(value) ? Boolean.valueOf(value) : value;
            default -> value;
        };
    }
}


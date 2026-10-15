package com.hk.common.security.permission;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.hk.common.core.exception.ServiceException;
import net.sf.jsqlparser.expression.AnalyticExpression;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionVisitorAdapter;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.JsonAggregateFunction;
import net.sf.jsqlparser.expression.MySQLGroupConcat;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.AllColumns;
import net.sf.jsqlparser.statement.select.AllTableColumns;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.SelectItem;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.mapping.ResultMapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 从查询投影和结果映射定位权限字段，避免将关联字段误绑定到主表。
 *
 * @author hk
 * @date 2026-10-15 14:00:00
 */
final class DataPermissionQueryFields {

    /**
     * 常见聚合函数；分组和已有 HAVING 也会进入聚合处理。
     */
    private static final Set<String> AGGREGATES = Set.of("COUNT", "SUM", "AVG", "MIN", "MAX",
            "GROUP_CONCAT", "STRING_AGG", "ARRAY_AGG", "JSON_ARRAYAGG", "JSON_OBJECTAGG",
            "STD", "STDDEV", "STDDEV_POP", "STDDEV_SAMP", "VAR_POP", "VAR_SAMP", "VARIANCE",
            "BIT_AND", "BIT_OR", "BIT_XOR", "BOOL_AND", "BOOL_OR", "EVERY");

    /**
     * 当前查询中的物理表及别名。
     */
    private final List<Table> tables = new ArrayList<>();

    /**
     * 输出列标签对应的表达式，保留重名候选以检查歧义。
     */
    private final Map<String, Set<String>> projections = new LinkedHashMap<>();

    /**
     * 业务属性对应的结果列标签。
     */
    private final Map<String, Set<String>> resultColumns = new LinkedHashMap<>();

    /**
     * 当前查询是否包含聚合。
     */
    private boolean aggregate;

    /**
     * 当前查询是否包含窗口表达式。
     */
    private boolean window;

    /**
     * 只检查业务工具查询的聚合阶段，字段来源由业务显式映射。
     *
     * @param select 业务构造的查询
     */
    DataPermissionQueryFields(PlainSelect select) {
        aggregate = select.getGroupBy() != null || select.getHaving() != null;
        select.getSelectItems().forEach(item -> inspect(item.getExpression()));
    }

    /**
     * 构建当前查询的字段解析器。
     *
     * @param select 当前查询
     * @param resultMaps 当前映射语句的结果映射
     */
    DataPermissionQueryFields(PlainSelect select, List<ResultMap> resultMaps) {
        this(select);
        if (select.getFromItem() instanceof Table table) {
            tables.add(table);
        }
        if (select.getJoins() != null) {
            select.getJoins().forEach(join -> {
                if (!(join.getRightItem() instanceof Table table)) {
                    throw new ServiceException("关联派生表需要使用业务 SQL 权限工具明确映射");
                }
                tables.add(table);
            });
        }
        for (SelectItem<?> item : select.getSelectItems()) {
            Expression expression = item.getExpression();
            if (expression instanceof AllTableColumns all) {
                List<Table> matching = tables.stream().filter(table -> matches(table, all.getTable().getName())).toList();
                if (matching.size() != 1) {
                    throw new ServiceException("无法确定通配符对应的查询表");
                }
                expand(matching.get(0));
            } else if (expression instanceof AllColumns) {
                tables.forEach(this::expand);
            } else {
                String label = item.getAlias() != null ? item.getAlias().getName()
                        : expression instanceof Column column ? column.getColumnName() : null;
                if (label != null) {
                    add(projections, label, expression.toString());
                }
            }
        }
        for (ResultMap resultMap : resultMaps) {
            for (ResultMapping mapping : resultMap.getResultMappings()) {
                if (mapping.getProperty() != null && mapping.getColumn() != null) {
                    add(resultColumns, mapping.getProperty(), mapping.getColumn());
                }
            }
        }
    }

    /**
     * 判断查询是否需要在聚合结果阶段过滤字段。
     *
     * @return 包含聚合时返回真
     */
    boolean isAggregate() {
        return aggregate;
    }

    /**
     * 判断查询是否需要业务显式处理窗口结果。
     *
     * @return 包含窗口时返回真
     */
    boolean isWindow() {
        return window;
    }

    /**
     * 根据输出属性找到唯一的源表达式；单表普通查询兼容未投影的实体字段。
     *
     * @param property 页面字段编码
     * @return 带可信表别名的 SQL 表达式
     */
    String resolve(String property) {
        DataPermissionMetadata.validateProperty(property);
        Set<String> expressions = new LinkedHashSet<>();
        Set<String> labels = resultColumns.get(key(property));
        if (labels != null) {
            for (String label : labels) {
                Set<String> candidates = projections.get(key(label));
                if (candidates == null) {
                    throw new ServiceException("结果映射引用了未返回的权限列：" + property);
                }
                expressions.addAll(candidates);
            }
        } else {
            expressions.addAll(projections.getOrDefault(key(property), Set.of()));
        }
        if (expressions.size() > 1) {
            throw new ServiceException("数据权限字段存在歧义，请使用唯一列别名及结果映射：" + property);
        }
        if (expressions.isEmpty()) {
            if (tables.size() == 1 && !aggregate && !window) {
                Table table = tables.get(0);
                TableInfo metadata = metadata(table);
                if (metadata != null) {
                    return prefix(table) + "." + DataPermissionMetadata.requiredField(metadata, property);
                }
            }
            throw new ServiceException("查询结果缺少数据权限字段映射：" + property);
        }
        return qualify(expressions.iterator().next());
    }

    /**
     * 聚合结果只能按聚合表达式或分组键过滤，禁止依赖数据库非严格分组行为。
     *
     * @param select 当前聚合查询
     * @param text 待过滤的已解析表达式
     */
    void validateGroupedField(PlainSelect select, String text) {
        try {
            Set<String> groups = new LinkedHashSet<>();
            if (select.getGroupBy() != null) {
                if (select.getGroupBy().getGroupingSets() != null
                        && !select.getGroupBy().getGroupingSets().isEmpty()) {
                    throw new ServiceException("分组集合需由业务明确权限过滤语义");
                }
                for (Object group : select.getGroupBy().getGroupByExpressionList()) {
                    Set<String> aliases = projections.get(key(group.toString()));
                    String expression = aliases != null && aliases.size() == 1
                            ? aliases.iterator().next() : group.toString();
                    groups.add(qualify(expression));
                }
            }
            if (groups.contains(text)) {
                return;
            }
            Expression expression = CCJSqlParserUtil.parseExpression(text);
            expression.accept(new ExpressionVisitorAdapter() {
                @Override
                public void visit(Function function) {
                    if (!AGGREGATES.contains(function.getName().toUpperCase(Locale.ROOT))) {
                        super.visit(function);
                    }
                }

                @Override
                public void visit(MySQLGroupConcat expression) {
                }

                @Override
                public void visit(JsonAggregateFunction expression) {
                }

                @Override
                public void visit(Column column) {
                    if (!groups.contains(column.toString())) {
                        throw new ServiceException("聚合权限字段包含非分组列，请明确业务过滤语义：" + column);
                    }
                }
            });
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException("无法校验聚合权限字段，请使用业务 SQL 权限工具");
        }
    }

    /**
     * 展开已注册实体的通配符，仅用于字段定位，不改变原始投影。
     *
     * @param table 待展开的表
     */
    private void expand(Table table) {
        TableInfo metadata = metadata(table);
        if (metadata == null) {
            throw new ServiceException("通配符表缺少实体映射，请显式列出查询字段：" + table.getName());
        }
        DataPermissionMetadata.fields(metadata).forEach((property, column) ->
                add(projections, column, prefix(table) + "." + column));
    }

    /**
     * 为未限定来源的字段补全唯一表别名，存在未知表或重复字段时拒绝猜测。
     *
     * @param text 投影表达式
     * @return 可用于过滤的表达式
     */
    private String qualify(String text) {
        try {
            Expression expression = CCJSqlParserUtil.parseExpression(text);
            expression.accept(new ExpressionVisitorAdapter() {
                @Override
                public void visit(Column column) {
                    String qualifier = column.getTable() == null ? null : column.getTable().getName();
                    if (qualifier != null && !qualifier.isBlank()) {
                        if (tables.stream().noneMatch(table -> matches(table, qualifier))) {
                            throw new ServiceException("权限字段引用了未知表别名：" + qualifier);
                        }
                        return;
                    }
                    List<Table> candidates = tables.stream().filter(table -> {
                        TableInfo metadata = metadata(table);
                        return metadata == null || DataPermissionMetadata.fields(metadata).values().stream()
                                .anyMatch(name -> key(name).equals(key(column.getColumnName())));
                    }).toList();
                    if (candidates.size() != 1) {
                        throw new ServiceException("权限字段来源不明确，请限定查询表别名：" + column.getColumnName());
                    }
                    column.setTable(new Table(prefix(candidates.get(0))));
                }
            });
            return expression.toString();
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException("数据权限字段表达式解析失败：" + text);
        }
    }

    /**
     * 检查投影中的聚合和窗口，避免将结果过滤错误放入 WHERE。
     *
     * @param expression 查询投影
     */
    private void inspect(Expression expression) {
        expression.accept(new ExpressionVisitorAdapter() {
            @Override
            public void visit(Function function) {
                aggregate |= AGGREGATES.contains(function.getName().toUpperCase(Locale.ROOT));
                super.visit(function);
            }

            @Override
            public void visit(AnalyticExpression expression) {
                window = true;
            }

            @Override
            public void visit(MySQLGroupConcat expression) {
                aggregate = true;
            }

            @Override
            public void visit(JsonAggregateFunction expression) {
                aggregate = true;
            }
        });
    }

    /**
     * 读取实际表的实体元数据。
     *
     * @param table 查询表
     * @return 已注册元数据
     */
    static TableInfo metadata(Table table) {
        return DataPermissionMetadata.forTable(table.getName().replace("`", "").replace("\"", ""));
    }

    /**
     * 取得当前表可引用的限定名。
     *
     * @param table 查询表
     * @return 别名或完整表名
     */
    static String prefix(Table table) {
        return table.getAlias() == null ? table.getFullyQualifiedName() : table.getAlias().getName();
    }

    /**
     * 判断限定名是否指向指定查询表。
     *
     * @param table 查询表
     * @param qualifier 字段限定名
     * @return 匹配时返回真
     */
    private static boolean matches(Table table, String qualifier) {
        return key(prefix(table)).equals(key(qualifier));
    }

    /**
     * 统一数据库标签与驼峰业务属性的比较方式，冲突仍作为歧义处理。
     *
     * @param value 字段或标签
     * @return 标准化索引键
     */
    private static String key(String value) {
        return value.replace("`", "").replace("\"", "").replace("_", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 登记标签对应的全部候选，避免后写入的映射覆盖歧义。
     *
     * @param target 目标映射
     * @param label 属性或标签
     * @param expression 候选表达式
     */
    private static void add(Map<String, Set<String>> target, String label, String expression) {
        target.computeIfAbsent(key(label), ignored -> new LinkedHashSet<>()).add(expression);
    }
}

package com.hk.common.security.permission;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.security.enums.DataPermissionOperator;
import com.hk.common.security.enums.DataPermissionValueType;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.ParenthesedSelect;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.session.Configuration;

import java.util.*;
import java.util.function.Function;

/**
 * 使用 SQL AST 和参数绑定实现资源权限过滤。
 *
 * @author hk
 * @date 2026-10-15 14:00:00
 */
public class DataPermissionSqlRewriter {

    /**
     * 原始参数名称前缀。
     */
    private static final String ORIGINAL_PREFIX = "__permissionOriginal";

    /**
     * 权限参数名称前缀。
     */
    private static final String VALUE_PREFIX = "__permissionValue";

    /**
     * 校验登录快照属于当前用户，自动过滤及业务工具共用。
     *
     * @return 当前可信登录用户
     */
    static LoginUser currentUser() {
        LoginUser user = SecurityUtils.getLoginUser();
        if (user == null || user.getDataPermission() == null) {
            throw new ServiceException("数据权限登录信息缺失，请重新登录");
        }
        if (!Objects.equals(user.getUserid(), user.getDataPermission().getUserId())) {
            throw new ServiceException("数据权限登录快照与当前用户不匹配，请重新登录");
        }
        if (!Objects.equals(user.getDataPermission().getFormatVersion(), DataScopePermission.CURRENT_FORMAT_VERSION)) {
            throw new ServiceException("数据权限登录快照格式已更新，请重新登录");
        }
        String configurationError = user.getDataPermission().getConfigurationError();
        if (configurationError != null && !configurationError.isBlank()) {
            throw new ServiceException(configurationError);
        }
        return user;
    }

    /**
     * 改写没有显式结果映射的业务查询。
     *
     * @param configuration 当前会话配置
     * @param source        原始查询
     * @return 当前调用独有的查询
     */
    public BoundSql rewrite(Configuration configuration, BoundSql source) {
        return rewrite(configuration, source, List.of());
    }

    /**
     * 根据当前语句的投影与结果映射改写联表查询。
     *
     * @param configuration 当前会话配置
     * @param source        原始查询
     * @param resultMaps    当前语句的结果映射
     * @return 当前调用独有的查询
     */
    public BoundSql rewrite(Configuration configuration, BoundSql source, List<ResultMap> resultMaps) {
        if (DataPermissionSqlUtils.isFiltered(source)) {
            return source;
        }
        return rewrite(configuration, source, resultMaps, null, null, Map.of());
    }

    /**
     * 自动改写和业务工具共用参数绑定、授权分支及过滤位置判定。
     *
     * @param configuration    当前会话配置
     * @param source           原始查询
     * @param resultMaps       结果映射
     * @param mainEntity       业务工具指定的主表实体，自动模式为空
     * @param mainAlias        业务工具指定的主表或派生表别名
     * @param fieldExpressions 仅由后端提供的业务属性与表达式映射
     * @return 绑定完整权限条件的查询
     */
    BoundSql rewrite(Configuration configuration, BoundSql source, List<ResultMap> resultMaps,
                     Class<?> mainEntity, String mainAlias, Map<String, String> fieldExpressions) {
        LoginUser user = currentUser();
        if (user.getDataPermission().getBranches().isEmpty()
                || user.getDataPermission().getBranches().stream()
                .anyMatch(branch -> branch.isAllData() && branch.getConditions().isEmpty())) {
            return source;
        }
        try {
            Map<String, ParameterMapping> mappings = new LinkedHashMap<>();
            for (int index = 0; index < source.getParameterMappings().size(); index++) {
                mappings.put(ORIGINAL_PREFIX + index, source.getParameterMappings().get(index));
            }
            Statement statement = CCJSqlParserUtil.parse(encodeParameters(source.getSql()));
            if (!(statement instanceof PlainSelect select) || select.getWithItemsList() != null) {
                throw new ServiceException("数据权限自动改写不支持 UNION 或 CTE，请在业务查询层使用权限 SQL 工具");
            }
            if (mainEntity == null) {
                new TablesNamesFinder() {
                    @Override
                    public void visit(ParenthesedSelect nested) {
                        throw new ServiceException("嵌套查询需要在业务查询层使用权限 SQL 工具明确过滤位置");
                    }
                }.getTables(statement);
            }
            if (select.getFromItem() == null) {
                return source;
            }
            TableInfo resource;
            String prefix;
            DataPermissionQueryFields fields;
            Function<String, String> resolver;
            if (mainEntity == null) {
                if (!(select.getFromItem() instanceof Table table)) {
                    throw new ServiceException("无法确定数据权限主表，请使用业务 SQL 权限工具");
                }
                resource = DataPermissionQueryFields.metadata(table);
                if (resource == null) {
                    throw new ServiceException("查询主表缺少已注册的实体映射，无法校验数据权限");
                }
                prefix = DataPermissionQueryFields.prefix(table);
                fields = new DataPermissionQueryFields(select, resultMaps);
                resolver = property -> fieldExpressions.containsKey(property)
                        ? fieldExpressions.get(property) : fields.resolve(property);
            } else {
                resource = TableInfoHelper.getTableInfo(mainEntity);
                if (resource == null) {
                    throw new ServiceException("业务权限工具指定的主表实体尚未注册");
                }
                DataPermissionMetadata.validateProperty(mainAlias);
                String actualAlias = select.getFromItem().getAlias() == null
                        ? select.getFromItem() instanceof Table table ? table.getName() : null
                        : select.getFromItem().getAlias().getName();
                if (!mainAlias.equals(actualAlias)) {
                    throw new ServiceException("业务权限工具的主表别名与查询不一致");
                }
                if (select.getFromItem() instanceof Table table
                        && !resource.getTableName().equalsIgnoreCase(table.getName().replace("\"", "").replace("`", ""))) {
                    throw new ServiceException("业务权限工具的实体与查询主表不一致");
                }
                prefix = mainAlias;
                boolean automaticFields = select.getFromItem() instanceof Table
                        && (select.getJoins() == null || select.getJoins().stream()
                        .allMatch(join -> join.getRightItem() instanceof Table));
                fields = automaticFields ? new DataPermissionQueryFields(select, resultMaps)
                        : new DataPermissionQueryFields(select);
                resolver = property -> {
                    DataPermissionMetadata.validateProperty(property);
                    String expression = fieldExpressions.get(property);
                    if (expression == null || expression.isBlank()) {
                        if (automaticFields) {
                            return fields.resolve(property);
                        }
                        throw new ServiceException("业务 SQL 权限工具缺少字段映射：" + property);
                    }
                    return expression;
                };
            }
            if (fields.isWindow() || select.getQualify() != null) {
                throw new ServiceException("窗口结果需由业务外层查询暴露结果字段，再使用 SQL 权限工具过滤");
            }
            List<DataScopePermissionBranch> branches = resolveBranches(user);
            if (branches.isEmpty()) {
                throw new ServiceException("当前资源没有有效的数据权限");
            }
            Map<String, Object> values = new LinkedHashMap<>();
            boolean aggregate = fields.isAggregate() || select.getHaving() != null;
            if (aggregate && branches.stream().anyMatch(branch -> !sameScope(branches.get(0), branch))) {
                throw new ServiceException("聚合查询包含不同部门或本人范围，请在业务聚合前按授权分支过滤");
            }
            if (aggregate && mainEntity == null) {
                for (DataScopePermissionBranch branch : branches) {
                    for (DataPermissionConditionSnapshot condition : branch.getConditions()) {
                        fields.validateGroupedField(select, resolver.apply(condition.getFieldCode()));
                    }
                }
            }
            if (aggregate) {
                String scope = scope(configuration, mappings, values, prefix, resource, branches.get(0), user);
                select.setWhere(and(select.getWhere(), CCJSqlParserUtil.parseCondExpression(scope)));
            }
            List<String> alternatives = new ArrayList<>();
            for (DataScopePermissionBranch branch : branches) {
                List<String> predicates = new ArrayList<>();
                if (!aggregate) {
                    predicates.add(scope(configuration, mappings, values, prefix, resource, branch, user));
                }
                for (DataPermissionConditionSnapshot condition : branch.getConditions()) {
                    predicates.add(condition(configuration, mappings, values, resolver, DataPermissionContext.getPageId(), condition, user));
                }
                alternatives.add("(" + (predicates.isEmpty() ? "1 = 1" : String.join(" and ", predicates)) + ")");
            }
            Expression permission = CCJSqlParserUtil.parseCondExpression("(" + String.join(" or ", alternatives) + ")");
            if (aggregate) {
                select.setHaving(and(select.getHaving(), permission));
            } else {
                select.setWhere(and(select.getWhere(), permission));
            }
            List<ParameterMapping> ordered = new ArrayList<>();
            String sql = decodeParameters(select.toString(), mappings, ordered);
            BoundSql result = new BoundSql(configuration, sql, ordered, source.getParameterObject());
            source.getAdditionalParameters().forEach(result::setAdditionalParameter);
            values.forEach(result::setAdditionalParameter);
            return result;
        } catch (ServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceException("数据权限 SQL 解析失败，查询已拒绝：" + ex.getMessage());
        }
    }

    /**
     * 将已有条件整体括起后追加权限，保留原有 OR 语义。
     *
     * @param original   原始条件
     * @param permission 权限条件
     * @return 合并后的条件
     */
    private Expression and(Expression original, Expression permission) {
        return original == null ? permission : new AndExpression(new Parenthesis(original), permission);
    }

    /**
     * 判断角色的部门或本人范围是否一致，避免聚合阶段交叉扩权。
     *
     * @param left  第一个分支
     * @param right 第二个分支
     * @return 范围相同时返回真
     */
    private boolean sameScope(DataScopePermissionBranch left, DataScopePermissionBranch right) {
        if (left.isAllData() || right.isAllData()) {
            return left.isAllData() == right.isAllData();
        }
        return left.isSelfData() == right.isSelfData()
                && (left.isSelfData() || left.getDeptIds().equals(right.getDeptIds()));
    }

    /**
     * 部门与本人条件始终以 FROM 主表为归属，不使用关联表代替。
     *
     * @param configuration 会话配置
     * @param mappings      参数映射
     * @param values        权限参数值
     * @param prefix        主表别名
     * @param resource      主表实体元数据
     * @param branch        当前角色分支
     * @param user          当前用户
     * @return 参数化范围条件
     */
    private String scope(Configuration configuration, Map<String, ParameterMapping> mappings,
                         Map<String, Object> values, String prefix, TableInfo resource,
                         DataScopePermissionBranch branch, LoginUser user) {
        if (branch.isAllData()) {
            return "1 = 1";
        }
        if (branch.isSelfData()) {
            Object owner = DataPermissionMetadata.usesUserId(resource) ? user.getUserid() : user.getUsername();
            return prefix + "." + DataPermissionMetadata.ownerField(resource) + " = "
                    + parameter(configuration, mappings, values, owner);
        }
        if (branch.getDeptIds().isEmpty()) {
            return "1 = 0";
        }
        String department = DataPermissionMetadata.departmentField(resource);
        if (department == null) {
            throw new ServiceException("资源尚未建立部门归属，不能执行部门范围：" + resource.getTableName());
        }
        List<String> departments = new ArrayList<>();
        for (Long id : branch.getDeptIds()) {
            departments.add(parameter(configuration, mappings, values, id));
        }
        return prefix + "." + department + " in (" + String.join(",", departments) + ")";
    }

    /**
     * 每条主规则始终保留部门范围，仅筛选当前页面的字段条件，不按角色覆盖其他规则。
     *
     * @param user 登录用户
     * @return 当前页面的授权分支集合
     * @throws ServiceException 已配置页面规则但请求缺少页面上下文时抛出
     */
    public List<DataScopePermissionBranch> resolveBranches(LoginUser user) {
        List<DataScopePermissionBranch> all = user.getDataPermission().getBranches();
        Long pageId = DataPermissionContext.getPageId();
        if (pageId == null && all.stream().anyMatch(branch -> !branch.getConditions().isEmpty())) {
            throw new ServiceException("请提供完整的页面权限上下文");
        }
        return all.stream().map(branch -> {
            DataScopePermissionBranch selected = new DataScopePermissionBranch();
            selected.setRoleId(branch.getRoleId());
            selected.setUserId(branch.getUserId());
            selected.setAllData(branch.isAllData());
            selected.setSelfData(branch.isSelfData());
            selected.setDeptIds(branch.getDeptIds());
            selected.setConditions(branch.getConditions().stream()
                    .filter(condition -> Objects.equals(pageId, condition.getPageId())).toList());
            return selected;
        }).toList();
    }

    /**
     * 根据可信字段和运算符构建参数化条件。
     *
     * @param configuration 会话配置
     * @param mappings      参数映射
     * @param values        权限参数
     * @param resolver      当前查询的可信字段解析器
     * @param pageId        当前授权分支的页面标识
     * @param condition     条件快照
     * @param user          登录用户
     * @return 参数化条件
     */
    private String condition(Configuration configuration, Map<String, ParameterMapping> mappings,
                             Map<String, Object> values, Function<String, String> resolver, Long pageId,
                             DataPermissionConditionSnapshot condition, LoginUser user) {
        if (pageId == null || !pageId.equals(condition.getPageId())) {
            throw new ServiceException("权限条件页面不匹配");
        }
        DataPermissionMetadata.validateValues(condition.getDataType(), condition.getOperator(),
                condition.getValueType(), condition.getValues());
        String field = "(" + resolver.apply(condition.getFieldCode()) + ")";
        DataPermissionOperator operator = DataPermissionOperator.fromCode(condition.getOperator());
        if (operator == DataPermissionOperator.IS_NULL || operator == DataPermissionOperator.IS_NOT_NULL) {
            return field + (operator == DataPermissionOperator.IS_NULL ? " is null" : " is not null");
        }
        List<String> inputs = condition.getValues();
        DataPermissionValueType valueType = DataPermissionValueType.fromCode(condition.getValueType());
        if (valueType == DataPermissionValueType.CURRENT_USER) {
            inputs = List.of(String.valueOf(user.getUserid()));
        } else if (valueType == DataPermissionValueType.CURRENT_DEPT) {
            if (user.getSysUser() == null || user.getSysUser().getDeptId() == null) {
                throw new ServiceException("当前用户未配置部门");
            }
            inputs = List.of(String.valueOf(user.getSysUser().getDeptId()));
        } else if (valueType != DataPermissionValueType.FIXED) {
            throw new ServiceException("不支持的数据权限值类型");
        }
        if (inputs == null || inputs.isEmpty()) {
            throw new ServiceException("数据权限条件值不能为空");
        }
        List<String> parameters = new ArrayList<>();
        for (String input : inputs) {
            Object value = DataPermissionMetadata.typedValue(condition.getDataType(), input);
            parameters.add(parameter(configuration, mappings, values, value));
        }
        if (operator == DataPermissionOperator.IN || operator == DataPermissionOperator.NOT_IN) {
            return field + (operator == DataPermissionOperator.IN ? " in (" : " not in (") + String.join(",", parameters) + ")";
        }
        if (operator == DataPermissionOperator.BETWEEN) {
            if (parameters.size() != 2) {
                throw new ServiceException("区间条件必须填写两个值");
            }
            return field + " between " + parameters.get(0) + " and " + parameters.get(1);
        }
        if (parameters.size() != 1) {
            throw new ServiceException("当前运算符只能填写一个值");
        }
        String comparison = switch (operator) {
            case EQ -> "=";
            case NE -> "<>";
            case GT -> ">";
            case GE -> ">=";
            case LT -> "<";
            case LE -> "<=";
            case LIKE -> "like";
            default -> throw new ServiceException("不支持的数据权限运算符");
        };
        return field + " " + comparison + " " + parameters.get(0);
    }

    /**
     * 登记权限参数，不将用户输入写入 SQL 文本。
     *
     * @param configuration 会话配置
     * @param mappings      参数映射
     * @param values        参数值
     * @param value         待绑定值
     * @return 临时命名占位符
     */
    private String parameter(Configuration configuration, Map<String, ParameterMapping> mappings,
                             Map<String, Object> values, Object value) {
        if (value == null) {
            throw new ServiceException("数据权限身份值不能为空");
        }
        String name = VALUE_PREFIX + values.size();
        values.put(name, value);
        mappings.put(name, new ParameterMapping.Builder(configuration, name, value.getClass()).build());
        return ":" + name;
    }

    /**
     * 将原始占位符暂时命名，保留 AST 重排后的参数顺序。
     *
     * @param sql 原始 SQL
     * @return 带临时命名参数的 SQL
     */
    private String encodeParameters(String sql) {
        return transformParameters(sql, null, null);
    }

    /**
     * 将 AST 中的参数恢复成 JDBC 占位符并生成对应的映射顺序。
     *
     * @param sql      AST SQL
     * @param mappings 参数映射
     * @param ordered  输出参数顺序
     * @return JDBC SQL
     */
    private String decodeParameters(String sql, Map<String, ParameterMapping> mappings, List<ParameterMapping> ordered) {
        return transformParameters(sql, mappings, ordered);
    }

    /**
     * 只转换字面量和注释外的占位符，避免误改字符串中的问号或冒号。
     *
     * @param sql      SQL 文本
     * @param mappings 解码映射；为空时编码
     * @param ordered  输出参数映射
     * @return 转换后的 SQL
     */
    private String transformParameters(String sql, Map<String, ParameterMapping> mappings, List<ParameterMapping> ordered) {
        StringBuilder result = new StringBuilder();
        char quote = 0;
        boolean lineComment = false;
        boolean blockComment = false;
        int original = 0;
        for (int index = 0; index < sql.length(); index++) {
            char ch = sql.charAt(index);
            char next = index + 1 < sql.length() ? sql.charAt(index + 1) : 0;
            if (lineComment) {
                result.append(ch);
                if (ch == '\n' || ch == '\r') {
                    lineComment = false;
                }
            } else if (blockComment) {
                result.append(ch);
                if (ch == '*' && next == '/') {
                    result.append(next);
                    index++;
                    blockComment = false;
                }
            } else if (quote != 0) {
                result.append(ch);
                if (ch == '\\' && next != 0) {
                    result.append(next);
                    index++;
                } else if (ch == quote) {
                    if (next == quote) {
                        result.append(next);
                        index++;
                    } else {
                        quote = 0;
                    }
                }
            } else if (ch == '-' && next == '-') {
                result.append(ch).append(next);
                index++;
                lineComment = true;
            } else if (ch == '/' && next == '*') {
                result.append(ch).append(next);
                index++;
                blockComment = true;
            } else if (ch == '\'' || ch == '"' || ch == '`') {
                quote = ch;
                result.append(ch);
            } else if (ch == '?' && mappings == null) {
                result.append(':').append(ORIGINAL_PREFIX).append(original++);
            } else if (ch == ':' && mappings != null && next != ':') {
                int end = index + 1;
                while (end < sql.length() && Character.isJavaIdentifierPart(sql.charAt(end))) {
                    end++;
                }
                String name = sql.substring(index + 1, end);
                ParameterMapping mapping = mappings.get(name);
                if (mapping != null) {
                    ordered.add(mapping);
                    result.append('?');
                    index = end - 1;
                } else {
                    result.append(ch);
                }
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }
}

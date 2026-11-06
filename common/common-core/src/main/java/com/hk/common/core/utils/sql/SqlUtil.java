package com.hk.common.core.utils.sql;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.web.domain.BaseEntity;

import java.util.Collection;
import java.util.Date;
import java.util.Objects;

import com.hk.common.core.exception.UtilException;
import com.hk.common.core.utils.StringUtils;

/**
 * sql操作工具类
 *
 * @author hk
 */
public class SqlUtil {
    /**
     * 限制orderBy最大长度
     */
    private static final int ORDER_BY_MAX_LENGTH = 500;

    /**
     * 定义常用的 sql关键字
     */
    public static String SQL_REGEX = "\u000B|and |extractvalue|updatexml|sleep|exec |insert |select |delete |update |drop |count |chr |mid |master |truncate |char |declare |or |union |like |+|/*|user()";

    /**
     * 仅支持字母、数字、下划线、空格、逗号、小数点（支持多个字段排序）
     */
    public static String SQL_PATTERN = "[a-zA-Z0-9_\\ \\,\\.]+";

    /**
     * 检查字符，防止注入绕过
     */
    public static String escapeOrderBySql(String value) {
        if (StringUtils.isNotEmpty(value) && !isValidOrderBySql(value)) {
            throw new UtilException("参数不符合规范，不能进行查询");
        }
        if (StringUtils.length(value) > ORDER_BY_MAX_LENGTH) {
            throw new UtilException("参数已超过最大限制，不能进行查询");
        }
        return value;
    }

    /**
     * 验证 order by 语法是否符合规范
     */
    public static boolean isValidOrderBySql(String value) {
        return value.matches(SQL_PATTERN);
    }

    /**
     * SQL关键字检查
     */
    public static void filterKeyword(String value) {
        if (StringUtils.isEmpty(value)) {
            return;
        }
        String[] sqlKeywords = StringUtils.split(SQL_REGEX, "\\|");
        for (String sqlKeyword : sqlKeywords) {
            if (StringUtils.indexOfIgnoreCase(value, sqlKeyword) > -1) {
                throw new UtilException("参数存在SQL注入风险");
            }
        }
    }

    /** 无登录上下文时的默认操作人。 */
    public static final String DEFAULT_OPERATOR = "system";

    /**
     * 为单条新增补齐审计字段与代码生成的雪花主键。
     *
     * @param entity 待新增实体
     */
    public static void fillInsertFields(BaseEntity entity) {
        fillFields(entity, true, currentOperator(), new Date());
    }

    /**
     * 为批量新增统一补齐基础字段，同一批次使用相同操作人与时间。
     *
     * @param entities 待新增实体集合，空集合或 null 不处理
     */
    public static void fillInsertFields(Collection<? extends BaseEntity> entities) {
        fillFields(entities, true);
    }

    /**
     * 覆盖单条更新的修改人和修改时间，保留主键与创建字段。
     *
     * @param entity 待更新实体
     */
    public static void fillUpdateFields(BaseEntity entity) {
        fillFields(entity, false, currentOperator(), new Date());
    }

    /**
     * 覆盖批量更新的修改人和修改时间。
     *
     * @param entities 待更新实体集合，空集合或 null 不处理
     */
    public static void fillUpdateFields(Collection<? extends BaseEntity> entities) {
        fillFields(entities, false);
    }

    /**
     * 按批次统一填充基础字段。
     *
     * @param entities 实体集合
     * @param insert 是否新增
     */
    private static void fillFields(Collection<? extends BaseEntity> entities, boolean insert) {
        if (entities == null || entities.isEmpty()) {
            return;
        }
        String operator = currentOperator();
        Date now = new Date();
        for (BaseEntity entity : entities) {
            fillFields(entity, insert, operator, now);
        }
    }

    /**
     * 填充实体的基础字段，不调整业务状态与备注。
     *
     * @param entity 实体
     * @param insert 是否新增
     * @param operator 当前操作人
     * @param now 当前批次时间
     */
    private static void fillFields(BaseEntity entity, boolean insert, String operator, Date now) {
        Objects.requireNonNull(entity, "待填充实体不能为空");
        if (insert) {
            fillInsertId(entity);
            if (entity.getCreateBy() == null || entity.getCreateBy().isBlank()) {
                entity.setCreateBy(operator);
            }
            if (entity.getCreateTime() == null) {
                entity.setCreateTime(now);
            }
            if (entity.getUpdateBy() == null || entity.getUpdateBy().isBlank()) {
                entity.setUpdateBy(operator);
            }
            if (entity.getUpdateTime() == null) {
                entity.setUpdateTime(now);
            }
        } else {
            entity.setUpdateBy(operator);
            entity.setUpdateTime(now);
        }
    }

    /**
     * 获取当前操作人，后台任务使用默认系统操作人。
     *
     * @return 操作人名称
     */
    private static String currentOperator() {
        String username = SecurityContextHolder.getUserName();
        return username == null || username.isBlank() ? DEFAULT_OPERATOR : username;
    }

    /**
     * 为单主键实体生成 Long 雪花主键，保留已有主键，联合主键关系不处理。
     *
     * @param entity 待新增实体
     */
    private static void fillInsertId(BaseEntity entity) {
        TableInfo tableInfo = TableInfoHelper.getTableInfo(entity.getClass());
        if (tableInfo != null && tableInfo.getKeyProperty() == null) {
            return;
        }
        if (entity.getId() == null) {
            entity.setId(IdWorker.getId(entity));
        }
    }
}

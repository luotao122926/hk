package com.hk.common.datasource.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.utils.sql.SqlUtil;
import com.hk.common.core.web.domain.BaseEntity;
import org.apache.ibatis.reflection.MetaObject;

import java.util.Date;


/**
 * MyBatis-Plus 审计字段自动填充处理器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class AuditMetaObjectHandler implements MetaObjectHandler {

    /**
     * 无登录上下文时的默认操作人。
     */
    private static final String DEFAULT_OPERATOR = "system";

    /**
     * 新增数据时填充创建字段。
     *
     * @param metaObject MyBatis-Plus 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof BaseEntity entity) {
            SqlUtil.fillInsertFields(entity);
            return;
        }
        String username = getCurrentUsername();
        Date now = new Date();
        fillWhenEmpty(metaObject, "createBy", username);
        fillWhenEmpty(metaObject, "createTime", now);
        fillWhenEmpty(metaObject, "updateBy", username);
        fillWhenEmpty(metaObject, "updateTime", now);
    }

    /**
     * 修改数据时直接覆盖更新字段，不保留请求中已有的更新人和更新时间。
     *
     * @param metaObject MyBatis-Plus 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.getOriginalObject() instanceof BaseEntity entity) {
            SqlUtil.fillUpdateFields(entity);
            return;
        }
        if (metaObject.hasSetter("updateBy")) {
            metaObject.setValue("updateBy", getCurrentUsername());
        }
        if (metaObject.hasSetter("updateTime")) {
            metaObject.setValue("updateTime", new Date());
        }
    }

    /**
     * 为新增实体补齐未提供的审计字段。
     *
     * @param metaObject 实体元对象
     * @param field      字段名称
     * @param value      待填充值
     */
    private void fillWhenEmpty(MetaObject metaObject, String field, Object value) {
        if (!metaObject.hasSetter(field)) {
            return;
        }
        Object current = metaObject.getValue(field);
        if (current == null || current instanceof String text && text.isBlank()) {
            metaObject.setValue(field, value);
        }
    }

    /**
     * 获取当前操作人，无登录上下文时使用系统操作人。
     *
     * @return 操作人名称
     */
    private String getCurrentUsername() {
        String username = SecurityContextHolder.getUserName();
        return username == null || username.isBlank() ? DEFAULT_OPERATOR : username;
    }
}

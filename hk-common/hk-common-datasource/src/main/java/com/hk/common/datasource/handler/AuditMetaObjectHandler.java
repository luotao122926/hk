package com.hk.common.datasource.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.utils.StringUtils;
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
     * 非请求上下文下使用的默认操作人。
     */
    private static final String DEFAULT_OPERATOR = "system";

    /**
     * 新增数据时填充创建字段。
     *
     * @param metaObject MyBatis-Plus 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        Date now = new Date();
        String username = getCurrentUsername();
        fillOperatorWhenBlank(metaObject, "createBy", username);
        fillOperatorWhenBlank(metaObject, "updateBy", username);
        this.strictInsertFill(metaObject, "createTime", Date.class, now);
        this.strictInsertFill(metaObject, "updateTime", Date.class, now);
    }

    /**
     * 修改数据时填充更新字段。
     *
     * @param metaObject MyBatis-Plus 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        Date now = new Date();
        String username = getCurrentUsername();
        fillOperatorWhenBlank(metaObject, "updateBy", username);
        this.strictUpdateFill(metaObject, "updateTime", Date.class, now);
    }

    /**
     * 当审计操作人为空时填充当前操作人，保留已有的非空操作人。
     *
     * @param metaObject MyBatis-Plus 元对象
     * @param fieldName  审计字段名称
     * @param username   当前操作人名称
     */
    private void fillOperatorWhenBlank(MetaObject metaObject, String fieldName, String username) {
        if (!metaObject.hasSetter(fieldName)) {
            return;
        }
        Object currentValue = metaObject.getValue(fieldName);
        if (currentValue == null || StringUtils.isEmpty(String.valueOf(currentValue).trim())) {
            metaObject.setValue(fieldName, username);
        }
    }

    /**
     * 获取当前操作人名称。
     *
     * @return 当前操作人名称，无登录上下文时返回系统默认操作人
     */
    private String getCurrentUsername() {
        String username = SecurityContextHolder.getUserName();
        if (StringUtils.isNotEmpty(username)) {
            return username;
        }
        return DEFAULT_OPERATOR;
    }
}

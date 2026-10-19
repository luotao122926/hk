package com.hk.common.core.excel.converter;

import com.hk.common.core.exception.ServiceException;
import org.springframework.beans.BeanUtils;

/**
 * Excel模型与持久化实体转换工具。
 *
 * <p>该工具只处理同名且类型兼容的属性复制。字段改名、枚举、外键或派生字段必须由具体Excel服务
 * 在转换方法中补充业务映射，不能依赖隐式类型转换。</p>
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public final class ExcelModelMapper {

    /**
     * 私有构造方法。
     */
    private ExcelModelMapper() {
    }

    /**
     * 将源对象复制为指定类型。
     *
     * @param source     源对象
     * @param targetType 目标类型
     * @param <T>        目标类型
     * @return 目标对象
     */
    public static <T> T map(Object source, Class<T> targetType) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetType.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (ReflectiveOperationException ex) {
            throw new ServiceException("Excel模型转换失败: " + targetType.getName());
        }
    }
}

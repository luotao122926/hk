package com.hk.common.core.common.service;

import com.hk.common.core.web.domain.AjaxResult;

import java.util.List;
import java.util.Map;

/**
 * 通用业务对象服务契约，由具体业务模块提供反射实现。
 *
 * @author hk
 * @date 2026-08-18 12:00:00
 */
public interface CommonService {

    /**
     * 根据 DTO 查询对象集合并转换为 VO 集合。
     *
     * @param objectClass DTO 类型
     * @param query       DTO 查询参数
     * @param <V>         VO 类型
     * @return VO 集合
     */
    <V> AjaxResult<List<V>> queryByDto(Class<?> objectClass, Object query);

    /**
     * 根据 Map 查询对象集合并转换为 VO 集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @param <V>         VO 类型
     * @return VO 集合
     */
    <V> AjaxResult<List<V>> queryByMap(Class<?> objectClass, Map<String, Object> query);

    /**
     * 根据 Map 查询原始对象集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return 原始对象 Map 集合
     */
    AjaxResult<List<Map<String, Object>>> queryMapRaw(Class<?> objectClass, Map<String, Object> query);

    /**
     * 根据主键查询对象并转换为 VO。
     *
     * @param objectClass DTO 或实体类型
     * @param id          主键
     * @param <V>         VO 类型
     * @return VO 对象
     */
    <V> AjaxResult<V> getById(Class<?> objectClass, Long id);

    /**
     * 根据 DTO 新增业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      新增 DTO
     * @param <T>         DTO 类型
     * @return 是否新增成功
     */
    <T> AjaxResult<Boolean> add(Class<T> objectClass, T object);

    /**
     * 根据 DTO 修改业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      修改 DTO
     * @param <T>         DTO 类型
     * @return 是否修改成功
     */
    <T> AjaxResult<Boolean> edit(Class<T> objectClass, T object);

    /**
     * 根据主键数组批量删除业务对象。
     *
     * @param objectClass DTO 或实体类型
     * @param ids         主键数组
     * @return 是否删除成功
     */
    AjaxResult<Boolean> remove(Class<?> objectClass, Long[] ids);
}

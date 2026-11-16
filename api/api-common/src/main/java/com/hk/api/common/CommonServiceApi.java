package com.hk.api.common;

import com.hk.common.core.web.domain.AjaxResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 业务模块通用对象操作 API。
 *
 * @author hk
 * @date 2026-08-26 16:54:00
 */
public interface CommonServiceApi {

    /**
     * 通过公共导入策略远程导入实体集合。
     *
     * @param businessType  导入业务类型
     * @param dataList      导入实体集合
     * @param updateSupport 是否支持更新
     * @param <T>           导入实体类型
     * @return 导入结果
     */
    @PostMapping(value = "/common/import/data/{businessType}", consumes = MediaType.APPLICATION_JSON_VALUE)
    <T> AjaxResult<?> importEntityData(
            @PathVariable String businessType,
            @RequestBody List<T> dataList,
            @RequestParam(value = "updateSupport", defaultValue = "false") boolean updateSupport);

    /**
     * 根据 DTO 查询对象集合并转换为 VO 集合。
     *
     * @param objectClass DTO 类型
     * @param query       DTO 查询参数
     * @return VO 集合
     */
    @PostMapping("/internal/common/query/dto")
    <V> AjaxResult<List<V>> queryByDto(@RequestParam("objectClass") Class<?> objectClass,
                                       @RequestBody Object query);

    /**
     * 根据 Map 查询对象集合并转换为 VO 集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return VO 集合
     */
    @PostMapping("/internal/common/query/map")
    <V> AjaxResult<List<V>> queryByMap(@RequestParam("objectClass") Class<?> objectClass,
                                       @RequestBody Map<String, Object> query);

    /**
     * 根据 Map 查询原始对象集合。
     *
     * @param objectClass DTO 或实体类型
     * @param query       Map 查询参数
     * @return 原始对象集合
     */
    @PostMapping("/internal/common/query/map/raw")
    AjaxResult<List<Map<String, Object>>> queryMapRaw(
            @RequestParam("objectClass") Class<?> objectClass,
            @RequestBody Map<String, Object> query);

    /**
     * 根据主键查询对象并转换为 VO。
     *
     * @param objectClass DTO 或实体类型
     * @param id          主键
     * @return VO 对象
     */
    @PostMapping("/internal/common/detail")
    <V> AjaxResult<V> getById(
            @RequestParam("objectClass") Class<?> objectClass,
            @RequestParam("id") Long id);

    /**
     * 根据 DTO 新增业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      新增 DTO
     * @return 是否新增成功
     */
    @PostMapping("/internal/common/add")
    <T> AjaxResult<Boolean> add(
            @RequestParam("objectClass") Class<T> objectClass,
            @RequestBody Object object);

    /**
     * 根据 DTO 修改业务对象。
     *
     * @param objectClass DTO 类型
     * @param object      修改 DTO
     * @return 是否修改成功
     */
    @PostMapping("/internal/common/edit")
    <T> AjaxResult<Boolean> edit(
            @RequestParam("objectClass") Class<T> objectClass,
            @RequestBody Object object);

    /**
     * 根据主键数组批量删除业务对象。
     *
     * @param objectClass DTO 或实体类型
     * @param ids         主键数组
     * @return 是否删除成功
     */
    @PostMapping("/internal/common/remove")
    AjaxResult<Boolean> remove(
            @RequestParam("objectClass") Class<?> objectClass,
            @RequestBody Long[] ids);
}

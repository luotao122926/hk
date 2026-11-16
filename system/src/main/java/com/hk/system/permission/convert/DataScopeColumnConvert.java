package com.hk.system.permission.convert;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.common.core.utils.SpringUtils;
import com.hk.system.permission.domain.DataScopeColumn;
import com.hk.system.permission.domain.dto.DataScopeColumnDTO;
import com.hk.system.permission.domain.vo.DataScopeColumnVO;
import org.mapstruct.Mapper;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * 页面字段条件保存与展示转换器，只保留实际使用的映射。
 *
 * @author hk
 * @date 2026-10-14 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DataScopeColumnConvert {

    /**
     * 将字段条件请求转换为持久化实体。
     *
     * @param request 字段条件保存请求
     * @return 字段条件实体
     */
    DataScopeColumn toEntity(DataScopeColumnDTO request);

    /**
     * 将字段条件转换为展示对象。
     *
     * @param entity 字段条件实体
     * @return 字段条件展示对象
     */
    DataScopeColumnVO toVo(DataScopeColumn entity);

    /**
     * 批量转换字段条件，复用单条展示映射。
     *
     * @param entities 字段条件实体集合
     * @return 字段条件展示集合
     */
    List<DataScopeColumnVO> toVoList(List<DataScopeColumn> entities);

    /**
     * 将条件值或展示标签序列化为数据库文本。
     *
     * @param values 条件值或展示标签集合
     * @return JSON 数组文本
     */
    default String stringListToJson(List<String> values) {
        return SpringUtils.getBean(ObjectMapper.class).writeValueAsString(values == null ? List.of() : values);
    }

    /**
     * 从数据库文本恢复条件值或展示标签。
     *
     * @param json JSON 数组文本
     * @return 非空字符串集合
     * @throws ServiceException JSON 内容不合法时抛出
     */
    default List<String> jsonToStringList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return SpringUtils.getBean(ObjectMapper.class).readValue(json, new TypeReference<List<String>>() {
            });
        } catch (RuntimeException ex) {
            throw new ServiceException("数据权限 JSON 格式错误");
        }
    }
}


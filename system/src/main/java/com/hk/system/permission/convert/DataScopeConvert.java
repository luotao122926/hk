package com.hk.system.permission.convert;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.common.core.utils.SpringUtils;
import com.hk.system.permission.domain.DataScope;
import com.hk.system.permission.domain.dto.DataScopeDTO;
import com.hk.system.permission.domain.vo.DataScopeVO;
import org.mapstruct.Mapper;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * 部门数据权限保存与展示转换器，只保留实际使用的映射。
 *
 * @author hk
 * @date 2026-10-14 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DataScopeConvert {

    /**
     * 将保存请求转换为持久化实体。
     *
     * @param request 数据权限保存请求
     * @return 数据权限实体
     */
    DataScope toEntity(DataScopeDTO request);

    /**
     * 将持久化规则转换为前端展示对象。
     *
     * @param entity 数据权限实体
     * @return 数据权限展示对象
     */
    DataScopeVO toVo(DataScope entity);

    /**
     * 将部门标识集合序列化为数据库文本。
     *
     * @param values 部门标识集合
     * @return JSON 数组文本
     */
    default String longListToJson(List<Long> values) {
        return SpringUtils.getBean(ObjectMapper.class).writeValueAsString(values == null ? List.of() : values);
    }

    /**
     * 从数据库文本恢复部门标识集合。
     *
     * @param json JSON 数组文本
     * @return 非空部门标识集合
     * @throws ServiceException JSON 内容不合法时抛出
     */
    default List<Long> jsonToLongList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return SpringUtils.getBean(ObjectMapper.class).readValue(json, new TypeReference<List<Long>>() {
            });
        } catch (RuntimeException ex) {
            throw new ServiceException("数据权限 JSON 格式错误");
        }
    }
}


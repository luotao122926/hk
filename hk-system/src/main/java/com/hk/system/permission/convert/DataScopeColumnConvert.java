package com.hk.system.permission.convert;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.common.core.utils.SpringUtils;
import com.hk.system.permission.domain.DataScopeColumn;
import com.hk.system.permission.domain.dto.DataScopeColumnDTO;
import com.hk.system.permission.domain.vo.DataScopeColumnVO;
import org.mapstruct.Mapper;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * 页面列条件实体、数据传输对象与视图对象转换器。
 *
 * @author hk
 * @date 2026-10-14 16:30:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DataScopeColumnConvert
        extends BaseConvert<DataScopeColumn, DataScopeColumnDTO, DataScopeColumnVO> {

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


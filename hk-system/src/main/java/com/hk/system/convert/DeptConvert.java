package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.dto.DeptDTO;
import com.hk.system.api.domain.vo.DeptVO;
import com.hk.system.domain.Dept;
import org.mapstruct.Mapper;

/**
 * 部门实体、数据传输对象和视图对象转换器。
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface DeptConvert extends BaseConvert<Dept, DeptDTO, DeptVO> {
}

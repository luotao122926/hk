package com.hk.system.organization.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.api.organization.domain.dto.DeptDTO;
import com.hk.system.api.organization.domain.vo.DeptVO;
import com.hk.system.organization.domain.Dept;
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

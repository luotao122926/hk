package com.hk.system.convert;

import com.hk.common.core.mapstruct.BaseConvert;
import com.hk.common.core.mapstruct.BaseMapperStruct;
import com.hk.system.api.domain.dto.LoginInfoDTO;
import com.hk.system.api.domain.vo.LoginInfoVO;
import com.hk.system.domain.LoginInfo;
import org.mapstruct.Mapper;

/**
 * 登录日志实体、数据传输对象和视图对象转换器。
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface LoginInfoConvert extends BaseConvert<LoginInfo, LoginInfoDTO, LoginInfoVO> {
}

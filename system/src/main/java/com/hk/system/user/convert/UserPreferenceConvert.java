package com.hk.system.user.convert;

import com.hk.common.core.utils.bean.BaseConvert;
import com.hk.common.core.utils.bean.BaseMapperStruct;
import com.hk.system.user.domain.UserPreference;
import com.hk.system.user.domain.dto.UserPreferenceDTO;
import com.hk.system.user.domain.vo.UserPreferenceVO;
import org.mapstruct.Mapper;

/**
 * 用户个性化配置模型转换器。
 *
 * @author hk
 * @date 2026-09-07 00:00:00
 */
@Mapper(config = BaseMapperStruct.class)
public interface UserPreferenceConvert
        extends BaseConvert<UserPreference, UserPreferenceDTO, UserPreferenceVO> {
}

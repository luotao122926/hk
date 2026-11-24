package com.hk.basicdata.calendar.domain.dto;

import com.hk.basicdata.calendar.enums.CalendarObjectType;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

/**
 * 日历生成过程中的对象及带日期条件的异常时间段，不参与数据库持久化。
 *
 * @author hk
 * @date 2026-11-23 15:00:00
 */
@Getter
@Setter
public class CalendarGenerationDTO {

    /**
     * 对象标识。
     */
    private Long objectId;

    /**
     * 对象编码。
     */
    private String objectCode;

    /**
     * 对象名称。
     */
    private String objectName;

    /**
     * 对象类型。
     */
    private CalendarObjectType objectType;

    /**
     * 资源所属池标识，未绑定时为空。
     */
    private Long poolId;

    /**
     * 对象专属异常规则，保留异常时间段与日期条件的对应关系。
     */
    private List<ExceptionCalendarDTO> exceptionRules = new ArrayList<>();
}

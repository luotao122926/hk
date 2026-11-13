package com.hk.system.api.common.feign;

import com.hk.api.common.CommonServiceApi;
import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.LabelValue;
import com.hk.common.core.web.domain.AjaxResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 系统通用对象查询 Feign 契约。
 *
 * @author hk
 * @date 2026-08-18 10:00:00
 */
@FeignClient(contextId = "commonFeign", value = ServiceNameConstants.SYSTEM_SERVICE)
public interface CommonFeign extends CommonServiceApi {

    /**
     * 查询指定字典类型的启用下拉选项。
     *
     * @param dictType 字典类型编码
     * @return 字典下拉选项
     */
    @GetMapping("/dict/data/options/{dictType}")
    AjaxResult<List<LabelValue<String>>> listDictDataOptions(@PathVariable String dictType);
}

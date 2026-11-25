package com.hk.basicdata.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 按组织编码批量读取公司快照的远程请求。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Getter
@Setter
public class OrganizationQueryApiDTO extends BaseDTO {

    /**
     * 生产组织编码集合，每批最多500项，空集合不查询全量数据。
     */
    @NotEmpty(message = "公司编码集合不能为空")
    @Size(max = 500, message = "每批最多查询500个公司编码")
    private List<@NotBlank @Size(max = 20) String> orgCodes;
}

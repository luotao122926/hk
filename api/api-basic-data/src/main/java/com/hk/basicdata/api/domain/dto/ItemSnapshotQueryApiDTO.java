package com.hk.basicdata.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 按物料编码批量读取路线关联快照的远程请求。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Getter
@Setter
public class ItemSnapshotQueryApiDTO extends BaseDTO {

    /**
     * 物料编码集合，每批最多500项，空集合不查询全量。
     */
    @NotEmpty(message = "物料编码集合不能为空")
    @Size(max = 500, message = "每批最多查询500个物料编码")
    private List<@NotBlank @Size(max = 20) String> itemCodes;
}

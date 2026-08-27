package com.hk.integration.model.response;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口分页访问结果。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
@Data
public class IntegrationPageResult<T> {
    /**
     * 当前页数据列表。
     */
    private List<T> records = new ArrayList<>();

    /**
     * 当前页码。
     */
    private Integer pageNo;

    /**
     * 每页数量。
     */
    private Integer pageSize;

    /**
     * 总数量。
     */
    private Long total;

    /**
     * 是否存在下一页。
     */
    private Boolean hasNext = false;

    /**
     * 下一页游标。
     */
    private String nextCursor;

}

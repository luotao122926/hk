package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 算法执行提交请求。
 *
 * @param <P> 调用方提交的业务参数类型
 * @author hk
 * @date 2026-07-28 15:52:43
 */
@Getter
@Setter
public class AlgorithmSubmitRequest<P> {

    /**
     * 业务类型。
     */
    @NotNull(message = "业务类型不能为空")
    private AlgorithmBusinessType businessType;

    /**
     * 用于组装算法输入文件的业务请求数据。
     */
    @Valid
    @NotNull(message = "算法业务数据不能为空")
    private P businessData;
}

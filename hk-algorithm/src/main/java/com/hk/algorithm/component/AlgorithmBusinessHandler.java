package com.hk.algorithm.component;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;

/**
 * 按业务类型注册的算法能力基础接口。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmBusinessHandler {

    /**
     * 获取当前处理器支持的业务类型。
     *
     * @return 算法业务类型
     */
    AlgorithmBusinessType getBusinessType();
}

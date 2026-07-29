package com.hk.algorithm.extension;

import com.hk.algorithm.domain.model.AlgorithmInputBase;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;

/**
 * 算法输入数据组装扩展点。
 *
 * @param <P> 业务请求数据类型
 * @param <I> 专用算法输入模型类型
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public interface AlgorithmDataAssembler<P, I extends AlgorithmInputBase> {

    /**
     * 组装算法输入数据。
     *
     * @param context 算法输入数据组装上下文
     * @return 继承算法输入基础模型的专用输入对象
     */
    I assemble(AlgorithmAssemblyContext<P> context);
}

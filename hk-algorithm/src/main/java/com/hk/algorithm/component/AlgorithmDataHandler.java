package com.hk.algorithm.component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;
import com.hk.algorithm.domain.model.AlgorithmFileContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;

/**
 * 单个业务类型的算法输入组装和输出业务处理能力。
 *
 * @param <P> 业务请求数据类型
 * @author hk
 * @date 2026-07-29 20:10:00
 */
public interface AlgorithmDataHandler<P> extends AlgorithmBusinessComponent {

    /**
     * 获取业务请求数据的反序列化类型。
     *
     * @return 业务请求数据类型引用
     */
    TypeReference<P> getRequestType();

    /**
     * 根据业务请求生成当前算法需要的本地输入文件。
     *
     * @param context 已完成类型绑定和校验的输入组装上下文
     * @throws Exception 输入数据查询、组装或文件生成失败时抛出
     */
    void prepareInput(AlgorithmAssemblyContext<P> context) throws Exception;

    /**
     * 解析当前算法的本地输出文件并完成业务数据处理。
     *
     * @param context 算法输出文件上下文
     * @return 算法输出业务处理结果
     * @throws Exception 输出解析或业务数据处理失败时抛出
     */
    AlgorithmParseResult processOutput(AlgorithmFileContext context) throws Exception;
}

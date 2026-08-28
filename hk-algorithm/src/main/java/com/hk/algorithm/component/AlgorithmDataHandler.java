package com.hk.algorithm.component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;

/**
 * 单个业务类型和输入类型对应的算法输入组装及结果处理能力。
 *
 * @param <P> 业务输入数据类型
 * @author hk
 * @date 2026-08-28 10:00:00
 */
public interface AlgorithmDataHandler<P> extends AlgorithmBusinessHandler {

    /**
     * 获取当前处理器支持的算法输入类型。
     *
     * @return 算法输入类型
     */
    AlgorithmInputType getInputType();

    /**
     * 获取业务输入数据的反序列化类型。
     *
     * @return 业务输入数据类型引用
     */
    TypeReference<P> getRequestType();

    /**
     * 根据业务输入生成当前算法需要的本地输入文件。
     *
     * @param context 已完成类型绑定和校验的输入组装上下文
     * @throws Exception 输入数据组装或文件生成失败时抛出
     */
    void prepareInput(AlgorithmDataContext<P> context) throws Exception;

    /**
     * 解析当前算法的本地输出文件并完成业务数据处理。
     *
     * @param context 算法输出文件上下文
     * @return 算法输出业务处理结果
     * @throws Exception 输出解析或业务数据处理失败时抛出
     */
    AlgorithmParseResult processOutput(AlgorithmDataContext<?> context) throws Exception;
}

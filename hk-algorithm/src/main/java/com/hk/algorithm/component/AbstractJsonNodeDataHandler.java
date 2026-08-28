package com.hk.algorithm.component;

import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmDataContext;
import com.hk.common.core.exception.ServiceException;

/**
 * JSON算法输入公共处理模板，统一校验输入后交由具体业务生成算法文件。
 *
 * @param <P> JSON业务输入类型
 * @author hk
 * @date 2026-08-28 10:00:00
 */
public abstract class AbstractJsonNodeDataHandler<P> implements AlgorithmDataHandler<P> {

    /**
     * 固定返回JSON输入类型。
     *
     * @return JSON输入类型
     */
    @Override
    public final AlgorithmInputType getInputType() {
        return AlgorithmInputType.JSON;
    }

    /**
     * 校验JSON业务输入并调用具体业务输入组装逻辑。
     *
     * @param context 已完成类型绑定和校验的输入组装上下文
     * @throws Exception 业务输入组装失败时抛出
     */
    @Override
    public final void prepareInput(AlgorithmDataContext<P> context) throws Exception {
        if (context == null || context.getBusinessData() == null) {
            throw new ServiceException("算法JSON输入数据不能为空");
        }
        prepareJsonInput(context);
    }

    /**
     * 根据具体业务JSON数据生成算法输入文件。
     *
     * @param context 算法输入组装上下文
     * @throws Exception 业务输入组装失败时抛出
     */
    protected abstract void prepareJsonInput(AlgorithmDataContext<P> context) throws Exception;
}

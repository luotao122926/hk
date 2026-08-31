package com.hk.algorithm.component;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmDataContext;

/**
 * JSON算法输入公共处理模板，统一校验输入后交由具体业务生成算法文件。
 *
 * @param <P> JSON业务输入类型
 * @author hk
 * @date 2026-08-28 10:00:00
 */
public abstract class AbstractJsonNodeDataHandler<P> extends AbstractAlgorithmHandler
        implements AlgorithmDataHandler<P> {

    /**
     * 创建指定业务类型的JSON算法数据处理器。
     *
     * @param businessType 算法业务类型
     */
    protected AbstractJsonNodeDataHandler(AlgorithmBusinessType businessType) {
        super(businessType);
    }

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
        requireBusinessData(context);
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

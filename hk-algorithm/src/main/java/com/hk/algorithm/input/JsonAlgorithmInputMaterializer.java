package com.hk.algorithm.input;

import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.extension.AlgorithmBusinessExtension;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

/**
 * JSON算法输入物化策略。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Component
public class JsonAlgorithmInputMaterializer implements AlgorithmInputMaterializer {

    @Override
    public AlgorithmInputType getInputType() {
        return AlgorithmInputType.JSON;
    }

    @Override
    public void materialize(AlgorithmExecutionContext context,
                            AlgorithmBusinessExtension extension) throws Exception {
        if (context.getBusinessData() == null || context.getBusinessData().isNull()) {
            throw new ServiceException("算法JSON输入不能为空");
        }
        extension.prepareInput(context);
    }
}

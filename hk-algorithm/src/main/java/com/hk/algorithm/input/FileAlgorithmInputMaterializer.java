package com.hk.algorithm.input;

import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.extension.AlgorithmBusinessExtension;
import com.hk.algorithm.service.AlgorithmStorageService;
import org.springframework.stereotype.Component;

/**
 * 文件算法输入物化策略。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Component
public class FileAlgorithmInputMaterializer implements AlgorithmInputMaterializer {

    private final AlgorithmStorageService storageService;

    /**
     * 创建文件算法输入物化策略。
     *
     * @param storageService 算法文件存储服务
     */
    public FileAlgorithmInputMaterializer(AlgorithmStorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public AlgorithmInputType getInputType() {
        return AlgorithmInputType.FILE;
    }

    @Override
    public void materialize(AlgorithmExecutionContext context,
                            AlgorithmBusinessExtension extension) throws Exception {
        context.setInputFile(storageService.downloadSubmittedFile(context));
        extension.prepareInput(context);
    }
}

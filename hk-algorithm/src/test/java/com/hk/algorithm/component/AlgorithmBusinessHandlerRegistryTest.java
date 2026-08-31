package com.hk.algorithm.component;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * 算法业务处理器注册中心测试。
 *
 * @author hk
 * @date 2026-08-28 10:30:00
 */
class AlgorithmBusinessHandlerRegistryTest {

    /**
     * 验证同一业务类型可以分别注册JSON和文件数据处理器。
     */
    @Test
    void shouldResolveDataHandlerByBusinessAndInputType() {
        AlgorithmDataHandler<?> jsonHandler = dataHandler(AlgorithmInputType.JSON);
        AlgorithmDataHandler<?> fileHandler = dataHandler(AlgorithmInputType.FILE);
        AlgorithmFileHandler algorithmFileHandler = component(AlgorithmFileHandler.class);
        AlgorithmMessageHandler messageHandler = component(AlgorithmMessageHandler.class);
        AlgorithmProcessHandler processHandler = component(AlgorithmProcessHandler.class);
        AlgorithmBusinessHandlerRegistry registry = new AlgorithmBusinessHandlerRegistry(
                List.of((AlgorithmBusinessHandler) jsonHandler,
                        (AlgorithmBusinessHandler) fileHandler,
                        algorithmFileHandler, messageHandler, processHandler));

        assertSame(jsonHandler, registry.getRequiredDataHandler(
                AlgorithmBusinessType.AP, AlgorithmInputType.JSON));
        assertSame(fileHandler, registry.getRequiredDataHandler(
                AlgorithmBusinessType.AP, AlgorithmInputType.FILE));
    }

    /**
     * 验证同一个业务处理器可以同时注册多种算法能力。
     */
    @Test
    void shouldRegisterMultipleCapabilitiesFromOneHandler() {
        AlgorithmDataHandler<?> combined = mock(AlgorithmDataHandler.class,
                withSettings().extraInterfaces(
                        AlgorithmFileHandler.class,
                        AlgorithmMessageHandler.class,
                        AlgorithmProcessHandler.class));
        when(combined.getBusinessType()).thenReturn(AlgorithmBusinessType.AP);
        when(combined.getInputType()).thenReturn(AlgorithmInputType.JSON);
        AlgorithmDataHandler<?> fileHandler = dataHandler(AlgorithmInputType.FILE);
        AlgorithmBusinessHandlerRegistry registry = new AlgorithmBusinessHandlerRegistry(
                List.of((AlgorithmBusinessHandler) combined,
                        (AlgorithmBusinessHandler) fileHandler));

        AlgorithmBusinessHandlers handlers = registry.getRequired(AlgorithmBusinessType.AP);
        assertSame(combined, handlers.dataHandlers().get(AlgorithmInputType.JSON));
        assertSame(combined, handlers.fileHandler());
        assertSame(combined, handlers.messageHandler());
        assertSame(combined, handlers.processHandler());
    }

    /**
     * 创建指定输入类型的算法数据处理器测试对象。
     *
     * @param inputType 算法输入类型
     * @return 算法数据处理器测试对象
     */
    private AlgorithmDataHandler<?> dataHandler(AlgorithmInputType inputType) {
        AlgorithmDataHandler<?> handler = mock(AlgorithmDataHandler.class);
        when(handler.getBusinessType()).thenReturn(AlgorithmBusinessType.AP);
        when(handler.getInputType()).thenReturn(inputType);
        return handler;
    }

    /**
     * 创建指定类型的算法业务处理器测试对象。
     *
     * @param type 处理器接口类型
     * @param <T>  处理器接口泛型
     * @return 算法业务处理器测试对象
     */
    private <T extends AlgorithmBusinessHandler> T component(Class<T> type) {
        T component = mock(type);
        when(component.getBusinessType()).thenReturn(AlgorithmBusinessType.AP);
        return component;
    }

}

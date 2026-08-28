package com.hk.algorithm.component;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
        AlgorithmBusinessHandlerRegistry registry = new AlgorithmBusinessHandlerRegistry(
                List.of(jsonHandler, fileHandler),
                List.of(component(AlgorithmFileHandler.class)),
                List.of(component(AlgorithmMessageHandler.class)),
                List.of(component(AlgorithmProcessHandler.class)));

        assertSame(jsonHandler, registry.getRequiredDataHandler(
                AlgorithmBusinessType.AP, AlgorithmInputType.JSON));
        assertSame(fileHandler, registry.getRequiredDataHandler(
                AlgorithmBusinessType.AP, AlgorithmInputType.FILE));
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

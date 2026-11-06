package com.hk.workflow.core.spi;

import java.util.Set;

/**
 * 业务工作流扩展标记接口。
 *
 * @author hk
 */
public interface WorkflowExtensionHandler {

    /**
     * 返回处理器支持的业务类型；通用处理器只返回星号。
     *
     * @return 业务类型集合
     */
    Set<String> businessTypes();

    /**
     * 返回稳定执行顺序。
     *
     * @return 顺序，取值范围为零到九百九十九
     */
    default int order() {
        return 100;
    }
}

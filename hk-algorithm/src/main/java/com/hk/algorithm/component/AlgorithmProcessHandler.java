package com.hk.algorithm.component;

import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;

/**
 * 单个业务类型的算法进程命令和环境参数构建能力。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
public interface AlgorithmProcessHandler extends AlgorithmBusinessComponent {

    /**
     * 构建当前业务算法的结构化进程启动说明。
     *
     * @param context 算法进程构建上下文
     * @return 结构化进程启动说明
     * @throws Exception 命令或环境参数构建失败时抛出
     */
    AlgorithmProcessSpec buildProcess(AlgorithmProcessContext context) throws Exception;
}

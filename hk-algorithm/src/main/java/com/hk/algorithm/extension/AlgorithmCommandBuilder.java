package com.hk.algorithm.extension;

import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;

/**
 * 算法进程命令构建扩展点。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public interface AlgorithmCommandBuilder {

    /**
     * 根据当前业务算法协议生成结构化进程参数。
     *
     * @param context 算法进程命令构建上下文
     * @return 算法进程结构化启动说明
     */
    AlgorithmProcessSpec build(AlgorithmProcessContext context);
}

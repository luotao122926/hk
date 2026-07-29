package com.hk.algorithm.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 算法进程结构化启动说明。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
 */
@Getter
@RequiredArgsConstructor
public class AlgorithmProcessSpec {

    /**
     * 传递给进程构建器的完整参数列表。
     */
    private final List<String> command;

    /**
     * 本次算法进程需要追加的环境变量。
     */
    private final Map<String, String> environment;
}

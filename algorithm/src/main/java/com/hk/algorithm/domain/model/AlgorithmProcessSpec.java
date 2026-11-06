package com.hk.algorithm.domain.model;

import java.util.List;
import java.util.Map;

/**
 * 算法进程结构化启动说明。
 *
 * @param command     传递给进程构建器的完整参数列表。
 * @param environment 本次算法进程需要追加的环境变量。
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public record AlgorithmProcessSpec(List<String> command, Map<String, String> environment) {

}

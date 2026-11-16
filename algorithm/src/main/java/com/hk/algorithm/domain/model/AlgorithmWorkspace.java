package com.hk.algorithm.domain.model;

import java.nio.file.Path;

/**
 * 算法单次执行使用的本地工作空间。
 *
 * @param workDirectory   算法执行根目录
 * @param inputDirectory  算法输入目录
 * @param outputDirectory 算法输出目录
 * @param statusPath      算法状态文件路径
 * @param logPath         算法运行日志路径
 * @author hk
 * @date 2026-09-01 10:00:00
 */
public record AlgorithmWorkspace(Path workDirectory,
                                 Path inputDirectory,
                                 Path outputDirectory,
                                 Path statusPath,
                                 Path logPath) {
}

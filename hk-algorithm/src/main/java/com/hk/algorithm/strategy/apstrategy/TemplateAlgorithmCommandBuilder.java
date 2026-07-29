package com.hk.algorithm.strategy.apstrategy;

import com.hk.algorithm.domain.model.AlgorithmProcessContext;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;
import com.hk.algorithm.extension.AlgorithmCommandBuilder;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * AP 算法命令模板构建器，仅负责 AP 业务算法的参数协议。
 *
 * @author hk
 * @date 2026-07-29 14:50:00
 */
@Component
public class TemplateAlgorithmCommandBuilder implements AlgorithmCommandBuilder {

    /**
     * 根据当前操作系统和 AP 算法参数协议生成进程参数列表。
     *
     * @param context 算法进程命令构建上下文
     * @return 算法进程结构化启动说明
     */
    @Override
    public AlgorithmProcessSpec build(AlgorithmProcessContext context) {
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        List<String> template = windows
                ? context.getDefinition().getWindowsCommand()
                : context.getDefinition().getLinuxCommand();
        if (template == null || template.isEmpty()) {
            throw new ServiceException("当前操作系统未配置算法命令: "
                    + context.getExecution().getAlgorithmCode());
        }
        Map<String, String> variables = createVariables(context);
        List<String> command = new ArrayList<>(template.size());
        for (String argument : template) {
            String resolved = argument;
            for (Map.Entry<String, String> variable : variables.entrySet()) {
                resolved = resolved.replace(variable.getKey(), variable.getValue());
            }
            command.add(resolved);
        }
        return new AlgorithmProcessSpec(command, Map.of());
    }

    /**
     * 创建 AP 业务算法命令模板可以使用的变量集合。
     *
     * @param context 算法进程命令构建上下文
     * @return AP 算法命令模板变量
     */
    private Map<String, String> createVariables(AlgorithmProcessContext context) {
        Map<String, String> variables = new LinkedHashMap<>();
        variables.put("{inputDir}", context.getInputDirectory().toString());
        variables.put("{outputDir}", context.getOutputDirectory().toString());
        variables.put("{status}", context.getStatusPath().toString());
        variables.put("{log}", context.getLogPath().toString());
        variables.put("{executionId}", String.valueOf(context.getExecution().getExecutionId()));
        return variables;
    }
}

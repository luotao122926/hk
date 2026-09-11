package com.hk.common.core.excel.importer.strategy;

import com.hk.common.core.excel.ExcelStrategy;
import com.hk.common.core.excel.importer.model.ImportResult;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 公共数据导入策略。
 *
 * @param <T> Excel导入模型类型
 * @author hk
 * @date 2026-08-26 16:44:59
 */
public interface ImportStrategy<T> extends ExcelStrategy {

    /**
     * 获取Excel导入模型类型。
     *
     * @return Excel导入模型类型
     */
    Class<T> getEntityClass();

    /**
     * 从文件解析并导入数据。
     *
     * @param file          导入文件
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     * @throws IOException 文件读取失败时抛出
     */
    ImportResult importData(MultipartFile file, boolean updateSupport, String operName) throws IOException;

    /**
     * 直接导入已经转换为Excel模型的集合。
     *
     * @param dataList      Excel模型集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     */
    ImportResult importData(List<T> dataList, boolean updateSupport, String operName);

    /**
     * 下载导入模板。
     *
     * @param response 响应
     * @throws IOException 模板写入失败时抛出
     */
    void importTemplate(HttpServletResponse response) throws IOException;
}

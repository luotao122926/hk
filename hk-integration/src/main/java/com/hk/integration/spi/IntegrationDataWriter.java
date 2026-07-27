package com.hk.integration.spi;

import com.hk.integration.model.IntegrationHandleResult;

import java.util.List;

/**
 * 第三方接口数据写入器。
 *
 * @param <T> 系统内部数据类型
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationDataWriter<T> {
    /**
     * 获取第三方系统编码。
     *
     * @return 第三方系统编码
     */
    String getChannelCode();

    /**
     * 获取第三方接口编码。
     *
     * @return 第三方接口编码
     */
    String getApiCode();

    /**
     * 写入转换后的第三方接口数据。
     *
     * @param dataList 转换后的数据列表
     * @return 写入结果
     */
    IntegrationHandleResult write(List<T> dataList);
}

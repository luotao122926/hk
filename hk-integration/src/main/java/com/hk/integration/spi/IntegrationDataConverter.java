package com.hk.integration.spi;

import java.util.List;

/**
 * 第三方接口数据转换器。
 *
 * @param <S> 第三方原始数据类型
 * @param <T> 系统内部数据类型
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationDataConverter<S, T> {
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
     * 转换单条第三方数据。
     *
     * @param source 第三方原始数据
     * @return 系统内部数据
     */
    T convert(S source);

    /**
     * 转换第三方数据列表。
     *
     * @param sourceList 第三方原始数据列表
     * @return 系统内部数据列表
     */
    List<T> convertList(List<S> sourceList);
}

package com.hk.integration.core;

import com.hk.common.core.web.domain.BaseEntity;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.staging.IntegrationStagingPayload;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 第三方接口数据转换、中间表落地和业务写入处理器。
 *
 * @param <T> 中间表数据类型
 * @author hk
 * @date 2026-08-04 17:30:00
 */
public abstract class AbstractIntegrationDataHandler<T extends BaseEntity> {

    /**
     * 将本次接口数据转换为中间表数据。
     *
     * @param payload 中间表处理载荷
     * @return 转换后的中间表数据
     */
    public abstract List<T> convert(IntegrationStagingPayload payload);

    /**
     * 删除当前接口中间表历史数据。
     *
     * @param payload 中间表处理载荷
     */
    protected abstract void deleteHistory(IntegrationStagingPayload payload);

    /**
     * 批量保存当前接口中间表数据。
     *
     * @param dataList 中间表数据
     */
    protected abstract void saveBatch(List<T> dataList);

    /**
     * 通过业务 Feign API 写入中间表数据。
     *
     * @param dataList 中间表数据
     * @return 业务写入结果
     */
    public abstract IntegrationHandleResult write(List<T> dataList);

    /**
     * 删除历史数据并保存本次全部中间表数据。
     *
     * @param payload  中间表处理载荷
     * @param dataList 转换后的中间表数据
     * @return 中间表保存结果
     */
    @Transactional(rollbackFor = Exception.class)
    public IntegrationHandleResult replace(
            IntegrationStagingPayload payload,
            List<T> dataList) {
        List<T> safeDataList = dataList == null ? Collections.emptyList() : dataList;
        deleteHistory(payload);
        if (!safeDataList.isEmpty()) {
            saveBatch(safeDataList);
        }
        IntegrationHandleResult result = new IntegrationHandleResult();
        result.setRequestCount(safeDataList.size());
        result.setMessage(safeDataList.isEmpty() ? "本次没有中间表数据" : "中间表数据保存成功");
        return result;
    }
}

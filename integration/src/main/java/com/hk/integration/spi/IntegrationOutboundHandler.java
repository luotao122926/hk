package com.hk.integration.spi;

import com.hk.integration.core.AbstractIntegrationDataHandler;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.model.context.IntegrationOutboundContext;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPageResult;

import java.util.List;

/**
 * 当前服务访问第三方处理器，统一支持拉取和推送操作。
 *
 * @author hk
 * @date 2026-08-04 17:30:00
 */
public interface IntegrationOutboundHandler {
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
     * 获取访问第三方接口的操作类型。
     *
     * @return 操作类型
     */
    IntegrationOperationType getOperationType();

    /**
     * 获取当前接口的数据落地处理器。
     *
     * @return 独立注册为 Spring Bean 的数据落地处理器，不需要中间表处理时返回空
     */
    default AbstractIntegrationDataHandler<?> getDataHandler() {
        return null;
    }

    /**
     * 主动拉取第三方接口数据。
     *
     * @param context 主动访问上下文
     * @return 分页访问结果
     */
    default IntegrationPageResult<?> pull(IntegrationOutboundContext context) {
        throw new UnsupportedOperationException("当前处理器不支持主动拉取");
    }

    /**
     * 根据首次请求结果计算分批请求总次数。
     *
     * <p>具体第三方接口可以覆盖该方法实现专有总次数解析规则。</p>
     *
     * @param context     主动访问上下文
     * @param firstResult 首次请求结果
     * @return 分批请求总次数，返回负数表示继续依据是否存在下一批判断
     */
    default int resolveTotalBatchCount(
            IntegrationOutboundContext context,
            IntegrationPageResult<?> firstResult) {
        Integer batchSize = context.getRequest() == null ? null : context.getRequest().getPageSize();
        if (firstResult != null && firstResult.getTotal() != null && batchSize != null && batchSize > 0) {
            long total = firstResult.getTotal();
            long batchCount = total / batchSize + (total % batchSize == 0 ? 0 : 1);
            return Math.toIntExact(batchCount);
        }
        return firstResult != null && Boolean.TRUE.equals(firstResult.getHasNext()) ? -1 : 1;
    }

    /**
     * 获取待推送数据总数量。
     *
     * @param context 推送执行上下文
     * @return 待推送数据总数量
     */
    default long countPushData(IntegrationOutboundContext context) {
        throw new UnsupportedOperationException("当前处理器不支持主动推送");
    }

    /**
     * 分批查询待推送数据。
     *
     * @param context   推送执行上下文
     * @param batchNo   批次序号
     * @param batchSize 单批数据数量
     * @return 当前批次待推送数据
     */
    default List<?> loadPushData(IntegrationOutboundContext context, int batchNo, int batchSize) {
        throw new UnsupportedOperationException("当前处理器不支持主动推送");
    }

    /**
     * 查询不分批推送的全部数据。
     *
     * @param context 推送执行上下文
     * @return 全部待推送数据
     */
    default List<?> loadAllPushData(IntegrationOutboundContext context) {
        throw new UnsupportedOperationException("当前处理器不支持主动推送");
    }

    /**
     * 单次向第三方接口推送当前批次数据。
     *
     * @param context 已组装请求参数的推送执行上下文
     * @return 单次推送结果
     */
    default IntegrationHandleResult push(IntegrationOutboundContext context) {
        throw new UnsupportedOperationException("当前处理器不支持主动推送");
    }
}

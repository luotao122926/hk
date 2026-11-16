package com.hk.mps.execution.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.api.BasicDataFeign;
import com.hk.basicdata.api.domain.dto.SalesOrderQueryApiDTO;
import com.hk.basicdata.api.domain.vo.SalesOrderApiVO;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.CollectionUtils;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.mps.api.domain.dto.OrderExecutionCreateApiDTO;
import com.hk.mps.execution.convert.OrderExecutionConvert;
import com.hk.mps.execution.domain.OrderExecution;
import com.hk.mps.execution.domain.dto.OrderExecutionDTO;
import com.hk.mps.execution.domain.vo.OrderExecutionVO;
import com.hk.mps.execution.enums.OrderExecutionStatus;
import com.hk.mps.execution.enums.OrderExecutionDataSource;
import com.hk.mps.execution.mapper.OrderExecutionMapper;
import com.hk.mps.execution.service.IOrderExecutionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单行执行服务，维护业务关联、唯一当前态和执行事实。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Service
public class OrderExecutionServiceImpl extends BaseServiceImpl<OrderExecutionMapper, OrderExecution, OrderExecutionVO>
        implements IOrderExecutionService {

    @Resource
    private OrderExecutionConvert convert;

    @Resource
    private BasicDataFeign basicDataService;

    /**
     * 查询当前页面数据权限范围内的记录。
     *
     * @param query 查询条件
     * @return 执行记录
     */
    @Override
    public List<OrderExecutionVO> selectOrderExecutionList(OrderExecutionDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectOrderExecutionList", () -> baseMapper.selectOrderExecutionList(query));
    }

    /**
     * 保存单个执行当前态并禁止重复引用同一订单行。
     *
     * @param dto 执行数据
     * @param update 是否修改
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateOrderExecution(OrderExecutionDTO dto, boolean update) {
        OrderExecution original = update ? requireAccessible(dto.getId()) : null;
        OrderExecution entity = convert.toEntity(dto);
        if (!update) {
            entity.setId(null);
        }
        SalesOrderQueryApiDTO query = new SalesOrderQueryApiDTO();
        query.setIds(List.of(Objects.requireNonNull(entity.getOrderLineId(), "客户订单行不能为空")));
        var response = basicDataService.selectSalesOrderList(query);
        if (response == null || response.getCode() != 200 || response.getData() == null) {
            throw new ServiceException("获取订单行关联失败，请稍后重试");
        }
        SalesOrderApiVO source = response.getData().stream()
                .filter(row -> entity.getOrderLineId().equals(row.getId())).findFirst().orElse(null);
        prepareExecution(entity, original, source);
        if (count(Wrappers.<OrderExecution>lambdaQuery()
                .eq(OrderExecution::getOrderLineId, entity.getOrderLineId())
                .ne(update, OrderExecution::getId, entity.getId())) > 0) {
            throw new ServiceException("该订单行已有执行记录，请编辑现有记录");
        }
        if (update) {
            entity.setUpdateBy(SecurityUtils.getUsername());
            entity.setUpdateTime(new Date());
            return baseMapper.batchUpdate(List.of(entity)) > 0;
        }
        entity.setCreateBy(SecurityUtils.getUsername());
        entity.setCreateTime(new Date());
        return save(entity);
    }

    /**
     * 预加载来源及已有当前态，完成整批校验后使用公共多值写入并统一回滚。
     *
     * @param rows 执行事实集合
     * @return 新增记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public StringBuilder insertOrUpdateOrderExecutionBatch(List<OrderExecutionCreateApiDTO> rows) {
        StringBuilder error = new StringBuilder();
        if (rows == null || rows.isEmpty()) {
            error.append("批量新增数据不能为空");
            return error;
        }
        var orderLineCodeList = new HashSet<String>();
        List<OrderExecution> entities = new ArrayList<>(rows.size());
        for (int index = 0; index < rows.size(); index++) {
            OrderExecutionCreateApiDTO row = rows.get(index);
            if (row == null) {
                error.append("第").append(index + 1).append("条执行数据不能为空；\n");
                continue;
            }
            var violations = validator.validate(row);
            if (!violations.isEmpty()) {
                error.append("第").append(index + 1).append("条：").append(violations.iterator().next().getMessage()).append("；\n");
            }
            if (!orderLineCodeList.add(row.getOrderLineCode())) {
                error.append("第").append(index + 1).append("条：批内重复引用同一订单行；\n");
            }
            if (row.getActualStartDate() != null && row.getActualFinishDate() != null
                    && row.getActualFinishDate().before(row.getActualStartDate())) {
                error.append("第").append(index + 1).append("条：实际完工日期不能早于实际开工日期；\n");
            }
            entities.add(convert.fromCreateDTO(row));
        }
        if (!error.isEmpty()) {
            return error;
        }
        List<SalesOrderApiVO> sources = BatchQueryUtils.query(orderLineCodeList, batch -> {
            SalesOrderQueryApiDTO query = new SalesOrderQueryApiDTO();
            query.setOrderCodeList(batch);
            var response = basicDataService.selectSalesOrderList(query);
            if (response == null || response.getCode() != 200 || response.getData() == null) {
                throw new ServiceException("获取订单行关联失败，请稍后重试");
            }
            return response.getData();
        });
        Map<Long, SalesOrderApiVO> sourceMap = new LinkedHashMap<>();
        for (SalesOrderApiVO source : sources) {
            sourceMap.put(source.getId(), source);
        }
        var existingMap = BatchQueryUtils.query(orderLineCodeList, batch -> baseMapper.selectList(
                Wrappers.<OrderExecution>lambdaQuery().in(OrderExecution::getOrderLineNo, batch)))
                .stream().collect(Collectors.toMap(OrderExecution::getOrderLineNo, entity -> entity));
        List<OrderExecution> insertList = new ArrayList<>();
        List<OrderExecution> updateList = new ArrayList<>();
        for (OrderExecution entity : entities) {
            if (existingMap.containsKey(entity.getOrderLineNo())) {
                updateList.add(entity);
                prepareExecution(entity, existingMap.get(entity.getOrderLineNo()), sourceMap.get(entity.getOrderLineId()));
            } else {
                insertList.add(entity);
                prepareExecution(entity, null, sourceMap.get(entity.getOrderLineId()));
            }
        }
        if (CollectionUtils.isNotEmpty(insertList)) {
            baseMapper.batchInsert(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            baseMapper.batchUpdate(updateList);
        }
        return error;
    }

    /**
     * 校验可访问性后删除执行记录。
     *
     * @param id 执行标识
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrderExecution(Long id) {
        requireAccessible(id);
        return removeById(id);
    }

    /**
     * 读取权限范围内的原记录，拒绝越权修改或删除。
     *
     * @param id 执行标识
     * @return 原始实体
     */
    private OrderExecution requireAccessible(Long id) {
        if (id == null) {
            throw new ServiceException("执行记录不存在或无权操作");
        }
        OrderExecutionDTO query = new OrderExecutionDTO();
        query.setId(id);
        var rows = selectOrderExecutionList(query);
        if (rows.isEmpty()) {
            throw new ServiceException("执行记录不存在或无权操作");
        }
        return convert.toEntityFromVo(rows.get(0));
    }

    /**
     * 回填来源快照并统一执行事实校验，客户端不能伪造业务快照。
     *
     * @param entity 待保存实体
     * @param original 原记录
     * @param source 订单行来源
     */
    @Override
    public void prepareExecution(OrderExecution entity, OrderExecution original, SalesOrderApiVO source) {
        if (source == null) {
            throw new ServiceException("客户订单行不存在或无权引用");
        }
        entity.setOrderLineId(source.getId());
        entity.setOrderCode(source.getOrderCode());
        entity.setOrderLineNo(source.getOrderLineNo());
        entity.setPlanUnitId(source.getPlanUnitId());
        entity.setItemCode(source.getItemCode());
        entity.setItemName(source.getItemName());
        entity.setPlanLocationCode(source.getPlanLocationCode());
        entity.setPlanLocationName(source.getPlanLocationName());
        if (entity.getActualCompletedQty() == null) {
            entity.setActualCompletedQty(BigDecimal.ZERO);
        }
        if (entity.getStatus() == null || entity.getStatus().isBlank()) {
            entity.setStatus(original == null ? OrderExecutionStatus.NOT_STARTED.name() : original.getStatus());
        }
        if (entity.getDataSource() == null || entity.getDataSource().isBlank()) {
            entity.setDataSource(original == null ? OrderExecutionDataSource.MANUAL.name() : original.getDataSource());
        }
        if (entity.getActualStartDate() != null && entity.getActualFinishDate() != null
                && entity.getActualFinishDate().before(entity.getActualStartDate())) {
            throw new ServiceException("实际完工日期不能早于实际开工日期");
        }
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new ServiceException(violations.iterator().next().getMessage());
        }
        if (entity.getRemark() != null && entity.getRemark().length() > 500) {
            throw new ServiceException("备注长度不能超过500个字符");
        }
    }
}

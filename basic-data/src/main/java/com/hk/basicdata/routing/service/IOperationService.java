package com.hk.basicdata.routing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.vo.OperationVO;
import java.util.List;

/**
 * 工序主数据业务接口。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
public interface IOperationService extends IService<Operation> {

    /**
     * 按页面数据权限查询工序。
     *
     * @param query 查询条件
     * @return 工序响应列表
     */
    List<OperationVO> selectOperationList(OperationDTO query);

    /**
     * 校验字段和编码唯一性后新增工序。
     *
     * @param dto 工序数据
     * @return 是否新增成功
     * @throws ServiceException 字段校验失败或工序编码已存在时抛出
     */
    boolean insertOperation(OperationDTO dto);

    /**
     * 校验记录和编码唯一性后修改工序。
     *
     * @param dto 工序数据
     * @return 是否修改成功
     * @throws ServiceException 记录不存在、字段不合法或工序编码重复时抛出
     */
    boolean updateOperation(OperationDTO dto);
}

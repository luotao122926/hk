package com.hk.basicdata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.basicdata.domain.Bom;
import com.hk.basicdata.domain.dto.BomDTO;
import com.hk.basicdata.domain.vo.BomVO;
import com.hk.common.core.exception.ServiceException;

import java.util.List;

/**
 * 标准BOM数据服务。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
public interface IBomService extends IService<Bom> {

    /**
     * 根据条件查询标准BOM数据列表。
     *
     * @param query 查询条件
     * @return 标准BOM数据列表
     */
    List<BomVO> selectBomList(BomDTO query);

    /**
     * 精确匹配版本，查询该版本的全部 BOM，不启用页面数据权限过滤。
     *
     * @param version 版本号
     * @return 对应版本的 BOM 集合，不存在时返回空集合
     * @throws ServiceException 版本号为空时抛出
     */
    List<BomVO> selectBomListByVersion(String version);

    /**
     * 精确匹配父件编码，递归展开全部层级，返回各版本内可达的 BOM 关系。
     * 不跨版本展开，不重复返回同一关系，不启用页面数据权限过滤。
     *
     * @param parentMaterialCode 起始父件编码
     * @return 各层级 BOM 关系的平铺集合，不存在时返回空集合
     * @throws ServiceException 父件编码为空时抛出
     */
    List<BomVO> selectBomListByParentMaterialCode(String parentMaterialCode);

    /**
     * 校验父件、物料和版本组合是否唯一。
     *
     * @param dto 标准BOM数据
     * @return 唯一时返回 true
     */
    boolean checkBusinessKeyUnique(BomDTO dto);

    /**
     * 批量删除标准BOM数据。
     *
     * @param ids BOM标识数组
     * @return 删除的数据量
     */
    int deleteBomByIds(Long[] ids);
}

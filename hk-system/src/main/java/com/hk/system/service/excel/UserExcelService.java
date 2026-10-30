package com.hk.system.service.excel;

import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.system.convert.UserConvert;
import com.hk.system.domain.User;
import com.hk.system.domain.excel.UserExcel;
import com.hk.system.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 用户数据 Excel 服务。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class UserExcelService extends AbstractExcelService<UserExcel, User> {

    @Resource
    private IUserService userService;

    @Resource
    private UserConvert userConvert;

    /**
     * 创建本次导入独享的公共校验状态。
     *
     * @param dataList 导入实体集合
     * @param updateSupport 是否支持更新
     * @param operName 操作人
     * @return 本批次校验状态
     */
    @Override
    protected ImportValidationContext<User> prepareValidation(List<User> dataList, boolean updateSupport, String operName) {
        return new ImportValidationContext<>(0, updateSupport, operName, dataList);
    }

    @Override
    protected IUserService getService() {
        return userService;
    }

    public String getBusinessType() {
        return "user";
    }

    /**
     * 获取用户数据工作表名称。
     *
     * @return 用户数据工作表名称
     */
    @Override
    public String getSheetName() {
        return "用户数据";
    }

    public Class<UserExcel> getEntityClass() {
        return UserExcel.class;
    }

    @Override
    protected List<User> selectPersistenceData(User query) {
        return userConvert.toEntityListFromVoList(getService().selectUserList(userConvert.toDto(query)));
    }

    @Override
    protected User convertToPersistence(UserExcel source) {
        return ExcelModelMapper.map(source, User.class);
    }

    @Override
    protected UserExcel convertToExcel(User source) {
        return ExcelModelMapper.map(source, UserExcel.class);
    }

    @Override
    protected Class<User> getPersistenceClass() {
        return User.class;
    }
}

package com.hk.system.enums;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.system.api.enums.UserSex;
import com.hk.system.api.enums.UserStatus;
import com.hk.system.api.enums.UserType;
import com.hk.system.domain.Role;
import com.hk.system.domain.excel.UserExcel;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证业务枚举迁移后仍能注册下拉缓存并解析 Excel 枚举配置。
 *
 * @author hk
 * @date 2026-10-27 10:33:15
 */
class BusinessEnumMigrationTest {

    /**
     * 验证迁移后的缓存键、枚举编码和中文转换均保持一致，旧包不再残留枚举。
     *
     * @throws Exception 字段或枚举类反射失败
     */
    @Test
    void preservesEnumRegistrationAndExcelMappings() throws Exception {
        CommonEnumFactory factory = new CommonEnumFactory();
        factory.init();
        assertEnumMapping(factory, UserSex.values(), UserExcel.class.getDeclaredField("sex"));
        assertEnumMapping(factory, UserStatus.values(), UserExcel.class.getDeclaredField("status"));
        assertEnumMapping(factory, UserType.values(), UserExcel.class.getDeclaredField("userType"));
        assertEnumMapping(factory, DeptDataScope.values(), Role.class.getDeclaredField("dataScope"));
        for (String enumName : List.of("UserSex", "UserStatus", "UserType", "DeptDataScope")) {
            assertThrows(ClassNotFoundException.class,
                    () -> Class.forName("com.hk.common.core.enums." + enumName));
        }
    }

    /**
     * 验证公共工厂能发现指定枚举，并通过 Excel 配置完成编码与名称双向转换。
     *
     * @param factory 公共枚举工厂
     * @param values  业务枚举值
     * @param field   使用枚举转换的导入导出字段
     */
    private void assertEnumMapping(CommonEnumFactory factory, BaseCodeEnum[] values, Field field) {
        assertEquals(List.of(values), factory.getByName(values[0].getClass().getSimpleName()));
        EnumExcelConverter converter = new EnumExcelConverter();
        Excel excel = field.getAnnotation(Excel.class);
        assertEquals(values[0].getClass().getName(), excel.args()[0]);
        for (BaseCodeEnum value : values) {
            assertEquals(value.getCode(), converter.importValue(value.getValue(), field, excel));
            assertEquals(value.getValue(), converter.exportValue(value.getCode(), field, excel));
        }
    }
}

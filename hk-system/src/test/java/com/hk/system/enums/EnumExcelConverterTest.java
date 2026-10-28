package com.hk.system.enums;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.BooleanFlag;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
import com.hk.common.core.excel.converter.SensitiveExcelConverter;
import com.hk.common.core.exception.ServiceException;
import com.hk.system.domain.Config;
import com.hk.system.domain.Notice;
import com.hk.system.domain.excel.UserExcel;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证统一枚举映射及非枚举扩展参数的兼容行为。
 *
 * @author hk
 * @date 2026-10-28 12:00:00
 */
class EnumExcelConverterTest {

    /**
     * 验证表达式迁移后保留原始编码，并继续拒绝非法导入值。
     *
     * @throws Exception 反射字段不存在时抛出
     */
    @Test
    void mapsFormerExpressionsUsingTypedEnums() throws Exception {
        EnumExcelConverter converter = new EnumExcelConverter();
        Field config = Config.class.getDeclaredField("configType");
        Excel configExcel = config.getAnnotation(Excel.class);
        assertEquals("是", converter.exportValue("Y", config, configExcel));
        assertEquals("N", converter.importValue("否", config, configExcel));
        Field notice = Notice.class.getDeclaredField("noticeType");
        Excel noticeExcel = notice.getAnnotation(Excel.class);
        assertEquals("通知", converter.exportValue("1", notice, noticeExcel));
        assertEquals("2", converter.importValue("公告", notice, noticeExcel));
        assertThrows(ServiceException.class, () -> converter.importValue("不存在", notice, noticeExcel));
        assertNull(converter.importValue(" ", notice, noticeExcel));
    }

    /**
     * 验证枚举字段推断、中文存储、整数和布尔字段转换。
     *
     * @throws Exception 反射字段不存在时抛出
     */
    @Test
    void preservesTypedAndDisplayValueStorage() throws Exception {
        assertEquals(CommonStatus.ENABLED, importValue("inferred", "启用"));
        assertEquals("是", importValue("display", "YES"));
        assertEquals(1, importValue("numeric", "停用"));
        assertEquals(true, importValue("booleanFlag", "是"));
        assertThrows(ServiceException.class, () -> importValue("missing", "0"));
    }

    /**
     * 验证脱敏仍通过非枚举扩展参数选择规则，导入不改变原始值。
     *
     * @throws Exception 反射字段不存在时抛出
     */
    @Test
    void retainsSensitiveArguments() throws Exception {
        Field phone = UserExcel.class.getDeclaredField("phonenumber");
        Excel excel = phone.getAnnotation(Excel.class);
        SensitiveExcelConverter converter = new SensitiveExcelConverter();
        assertEquals("PHONE", excel.args()[0]);
        assertEquals("138****5678", converter.exportValue("13812345678", phone, excel));
        assertEquals("13812345678", converter.importValue("13812345678", phone, excel));
    }

    /**
     * 根据测试字段声明执行导入转换。
     *
     * @param name 字段名
     * @param value 单元格值
     * @return 转换结果
     * @throws Exception 反射字段不存在时抛出
     */
    private Object importValue(String name, String value) throws Exception {
        Field field = Mapping.class.getDeclaredField(name);
        return new EnumExcelConverter().importValue(value, field, field.getAnnotation(Excel.class));
    }

    /**
     * 不同存储类型的枚举映射样例。
     *
     * @author hk
     * @date 2026-10-28 12:00:00
     */
    private static class Mapping {

        /**
         * 由字段自身推断枚举类型。
         */
        @Excel(converter = EnumExcelConverter.class)
        private CommonStatus inferred;

        /**
         * 按历史约定保存中文名称。
         */
        @Excel(converter = EnumExcelConverter.class, enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
        private String display;

        /**
         * 数字编码转换为整数。
         */
        @Excel(converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
        private Integer numeric;

        /**
         * 布尔编码转换为布尔值。
         */
        @Excel(converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
        private Boolean booleanFlag;

        /**
         * 未配置映射枚举的非法字段。
         */
        @Excel(converter = EnumExcelConverter.class)
        private String missing;
    }
}

package com.hk.common.core.excel.processor;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.handler.WriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.hk.common.core.annotation.Excel;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * EasyExcel写处理器注册器。
 *
 * <p>根据项目自定义{@link Excel}注解统一注册列宽、行高、单元格样式、下拉校验和纵向合并处理器。</p>
 *
 * @author hk
 * @date 2026-09-11 00:00:00
 */
@Component
public class EasyExcelWriteHandlerRegistry {

    /**
     * 注册字段对应的EasyExcel写处理器。
     *
     * @param fields 已完成权限过滤和排序的字段集合
     * @param rows   已完成值转换的数据行
     * @return EasyExcel写处理器集合
     */
    public List<WriteHandler> register(List<ExcelFieldDefinition> fields,
                                       List<List<Object>> rows) {
        if (fields == null || fields.isEmpty()) {
            return List.of();
        }
        List<WriteHandler> handlers = new ArrayList<>();
        handlers.add(new FieldWriteHandler(fields, rows));
        return handlers;
    }

    /**
     * 统一处理字段级EasyExcel写出扩展。
     *
     * @author hk
     * @date 2026-09-11 00:00:00
     */
    private static final class FieldWriteHandler
            implements CellWriteHandler, RowWriteHandler, SheetWriteHandler {

        /**
         * 字段定义集合。
         */
        private final List<ExcelFieldDefinition> fields;

        /**
         * 已转换的数据行。
         */
        private final List<List<Object>> rows;

        /**
         * 已创建的单元格样式缓存。
         */
        private final Map<String, CellStyle> styleCache = new HashMap<>();

        /**
         * 已执行的合并区域。
         */
        private final Set<String> mergedRegions = new HashSet<>();

        /**
         * 创建字段写处理器。
         *
         * @param fields 字段定义集合
         * @param rows   已转换的数据行
         */
        private FieldWriteHandler(List<ExcelFieldDefinition> fields,
                                  List<List<Object>> rows) {
            this.fields = fields;
            this.rows = rows == null ? List.of() : rows;
        }

        /**
         * 创建工作表后设置列宽和数据校验。
         *
         * @param writeWorkbookHolder 工作簿持有器
         * @param writeSheetHolder   工作表持有器
         */
        @Override
        public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder,
                                     WriteSheetHolder writeSheetHolder) {
            Sheet sheet = writeSheetHolder.getSheet();
            if (sheet == null) {
                return;
            }
            for (int index = 0; index < fields.size(); index++) {
                Excel excel = fields.get(index).excel();
                if (excel == null) {
                    continue;
                }
                if (excel.width() > 0) {
                    int width = (int) Math.round(excel.width() * 256);
                    sheet.setColumnWidth(index, Math.min(width, 255 * 256));
                }
                if (excel.combo().length > 0) {
                    addComboValidation(sheet, index, excel);
                }
            }
        }

        /**
         * 创建数据行后设置行高。
         *
         * @param writeSheetHolder 工作表持有器
         * @param writeTableHolder 表格持有器
         * @param row              当前行
         * @param relativeRowIndex 相对行号
         * @param isHead           是否为表头
         */
        @Override
        public void afterRowCreate(WriteSheetHolder writeSheetHolder,
                                   WriteTableHolder writeTableHolder,
                                   Row row,
                                   Integer relativeRowIndex,
                                   Boolean isHead) {
            if (row == null) {
                return;
            }
            double height = fields.stream()
                    .map(ExcelFieldDefinition::excel)
                    .filter(Objects::nonNull)
                    .mapToDouble(Excel::height)
                    .filter(value -> value > 0)
                    .findFirst()
                    .orElse(0);
            if (height > 0) {
                row.setHeightInPoints((float) height);
            }
        }

        /**
         * 单元格写出完成后设置样式并执行纵向合并。
         *
         * @param writeSheetHolder 工作表持有器
         * @param writeTableHolder 表格持有器
         * @param cellDataList     单元格数据
         * @param cell             当前单元格
         * @param head             表头信息
         * @param relativeRowIndex 相对行号
         * @param isHead           是否为表头
         */
        @Override
        public void afterCellDispose(WriteSheetHolder writeSheetHolder,
                                     WriteTableHolder writeTableHolder,
                                     List<WriteCellData<?>> cellDataList,
                                     Cell cell,
                                     Head head,
                                     Integer relativeRowIndex,
                                     Boolean isHead) {
            if (cell == null) {
                return;
            }
            int columnIndex = cell.getColumnIndex();
            if (columnIndex < 0 || columnIndex >= fields.size()) {
                return;
            }
            Excel excel = fields.get(columnIndex).excel();
            if (excel == null) {
                return;
            }
            applyStyle(writeSheetHolder.getParentWriteWorkbookHolder().getWorkbook(),
                    cell, excel, Boolean.TRUE.equals(isHead));
            if (!Boolean.TRUE.equals(isHead) && excel.needMerge()
                    && relativeRowIndex != null) {
                mergeRepeatedValues(writeSheetHolder.getSheet(), columnIndex,
                        relativeRowIndex);
            }
        }

        /**
         * 添加下拉选项和输入提示。
         *
         * @param sheet 目标工作表
         * @param column 列下标
         * @param excel Excel字段配置
         */
        private void addComboValidation(Sheet sheet, int column, Excel excel) {
            DataValidationHelper helper = sheet.getDataValidationHelper();
            DataValidationConstraint constraint =
                    helper.createExplicitListConstraint(excel.combo());
            int lastRow = Math.max(rows.size(), 1);
            CellRangeAddressList addressList =
                    new CellRangeAddressList(1, lastRow, column, column);
            DataValidation validation = helper.createValidation(constraint, addressList);
            if (!excel.prompt().isEmpty()) {
                validation.createPromptBox("输入提示", excel.prompt());
                validation.setShowPromptBox(true);
            }
            validation.setSuppressDropDownArrow(false);
            sheet.addValidationData(validation);
        }

        /**
         * 根据字段配置创建并应用单元格样式。
         *
         * @param workbook 工作簿
         * @param cell     当前单元格
         * @param excel    Excel字段配置
         * @param isHead   是否为表头
         */
        private void applyStyle(Workbook workbook, Cell cell, Excel excel, boolean isHead) {
            IndexedColors background = isHead
                    ? excel.headerBackgroundColor() : excel.backgroundColor();
            IndexedColors color = isHead ? excel.headerColor() : excel.color();
            HorizontalAlignment align = excel.align();
            String key = isHead + ":" + background.index + ":" + color.index + ":" + align
                    + ":" + excel.wrapText();
            CellStyle style = styleCache.computeIfAbsent(key,
                    ignored -> createStyle(workbook, background, color, align,
                            excel.wrapText()));
            cell.setCellStyle(style);
        }

        /**
         * 创建单元格样式和字体。
         *
         * @param workbook  工作簿
         * @param background 背景颜色
         * @param color      字体颜色
         * @param align      对齐方式
         * @param wrapText   是否换行
         * @return 创建的单元格样式
         */
        private CellStyle createStyle(Workbook workbook, IndexedColors background,
                                      IndexedColors color, HorizontalAlignment align,
                                      boolean wrapText) {
            CellStyle style = workbook.createCellStyle();
            style.setFillForegroundColor(background.index);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setAlignment(align);
            style.setWrapText(wrapText);
            Font font = workbook.createFont();
            font.setColor(color.index);
            style.setFont(font);
            return style;
        }

        /**
         * 合并连续且值相同的数据单元格。
         *
         * @param sheet              工作表
         * @param columnIndex        列下标
         * @param relativeRowIndex   当前数据相对行号
         */
        private void mergeRepeatedValues(Sheet sheet, int columnIndex,
                                         int relativeRowIndex) {
            if (relativeRowIndex < 0 || relativeRowIndex >= rows.size()) {
                return;
            }
            Object current = valueAt(relativeRowIndex, columnIndex);
            if (current == null) {
                return;
            }
            if (relativeRowIndex + 1 < rows.size()
                    && Objects.equals(current, valueAt(relativeRowIndex + 1, columnIndex))) {
                return;
            }
            int start = relativeRowIndex;
            while (start > 0
                    && Objects.equals(current, valueAt(start - 1, columnIndex))) {
                start--;
            }
            if (start == relativeRowIndex) {
                return;
            }
            int firstRow = start + 1;
            int lastRow = relativeRowIndex + 1;
            String key = firstRow + ":" + lastRow + ":" + columnIndex;
            if (mergedRegions.add(key)) {
                sheet.addMergedRegion(new CellRangeAddress(
                        firstRow, lastRow, columnIndex, columnIndex));
            }
        }

        /**
         * 获取数据行中的单元格值。
         *
         * @param row    数据行下标
         * @param column 列下标
         * @return 单元格值
         */
        private Object valueAt(int row, int column) {
            if (row < 0 || row >= rows.size()) {
                return null;
            }
            List<Object> values = rows.get(row);
            return column < values.size() ? values.get(column) : null;
        }
    }
}

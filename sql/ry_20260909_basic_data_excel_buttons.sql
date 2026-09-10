/*
 * 基础数据业务页面补充标准 Excel 操作按钮。
 *
 * 说明：
 * 1. 导入、导出当前、导出全部、导出模板均为独立按钮权限。
 * 2. 使用页面名称定位资源，脚本可重复执行。
 */
insert into sys_btn (page_id, btn_name, order_num, status, create_by, create_time, remark)
select p.page_id,
       e.btn_name,
       e.order_num,
       '0',
       'system',
       sysdate(),
       concat(p.page_name, ' Excel 操作')
from sys_page p
         join (select '产线管理' page_name, '导入' btn_name, 7 order_num
               union all
               select '产线管理', '导出当前', 8
               union all
               select '产线管理', '导出全部', 9
               union all
               select '产线管理', '导出模板', 10
               union all
               select '组织管理', '导入', 7
               union all
               select '组织管理', '导出当前', 8
               union all
               select '组织管理', '导出全部', 9
               union all
               select '组织管理', '导出模板', 10
               union all
               select '仓库管理', '导入', 7
               union all
               select '仓库管理', '导出当前', 8
               union all
               select '仓库管理', '导出全部', 9
               union all
               select '仓库管理', '导出模板', 10
               union all
               select '客户管理', '导入', 7
               union all
               select '客户管理', '导出当前', 8
               union all
               select '客户管理', '导出全部', 9
               union all
               select '客户管理', '导出模板', 10
               union all
               select '产品组管理', '导入', 7
               union all
               select '产品组管理', '导出当前', 8
               union all
               select '产品组管理', '导出全部', 9
               union all
               select '产品组管理', '导出模板', 10
               union all
               select '物料主数据', '导入', 7
               union all
               select '物料主数据', '导出当前', 8
               union all
               select '物料主数据', '导出全部', 9
               union all
               select '物料主数据', '导出模板', 10
               union all
               select '物料替代料', '导入', 7
               union all
               select '物料替代料', '导出当前', 8
               union all
               select '物料替代料', '导出全部', 9
               union all
               select '物料替代料', '导出模板', 10
               union all
               select '物料规格', '导入', 7
               union all
               select '物料规格', '导出当前', 8
               union all
               select '物料规格', '导出全部', 9
               union all
               select '物料规格', '导出模板', 10
               union all
               select '产品组规格', '导入', 7
               union all
               select '产品组规格', '导出当前', 8
               union all
               select '产品组规格', '导出全部', 9
               union all
               select '产品组规格', '导出模板', 10
               union all
               select '设备管理', '导入', 7
               union all
               select '设备管理', '导出当前', 8
               union all
               select '设备管理', '导出全部', 9
               union all
               select '设备管理', '导出模板', 10
               union all
               select '工具管理', '导入', 7
               union all
               select '工具管理', '导出当前', 8
               union all
               select '工具管理', '导出全部', 9
               union all
               select '工具管理', '导出模板', 10
               union all
               select '标准BOM数据', '导入', 7
               union all
               select '标准BOM数据', '导出当前', 8
               union all
               select '标准BOM数据', '导出全部', 9
               union all
               select '标准BOM数据', '导出模板', 10) e on e.page_name = p.page_name
where not exists (select 1
                  from sys_btn b
                  where b.page_id = p.page_id
                    and b.btn_name = e.btn_name);

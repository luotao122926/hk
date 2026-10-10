-- 任务中心查询布局与发起流程提交按钮资源补齐。
-- 页面继续使用全局 page_id；不创建采购专属页面，不默认授予角色。
start transaction;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select page.page_id, resource.btn_name, resource.order_num, '0', 'admin', now(), '工作流页面实际操作资源'
from sys_page page
join (
    select 'workflow-start' as route_name, '提交申请' as btn_name, 2 as order_num
    union all select 'workflow-tasks', '重置', 7
    union all select 'workflow-tasks', '详情', 8
) resource on resource.route_name = page.route_name
where not exists (
    select 1 from sys_btn existing
    where existing.page_id = page.page_id and existing.btn_name = resource.btn_name
);

commit;

-- 执行后通过角色管理授权“提交申请”，重新加载登录权限后生效。

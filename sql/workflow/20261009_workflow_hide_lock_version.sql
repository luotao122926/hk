-- 已执行中文映射迁移的环境可单独执行本脚本；可重复执行。
-- 禁用技术版本列，保留列记录及授权关系，不影响接口内部并发校验。
start transaction;

update sys_column c
join sys_page p on p.page_id = c.page_id
set c.status = '1',
    c.remark = '乐观锁版本仅供后端并发校验，不作为展示或查询字段',
    c.update_by = 'system',
    c.update_time = sysdate()
where p.route_name like 'workflow-%'
  and c.column_code in ('version', 'applicationVersion');

commit;

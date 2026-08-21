-- 页面固定列迁移：sys_column.page_id 为唯一页面列绑定关系。

-- 清理列已不存在或列不属于授权页面的历史角色列权限。
delete
rc
from sys_role_column rc
left join sys_column c
       on c.column_id = rc.column_id
      and c.page_id = rc.page_id
where c.column_id is null;

-- 页面列关系表不再参与列管理和权限计算。
drop table if exists sys_page_column;

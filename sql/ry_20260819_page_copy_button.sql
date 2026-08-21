-- 为页面管理页面添加复制按钮资源，不向任何角色分配权限。
insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select p.page_id, '复制', coalesce(max_button.max_order_num, 0) + 1, '0', 'system', sysdate(), '复制页面资源'
from sys_page p
         join sys_menu_page mp on mp.page_id = p.page_id
         join sys_system s on s.system_id = mp.system_id and s.system_code = 'system'
         left join (select page_id, max(order_num) max_order_num
                    from sys_btn
                    group by page_id) max_button on max_button.page_id = p.page_id
where p.page_name = '页面管理'
  and not exists (select 1
                  from sys_btn b
                  where b.page_id = p.page_id
                    and b.btn_name = '复制')
group by p.page_id, max_button.max_order_num;

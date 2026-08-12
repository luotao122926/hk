-- 页面按钮直接绑定迁移：sys_btn.page_id 为唯一页面按钮归属关系。

update sys_btn b
    join (
        select btn_id, min(page_id) as page_id
        from sys_page_btn
        group by btn_id
    ) pb on pb.btn_id = b.btn_id
set b.page_id = pb.page_id
where b.page_id is null;

delete rb
from sys_role_btn rb
         left join sys_btn b on b.btn_id = rb.btn_id
where b.btn_id is null
   or b.page_id is null
   or b.page_id <> rb.page_id;

select btn_id, page_id, btn_name, status
from sys_btn
order by page_id, order_num, btn_id;


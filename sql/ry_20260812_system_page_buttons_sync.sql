-- 系统管理平台页面按钮同步。
-- 前端 data-button-name 是按钮权限名称的唯一来源；结构控件不进入 sys_btn。

set names utf8mb4;
start transaction;

drop
temporary table if exists managed_system_pages;
create
temporary table managed_system_pages (
    page_id bigint not null primary key,
    page_name varchar(100) not null
);

-- 只同步数据库中归属于系统管理平台、且由当前前端实现的页面，避免影响其他业务系统。
insert
ignore into managed_system_pages(page_id, page_name)
select p.page_id, p.page_name
from sys_system s
         join sys_menu_page mp on mp.system_id = s.system_id
         join sys_page p on p.page_id = mp.page_id
where s.system_code = 'system'
  and p.page_name in (
                      '用户管理', '角色管理', '菜单管理', '部门管理', '岗位管理', '字典管理', '参数设置', '通知公告',
                      '定时任务', '系统接口', '操作日志', '登录日志', '页面管理', '按钮管理', '列管理', '字典数据',
                      '租户管理', '数据源配置'
    );

drop
temporary table if exists expected_system_page_buttons;
create
temporary table expected_system_page_buttons (
    page_id bigint not null,
    btn_name varchar(100) not null,
    order_num int not null,
    primary key (page_id, btn_name)
);

insert
ignore into expected_system_page_buttons(page_id, btn_name, order_num)
select managed.page_id, expected.btn_name, expected.order_num
from managed_system_pages managed
         join (select '用户管理' page_name, '查询' btn_name, 1 order_num
               union all
               select '用户管理', '新增用户', 2
               union all
               select '用户管理', '重置', 3
               union all
               select '用户管理', '个人中心', 4
               union all
               select '用户管理', '详情', 5
               union all
               select '用户管理', '停用', 6
               union all
               select '用户管理', '启用', 7
               union all
               select '用户管理', '编辑', 8
               union all
               select '用户管理', '删除', 9
               union all
               select '用户管理', '重置密码', 10
               union all
               select '用户管理', '分配角色', 11
               union all
               select '角色管理', '查询', 1
               union all
               select '角色管理', '新增角色', 2
               union all
               select '角色管理', '重置', 3
               union all
               select '角色管理', '编辑', 4
               union all
               select '角色管理', '删除', 5
               union all
               select '角色管理', '停用', 6
               union all
               select '角色管理', '启用', 7
               union all
               select '角色管理', '数据权限', 8
               union all
               select '角色管理', '租户权限', 9
               union all
               select '角色管理', '分配用户', 10
               union all
               select '角色管理', '编辑角色', 11
               union all
               select '角色管理', '保存权限', 12
               union all
               select '角色管理', '批量移除', 13
               union all
               select '角色管理', '移除', 14
               union all
               select '角色管理', '批量分配', 15
               union all
               select '菜单管理', '查询', 1
               union all
               select '菜单管理', '新增菜单', 2
               union all
               select '菜单管理', '重置', 3
               union all
               select '菜单管理', '保存排序', 4
               union all
               select '菜单管理', '新增下级', 5
               union all
               select '菜单管理', '编辑', 6
               union all
               select '菜单管理', '删除', 7
               union all
               select '菜单管理', '复制', 8
               union all
               select '部门管理', '查询', 1
               union all
               select '部门管理', '新增部门', 2
               union all
               select '部门管理', '重置', 3
               union all
               select '部门管理', '保存排序', 4
               union all
               select '部门管理', '编辑', 5
               union all
               select '部门管理', '新增子部门', 6
               union all
               select '部门管理', '删除', 7
               union all
               select '岗位管理', '查询', 1
               union all
               select '岗位管理', '新增岗位', 2
               union all
               select '岗位管理', '重置', 3
               union all
               select '岗位管理', '编辑', 4
               union all
               select '岗位管理', '删除', 5
               union all
               select '字典管理', '查询', 1
               union all
               select '字典管理', '新增字典类型', 2
               union all
               select '字典管理', '重置', 3
               union all
               select '字典管理', '导出当前', 4
               union all
               select '字典管理', '导出全部', 5
               union all
               select '字典管理', '导出模板', 6
               union all
               select '字典管理', '导入', 7
               union all
               select '字典管理', '刷新缓存', 8
               union all
               select '字典管理', '编辑', 9
               union all
               select '字典管理', '删除', 10
               union all
               select '字典管理', '数据项', 11
               union all
               select '字典数据', '查询', 1
               union all
               select '字典数据', '新增数据项', 2
               union all
               select '字典数据', '重置', 3
               union all
               select '字典数据', '导出当前', 4
               union all
               select '字典数据', '导出全部', 5
               union all
               select '字典数据', '导出模板', 6
               union all
               select '字典数据', '导入', 7
               union all
               select '字典数据', '编辑', 8
               union all
               select '字典数据', '删除', 9
               union all
               select '参数设置', '查询', 1
               union all
               select '参数设置', '新增参数', 2
               union all
               select '参数设置', '重置', 3
               union all
               select '参数设置', '导出当前', 4
               union all
               select '参数设置', '导出全部', 5
               union all
               select '参数设置', '导出模板', 6
               union all
               select '参数设置', '导入', 7
               union all
               select '参数设置', '刷新缓存', 8
               union all
               select '参数设置', '编辑', 9
               union all
               select '参数设置', '删除', 10
               union all
               select '通知公告', '查询', 1
               union all
               select '通知公告', '新增公告', 2
               union all
               select '通知公告', '重置', 3
               union all
               select '通知公告', '导出当前', 4
               union all
               select '通知公告', '导出全部', 5
               union all
               select '通知公告', '导出模板', 6
               union all
               select '通知公告', '导入', 7
               union all
               select '通知公告', '编辑', 8
               union all
               select '通知公告', '删除', 9
               union all
               select '通知公告', '已读用户', 10
               union all
               select '定时任务', '查询', 1
               union all
               select '定时任务', '新增任务', 2
               union all
               select '定时任务', '重置', 3
               union all
               select '定时任务', '导出当前', 4
               union all
               select '定时任务', '导出全部', 5
               union all
               select '定时任务', '导出模板', 6
               union all
               select '定时任务', '导入', 7
               union all
               select '定时任务', '任务日志', 8
               union all
               select '定时任务', '编辑', 9
               union all
               select '定时任务', '删除', 10
               union all
               select '定时任务', '停用', 11
               union all
               select '定时任务', '启用', 12
               union all
               select '定时任务', '立即执行', 13
               union all
               select '定时任务', '执行日志', 14
               union all
               select '系统接口', '查询', 1
               union all
               select '系统接口', '新增', 2
               union all
               select '系统接口', '重置', 3
               union all
               select '系统接口', '编辑', 4
               union all
               select '系统接口', '删除', 5
               union all
               select '操作日志', '查询', 1
               union all
               select '操作日志', '重置', 2
               union all
               select '操作日志', '导出当前', 3
               union all
               select '操作日志', '导出全部', 4
               union all
               select '操作日志', '导出模板', 5
               union all
               select '操作日志', '导入', 6
               union all
               select '操作日志', '清空日志', 7
               union all
               select '操作日志', '详情', 8
               union all
               select '登录日志', '查询', 1
               union all
               select '登录日志', '重置', 2
               union all
               select '登录日志', '导出当前', 3
               union all
               select '登录日志', '导出全部', 4
               union all
               select '登录日志', '导出模板', 5
               union all
               select '登录日志', '导入', 6
               union all
               select '登录日志', '清空日志', 7
               union all
               select '登录日志', '解锁用户', 8
               union all
               select '页面管理', '查询', 1
               union all
               select '页面管理', '新增页面', 2
               union all
               select '页面管理', '重置', 3
               union all
               select '页面管理', '编辑', 4
               union all
               select '页面管理', '删除', 5
               union all
               select '页面管理', '复制', 6
               union all
               select '按钮管理', '查询', 1
               union all
               select '按钮管理', '新增按钮', 2
               union all
               select '按钮管理', '重置', 3
               union all
               select '按钮管理', '编辑', 4
               union all
               select '按钮管理', '删除', 5
               union all
               select '列管理', '查询', 1
               union all
               select '列管理', '新增列', 2
               union all
               select '列管理', '重置', 3
               union all
               select '列管理', '编辑', 4
               union all
               select '列管理', '删除', 5
               union all
               select '租户管理', '查询', 1
               union all
               select '租户管理', '新增租户', 2
               union all
               select '租户管理', '重置', 3
               union all
               select '租户管理', '编辑', 4
               union all
               select '租户管理', '删除', 5
               union all
               select '数据源配置', '查询', 1
               union all
               select '数据源配置', '新增数据源', 2
               union all
               select '数据源配置', '重置', 3
               union all
               select '数据源配置', '编辑', 4
               union all
               select '数据源配置', '删除', 5) expected on expected.page_name = managed.page_name;

drop
temporary table if exists renamed_system_page_buttons;
create
temporary table renamed_system_page_buttons (
    page_name varchar(100) not null,
    old_name varchar(100) not null,
    new_name varchar(100) not null,
    primary key (page_name, old_name)
);

-- 能够一一对应的旧权限原位改名，保留 btn_id 及已有角色授权。
insert into renamed_system_page_buttons(page_name, old_name, new_name)
values ('用户管理', '用户查询', '查询'),
       ('用户管理', '用户新增', '新增用户'),
       ('用户管理', '用户修改', '编辑'),
       ('用户管理', '用户删除', '删除'),
       ('角色管理', '角色查询', '查询'),
       ('角色管理', '角色新增', '新增角色'),
       ('角色管理', '角色修改', '编辑'),
       ('角色管理', '角色删除', '删除'),
       ('菜单管理', '菜单查询', '查询'),
       ('菜单管理', '菜单新增', '新增菜单'),
       ('菜单管理', '菜单修改', '编辑'),
       ('菜单管理', '菜单删除', '删除'),
       ('部门管理', '部门查询', '查询'),
       ('部门管理', '部门新增', '新增部门'),
       ('部门管理', '部门修改', '编辑'),
       ('部门管理', '部门删除', '删除'),
       ('岗位管理', '岗位查询', '查询'),
       ('岗位管理', '岗位新增', '新增岗位'),
       ('岗位管理', '岗位修改', '编辑'),
       ('岗位管理', '岗位删除', '删除'),
       ('字典管理', '字典查询', '查询'),
       ('字典管理', '字典新增', '新增字典类型'),
       ('字典管理', '字典修改', '编辑'),
       ('字典管理', '字典删除', '删除'),
       ('字典管理', '字典导出', '导出'),
       ('字典数据', '字典查询', '查询'),
       ('字典数据', '字典新增', '新增数据项'),
       ('字典数据', '字典修改', '编辑'),
       ('字典数据', '字典删除', '删除'),
       ('字典数据', '字典导出', '导出'),
       ('参数设置', '参数查询', '查询'),
       ('参数设置', '参数新增', '新增参数'),
       ('参数设置', '参数修改', '编辑'),
       ('参数设置', '参数删除', '删除'),
       ('参数设置', '参数导出', '导出'),
       ('通知公告', '公告查询', '查询'),
       ('通知公告', '公告新增', '新增公告'),
       ('通知公告', '公告修改', '编辑'),
       ('通知公告', '公告删除', '删除'),
       ('定时任务', '任务查询', '查询'),
       ('定时任务', '任务新增', '新增任务'),
       ('定时任务', '任务修改', '编辑'),
       ('定时任务', '任务删除', '删除'),
       ('定时任务', '任务导出', '导出'),
       ('系统接口', '接口查询', '查询'),
       ('系统接口', '接口新增', '新增'),
       ('系统接口', '接口修改', '编辑'),
       ('系统接口', '接口删除', '删除'),
       ('操作日志', '操作查询', '查询'),
       ('操作日志', '日志导出', '导出'),
       ('登录日志', '登录查询', '查询'),
       ('登录日志', '日志导出', '导出'),
       ('登录日志', '账户解锁', '解锁用户'),
       ('页面管理', '页面查询', '查询'),
       ('页面管理', '页面新增', '新增页面'),
       ('页面管理', '页面修改', '编辑'),
       ('页面管理', '页面删除', '删除'),
       ('按钮管理', '按钮查询', '查询'),
       ('按钮管理', '按钮新增', '新增按钮'),
       ('按钮管理', '按钮修改', '编辑'),
       ('按钮管理', '按钮删除', '删除'),
       ('列管理', '列查询', '查询'),
       ('列管理', '列新增', '新增列'),
       ('列管理', '列修改', '编辑'),
       ('列管理', '列删除', '删除');

update sys_btn b
    join managed_system_pages managed
on managed.page_id = b.page_id
    join renamed_system_page_buttons renamed
    on renamed.page_name = managed.page_name and renamed.old_name = b.btn_name
    left join sys_btn existing
    on existing.page_id = b.page_id
    and existing.btn_name = renamed.new_name
    and existing.btn_id <> b.btn_id
    set b.btn_name = renamed.new_name, b.update_by = 'system', b.update_time = sysdate()
where existing.btn_id is null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select expected.page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat(expected.btn_name, '权限')
from expected_system_page_buttons expected
where not exists (select 1
                  from sys_btn b
                  where b.page_id = expected.page_id
                    and b.btn_name = expected.btn_name);

update sys_btn b
    join expected_system_page_buttons expected
on expected.page_id = b.page_id and expected.btn_name = b.btn_name
    set b.order_num = expected.order_num, b.status = '0', b.update_by = 'system', b.update_time = sysdate();

drop
temporary table if exists retained_system_page_buttons;
create
temporary table retained_system_page_buttons (
    page_id bigint not null,
    btn_name varchar(100) not null,
    btn_id bigint not null,
    primary key (page_id, btn_name)
);

insert into retained_system_page_buttons(page_id, btn_name, btn_id)
select b.page_id, b.btn_name, min(b.btn_id)
from sys_btn b
         join expected_system_page_buttons expected
              on expected.page_id = b.page_id and expected.btn_name = b.btn_name
group by b.page_id, b.btn_name;

insert
ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select rb.role_id, rb.system_id, rb.menu_id, rb.page_id, retained.btn_id
from sys_role_btn rb
         join sys_btn current_button on current_button.btn_id = rb.btn_id
         join retained_system_page_buttons retained
              on retained.page_id = current_button.page_id
                  and retained.btn_name = current_button.btn_name
where rb.btn_id <> retained.btn_id;

drop
temporary table if exists removed_system_page_buttons;
create
temporary table removed_system_page_buttons (btn_id bigint primary key);

insert
ignore into removed_system_page_buttons(btn_id)
select b.btn_id
from sys_btn b
where b.page_id in (select page_id from managed_system_pages)
  and (
    not exists (select 1
                from expected_system_page_buttons expected
                where expected.page_id = b.page_id
                  and expected.btn_name = b.btn_name)
        or exists (select 1
                   from retained_system_page_buttons retained
                   where retained.page_id = b.page_id
                     and retained.btn_name = b.btn_name
                     and retained.btn_id <> b.btn_id)
    );

delete
rb
from sys_role_btn rb
join removed_system_page_buttons removed on removed.btn_id = rb.btn_id;

delete
pb
from sys_page_btn pb
join removed_system_page_buttons removed on removed.btn_id = pb.btn_id;

delete
b
from sys_btn b
join removed_system_page_buttons removed on removed.btn_id = b.btn_id;

drop
temporary table removed_system_page_buttons;
drop
temporary table retained_system_page_buttons;
drop
temporary table renamed_system_page_buttons;

select p.page_id, p.page_name, p.route_name, b.btn_id, b.btn_name, b.order_num, b.status
from sys_page p
         join expected_system_page_buttons expected on expected.page_id = p.page_id
         join sys_btn b on b.page_id = expected.page_id and b.btn_name = expected.btn_name
order by p.page_id, b.order_num, b.btn_id;

drop
temporary table expected_system_page_buttons;
drop
temporary table managed_system_pages;
commit;

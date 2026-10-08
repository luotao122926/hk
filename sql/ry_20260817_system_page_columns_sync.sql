/*
 * 以系统管理平台列表接口实际返回字段为主、数据库字段为辅助校验，同步页面列定义。
 * 仅新增或校正 sys_column，不自动扩大任何角色的列权限。
 */
set names utf8mb4;

drop
temporary table if exists tmp_system_page_column_inventory;
create
temporary table tmp_system_page_column_inventory
(
    page_id       bigint null,
    page_name     varchar(100) not null,
    route_name    varchar(100) not null,
    page_path     varchar(200) not null,
    source_table  varchar(100) not null,
    source_column varchar(100) not null,
    column_code   varchar(64)  not null,
    column_name   varchar(100) not null,
    order_num     int          not null,
    primary key (route_name, column_code)
);

insert into tmp_system_page_column_inventory
(page_name, route_name, page_path, source_table, source_column, column_code, column_name, order_num)
values ('系统模块管理', 'systems', 'systems', 'sys_system', 'system_id', 'systemId', '系统编号', 1),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'system_code', 'systemCode', '系统编码', 2),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'system_name', 'systemName', '系统名称', 3),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'system_type', 'systemType', '系统类型', 4),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'icon', 'icon', '图标', 5),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'path', 'path', '路由路径', 6),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'order_num', 'orderNum', '显示顺序', 7),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'status', 'status', '状态', 8),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'remark', 'remark', '备注', 9),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'create_time', 'createTime', '创建时间', 10),

       ('菜单管理', 'menus', 'menus', 'sys_menu', 'menu_name', 'menuName', '菜单名称', 1),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'order_num', 'orderNum', '排序', 2),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'path', 'path', '路由地址', 3),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'status', 'status', '状态', 4),

       ('页面管理', 'pages', 'pages', 'sys_page', 'page_name', 'pageName', '页面名称', 1),
       ('页面管理', 'pages', 'pages', 'sys_page', 'path', 'path', '路由地址', 2),
       ('页面管理', 'pages', 'pages', 'sys_page', 'component', 'component', '组件路径', 3),
       ('页面管理', 'pages', 'pages', 'sys_page', 'order_num', 'orderNum', '排序', 4),
       ('页面管理', 'pages', 'pages', 'sys_page', 'status', 'status', '状态', 5),

       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'btn_name', 'btnName', '按钮名称', 1),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'page_id', 'pageId', '绑定页面', 2),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'order_num', 'orderNum', '排序', 3),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'status', 'status', '状态', 4),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'create_time', 'createTime', '创建时间', 5),

       ('列管理', 'columns', 'columns', 'sys_column', 'column_code', 'columnCode', '列编码', 1),
       ('列管理', 'columns', 'columns', 'sys_column', 'column_name', 'columnName', '列名称', 2),
       ('列管理', 'columns', 'columns', 'sys_column', 'page_id', 'pageId', '绑定页面', 3),
       ('列管理', 'columns', 'columns', 'sys_column', 'order_num', 'orderNum', '排序', 4),
       ('列管理', 'columns', 'columns', 'sys_column', 'status', 'status', '状态', 5),
       ('列管理', 'columns', 'columns', 'sys_column', 'create_time', 'createTime', '创建时间', 6),

       ('用户管理', 'users', 'users', 'sys_user', 'user_id', 'userId', '用户编号', 1),
       ('用户管理', 'users', 'users', 'sys_user', 'user_name', 'userName', '用户名', 2),
       ('用户管理', 'users', 'users', 'sys_user', 'nick_name', 'nickName', '昵称', 3),
       ('用户管理', 'users', 'users', 'sys_dept', 'dept_name', 'deptName', '部门', 4),
       ('用户管理', 'users', 'users', 'sys_user', 'phonenumber', 'phonenumber', '手机号码', 5),
       ('用户管理', 'users', 'users', 'sys_user', 'status', 'status', '状态', 6),
       ('用户管理', 'users', 'users', 'sys_user', 'create_time', 'createTime', '创建时间', 7),

       ('角色管理', 'roles', 'roles', 'sys_role', 'role_name', 'roleName', '角色名称', 1),
       ('角色管理', 'roles', 'roles', 'sys_role', 'role_key', 'roleKey', '权限字符', 2),
       ('角色管理', 'roles', 'roles', 'sys_role', 'role_sort', 'roleSort', '显示顺序', 3),
       ('角色管理', 'roles', 'roles', 'sys_role', 'status', 'status', '状态', 4),

       ('分配用户', 'role-users', 'role-users', 'sys_user', 'user_id', 'userId', '用户编号', 1),
       ('分配用户', 'role-users', 'role-users', 'sys_user', 'user_name', 'userName', '用户名称', 2),
       ('分配用户', 'role-users', 'role-users', 'sys_user', 'nick_name', 'nickName', '昵称', 3),
       ('分配用户', 'role-users', 'role-users', 'sys_dept', 'dept_name', 'deptName', '部门', 4),
       ('分配用户', 'role-users', 'role-users', 'sys_user', 'phonenumber', 'phonenumber', '手机号码', 5),
       ('分配用户', 'role-users', 'role-users', 'sys_user', 'status', 'status', '状态', 6),

       ('部门管理', 'depts', 'depts', 'sys_dept', 'dept_name', 'deptName', '部门名称', 1),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'order_num', 'orderNum', '排序', 2),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'leader', 'leader', '负责人', 3),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'phone', 'phone', '电话', 4),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'email', 'email', '邮箱', 5),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'status', 'status', '状态', 6),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'create_time', 'createTime', '创建时间', 7),

       ('岗位管理', 'posts', 'posts', 'sys_post', 'post_id', 'postId', '岗位编号', 1),
       ('岗位管理', 'posts', 'posts', 'sys_post', 'post_code', 'postCode', '岗位编码', 2),
       ('岗位管理', 'posts', 'posts', 'sys_post', 'post_name', 'postName', '岗位名称', 3),
       ('岗位管理', 'posts', 'posts', 'sys_post', 'post_sort', 'postSort', '岗位顺序', 4),
       ('岗位管理', 'posts', 'posts', 'sys_post', 'status', 'status', '状态', 5),
       ('岗位管理', 'posts', 'posts', 'sys_post', 'create_time', 'createTime', '创建时间', 6),

       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'dict_id', 'dictId', '字典编号', 1),
       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'dict_name', 'dictName', '字典名称', 2),
       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'dict_type', 'dictType', '字典类型', 3),
       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'status', 'status', '状态', 4),
       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'remark', 'remark', '备注', 5),
       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'create_time', 'createTime', '创建时间', 6),

       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'dict_code', 'dictCode', '字典编码', 1),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'dict_label', 'dictLabel', '数据标签', 2),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'dict_value', 'dictValue', '数据键值', 3),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'dict_sort', 'dictSort', '排序', 4),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'list_class', 'listClass', '回显样式', 5),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'is_default', 'isDefault', '默认值', 6),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'status', 'status', '状态', 7),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'create_time', 'createTime', '创建时间', 8),

       ('参数设置', 'configs', 'configs', 'sys_config', 'config_id', 'configId', '参数编号', 1),
       ('参数设置', 'configs', 'configs', 'sys_config', 'config_name', 'configName', '参数名称', 2),
       ('参数设置', 'configs', 'configs', 'sys_config', 'config_key', 'configKey', '参数键名', 3),
       ('参数设置', 'configs', 'configs', 'sys_config', 'config_value', 'configValue', '参数键值', 4),
       ('参数设置', 'configs', 'configs', 'sys_config', 'config_type', 'configType', '系统内置', 5),
       ('参数设置', 'configs', 'configs', 'sys_config', 'remark', 'remark', '备注', 6),
       ('参数设置', 'configs', 'configs', 'sys_config', 'create_time', 'createTime', '创建时间', 7),

       ('通知公告', 'notices', 'notices', 'sys_notice', 'notice_id', 'noticeId', '公告编号', 1),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'notice_title', 'noticeTitle', '公告标题', 2),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'notice_type', 'noticeType', '类型', 3),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'status', 'status', '状态', 4),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'create_by', 'createBy', '创建人', 5),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'create_time', 'createTime', '创建时间', 6),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'notice_content', 'noticeContent', '内容摘要', 7),

       ('登录日志', 'logininfor', 'logininfor', 'sys_logininfor', 'info_id', 'infoId', '访问编号', 1),
       ('登录日志', 'logininfor', 'logininfor', 'sys_logininfor', 'user_name', 'userName', '用户名称', 2),
       ('登录日志', 'logininfor', 'logininfor', 'sys_logininfor', 'ipaddr', 'ipaddr', '地址', 3),
       ('登录日志', 'logininfor', 'logininfor', 'sys_logininfor', 'status', 'status', '登录状态', 4),
       ('登录日志', 'logininfor', 'logininfor', 'sys_logininfor', 'msg', 'msg', '描述', 5),
       ('登录日志', 'logininfor', 'logininfor', 'sys_logininfor', 'access_time', 'accessTime', '访问时间', 6),

       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'oper_id', 'operId', '日志编号', 1),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'title', 'title', '系统模块', 2),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'business_type', 'businessType', '业务类型', 3),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'request_method', 'requestMethod', '请求方式', 4),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'oper_name', 'operName', '操作人员', 5),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'oper_ip', 'operIp', '地址', 6),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'status', 'status', '状态', 7),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'oper_time', 'operTime', '操作时间', 8),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'cost_time', 'costTime', '耗时', 9),

       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'tenant_id', 'tenantId', '租户ID', 1),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'tenant_code', 'tenantCode', '租户编码', 2),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'tenant_name', 'tenantName', '租户名称', 3),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'data_source_key', 'dataSourceKey', '数据源键', 4),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'order_num', 'orderNum', '显示顺序', 5),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'status', 'status', '状态', 6),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'create_time', 'createTime', '创建时间', 7),

       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'id', 'id', '配置ID', 1),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'data_source_key',
        'dataSourceKey', '数据源键', 2),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'url', 'url',
        'JDBC连接地址', 3),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'username', 'username',
        '用户名', 4),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'driver_class_name',
        'driverClassName', '驱动类名', 5),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'min_idle', 'minIdle',
        '连接池配置', 6),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'status', 'status',
        '状态', 7),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'create_time',
        'createTime', '创建时间', 8),

       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'outbox_id', 'outboxId', '发件箱ID', 1),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'message_id', 'messageId', '消息ID', 2),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'business_type', 'businessType', '业务类型', 3),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'topic', 'topic', '主题', 4),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'channel', 'channel', '通道', 5),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'title', 'title', '标题', 6),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'status', 'status', '状态', 7),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'retry_count', 'retryCount', '重发次数', 8),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'error_message', 'errorMessage', '错误信息', 9),

       ('定时任务', 'jobs', 'jobs', 'sys_job', 'job_id', 'jobId', '任务编号', 1),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'job_name', 'jobName', '任务名称', 2),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'job_group', 'jobGroup', '分组', 3),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'invoke_target', 'invokeTarget', '调用目标', 4),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'cron_expression', 'cronExpression', 'Cron 表达式', 5),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'misfire_policy', 'misfirePolicy', '执行策略', 6),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'concurrent', 'concurrent', '并发', 7),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'status', 'status', '状态', 8),

       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'channel_name', 'channelName', '系统', 1),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'api_name', 'apiName', '接口', 2),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'direction', 'direction', '方向', 3),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'operation_type', 'operationType', '类型', 4),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'request_method', 'requestMethod', '方式', 5),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'request_path', 'requestPath', '请求地址', 6),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'batch_enabled', 'batchEnabled', '分批', 7),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'enabled', 'enabled', '状态', 8);

/* 接口实际返回、但旧页面尚未展示的安全字段。敏感凭证和原始报文不进入列权限。 */
insert into tmp_system_page_column_inventory
(page_name, route_name, page_path, source_table, source_column, column_code, column_name, order_num)
values ('系统模块管理', 'systems', 'systems', 'sys_system', 'create_by', 'createBy', '创建人', 11),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'update_by', 'updateBy', '更新人', 12),
       ('系统模块管理', 'systems', 'systems', 'sys_system', 'update_time', 'updateTime', '更新时间', 13),

       ('菜单管理', 'menus', 'menus', 'sys_menu', 'menu_id', 'menuId', '菜单编号', 11),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'parent_id', 'parentId', '上级菜单', 12),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'icon', 'icon', '图标', 14),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'is_frame', 'isFrame', '外链', 18),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'is_cache', 'isCache', '缓存', 19),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'visible', 'visible', '显示', 20),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'create_by', 'createBy', '创建人', 21),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'create_time', 'createTime', '创建时间', 22),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'update_by', 'updateBy', '更新人', 23),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'update_time', 'updateTime', '更新时间', 24),
       ('菜单管理', 'menus', 'menus', 'sys_menu', 'remark', 'remark', '备注', 25),

       ('页面管理', 'pages', 'pages', 'sys_page', 'page_id', 'pageId', '页面编号', 11),
       ('页面管理', 'pages', 'pages', 'sys_menu_page', 'system_id', 'systemId', '系统编号', 12),
       ('页面管理', 'pages', 'pages', 'sys_menu_page', 'menu_id', 'menuId', '菜单编号', 13),
       ('页面管理', 'pages', 'pages', 'sys_page', 'parent_id', 'parentId', '父页面', 14),
       ('页面管理', 'pages', 'pages', 'sys_page', 'query', 'query', '路由参数', 15),
       ('页面管理', 'pages', 'pages', 'sys_page', 'route_name', 'routeName', '路由名称', 16),
       ('页面管理', 'pages', 'pages', 'sys_page', 'is_frame', 'isFrame', '外链', 17),
       ('页面管理', 'pages', 'pages', 'sys_page', 'is_cache', 'isCache', '缓存', 18),
       ('页面管理', 'pages', 'pages', 'sys_page', 'visible', 'visible', '显示', 19),
       ('页面管理', 'pages', 'pages', 'sys_page', 'icon', 'icon', '图标', 20),
       ('页面管理', 'pages', 'pages', 'sys_page', 'create_by', 'createBy', '创建人', 21),
       ('页面管理', 'pages', 'pages', 'sys_page', 'create_time', 'createTime', '创建时间', 22),
       ('页面管理', 'pages', 'pages', 'sys_page', 'update_by', 'updateBy', '更新人', 23),
       ('页面管理', 'pages', 'pages', 'sys_page', 'update_time', 'updateTime', '更新时间', 24),
       ('页面管理', 'pages', 'pages', 'sys_page', 'remark', 'remark', '备注', 25),

       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'btn_id', 'btnId', '按钮编号', 11),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'create_by', 'createBy', '创建人', 12),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'update_by', 'updateBy', '更新人', 13),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'update_time', 'updateTime', '更新时间', 14),
       ('按钮管理', 'buttons', 'buttons', 'sys_btn', 'remark', 'remark', '备注', 15),

       ('列管理', 'columns', 'columns', 'sys_column', 'column_id', 'columnId', '列编号', 11),
       ('列管理', 'columns', 'columns', 'sys_column', 'create_by', 'createBy', '创建人', 12),
       ('列管理', 'columns', 'columns', 'sys_column', 'update_by', 'updateBy', '更新人', 13),
       ('列管理', 'columns', 'columns', 'sys_column', 'update_time', 'updateTime', '更新时间', 14),
       ('列管理', 'columns', 'columns', 'sys_column', 'remark', 'remark', '备注', 15),

       ('用户管理', 'users', 'users', 'sys_user', 'dept_id', 'deptId', '部门编号', 11),
       ('用户管理', 'users', 'users', 'sys_user', 'user_type', 'userType', '用户类型', 12),
       ('用户管理', 'users', 'users', 'sys_user', 'email', 'email', '邮箱', 13),
       ('用户管理', 'users', 'users', 'sys_user', 'sex', 'sex', '性别', 14),
       ('用户管理', 'users', 'users', 'sys_user', 'login_ip', 'loginIp', '最后登录IP', 15),
       ('用户管理', 'users', 'users', 'sys_user', 'login_date', 'loginDate', '最后登录时间', 16),
       ('用户管理', 'users', 'users', 'sys_user', 'pwd_update_date', 'pwdUpdateDate', '密码更新时间', 17),
       ('用户管理', 'users', 'users', 'sys_user', 'create_by', 'createBy', '创建人', 18),
       ('用户管理', 'users', 'users', 'sys_user', 'update_by', 'updateBy', '更新人', 19),
       ('用户管理', 'users', 'users', 'sys_user', 'update_time', 'updateTime', '更新时间', 20),
       ('用户管理', 'users', 'users', 'sys_user', 'remark', 'remark', '备注', 21),

       ('角色管理', 'roles', 'roles', 'sys_role', 'role_id', 'roleId', '角色编号', 11),
       ('角色管理', 'roles', 'roles', 'sys_role', 'data_scope', 'dataScope', '数据范围', 12),
       ('角色管理', 'roles', 'roles', 'sys_role', 'menu_check_strictly', 'menuCheckStrictly', '菜单级联', 13),
       ('角色管理', 'roles', 'roles', 'sys_role', 'dept_check_strictly', 'deptCheckStrictly', '部门级联', 14),
       ('角色管理', 'roles', 'roles', 'sys_role', 'create_by', 'createBy', '创建人', 15),
       ('角色管理', 'roles', 'roles', 'sys_role', 'create_time', 'createTime', '创建时间', 16),
       ('角色管理', 'roles', 'roles', 'sys_role', 'update_by', 'updateBy', '更新人', 17),
       ('角色管理', 'roles', 'roles', 'sys_role', 'update_time', 'updateTime', '更新时间', 18),
       ('角色管理', 'roles', 'roles', 'sys_role', 'remark', 'remark', '备注', 19),

       ('分配用户', 'role-users', 'role-users', 'sys_user', 'create_time', 'createTime', '创建时间', 7),

       ('部门管理', 'depts', 'depts', 'sys_dept', 'dept_id', 'deptId', '部门编号', 11),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'parent_id', 'parentId', '上级部门', 12),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'ancestors', 'ancestors', '祖级列表', 13),
       ('部门管理', 'depts', 'depts', 'sys_dept', 'create_by', 'createBy', '创建人', 14),

       ('岗位管理', 'posts', 'posts', 'sys_post', 'create_by', 'createBy', '创建人', 11),
       ('岗位管理', 'posts', 'posts', 'sys_post', 'remark', 'remark', '备注', 12),

       ('字典管理', 'dicts', 'dicts', 'sys_dict_type', 'create_by', 'createBy', '创建人', 11),

       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'dict_type', 'dictType', '字典类型', 11),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'css_class', 'cssClass', '样式属性', 12),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'create_by', 'createBy', '创建人', 13),
       ('字典数据', 'dict-data', 'dict-data', 'sys_dict_data', 'remark', 'remark', '备注', 14),

       ('参数设置', 'configs', 'configs', 'sys_config', 'create_by', 'createBy', '创建人', 11),
       ('参数设置', 'configs', 'configs', 'sys_config', 'update_by', 'updateBy', '更新人', 12),
       ('参数设置', 'configs', 'configs', 'sys_config', 'update_time', 'updateTime', '更新时间', 13),

       ('通知公告', 'notices', 'notices', 'sys_notice', 'update_by', 'updateBy', '更新人', 11),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'update_time', 'updateTime', '更新时间', 12),
       ('通知公告', 'notices', 'notices', 'sys_notice', 'remark', 'remark', '备注', 13),

       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'method', 'method', '方法名称', 11),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'operator_type', 'operatorType', '操作类别', 12),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'dept_name', 'deptName', '部门名称', 13),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'oper_url', 'operUrl', '请求地址', 14),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'error_msg', 'errorMsg', '错误消息', 15),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'create_by', 'createBy', '创建人', 16),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'create_time', 'createTime', '创建时间', 17),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'update_by', 'updateBy', '更新人', 18),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'update_time', 'updateTime', '更新时间', 19),
       ('操作日志', 'operlogs', 'operlogs', 'sys_oper_log', 'remark', 'remark', '备注', 20),

       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'create_by', 'createBy', '创建人', 11),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'update_by', 'updateBy', '更新人', 12),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'update_time', 'updateTime', '更新时间', 13),
       ('租户管理', 'tenants', 'tenants', 'sys_tenant', 'remark', 'remark', '备注', 14),

       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'max_active', 'maxActive',
        '最大活动连接', 11),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'max_wait', 'maxWait',
        '最大等待时间', 12),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'create_by', 'createBy',
        '创建人', 13),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'update_by', 'updateBy',
        '更新人', 14),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'update_time',
        'updateTime', '更新时间', 15),
       ('数据源配置', 'data-source-configs', 'data-source-configs', 'sys_data_source_config', 'remark', 'remark',
        '备注', 16),

       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'delivery_id', 'deliveryId', '投递标识', 11),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'message_group', 'messageGroup', '消息分组', 12),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'send_type', 'sendType', '发送类型', 13),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'consume_mode', 'consumeMode', '消费模式', 14),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'consume_required', 'consumeRequired', '需要消费',
        15),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'consume_status', 'consumeStatus', '消费状态', 16),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'consumed_time', 'consumedTime', '消费时间', 17),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'consume_error_message', 'consumeErrorMessage',
        '消费错误', 18),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'create_by', 'createBy', '创建人', 19),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'create_time', 'createTime', '创建时间', 20),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'update_by', 'updateBy', '更新人', 21),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'update_time', 'updateTime', '更新时间', 22),
       ('消息管理', 'messages', 'messages', 'sys_message_outbox', 'remark', 'remark', '备注', 23),

       ('定时任务', 'jobs', 'jobs', 'sys_job', 'create_by', 'createBy', '创建人', 11),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'create_time', 'createTime', '创建时间', 12),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'update_by', 'updateBy', '更新人', 13),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'update_time', 'updateTime', '更新时间', 14),
       ('定时任务', 'jobs', 'jobs', 'sys_job', 'remark', 'remark', '备注', 15),

       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'id', 'id', '配置编号', 11),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'channel_code', 'channelCode', '系统编码', 12),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'api_code', 'apiCode', '接口编码', 13),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'base_url', 'baseUrl', '基础地址', 14),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'batch_param_position', 'batchParamPosition',
        '批次参数位置', 15),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'batch_no_param', 'batchNoParam', '批次序号参数',
        16),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'batch_size_param', 'batchSizeParam',
        '批次数量参数', 17),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'batch_start_no', 'batchStartNo', '起始批次',
        18),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'batch_size', 'batchSize', '单批数量', 19),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'max_batch_count', 'maxBatchCount', '最大批次数',
        20),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'connect_timeout', 'connectTimeout', '连接超时',
        21),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'read_timeout', 'readTimeout', '读取超时', 22),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'sort_order', 'sortOrder', '执行顺序', 23),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'create_by', 'createBy', '创建人', 24),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'create_time', 'createTime', '创建时间', 25),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'update_by', 'updateBy', '更新人', 26),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'update_time', 'updateTime', '更新时间', 27),
       ('系统接口', 'interfaces', 'interfaces', 'sys_integration_api', 'remark', 'remark', '备注', 28);

/* 参数设置页面沿用系统页面迁移后的固定 page_id，后续列同步按 page_id 关联。 */
update tmp_system_page_column_inventory
set page_id = 106
where route_name = 'configs';

update tmp_system_page_column_inventory
set column_name = '最小空闲连接'
where route_name = 'data-source-configs'
  and column_code = 'minIdle';

update tmp_system_page_column_inventory
set column_name = '请求路径'
where route_name = 'interfaces'
  and column_code = 'requestPath';

update tmp_system_page_column_inventory
set column_name = case column_code
                      when 'channelName' then '系统名称'
                      when 'apiName' then '接口名称'
                      else column_name
    end
where route_name = 'interfaces'
  and column_code in ('channelName', 'apiName');

/* 旧版本的全局 column_code 唯一索引与页面级列权限冲突，存在时改为页面内唯一。 */
set
@drop_global_column_code_index := (
    select if(count(*) > 0,
              'alter table sys_column drop index uk_sys_column_code',
              'select 1')
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'sys_column'
      and index_name = 'uk_sys_column_code'
);
prepare drop_global_column_code_index_stmt from @drop_global_column_code_index;
execute drop_global_column_code_index_stmt;
deallocate prepare drop_global_column_code_index_stmt;

start transaction;

insert into sys_column(page_id, column_code, column_name, order_num, status,
                       `create_by`, `create_time`, `update_by`, `update_time`)
select distinct p.page_id,
                inventory.column_code,
                inventory.column_name,
                inventory.order_num,
                '0',
                'system',
                sysdate(),
                '',
                null
from tmp_system_page_column_inventory inventory,
     information_schema.columns source_field,
     sys_page p
where source_field.table_schema = database()
  and source_field.table_name = inventory.source_table
  and source_field.column_name = inventory.source_column
  and p.status = '0'
  and (p.page_id = inventory.page_id
      or (inventory.page_id is null and p.page_name = inventory.page_name)
      or (inventory.page_id is null and p.route_name = inventory.route_name)
      or (inventory.page_id is null and p.path = inventory.page_path))
  and p.page_id in (
    select menu_page_scope.page_id
    from sys_menu_page menu_page_scope
             join sys_system_menu system_menu_scope
                  on system_menu_scope.menu_id = menu_page_scope.menu_id
             join sys_system system_scope
                  on system_scope.system_id = system_menu_scope.system_id
    where system_scope.system_type = '0'
      and system_scope.status = '0'
)
  and not exists (select 1
                  from sys_column existing
                  where existing.page_id = p.page_id
                    and existing.column_code = inventory.column_code);

update sys_column target
    join sys_page p
on p.page_id = target.page_id
    join tmp_system_page_column_inventory inventory
    on (p.page_id = inventory.page_id
    or (inventory.page_id is null and p.page_name = inventory.page_name)
    or (inventory.page_id is null and p.route_name = inventory.route_name)
    or (inventory.page_id is null and p.path = inventory.page_path))
    and target.column_code = inventory.column_code
    join information_schema.columns source_field
    on source_field.table_schema = database()
    and source_field.table_name = inventory.source_table
    and source_field.column_name = inventory.source_column
    set target.column_name = inventory.column_name, target.order_num = inventory.order_num, target.status = '0', target.update_by = 'system', target.update_time = sysdate(), target.remark = '依据系统页面、接口返回对象及数据库字段同步';

/* 保留最早的列定义，并将历史角色授权迁移到保留记录。 */
drop
temporary table if exists tmp_duplicate_system_columns;
create
temporary table tmp_duplicate_system_columns
(
    column_id          bigint not null primary key,
    retained_column_id bigint not null
);

insert into tmp_duplicate_system_columns(column_id, retained_column_id)
select duplicate_column.column_id, retained.column_id
from sys_column duplicate_column
         join (select page_id, column_code, min(column_id) column_id
               from sys_column
               group by page_id, column_code
               having count(*) > 1) retained
              on retained.page_id = duplicate_column.page_id
                  and retained.column_code = duplicate_column.column_code
where duplicate_column.column_id <> retained.column_id;

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select role_column.role_id,
       role_column.system_id,
       role_column.menu_id,
       role_column.page_id,
       duplicate_map.retained_column_id
from sys_role_column role_column
         join tmp_duplicate_system_columns duplicate_map on duplicate_map.column_id = role_column.column_id;

delete
role_column
from sys_role_column role_column
join tmp_duplicate_system_columns duplicate_map on duplicate_map.column_id = role_column.column_id;

delete
duplicate_column
from sys_column duplicate_column
join tmp_duplicate_system_columns duplicate_map on duplicate_map.column_id = duplicate_column.column_id;

drop
temporary table if exists tmp_duplicate_system_columns;
drop
temporary table if exists tmp_system_page_column_inventory;
commit;

set
@add_page_column_unique_index := (
    select if(count(*) = 0,
              'alter table sys_column add unique key uk_sys_column_page_code (page_id, column_code)',
              'select 1')
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'sys_column'
      and index_name = 'uk_sys_column_page_code'
);
prepare add_page_column_unique_index_stmt from @add_page_column_unique_index;
execute add_page_column_unique_index_stmt;
deallocate prepare add_page_column_unique_index_stmt;

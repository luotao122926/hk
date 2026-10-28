-- 04_系统工具必要初始化数据
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `sys_calculation_rule` (`rule_id`, `rule_code`, `rule_name`, `expression`, `result_type`, `decimal_scale`,
                                    `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       'QTY_TO_PB',
       'qty转pb',
       'qty * 1024',
       'NUMBER',
       2,
       '0',
       'admin',
       '2026-08-19 13:58:08',
       '',
       '2026-08-19 15:32:02',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_calculation_rule` WHERE `rule_id` <=> 1);

INSERT INTO `sys_calculation_rule` (`rule_id`, `rule_code`, `rule_name`, `expression`, `result_type`, `decimal_scale`,
                                    `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2,
       'PB_TO_QTY',
       'pb转qty',
       'pb/1024',
       'NUMBER',
       4,
       '0',
       'admin',
       '2026-08-19 14:44:53',
       'admin',
       '2026-08-19 16:02:35',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_calculation_rule` WHERE `rule_id` <=> 2);

INSERT INTO `sys_calculation_rule_input` (`input_id`, `rule_id`, `input_name`, `input_label`, `input_type`,
                                          `decimal_scale`, `required_flag`, `default_value`, `order_num`, `status`,
                                          `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       1,
       'qty',
       '数量',
       'NUMBER',
       2,
       1,
       NULL,
       1,
       '0',
       'admin',
       '2026-08-19 13:58:08',
       'system',
       '2026-08-19 16:00:39',
       '由计算规则输入参数定义迁移' WHERE NOT EXISTS (SELECT 1 FROM `sys_calculation_rule_input` WHERE `input_id` <=> 1);

INSERT INTO `sys_calculation_rule_input` (`input_id`, `rule_id`, `input_name`, `input_label`, `input_type`,
                                          `decimal_scale`, `required_flag`, `default_value`, `order_num`, `status`,
                                          `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 4,
       2,
       'pb',
       'pb数量',
       'NUMBER',
       4,
       1,
       NULL,
       1,
       '0',
       'admin',
       '2026-08-19 16:02:35',
       NULL,
       NULL,
       '由计算规则输入参数定义迁移' WHERE NOT EXISTS (SELECT 1 FROM `sys_calculation_rule_input` WHERE `input_id` <=> 4);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       '主框架页-默认皮肤样式名称',
       'sys.index.skinName',
       'skin-blue',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 1);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2,
       '用户管理-账号初始密码',
       'sys.user.initPassword',
       COALESCE(@HK_DEFAULT_USER_PASSWORD, ''),
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '初始化密码 123456' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 2);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 3,
       '主框架页-侧边栏主题',
       'sys.index.sideTheme',
       'theme-dark',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '深色主题theme-dark，浅色主题theme-light' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 3);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 4,
       '账号自助-是否开启用户注册功能',
       'sys.account.registerUser',
       'false',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '是否开启注册用户功能（true开启，false关闭）' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 4);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 5,
       '用户登录-黑名单列表',
       'sys.login.blackIPList',
       '',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 5);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 6,
       '用户管理-初始密码修改策略',
       'sys.account.initPasswordModify',
       '1',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 6);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 7,
       '用户管理-账号密码更新周期',
       'sys.account.passwordValidateDays',
       '0',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 7);

INSERT INTO `sys_config` (`config_id`, `config_name`, `config_key`, `config_value`, `config_type`, `create_by`,
                          `create_time`, `update_by`, `update_time`, `remark`)
SELECT 8,
       '用户管理-密码字符范围',
       'sys.account.chrtype',
       '0',
       'Y',
       'admin',
       '2026-07-09 15:34:56',
       '',
       NULL,
       '默认任意字符范围，0任意（密码可以输入任意字符），1数字（密码只能为0-9数字），2英文字母（密码只能为a-z和A-Z字母），3字母和数字（密码必须包含字母，数字）,4字母数字和特殊字符（目前支持的特殊字符包括：~!@#$%^&*()-=_+）' WHERE NOT EXISTS (SELECT 1 FROM `sys_config` WHERE `config_id` <=> 8);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 1,
       1,
       '男',
       '0',
       'sys_user_sex',
       '',
       '',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '性别男' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 1);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 2,
       2,
       '女',
       '1',
       'sys_user_sex',
       '',
       '',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '性别女' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 2);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 3,
       3,
       '未知',
       '2',
       'sys_user_sex',
       '',
       '',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '性别未知' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 3);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 4,
       1,
       '显示',
       '0',
       'sys_show_hide',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '显示菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 4);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 5,
       2,
       '隐藏',
       '1',
       'sys_show_hide',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '隐藏菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 5);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 6,
       1,
       '正常',
       '0',
       'sys_normal_disable',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '正常状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 6);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 7,
       2,
       '停用',
       '1',
       'sys_normal_disable',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '停用状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 7);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 8,
       1,
       '正常',
       '0',
       'sys_job_status',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '正常状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 8);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 9,
       2,
       '暂停',
       '1',
       'sys_job_status',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '停用状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 9);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 10,
       1,
       '默认',
       'DEFAULT',
       'sys_job_group',
       '',
       '',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '默认分组' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 10);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 11,
       2,
       '系统',
       'SYSTEM',
       'sys_job_group',
       '',
       '',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '系统分组' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 11);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 12,
       1,
       '是',
       'Y',
       'sys_yes_no',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '系统默认是' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 12);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 13,
       2,
       '否',
       'N',
       'sys_yes_no',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '系统默认否' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 13);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 14,
       1,
       '通知',
       '1',
       'sys_notice_type',
       '',
       'warning',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '通知' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 14);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 15,
       2,
       '公告',
       '2',
       'sys_notice_type',
       '',
       'success',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '公告' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 15);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 16,
       1,
       '正常',
       '0',
       'sys_notice_status',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '正常状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 16);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 17,
       2,
       '关闭',
       '1',
       'sys_notice_status',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '关闭状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 17);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 18,
       99,
       '其他',
       '0',
       'sys_oper_type',
       '',
       'info',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '其他操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 18);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 19,
       1,
       '新增',
       '1',
       'sys_oper_type',
       '',
       'info',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '新增操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 19);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 20,
       2,
       '修改',
       '2',
       'sys_oper_type',
       '',
       'info',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '修改操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 20);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 21,
       3,
       '删除',
       '3',
       'sys_oper_type',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '删除操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 21);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 22,
       4,
       '授权',
       '4',
       'sys_oper_type',
       '',
       'primary',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '授权操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 22);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 23,
       5,
       '导出',
       '5',
       'sys_oper_type',
       '',
       'warning',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '导出操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 23);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 24,
       6,
       '导入',
       '6',
       'sys_oper_type',
       '',
       'warning',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '导入操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 24);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 25,
       7,
       '强退',
       '7',
       'sys_oper_type',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '强退操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 25);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 26,
       8,
       '生成代码',
       '8',
       'sys_oper_type',
       '',
       'warning',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '生成操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 26);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 27,
       9,
       '清空数据',
       '9',
       'sys_oper_type',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '清空操作' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 27);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 28,
       1,
       '成功',
       '0',
       'sys_common_status',
       '',
       'primary',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '正常状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 28);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 29,
       2,
       '失败',
       '1',
       'sys_common_status',
       '',
       'danger',
       'N',
       '0',
       'admin',
       '2026-07-09 15:34:55',
       '',
       NULL,
       '停用状态' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 29);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 100,
       0,
       '系统',
       'system',
       'workflow_business_type',
       '',
       'default',
       'Y',
       '0',
       'admin',
       '2026-09-29 16:11:58',
       'admin',
       '2026-09-29 16:11:58',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 100);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 101,
       0,
       '需求',
       'demand',
       'workflow_business_type',
       '',
       'default',
       'N',
       '0',
       'admin',
       '2026-09-29 16:12:12',
       'admin',
       '2026-09-29 16:12:12',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 101);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 102,
       0,
       '基础数据',
       'basic-data',
       'workflow_business_type',
       '',
       'default',
       'N',
       '0',
       'admin',
       '2026-09-29 16:12:35',
       'admin',
       '2026-09-29 16:12:35',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 102);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 103,
       0,
       '三方接口',
       'integration',
       'workflow_business_type',
       '',
       'default',
       'N',
       '0',
       'admin',
       '2026-09-29 16:13:16',
       'admin',
       '2026-09-29 16:13:16',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 103);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 104,
       0,
       '定时任务',
       'job',
       'workflow_business_type',
       '',
       'default',
       'N',
       '0',
       'admin',
       '2026-09-29 16:13:29',
       'admin',
       '2026-09-29 16:13:29',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 104);

INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`,
                             `list_class`, `is_default`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 105,
       0,
       '算法',
       'algorithm',
       'workflow_business_type',
       '',
       'default',
       'N',
       '0',
       'admin',
       '2026-09-29 16:13:46',
       'admin',
       '2026-09-29 16:13:46',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_data` WHERE `dict_code` <=> 105);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 1,
       '用户性别',
       'sys_user_sex',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '用户性别列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 1);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 2,
       '菜单状态',
       'sys_show_hide',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '菜单状态列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 2);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 3,
       '系统开关',
       'sys_normal_disable',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '系统开关列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 3);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 4,
       '任务状态',
       'sys_job_status',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '任务状态列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 4);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 5,
       '任务分组',
       'sys_job_group',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '任务分组列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 5);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 6,
       '系统是否',
       'sys_yes_no',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '系统是否列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 6);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 7,
       '通知类型',
       'sys_notice_type',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '通知类型列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 7);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 8,
       '通知状态',
       'sys_notice_status',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '通知状态列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 8);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 9,
       '操作类型',
       'sys_oper_type',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '操作类型列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 9);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 10,
       '系统状态',
       'sys_common_status',
       '0',
       'admin',
       '2026-07-09 15:34:54',
       '',
       NULL,
       '登录状态列表' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 10);

INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `create_by`, `create_time`, `update_by`,
                             `update_time`, `remark`)
SELECT 100,
       '工作流业务类型',
       'workflow_business_type',
       '0',
       'system',
       '2026-09-29 16:05:20',
       '',
       NULL,
       '流程定义业务类型下拉选项' WHERE NOT EXISTS (SELECT 1 FROM `sys_dict_type` WHERE `dict_id` <=> 100);

COMMIT;

-- 2026-10-26：物料计量单位数据字典，编码保存到 item.uom，界面显示字典标签。
START TRANSACTION;
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
SELECT '物料计量单位',
       'item_uom',
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据使用的单位编码' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type='item_uom');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, is_default, status, create_by, create_time,
                           update_by, update_time, remark)
SELECT 1,
       '件',
       'PCS',
       'item_uom',
       'N',
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料计量单位' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='item_uom' AND dict_value='PCS');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, is_default, status, create_by, create_time,
                           update_by, update_time, remark)
SELECT 2,
       '千克',
       'KG',
       'item_uom',
       'N',
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料计量单位' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='item_uom' AND dict_value='KG');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, is_default, status, create_by, create_time,
                           update_by, update_time, remark)
SELECT 3,
       '米',
       'M',
       'item_uom',
       'N',
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料计量单位' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='item_uom' AND dict_value='M');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, is_default, status, create_by, create_time,
                           update_by, update_time, remark)
SELECT 4,
       '套',
       'SET',
       'item_uom',
       'N',
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料计量单位' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type='item_uom' AND dict_value='SET');
COMMIT;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_calculation_rule_input` a JOIN `sys_calculation_rule` b
ON a.`rule_id`=b.`rule_id` SET a.`rule_code`=b.`rule_code`, a.`rule_name`=b.`rule_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_dict_data` a JOIN `sys_dict_type` b
ON CONVERT (a.`dict_type` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`dict_type` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`dict_type_id`=b.`dict_id`, a.`dict_type_name`=b.`dict_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_notice_read` a JOIN `sys_notice` b
ON a.`notice_id`=b.`notice_id` SET a.`notice_title`=b.`notice_title`;
UPDATE `sys_notice_read` a JOIN `sys_user` b
ON a.`user_id`=b.`user_id` SET a.`user_name`=b.`user_name`, a.`nick_name`=b.`nick_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_user_favorite_page` a JOIN `sys_system` b
ON a.`system_id`=b.`system_id` SET a.`system_code`=b.`system_code`, a.`system_name`=b.`system_name`;
UPDATE `sys_user_favorite_page` a JOIN `sys_menu` b
ON a.`menu_id`=b.`menu_id` SET a.`menu_name`=b.`menu_name`;
UPDATE `sys_user_favorite_page` a JOIN `sys_page` b
ON a.`page_id`=b.`page_id` SET a.`page_name`=b.`page_name`;
UPDATE `sys_user_favorite_page` a JOIN `sys_user` b
ON a.`user_id`=b.`user_id` SET a.`user_name`=b.`user_name`, a.`nick_name`=b.`nick_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_user_preference` a JOIN `sys_user` b
ON a.`user_id`=b.`user_id` SET a.`user_name`=b.`user_name`, a.`nick_name`=b.`nick_name`;

create table if not exists sys_user_preference
(
    preference_id
    bigint
    not
    null
    auto_increment
    comment
    '配置标识',
    user_id
    bigint
    not
    null
    comment
    '用户标识',
    preference_key
    varchar
(
    64
) not null comment '配置键',
    preference_value text not null comment '配置值',
    create_by varchar
(
    64
) null comment '创建者',
    create_time datetime null comment '创建时间',
    update_by varchar
(
    64
) null comment '更新者',
    update_time datetime null comment '更新时间',
    remark varchar
(
    500
) null comment '备注',
    primary key
(
    preference_id
),
    unique key uk_user_preference
(
    user_id,
    preference_key
),
    key idx_user_preference_user
(
    user_id
)
    ) comment '用户个性化配置表';

alter table sys_user_preference
    modify column preference_value text not null comment '配置值';

update sys_user_preference
set preference_value = case preference_value
                           when 'default'
                               then '{"version":1,"themeId":"default","themeName":"默认","tokens":{"pageBackground":"radial-gradient(circle at 86% 8%, rgba(34, 197, 94, 0.15), transparent 30%), linear-gradient(180deg, #f8fbff 0%, #eef4f7 100%)","menuBackground":"radial-gradient(circle at 18% 8%, rgba(34, 197, 94, 0.16), transparent 34%), linear-gradient(180deg, #07111f 0%, #0b1726 62%, #111827 100%)","buttonBackground":"#0788b5","buttonText":"#ffffff","accent":"#0788b5","sidebarText":"#dbeafe","sidebarTextSoft":"rgba(219, 234, 254, .68)","sidebarBorder":"rgba(226, 232, 240, .1)","sidebarHover":"rgba(255, 255, 255, .1)","sidebarActive":"rgba(255, 255, 255, .12)"}}'
                           when 'sky'
                               then '{"version":1,"themeId":"sky","themeName":"天空蓝","tokens":{"pageBackground":"#f1f8fd","menuBackground":"#eef8fc","buttonBackground":"#2b9ec6","buttonText":"#ffffff","accent":"#1689b5","sidebarText":"#244254","sidebarTextSoft":"#475569","sidebarBorder":"rgba(148, 163, 184, .22)","sidebarHover":"rgba(7, 136, 181, .08)","sidebarActive":"rgba(7, 136, 181, .14)"}}'
                           when 'mint'
                               then '{"version":1,"themeId":"mint","themeName":"薄荷绿","tokens":{"pageBackground":"#f2faf7","menuBackground":"#effaf6","buttonBackground":"#249a78","buttonText":"#ffffff","accent":"#168569","sidebarText":"#244254","sidebarTextSoft":"#475569","sidebarBorder":"rgba(148, 163, 184, .22)","sidebarHover":"rgba(36, 154, 120, .08)","sidebarActive":"rgba(36, 154, 120, .14)"}}'
                           when 'lavender'
                               then '{"version":1,"themeId":"lavender","themeName":"淡紫灰","tokens":{"pageBackground":"#f7f6fb","menuBackground":"#f5f3fb","buttonBackground":"#7568b6","buttonText":"#ffffff","accent":"#6659a6","sidebarText":"#244254","sidebarTextSoft":"#475569","sidebarBorder":"rgba(148, 163, 184, .22)","sidebarHover":"rgba(117, 104, 182, .08)","sidebarActive":"rgba(117, 104, 182, .14)"}}'
                           when 'warm'
                               then '{"version":1,"themeId":"warm","themeName":"暖灰白","tokens":{"pageBackground":"#faf9f6","menuBackground":"#f8f7f3","buttonBackground":"#9a7455","buttonText":"#ffffff","accent":"#826044","sidebarText":"#244254","sidebarTextSoft":"#475569","sidebarBorder":"rgba(148, 163, 184, .22)","sidebarHover":"rgba(154, 116, 85, .08)","sidebarActive":"rgba(154, 116, 85, .14)"}}'
                           else preference_value
    end
where preference_key = 'workspace.theme'
  and preference_value in ('default', 'sky', 'mint', 'lavender', 'warm');

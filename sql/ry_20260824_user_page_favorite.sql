create table if not exists sys_user_favorite_page
(
    favorite_id
    bigint
    not
    null
    auto_increment
    comment
    '收藏标识',
    user_id
    bigint
    not
    null
    comment
    '用户标识',
    system_id
    bigint
    not
    null
    comment
    '系统标识',
    menu_id
    bigint
    not
    null
    comment
    '菜单标识',
    page_id
    bigint
    not
    null
    comment
    '页面标识',
    order_num
    int
    not
    null
    default
    0
    comment
    '显示顺序',
    create_by
    varchar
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
    favorite_id
),
    unique key uk_user_favorite_page_context
(
    user_id,
    system_id,
    menu_id,
    page_id
),
    key idx_user_favorite_page_order
(
    user_id,
    order_num
)
    ) comment '用户页面收藏表';

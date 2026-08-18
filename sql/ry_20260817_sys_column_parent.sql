-- 页面列增加父节点，用于构建任意层级的多重表头。
alter table sys_column
    add column parent_id bigint not null default 0 comment '父列节点标识，顶层节点为0'
        after page_id,
    add index idx_sys_column_page_parent (page_id, parent_id);

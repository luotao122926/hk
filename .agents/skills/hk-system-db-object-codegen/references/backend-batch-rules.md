# 批量持久化规范

- 批量方法固定使用 `BatchMapper<T>` 提供的 `batchInsert` 和 `batchUpdate` 默认方法；默认每批 500 条，调用方可传入正数批大小，非正数必须拒绝。
- XML 方法固定命名为 `executeBatchInsert` 和 `executeBatchUpdate`，只负责处理当前分片，不负责再次分片。
- `executeBatchInsert` 必须生成一条多值 `insert into ... values (...), (...)`；禁止使用分号拼接多条 SQL，也不能把 JDBC
  批执行误当作多值 SQL。
- `executeBatchUpdate` 必须使用一条 `update`、主键 `CASE WHEN` 和 `where primary_key in (...)` 完成当前分片更新。
- 树形复制使用数据库生成 ID 时，先批量插入临时父级关系，取得新 ID 后在内存重建父子关系，再批量更新并生成关联记录；整个操作放在一个可回滚事务中。

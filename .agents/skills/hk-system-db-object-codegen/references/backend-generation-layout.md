# 后端生成结构与命名

## 交付结构

生成新类型前必须按领域名称、数据库表、接口路径和现有调用方检索已有代码。已有同领域类型可自然承接新增方法时，直接扩展原类型和对应
XML，不为单个查询或单个接口生成平行薄层。

完整数据库对象通常包含以下同名类型，均位于持久化职责所属业务模块：

- `domain/Xxx.java`：数据库实体。
- `dto/XxxDTO.java`：请求或查询 DTO（只有契约需要时生成）。
- `vo/XxxVO.java`：接口返回 VO（只有存在返回投影或关联展示时生成）。
- `convert/XxxConvert.java`：实体、DTO、VO 的模块内转换器（只有实际转换时生成）。
- `controller/XxxController.java`：列表、详情、新增、修改、删除等接口。
- `service/IXxxService.java` 与 `service/impl/XxxServiceImpl.java`：业务接口及实现。
- `mapper/XxxMapper.java` 与资源目录下对应的 `XxxMapper.xml`：持久化接口和 SQL 映射。

不需要的对象不创建；迁移时完全无调用且不属于远程契约的空壳类型应删除，不为兼容旧设计保留无效层。

只有下列边界至少一项明确不同时，才新增独立 Mapper、Service、Controller 或 Feign 契约：

- 领域职责不同，合并会破坏原类型的单一领域语义。
- 数据源或持久化对象不同，无法由现有 Mapper/XML 正常承接。
- 事务边界不同，需要独立控制事务和一致性。
- 对外契约具有独立版本、权限或演进周期。

## 命名

- Java 类型从表名转换为 PascalCase；表名的业务前缀按现有领域约定保留。
- 数据库下划线字段转换为 lowerCamelCase；主键和批量删除路径使用明确的单复数形式。
- Service 接口命名为 `IXxxService`，实现命名为 `XxxServiceImpl`，Mapper 命名为 `XxxMapper`，XML 的 namespace 使用 Mapper
  全限定名。
- Controller 路径使用业务名称的小写片段；字段、方法和资源名称表达实际业务含义，不使用无意义缩写。
- 复杂查询方法使用 `selectXxxList`、`checkXxxUnique` 等能表达意图的名称，不为 MyBatis-Plus 已有方法另起同义包装。

## 生成顺序

1. 先确定实体字段和主键映射，再确定 DTO/VO 契约及转换边界。
2. 根据列表、唯一性、树结构或统计需求定义 Mapper 方法和 XML。
3. 实现 Service 接口和事务内业务逻辑，最后实现 Controller 的参数校验、分页和审计字段处理。
4. 同时存在页面时，再生成资源 SQL 并核对前后端字段、按钮和列编码。

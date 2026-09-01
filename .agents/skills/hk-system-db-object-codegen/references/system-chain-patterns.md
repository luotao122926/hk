# hk-system Backend Chain Patterns

Use this reference when generating a database-object backend chain under `hk-system`.

## Entity

- Package: `com.hk.system.domain`.
- Extend `BaseEntity` unless the closest existing object uses a specialized base class.
- Add `@Getter`, `@Setter`, and `@TableName("table_name")`.
- Primary key:

```java
@TableId(value = "post_id", type = IdType.AUTO)
private Long postId;
```

- Add Chinese JavaDoc to every field.
- Add validation annotations only when the table/business rule clearly requires them:
    - `@NotBlank(message = "...不能为空")`
    - `@Size(min = 0, max = N, message = "...不能超过N个字符")`
- Add `@Excel` annotations only when export/import is in scope or a nearby object with the same management style uses
  it.
- Add `toString()` with `ToStringBuilder` when following older system entities such as `Config`; otherwise keep the
  newer local entity style if the closest object omits it.

## Controller

- Package: `com.hk.system.controller`.
- Extend `BaseController`.
- Use `@RestController` and `@RequestMapping("/xxx")`.
- Inject services with `@Resource`.
- Standard methods:
    - `GET /list`: 仅接收一个实体或 DTO 查询对象，调用 `startPage()`、service `selectXxxList(query)` 并返回
      `getDataTable(list)`；不得附加独立查询参数。
        - `GET /{id}`: return `success(service.getById(id))`.
        - `POST`: validate uniqueness, set `createBy`, call `service.save(entity)`.
        - `PUT`: validate uniqueness, set `updateBy`, call `service.updateById(entity)`.
        - `DELETE /{ids}`: call `service.deleteXxxByIds(ids)` when custom delete validation exists; otherwise
          `removeBatchByIds`.
- `/list` 分页必须由 PageHelper/MyBatis 在数据库查询阶段完成，并返回 `rows/total`；不得查询全量集合后在 Java 或前端使用
  `subList`、`slice` 分页。树形下拉数据使用独立接口，不复用分页列表接口。
- 关联筛选字段已存在于 DTO 时，Mapper XML 直接读取 DTO 字段，禁止复制到实体的 `params` Map。
- Use `@Log(title = "中文业务名", businessType = BusinessType.INSERT/UPDATE/DELETE/EXPORT)`.
- Use the local error style:

```java
return error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
```

## DTO

- Generate a DTO only when the user requests one or the surrounding object family already uses DTO conversion.
- Extend `BaseDTO` so the DTO inherits the common `status` and `remark` fields. Do not redeclare these fields,
  implement `Serializable`, or declare `serialVersionUID`.
- Do not copy `BaseEntity` technical fields such as `createBy`, `createTime`, `updateBy`, `updateTime`,
  `searchValue`, or `params` into the DTO. The controller or service writes audit fields on the converted entity.
- Add separate Chinese JavaDoc to every field.

## Service Interface

- Name: `IXxxService`.
- Extend `IService<Xxx>`.
- Declare custom list, delete validation, unique checks, and option-select methods only when needed.
- Add Chinese JavaDoc for every method, including parameters and return values.

Common signatures:

```java
List<Xxx> selectXxxList(Xxx xxx);

boolean checkXxxNameUnique(Xxx xxx);

int deleteXxxByIds(Long[] xxxIds);
```

## Service Implementation

- Name: `XxxServiceImpl`.
- Extend `ServiceImpl<XxxMapper, Xxx>` and implement `IXxxService`.
- Annotate with `@Service`.
- Inject mapper with `@Resource` when custom mapper methods are used.
- List method delegates to mapper:

```java
@Override
public List<Xxx> selectXxxList(Xxx xxx) {
    return xxxMapper.selectXxxList(xxx);
}
```

- Unique checks follow the local `UserConstants` style:

```java
Long xxxId = StringUtils.isNull(xxx.getXxxId()) ? -1L : xxx.getXxxId();
Xxx info = xxxMapper.checkXxxNameUnique(xxx.getXxxName());
if (StringUtils.isNotNull(info) && info.getXxxId().longValue() != xxxId.longValue()) {
    return UserConstants.NOT_UNIQUE;
}
return UserConstants.UNIQUE;
```

- Delete validation throws `ServiceException` with a Chinese message when a record is referenced or protected.
- For simple batch delete:

```java
return removeBatchByIds(Arrays.asList(xxxIds)) ? xxxIds.length : 0;
```

## Mapper Interface

- Name: `XxxMapper`.
- 实体 Mapper 和纯关系 Mapper 均统一继承 `BatchMapper<Xxx>`，批量新增、批量修改能力直接在该接口中定义，不再设计额外的批量
  Mapper 接口。
- 不得声明与 `BaseMapper` 等价的单条查询、新增、修改和删除方法。简单 CRUD 由 Service 直接调用
  `selectById`、`insert`、`updateById`、`deleteById` 或 `deleteByIds`。
- Declare custom XML-backed methods only:

```java
List<Xxx> selectXxxList(Xxx xxx);

Xxx checkXxxNameUnique(String xxxName);
```

- Add Chinese JavaDoc for interface and every method.

## Mapper XML

- Location: `hk-system/src/main/resources/mapper/system/XxxMapper.xml`.
- Namespace: `com.hk.system.mapper.XxxMapper`.
- Use a `resultMap` named `XxxResult`.
- Use reusable SQL named `selectXxxVo` for the base select list.
- 在实体 `resultMap` 下方集中放置基础字段 SQL；所有全字段实体查询必须通过 `<include>` 复用，不得在各个
  `<select>` 中重复列清单。
- 存在 `XxxVO` 时增加 `XxxVOResult` 和 `XxxVOColumns`，VO 查询统一引用 VO SQL。VO 没有额外字段时可以
  通过 `extends="XxxResult"` 复用实体映射；存在额外联表字段时在 VO resultMap 中显式补充。
- 批量新增拆分为 `batchInsertColumns` 和 `batchInsertValues` 两个 `<sql>`；`executeBatchInsert` 使用一次
  `<foreach separator=",">` 生成单条多值 INSERT。
- 批量修改拆分为 `batchUpdateSet` `<sql>`；每个可修改字段使用主键 `CASE WHEN`，
  `executeBatchUpdate` 使用一条 UPDATE 和主键 `IN` 完成当前分片更新。
- Java 侧通过 `BatchMapper` 默认方法按 500 条分片，也允许调用 `batchInsert(list, batchSize)` 或
  `batchUpdate(list, batchSize)` 指定正数分片大小。XML 不负责分片，不得逐行生成分号分隔 SQL。
- Map inherited base fields when the table has them:
    - `create_by`, `create_time`, `update_by`, `update_time`, `remark`.
- List query style:

列表查询必须覆盖
DTO/查询对象中的全部可查询字段，并保留完整返回列。下例仅为结构示例，实际生成时必须按对象字段逐项扩展，不能机械地只生成名称和状态条件。主键、外键、枚举、布尔值和时间使用精确匹配，名称、编码和说明类文本按业务需要使用模糊匹配。分页、排序、运行时对象、树子节点、计算属性和敏感字段不直接拼接为普通条件。
名称包含 `List` 的 XML 列表查询不得添加固定 `order by`，排序由调用方或公共分页排序上下文提供。

```xml
<select id="selectXxxList" parameterType="com.hk.system.domain.Xxx" resultMap="XxxResult">
    <include refid="selectXxxVo"/>
    <where>
        <if test="xxxName != null and xxxName != ''">
            and xxx_name like concat('%', #{xxxName}, '%')
        </if>
        <if test="status != null and status != ''">
            and status = #{status}
        </if>
        <if test="params.beginTime != null and params.beginTime != ''">
            and date_format(create_time, '%Y%m%d') &gt;= date_format(#{params.beginTime}, '%Y%m%d')
        </if>
        <if test="params.endTime != null and params.endTime != ''">
            and date_format(create_time, '%Y%m%d') &lt;= date_format(#{params.endTime}, '%Y%m%d')
        </if>
    </where>
</select>
```

- Unique checks use the local pattern unless cross-database SQL is required:

```xml
<select id="checkXxxNameUnique" parameterType="java.lang.String" resultMap="XxxResult">
    <include refid="selectXxxVo"/>
    where xxx_name = #{xxxName} limit 1
</select>
```

## Naming Heuristics

- Java class: PascalCase from table name, preserving `Sys` prefix for `sys_` tables.
- Fields: lowerCamel from snake_case columns.
- Service field in controller: object name without `Sys` prefix, such as `postService`.
- Mapper field in implementation: object name without `Sys` prefix, such as `postMapper`.
- ID array path variable: plural primary key name, such as `postIds`.

## Final Check

- Confirm all generated Java files have Chinese class and method JavaDoc.
- Confirm mapper namespace and `resultMap` type match the Java package and class.
- Confirm Controller request path does not collide with existing controllers.
- Confirm XML file is under `mapper/system`.
- Run compile or explain the unrelated blocker if compilation fails outside generated code.

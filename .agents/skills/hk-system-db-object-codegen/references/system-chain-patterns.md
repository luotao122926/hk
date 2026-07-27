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
- Add `@Excel` annotations only when export/import is in scope or a nearby object with the same management style uses it.
- Add `toString()` with `ToStringBuilder` when following older system entities such as `SysConfig`; otherwise keep the newer local entity style if the closest object omits it.

## Controller

- Package: `com.hk.system.controller`.
- Extend `BaseController`.
- Use `@RestController` and `@RequestMapping("/xxx")`.
- Inject services with `@Resource`.
- Standard methods:
  - `GET /list`: call `startPage()`, service `selectXxxList(query)`, return `getDataTable(list)`.
  - `GET /{id}`: return `success(service.getById(id))`.
  - `POST`: validate uniqueness, set `createBy`, call `service.save(entity)`.
  - `PUT`: validate uniqueness, set `updateBy`, call `service.updateById(entity)`.
  - `DELETE /{ids}`: call `service.deleteXxxByIds(ids)` when custom delete validation exists; otherwise `removeBatchByIds`.
- Use `@Log(title = "中文业务名", businessType = BusinessType.INSERT/UPDATE/DELETE/EXPORT)`.
- Use the local error style:

```java
return error("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
```

## Service Interface

- Name: `ISysXxxService`.
- Extend `IService<SysXxx>`.
- Declare custom list, delete validation, unique checks, and option-select methods only when needed.
- Add Chinese JavaDoc for every method, including parameters and return values.

Common signatures:

```java
List<SysXxx> selectXxxList(SysXxx xxx);

boolean checkXxxNameUnique(SysXxx xxx);

int deleteXxxByIds(Long[] xxxIds);
```

## Service Implementation

- Name: `SysXxxServiceImpl`.
- Extend `ServiceImpl<SysXxxMapper, SysXxx>` and implement `ISysXxxService`.
- Annotate with `@Service`.
- Inject mapper with `@Resource` when custom mapper methods are used.
- List method delegates to mapper:

```java
@Override
public List<SysXxx> selectXxxList(SysXxx xxx) {
    return xxxMapper.selectXxxList(xxx);
}
```

- Unique checks follow the local `UserConstants` style:

```java
Long xxxId = StringUtils.isNull(xxx.getXxxId()) ? -1L : xxx.getXxxId();
SysXxx info = xxxMapper.checkXxxNameUnique(xxx.getXxxName());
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

- Name: `SysXxxMapper`.
- Extend `BaseMapper<SysXxx>`.
- Declare custom XML-backed methods only:

```java
List<SysXxx> selectXxxList(SysXxx xxx);

SysXxx checkXxxNameUnique(String xxxName);
```

- Add Chinese JavaDoc for interface and every method.

## Mapper XML

- Location: `hk-system/src/main/resources/mapper/system/SysXxxMapper.xml`.
- Namespace: `com.hk.system.mapper.SysXxxMapper`.
- Use a `resultMap` named `SysXxxResult`.
- Use reusable SQL named `selectXxxVo` for the base select list.
- Map inherited base fields when the table has them:
  - `create_by`, `create_time`, `update_by`, `update_time`, `remark`.
- List query style:

```xml
<select id="selectXxxList" parameterType="com.hk.system.domain.SysXxx" resultMap="SysXxxResult">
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
<select id="checkXxxNameUnique" parameterType="java.lang.String" resultMap="SysXxxResult">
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

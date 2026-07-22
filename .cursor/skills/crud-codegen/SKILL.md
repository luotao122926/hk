---
name: crud-codegen
description: >-
  Generates CRUD stack from table DDL or Java class in fixed packages: entity,
  ImportDTO, ExportDTO, ImportService (AbstractImportService), Controller,
  Service/Impl, Mapper(Dao) and MyBatis XML. After backend codegen, optionally
  invokes demo-ui to generate a Vue list page when frontendPage (menu route path)
  is specified; skips frontend if frontendPage is omitted. Use when scaffolding
  CRUD, Excel import via /hk-common/import/data, or full-stack codegen for demo modules.
disable-model-invocation: true
---

# Demo 业务模块代码生成

根据**表结构（DDL）**或**已有类对象（字段列表）**，在指定包下生成完整 CRUD + 导出 + **通用导入 Service**。导入走
`CommonImportController`（`/hk-common/import/data`），由继承 `AbstractImportService` 的实现类完成。生成前必须先阅读目标模块已有同类文件，保持命名、注解、SQL
方言与项目一致。

## 触发条件

- 用户提供 `CREATE TABLE`、字段清单、或 Java 类定义
- 用户要求生成实体 / Controller / Service / Dao(Mapper) / 导入导出 DTO / ImportService
- 用户提到「分页查询、批量新增、批量删除、导出接口、通用导入、AbstractImportService」

## 生成前必问 / 必确认

| 参数                 | 说明                       | 本项目默认                                              |
|--------------------|--------------------------|----------------------------------------------------|
| `module`           | Maven 模块                 | `demo-hk-system`（业务）、`demo-admin`（Controller）      |
| `tableName`        | 数据库表名                    | 如 `biz_order`                                      |
| `businessName`     | 业务英文名（驼峰）                | 如 `BizOrder`                                       |
| `permissionPrefix` | 权限标识前缀                   | 如 `hk-system:order`                                |
| `hk-apiPath`       | 接口路径                     | 如 `/hk-system/order`                               |
| `primaryKey`       | 主键列 / 字段                 | 如 `order_id` → `orderId`                           |
| `importType`       | 通用导入类型编码                 | 如 `biz_order`（`@ImportService.type`，全局唯一）          |
| `uniqueKeyField`   | ImportDTO 业务唯一键          | 如 `orderCode`（对应 `getUniqueKey()`）                 |
| **`frontendPage`** | **（可选）** 前端列表页挂载的路由 path | 如 `/algorithm-exec/log`、`/order/order`；见下文「前端页面联动」 |

未指定时从表名推导：`biz_order` → 类名 `BizOrder`，路径 `/hk-system/order`（或与用户给定模块前缀一致）。

### 前端页面联动（demo-ui）

| 条件                                  | 行为                                                                                              |
|-------------------------------------|-------------------------------------------------------------------------------------------------|
| 用户**已指定** `frontendPage`（菜单路由 path） | 后端代码生成并编译通过后，**必须**读取并执行 [demo-ui](../demo-ui/SKILL.md) skill，在同一任务内生成前端列表页；前端样式需对齐 hk-admin 风格 |
| 用户**未指定** `frontendPage`            | **仅生成后端**，不调用 demo-ui、不创建 `ui/src/views` / `hk-api` / 路由覆盖                                      |

`frontendPage` 示例（与 `ui/src/config/menu.ts` 中 `path` 一致）：

- `/algorithm-exec/log` → 页面文件 `ui/src/views/algorithm-exec/log/`
- `/product/material` → `ui/src/views/product/material/`

生成前端时向 demo-ui 传递的上下文（写入执行说明，不必单独文件）：

| 传给 demo-ui       | 来源                                                     |
|------------------|--------------------------------------------------------|
| `controllerPath` | 本次生成的 `{BusinessName}Controller.java` 绝对路径             |
| `entityPath`     | 本次生成的 `{BusinessName}.java` 绝对路径                       |
| `frontendPage`   | 用户指定的路由 path（与上表相同）                                    |
| `pageTitle`      | 用户指定，或从菜单项 `title` / 表注释推导                             |
| `hk-apiPath`     | 本次 Controller 的 `@RequestMapping`（如 `/algorithm/task`） |

> **注意**：`frontendPage`（菜单路由）与 `hk-apiPath`（接口前缀）可以不同。例如菜单 `/algorithm-exec/log` 对接接口
`/algorithm/task` 时，demo-ui 按 Controller 扫接口，路由注册用 `frontendPage`。

## 包路径约定（可配置，默认如下）

```
demo-hk-system/src/main/java/com/demo/hk-system/
  domain/{BusinessName}.java              # 实体
  domain/dto/{BusinessName}ImportDTO.java
  domain/dto/{BusinessName}ExportDTO.java
  mapper/{BusinessName}Mapper.java        # 数据访问（用户称 Dao）
  service/I{BusinessName}Service.java
  service/impl/{BusinessName}ServiceImpl.java
  service/imports/{BusinessName}ImportService.java   # 继承 AbstractImportService

demo-hk-system/src/main/resources/mapper/hk-system/
  {BusinessName}Mapper.xml                # namespace 指向 Mapper 接口

demo-admin/src/main/java/com/demo/web/controller/hk-system/
  {BusinessName}Controller.java
```

> 本项目持久层接口命名为 **Mapper**，XML 的 `namespace` 必须为 Mapper 接口全限定名。对用户说明时可用「Dao」，生成文件仍用
`XxxMapper`。

### Mapper / XML 生成规范（强制）

| 规则                    | 说明                                                                                                                                                           |
|-----------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **`@Param` 全覆盖**      | `{BusinessName}Mapper` 接口中**每一个**入参都必须标注 `@Param`，`value` 与 Java 形参名一致（如 `@Param("query") BizOrder query`）                                                   |
| **XML 实体全限定名**        | `resultMap` 的 `type`、`parameterType` 等引用实体/对象时，使用**完整类路径**，禁止仅写短类名（如 `com.demo.hk-system.domain.BizOrder`，不用 `BizOrder`）                                     |
| **XML 与 `@Param` 对齐** | 凡 Mapper 方法对**实体/对象**使用了 `@Param("xxx")`，XML 中**所有**引用该入参的地方（含 `<if test="...">` 与 `#{...}`）必须以 `@Param` 名为前缀，**禁止**直接写属性名                                   |
| **典型错误**              | 接口 `insert(@Param("bizItem") BizItem bizItem)`，XML 写 `#{itemId}` 或 `test="itemCode != null"` → 运行时报参绑定失败                                                     |
| **正确写法**              | 同上接口应写 `#{bizItem.itemId}`、`test="bizItem.itemCode != null"`；`@Param("list")` 批量写 `collection="list"`、`#{item.xxx}`（`foreach` 的 `item` 为循环变量名，与 `@Param` 无关） |
| **默认当前时间**            | 写入 `create_time` / `update_time` 时统一使用 **`datetime('now', 'localtime')`**（SQLite 本地时间）；**禁止**裸用 `datetime('now')`（UTC）                                       

## 命名与类型映射

| 数据库            | Java 实体          | ImportDTO / ExportDTO |
|----------------|------------------|-----------------------|
| bigint / int   | Long / Integer   | 同实体列                  |
| varchar / text | String           | 同实体列                  |
| decimal        | BigDecimal       | 同实体列                  |
| datetime       | Date             | 同实体列                  |
| tinyint(1)     | String 或 Boolean | 按项目同表惯例               |

- 表列 `snake_case` → Java `camelCase`；`@Excel(name = "中文列名")` 写在 ImportDTO / ExportDTO 上。
- 实体继承 `com.demo.hk-common.core.domain.BaseEntity`（含 createBy、createTime、updateBy、updateTime、remark）。
- 主键加 `@Excel` 时 `cellType = ColumnType.NUMERIC`（Long 主键）。

## 生成清单（按顺序）

```
- [ ] 1. 实体 {BusinessName}
- [ ] 2. {BusinessName}ImportDTO（实现 ImportData）
- [ ] 3. {BusinessName}ExportDTO（导出列）
- [ ] 4. {BusinessName}Mapper（全部入参 `@Param`）+ {BusinessName}Mapper.xml（实体全限定名、与 `@Param` 对齐、`create_time`/`update_time` 用 `datetime('now', 'localtime')`）
- [ ] 5. I{BusinessName}Service + {BusinessName}ServiceImpl（含 batchInsert/batchUpdate）
- [ ] 6. {BusinessName}ImportService（继承 AbstractImportService）
- [ ] 7. {BusinessName}Controller（入参 `@RequestBody` / `@RequestParam` / `@PathVariable` / `@ModelAttribute` 齐全；不含 /importData）
- [ ] 8. mvn -pl demo-hk-system,demo-admin -am compile 校验
- [ ] 9. **（仅当用户指定 `frontendPage`）** 调用 demo-ui：见下方「完成后 · 前端」
```

---

## 1. 实体类

```java
package com.demo.hk-system.domain;

import com.demo.hk-common.annotation.Excel;
import com.demo.hk-common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
// ...

/** 表注释 {tableName} */
public class BizOrder extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long orderId;

    // 字段 + getter/setter；校验注解加在 getter 上（与 SysPost 一致）
}
```

---

## 2. ImportDTO / ExportDTO

**ImportDTO** — 后缀 `ImportDTO`，实现 `com.demo.hk-common.core.imports.ImportData`：

```java
package com.demo.hk-system.domain.dto;

import com.demo.hk-common.annotation.Excel;
import com.demo.hk-common.core.imports.ImportData;

public class BizOrderImportDTO implements ImportData {

    @Excel(name = "订单编号")
    private String orderCode;

    private int rowNum = -1;

    @Override
    public String getUniqueKey() {
        return orderCode;
    }

    @Override
    public int getRowNum() {
        return rowNum;
    }

    public void setRowNum(int rowNum) {
        this.rowNum = rowNum;
    }
    // 其余导入列 + getter/setter
}
```

- `getUniqueKey()` 返回值必须与 `getExistingData` 的 Map key、库表业务唯一列一致。
- 唯一键为空时，基类会报错「唯一键不能为空」；空键行不会参与新增/修改判断。

**ExportDTO** — 后缀 `ExportDTO`，仅包含导出列 + `@Excel`：

```java
package com.demo.hk-system.domain.dto;

import com.demo.hk-common.annotation.Excel;

public class BizOrderExportDTO {
    @Excel(name = "订单编号")
    private String orderCode;
    // 字段与列表展示列一致
}
```

---

## 3. Controller

继承 `BaseController`，路径 `{hk-apiPath}`。**每个接口方法的入参都必须显式声明绑定注解**（`HttpServletResponse` 等框架保留参数除外）。

### 入参注解规范（强制）

| 入参类型                            | 注解                         | 说明                                                       |
|---------------------------------|----------------------------|----------------------------------------------------------|
| **实体对象**（POST/PUT 请求体）          | `@RequestBody`             | 配合 `@Validated`；形参名建议 `bizOrder`、`query` 等与业务一致          |
| **List / Collection**（请求体）      | `@RequestBody`             | 如 `batchSave(@RequestBody List<BizOrder> list)`          |
| **实体对象**（GET 查询条件、非 body）       | `@ModelAttribute("query")` | 分页列表、导出筛选等；`value` 与形参名一致（如 `query`）                     |
| **路径变量**（`/{id}`、`/{ids}`）      | `@PathVariable("xxx")`     | `value` 与形参名一致，如 `@PathVariable("orderId") Long orderId` |
| **基本类型 / 包装类 / String**（独立查询参数） | `@RequestParam("xxx")`     | `value` 与形参名一致；如 `@RequestParam("status") String status` |

**基本类型**含：`String`、`Long`、`Integer`、`int`、`long`、`boolean`、`Boolean`、`Double`、`BigDecimal` 等；**非**自定义实体、**非
** `List`/`Collection`。

**禁止**：入参无任何绑定注解；实体作 POST/PUT body 却未加 `@RequestBody`；标量查询参数未加 `@RequestParam`；GET 列表查询实体误用
`@RequestBody`。

必须 `import`：

```java
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
```

### 接口约定

| 方法   | HTTP   | 路径        | 入参注解要点                                               |
|------|--------|-----------|------------------------------------------------------|
| 分页查询 | GET    | `/list`   | `@ModelAttribute("query") {Entity} query`            |
| 详情   | GET    | `/{id}`   | `@PathVariable("{pk}")`                              |
| 新增   | POST   | `/`       | `@Validated @RequestBody {Entity} xxx`               |
| 编辑   | PUT    | `/`       | `@Validated @RequestBody {Entity} xxx`，`setUpdateBy` |
| 删除   | DELETE | `/{ids}`  | `@PathVariable("{pk}s")` 数组或集合                       |
| 导出   | POST   | `/export` | `HttpServletResponse` + `@ModelAttribute("query")`   |

### 完整模板示例

```java
@RestController
@RequestMapping("/hk-system/order")
public class BizOrderController extends BaseController {

    @Resource private IBizOrderService bizOrderService;

    @GetMapping("/list")
    public TableDataInfo list(@ModelAttribute("query") BizOrder query) {
        startPage();
        List<BizOrder> list = bizOrderService.selectBizOrderList(query);
        return getDataTable(list);
    }

    @Log(title = "订单管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(
            HttpServletResponse response, @ModelAttribute("query") BizOrder query) {
        List<BizOrder> list = bizOrderService.selectBizOrderList(query);
        List<BizOrderExportDTO> rows = list.stream().map(this::toExportDto).toList();
        ExcelUtil<BizOrderExportDTO> util = new ExcelUtil<>(BizOrderExportDTO.class);
        util.exportExcel(response, rows, "订单数据");
    }

    @GetMapping("/{orderId}")
    public CommonResult<BizOrder> getInfo(@PathVariable("orderId") Long orderId) {
        return success(bizOrderService.selectBizOrderById(orderId));
    }

    @Log(title = "订单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Void> add(@Validated @RequestBody BizOrder bizOrder) {
        bizOrder.setCreateBy(getUsername());
        return toAjax(bizOrderService.insertBizOrder(bizOrder));
    }

    @Log(title = "订单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Void> edit(@Validated @RequestBody BizOrder bizOrder) {
        bizOrder.setUpdateBy(getUsername());
        return toAjax(bizOrderService.updateBizOrder(bizOrder));
    }

    @Log(title = "订单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{orderIds}")
    public CommonResult<Void> remove(@PathVariable("orderIds") Long[] orderIds) {
        return toAjax(bizOrderService.deleteBizOrderByIds(orderIds));
    }
}
```

增删改返回：`return toAjax(rows)`；业务校验失败：`return error("消息")`。

> **导入接口**：不在业务 Controller 生成 `/importData`。前端调用 `POST /hk-common/import/data?importType={importType}`，请求体
`multipart` 上传 `hk-file`，由 `{BusinessName}ImportService` 自动注册处理。

---

## 4. ImportService（继承 AbstractImportService）

基类路径：`demo-hk-common/.../imports/AbstractImportService.java`

### 基类流程（子类勿重复实现）

1. `validateRow` 行级校验（可覆写）
2. `getExternalValidation` 外部数据校验（可覆写，默认空）
3. `loadExistingData` 加载已存在数据（**必须实现**，基类按 500 条分段调用并合并）
4. 按 `getUniqueKey()` + `resolveImportType` 判断 INSERT / UPDATE
5. `getEntityConverter` 转为实体（**必须实现**）
6. 无错误时基类按 500 条分段调用 `insertBatch` / `updateBatch`（**必须实现**）

### 生成类模板

```java
package com.demo.hk-system.service.imports;

import com.demo.hk-common.annotation.ImportService;
import com.demo.hk-common.core.imports.AbstractImportService;
import com.demo.hk-common.core.imports.ImportEntityConverter;
import com.demo.hk-common.core.imports.ImportExternalValidation;
import com.demo.hk-common.core.imports.ImportType;
import com.demo.hk-common.utils.StringUtils;
import com.demo.hk-system.domain.BizOrder;
import com.demo.hk-system.domain.dto.BizOrderImportDTO;
import com.demo.hk-system.mapper.BizOrderMapper;
import com.demo.hk-system.service.IBizOrderService;

import jakarta.annotation.Resource;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@ImportService(type = "biz_order", title = "订单管理")
@Service
public class BizOrderImportService
        extends AbstractImportService<BizOrderImportDTO, BizOrder> {

    @Resource private BizOrderMapper bizOrderMapper;
    @Resource private IBizOrderService bizOrderService;

    @Override
    public Class<BizOrderImportDTO> getImportDtoClass() {
        return BizOrderImportDTO.class;
    }

    @Override
    protected ImportEntityConverter<BizOrderImportDTO, BizOrder> getEntityConverter() {
        return new ImportEntityConverter<>() {
            @Override
            public BizOrder convertForInsert(BizOrderImportDTO dto) {
                BizOrder entity = new BizOrder();
                entity.setOrderCode(dto.getOrderCode());
                // 映射其余字段；create_time / update_time 由 Mapper XML 的 datetime('now', 'localtime') 写入，勿在 Java 中 setCreateTime
                return entity;
            }

            @Override
            public BizOrder convertForUpdate(BizOrderImportDTO dto, BizOrder existing) {
                existing.setOrderCode(dto.getOrderCode());
                // 覆盖可导入字段，保留主键 existing.getOrderId()
                return existing;
            }
        };
    }

    @Override
    protected Map<String, BizOrder> loadExistingData(List<BizOrderImportDTO> importChunk) {
        List<String> keys =
                importChunk.stream()
                        .map(BizOrderImportDTO::getUniqueKey)
                        .filter(StringUtils::isNotEmpty)
                        .distinct()
                        .collect(Collectors.toList());
        if (keys.isEmpty()) {
            return Map.of();
        }
        List<BizOrder> existing = bizOrderMapper.selectBizOrderByOrderCodes(keys);
        Map<String, BizOrder> map = new HashMap<>();
        for (BizOrder row : existing) {
            map.put(row.getOrderCode(), row);
        }
        return map;
    }

    @Override
    protected void insertBatch(List<BizOrder> list) {
        bizOrderService.batchInsert(list);
    }

    @Override
    protected void updateBatch(List<BizOrder> list) {
        bizOrderService.batchUpdate(list);
    }

    // --- 可选覆写 ---

    @Override
    protected List<String> validateRow(BizOrderImportDTO dto, int rowIndex) {
        List<String> errors = new java.util.ArrayList<>();
        if (StringUtils.isEmpty(dto.getOrderCode())) {
            errors.add("订单编号不能为空");
        }
        return errors;
    }

    @Override
    protected Optional<ImportExternalValidation<BizOrderImportDTO, ?, ?>> getExternalValidation() {
        return Optional.empty();
    }
}
```

### 必须实现的 4 个抽象/接口方法

| 方法                            | 说明                                                                      |
|-------------------------------|-------------------------------------------------------------------------|
| `getImportDtoClass()`         | 返回 `{BusinessName}ImportDTO.class`                                      |
| `getEntityConverter()`        | `convertForInsert` / `convertForUpdate`                                 |
| `loadExistingData(List<T>)`   | 单段（≤500 条）按唯一键查库，返回 `Map<唯一键, 实体>`；`getExistingData` 由基类分段合并            |
| `insertBatch` / `updateBatch` | 单段持久化，委托 `I{BusinessName}Service.batchInsert/batchUpdate`；基类按 500 条分段调用 |

> **分段大小**：`AbstractImportService` 默认 `IMPORT_BATCH_SIZE = 500`，历史查询与批量新增/更新均自动分段，子类只需实现单段逻辑。

### 可选覆写

| 方法                      | 默认行为                                     |
|-------------------------|------------------------------------------|
| `validateRow`           | 不校验                                      |
| `getExternalValidation` | 不启用外部校验                                  |
| `resolveImportType`     | 唯一键在 `existingData` 中则为 UPDATE，否则 INSERT |
| `stopOnValidationError` | `true`，有错误则不落库                           |

### Mapper 为导入补充查询

在 `{BusinessName}Mapper` + XML 增加按业务唯一键批量查询，供 `loadExistingData` 使用：

```java
List<BizOrder> selectBizOrderByOrderCodes(@Param("codes") List<String> codes);
```

```xml
<select id="selectBizOrderByOrderCodes" resultMap="BizOrderResult">
    <include refid="selectBizOrderVo"/>
    where order_code in
    <foreach collection="codes" item="code" open="(" separator="," close=")">
        #{code}
    </foreach>
</select>
```

### 注册与调用

- `@ImportService` + `@Service`：启动时注册到 `ImportServiceRegistry`
- `importType` 与注解 `type` 一致，前端导入时传入
- 操作日志由 `ImportDispatcher` 写入 `sys_oper_log`
- 查询已注册类型：`GET /hk-common/import/types`

---

## 5. Service 接口与实现

**接口 `I{BusinessName}Service` 必须包含：**

| 方法                            | 说明                               |
|-------------------------------|----------------------------------|
| `select{X}List({X} query)`    | 分页列表（Controller 已 `startPage()`） |
| `select{X}ById(Long id)`      | 详情                               |
| `insert{X}({X} entity)`       | 单条新增                             |
| `batchInsert(List<{X}> list)` | 批量新增                             |
| `update{X}({X} entity)`       | 单条编辑                             |
| `batchUpdate(List<{X}> list)` | 批量编辑                             |
| `delete{X}ById(Long id)`      | 单条删除                             |
| `delete{X}ByIds(Long[] ids)`  | 批量删除                             |

**实现类** `@Service`，注入 Mapper，`@Transactional` 用于批量写。

```java
@Override
public int batchInsert(List<BizOrder> list) {
    if (list == null || list.isEmpty()) {
        return 0;
    }
    return bizOrderMapper.batchInsert(list);
}

@Override
public int batchUpdate(List<BizOrder> list) {
    if (list == null || list.isEmpty()) {
        return 0;
    }
    return bizOrderMapper.batchUpdate(list);
}

@Override
public int deleteBizOrderByIds(Long[] ids) {
    return bizOrderMapper.deleteBizOrderByIds(ids);
}
```

---

## 6. Mapper（Dao）+ XML

**接口 `{BusinessName}Mapper`：**

- 必须 `import org.apache.ibatis.annotations.Param;`
- **所有方法入参**均加 `@Param("形参名")`，`value` 与 Java 形参名一致（含单参、集合、数组、实体）

```java
package com.demo.hk-system.mapper;

import com.demo.hk-system.domain.BizOrder;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizOrderMapper {

    List<BizOrder> selectBizOrderList(@Param("query") BizOrder query);

    BizOrder selectBizOrderById(@Param("orderId") Long orderId);

    List<BizOrder> selectBizOrderByOrderCodes(@Param("codes") List<String> codes);

    int insertBizOrder(@Param("bizOrder") BizOrder bizOrder);

    int batchInsert(@Param("list") List<BizOrder> list);

    int updateBizOrder(@Param("bizOrder") BizOrder bizOrder);

    int batchUpdate(@Param("list") List<BizOrder> list);

    int deleteBizOrderById(@Param("orderId") Long orderId);

    int deleteBizOrderByIds(@Param("ids") Long[] ids);
}
```

**XML** 路径：`demo-hk-system/src/main/resources/mapper/hk-system/BizOrderMapper.xml`

- `resultMap` 的 `type`、`select`/`insert`/`update` 的 `parameterType`（若有）使用实体**全限定类名**
- 条件里访问实体属性时，`<if test>` 与 `#{...}` **都必须**带 `@Param` 前缀（如 `@Param("query")` → `query.orderCode`；
  `@Param("bizItem")` → `#{bizItem.itemId}`）
- 仅当方法**只有一个入参且未加 `@Param`** 时，才可省略前缀（本项目规范要求全部加 `@Param`，故**始终带前缀**）

```xml
<mapper namespace="com.demo.hk-system.mapper.BizOrderMapper">

    <resultMap type="com.demo.hk-system.domain.BizOrder" id="BizOrderResult">
        <id property="orderId" column="order_id"/>
        <!-- 其余字段 -->
    </resultMap>

    <sql id="selectBizOrderVo">
        select order_id, ... from biz_order
    </sql>

    <select id="selectBizOrderList"
            parameterType="com.demo.hk-system.domain.BizOrder"
            resultMap="BizOrderResult">
        <include refid="selectBizOrderVo"/>
        <where>
            <if test="query.orderCode != null and query.orderCode != ''">
                AND order_code like ('%' || #{query.orderCode} || '%')
            </if>
        </where>
    </select>

    <select id="selectBizOrderById" parameterType="java.lang.Long" resultMap="BizOrderResult">
        <include refid="selectBizOrderVo"/>
        where order_id = #{orderId}
    </select>

    <insert id="insertBizOrder" parameterType="com.demo.hk-system.domain.BizOrder">
        insert into biz_order (order_code, status, create_by, create_time)
        values (#{bizOrder.orderCode}, #{bizOrder.status}, #{bizOrder.createBy}, datetime('now', 'localtime'))
    </insert>

  <!-- 批量插入 -->
    <insert id="batchInsert">
        insert into biz_order (order_code, status, create_by, create_time)
        values
        <foreach collection="list" item="item" separator=",">
            (#{item.orderCode}, #{item.status}, #{item.createBy}, datetime('now', 'localtime'))
        </foreach>
    </insert>

    <!-- 批量更新：CASE WHEN 单条 SQL -->
    <update id="batchUpdate">
        UPDATE biz_order
        SET
            order_code = CASE order_id
                <foreach collection="list" item="item">
                    WHEN #{item.orderId} THEN #{item.orderCode}
                </foreach>
            END,
            status = CASE order_id
                <foreach collection="list" item="item">
                    WHEN #{item.orderId} THEN #{item.status}
                </foreach>
            END,
            remark = CASE order_id
                <foreach collection="list" item="item">
                    WHEN #{item.orderId} THEN #{item.remark}
                </foreach>
            END,
            update_by = CASE order_id
                <foreach collection="list" item="item">
                    WHEN #{item.orderId} THEN #{item.updateBy}
                </foreach>
            END,
            update_time = datetime('now', 'localtime')
        WHERE order_id IN
        <foreach collection="list" item="item" open="(" separator="," close=")">
            #{item.orderId}
        </foreach>
    </update>

    <update id="updateBizOrder" parameterType="com.demo.hk-system.domain.BizOrder">
        update biz_order
        <set>
            <if test="bizOrder.orderCode != null">order_code = #{bizOrder.orderCode},</if>
            update_time = datetime('now', 'localtime')
        </set>
        where order_id = #{bizOrder.orderId}
    </update>

    <delete id="deleteBizOrderById" parameterType="java.lang.Long">
        delete from biz_order where order_id = #{orderId}
    </delete>

    <delete id="deleteBizOrderByIds">
        delete from biz_order where order_id in
        <foreach collection="ids" item="id" open="(" separator="," close=")">
            #{id}
        </foreach>
    </delete>
</mapper>
```

### 批量更新 SQL 规范（强制）

本项目批量更新**必须**使用 `CASE {pk_column} WHEN ... THEN ... END` + `WHERE {pk_column} IN (...)` 单条 SQL，**禁止**在
Service 中循环调用单条 `update`，**禁止** `<foreach separator=";">` 多语句拼接。

| 规则              | 说明                                                                                      |
|-----------------|-----------------------------------------------------------------------------------------|
| **Mapper 方法**   | `int batchUpdate(@Param("list") List<{X}> list);`                                       |
| **SET 列**       | 每列一个 `CASE {pk_column} WHEN #{item.pk} THEN #{item.col} ... END`；与单条 `update{X}` 可更新列一致 |
| **update_time** | 统一 `datetime('now', 'localtime')`，勿放入 CASE                                              |
| **WHERE**       | `{pk_column} IN (...)`，`foreach` 收集 `#{item.pk}`                                        |
| **布尔列**         | `THEN` 内写 `case when #{item.xxx} then '1' else '0' end`（与 `insert` 一致）                  |
| **Service**     | `batchUpdate` 直接 `return mapper.batchUpdate(list)`，勿循环                                  |

模板（列名按表替换）：

```xml
<update id="batchUpdate">
    UPDATE biz_order
    SET
        order_code = CASE order_id
            <foreach collection="list" item="item">
                WHEN #{item.orderId} THEN #{item.orderCode}
            </foreach>
        END,
        status = CASE order_id
            <foreach collection="list" item="item">
                WHEN #{item.orderId} THEN #{item.status}
            </foreach>
        END,
        update_by = CASE order_id
            <foreach collection="list" item="item">
                WHEN #{item.orderId} THEN #{item.updateBy}
            </foreach>
        END,
        update_time = datetime('now', 'localtime')
    WHERE order_id IN
    <foreach collection="list" item="item" open="(" separator="," close=")">
        #{item.orderId}
    </foreach>
</update>
```

> **校验**：Mapper 接口是否存在未加 `@Param` 的入参；XML 中是否仍出现 `type="BizOrder"`、`parameterType="BizOrder"` 等短类名；
`create_time` / `update_time` 是否误用 `sysdate()`；**实体入参在 XML 中是否漏写 `@Param` 前缀**（对照接口逐个方法检查
`test` 与 `#{}`）；`batchUpdate` 是否采用 `CASE WHEN` + `IN` 而非循环单条更新。

---

## 从表结构解析字段

解析 DDL 时提取：

- 列名、类型、是否主键、是否可空、注释
- 忽略：`deleted`、`del_flag` 若项目用逻辑删除则保留并生成条件

解析 Java 类时提取：

- `private` 字段及类型
- 已有注解（`@Excel`、`@JsonProperty`）原样迁移到 ImportDTO / ExportDTO

---

## 示例：输入 → 输出

**输入（表）：**

```sql
CREATE TABLE biz_order (
  order_id   INTEGER PRIMARY KEY,
  order_code VARCHAR(64) NOT NULL,
  status     CHAR(1) DEFAULT '0',
  create_by  VARCHAR(64),
  create_time DATETIME
);
```

**输出文件：**

- `BizOrder.java`
- `BizOrderImportDTO.java` / `BizOrderExportDTO.java`
- `BizOrderMapper.java` / `BizOrderMapper.xml`
- `IBizOrderService.java` / `BizOrderServiceImpl.java`
- `BizOrderImportService.java`
- `BizOrderController.java`

---

## 禁止事项

- 不要生成与表无关的 CRUD 方法
- 不要跳过 XML（Mapper 接口必须有对应 statement）
- **不要**在 Mapper 接口中省略 `@Param`（哪怕只有一个入参）
- **不要**在 XML 中用短类名作为 `type` / `parameterType`（必须用实体全限定路径，如 `com.demo.hk-system.domain.BizOrder`）
- **不要**在 Mapper XML 中使用 `sysdate()` 写入时间；统一使用 `datetime('now', 'localtime')`
- **不要**在已有 `@Param("xxx")` 的实体入参上，于 XML 中直接写 `#{property}` 或 `test="property != null"`（必须
  `#{xxx.property}`、`test="xxx.property != null"`）
- ImportService **必须**继承 `AbstractImportService`，不要手写 `processData` 主流程
- ImportDTO **必须**实现 `ImportData`，`getUniqueKey()` 与 `getExistingData` 的 key 一致
- `importType` 全局唯一，重复注册会导致启动失败
- 不要在业务 Controller 重复实现 `/importData`（已有通用入口）
- **不要**生成无绑定注解的 Controller 入参；POST/PUT 实体/集合必须 `@RequestBody`；独立标量参数必须 `@RequestParam("形参名")`
- 不要硬编码用户 ID；使用 `getUsername()` / `SecurityUtils`
- 批量方法需处理 `null` 与空集合

## 完成后

### 后端

1. `mvn -pl demo-hk-system,demo-admin -am compile -DskipTests`
2. 告知用户：API 路径、`importType`、通用导入地址 `/hk-common/import/data`、权限 `permissionPrefix`
3. 若为新表，提醒补充 SQL 迁移脚本（本项目常用 SQLite：`sql/` 或 `data/demo.db`）

### 前端（仅当已指定 `frontendPage`）

在步骤 8 编译**成功**后，**在同一轮对话中**按顺序执行：

```
1. 阅读 c:\project\demo\.cursor\skills\demo-ui\SKILL.md 及其 references（controller-scan、data-list、folder-structure、buttons、hk-common-extract）
2. 扫描刚生成的 {BusinessName}Controller.java → ApiCapability
3. 在 ui/src 生成 hk-api / types / views（目录由 hk-apiPath 的 module/resource 决定，见 demo-ui folder-structure.md）
4. 注册前端路由（本项目约定）：
   - ui/src/router/index.ts → MENU_PAGE_OVERRIDES['{frontendPage}'] 指向新列表页
   - 若该 path 为列表布局 → LIST_PAGE_PATHS.add('{frontendPage}')
   - meta.title 使用 pageTitle；列表页 meta.layout = 'list'
5. npm run build（或 build:admin）校验前端
6. 告知用户：菜单 path、实际访问 URL、是否需 npm run build:admin
```

**未指定 `frontendPage` 时**：步骤 9 整段跳过；回复中说明「未指定前端页面路径，未生成 UI；若需要请提供 `frontendPage`（如
`/order/order`）」。

### 用户话术示例

| 用户说法                              | `frontendPage`        |
|-----------------------------------|-----------------------|
| 「生成 CRUD，前端挂在执行日志」                | `/algorithm-exec/log` |
| 「frontendPage: /product/material」 | `/product/material`   |
| 「只生成后端」 / 未提前端                    | （不填，跳过 demo-ui）       |

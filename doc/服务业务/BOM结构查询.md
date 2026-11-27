# BOM结构及父物料查询

接口：GET /basic-data/bom/getStructure/{materialCode}，可通过 version 查询参数指定精确版本。例如 /basic-data/bom/getStructure/ITEM001?version=V1。不传或传空版本时，按实际版本分别返回。

返回 AjaxResult<BomStructureVO>：

| 字段 | 含义 |
|---|---|
| materialCode | 当前查询物料编码 |
| version | 指定版本，未指定时为空 |
| bomList | 当前物料的子件BOM结构，BomVO 通过 children 自身嵌套全部层级 |
| parentBomList | 直接引用当前物料的父件BOM关系，只一层 |

bomList 直接使用 BomVO，包含关系ID、子件和父件ID/编码/名称、物料详情、数量、版本、状态及审计字段，`children` 为该子件的下级关系，叶子节点不返回 children 字段（`@JsonInclude` 空值不序列化）。仅按相同版本继续嵌套，不跨版本拼接；不传版本时各版本的子件并列在同一列表中，按版本升序、同版本按子件编码排序。共享子装配分别保留在每条父件路径中，用量保留原关系值，不计算累计需求。子件节点只回填自身物料详情，父件详情由嵌套关系表达，不回填 `parentMaterial`。

parentBomList 使用 BomVO，保留直接父件、版本和用量信息；不继续展开父件的上级。多个版本对同一物料的引用分别保留，指定版本时父件反查也使用该版本。

编码及版本采用SQL精确匹配，区别于原维护列表的模糊查询。父件只反查一层，使用一条精确查询返回列表数据；下级关系使用一条 `WITH RECURSIVE` 查询一次取回全部层级，只沿相同版本向下递归，不按行或按层循环访问数据库。递归片段带深度上限 64，仅用于防止异常循环数据在数据库侧无限展开。取回后在内存按版本索引关系并展开子件树，随后一次批量装配关联物料。按当前分支检测循环：发现自引用或间接环时返回业务错误，不返回截断结构。其他无关物料或其他版本的循环不影响指定范围。结果按版本和子件编码提供稳定顺序。

直接父件和关联物料沿用当前页面受控查询；递归下级查询无法被现有数据权限改写器改写（该改写器明确拒绝 CTE 与 UNION），因此只按物料编码和版本取关系，不再叠加数据权限过滤。无权限的父件和物料不进入结果，关联物料不存在或无权限时其详情为空，已有快照字段保留。未限制数据状态，按已有数据返回启用及停用关系。无关系或无可见关系时返回当前编码和空集合，不能据此区分不存在与无权限。

物料编码必填且最多64字符，版本可选且最多64字符，去除输入首尾空白。不分页，不修改已有列表和增删改接口，不新增数据库结构、页面或权限资源。

2026-11-27 验证：basic-data及依赖 Maven compile 通过。临时回归覆盖多层结构、全版本/指定版本、直接父件、共享子装配独立分支、批量层查询、用量和物料详情转换、精确编码、叶子、空结果、循环/自引用/跨版本隔离、输入边界、受控查询、Controller响应和Mapper XML参数绑定。测试使用模拟Mapper与真实XML解析，未验证部署环境HTTP和真实数据库数据权限执行。临时源码和参数文件已清理，未部署。

2026-11-27 改造：下级展开由"按层循环查询"改为单条递归 CTE 一次取回全部层级，父件查询只保留一层；`BomStructureDTO` 移除不再使用的父件编码集合字段，`BomMapper` 拆分为 `selectBomParentRelations` 与 `selectBomDescendantRelations`。返回结构同步收窄：删除 `BomTreeVO` 与 `BomStructureVO.bomByVersion`，改为 `BomVO.children` 自嵌套 + `bomList`/`parentBomList` 两个 BomVO 列表，子件节点不回填父件物料详情。校验方式：因工作区 `target` 目录被 Windows 文件权限拒绝写入，Maven 无法落盘，改用 javac 以全量依赖 classpath 编译改动源文件（含 Lombok 处理；`BomConvert` 因该依赖集合下 MapStruct 注解处理器无法加载，单独以 `-proc:none` 编译），均无错误、无警告；`BomMapper.xml` 通过 XML 结构解析（4 个 select）。递归 SQL 的实际执行结果未在真实 MySQL 上验证。

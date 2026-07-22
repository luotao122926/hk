---
name: "java-code-format"
description: "HK 项目 Java 代码空行格式化规范。当需要格式化后端 Java 代码、统一 Controller/Service/Mapper 及其他类的空行风格时调用。"
---

# Java 代码空行格式化规范

对 `c:\project\hk` 下所有后端模块 `src/main/java` 中的 Java 文件执行统一的空行格式化。

## 格式化规则

### 1. Controller（`*Controller.java`）

- 每个接口方法（`@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` 等）之间必须空一行。
- 每个引入的 Service（`@Resource` / `@Autowired` 注入字段）之间必须空一行。

### 2. Service（`*Service.java`、`*ServiceImpl.java`）

- 每个方法之间必须空一行。
- 每个引入的 Spring 类（`@Resource` / `@Autowired` 注入的 Bean 字段）之间必须空一行。

### 3. Mapper（`*Mapper.java`）

- 每个方法声明之间必须空一行。

### 4. 其他类

- 每个代码块（方法、构造函数、静态块、内部类、带注解的字段声明）之间必须空一行。
- 连续的无注解简单字段声明（如实体类字段）保持紧凑，不强制空行。

## 统一判定标准

在类成员层级（4 空格缩进）上，以下相邻两行之间必须存在一个空行：

1. 上一行为成员代码块结束符 `    }`，下一行为任意成员内容。
2. 上一行为以 `;` 结尾的成员声明，下一行以 `/**` 或 `@` 开头（新成员的文档或注解）。
3. 上一行为以 `;` 结尾的成员声明，下一行为包含 `(` 的成员声明（方法/接口方法）。

## 执行方式

使用技能自带脚本批量格式化（幂等，可重复执行，只插入空行，不改动任何代码逻辑）：

```powershell
powershell -ExecutionPolicy Bypass -File .trae/skills/java-code-format/scripts/format-blank-lines.ps1
```

脚本输出被格式化的文件数量。执行后必须通过编译验证：

```text
mvn -pl hk-system,hk-job,hk-file -am -DskipTests compile
```

## 注意事项

- 仅处理 `src/main/java` 下的 `.java` 文件，不触碰 `target/` 生成代码与前端文件。
- 保留文件原有换行符（CRLF/LF）与 BOM 设置。
- 格式化只插入空行，不删除空行、不改写代码，若编译失败说明改动越界，需回退检查。

# 公共计算规则模块

`hk-common-calculation` 通过 Redis 共享计算规则，各业务服务引入本模块后可直接注入
`CalculationExpressionExecutor`，使用规则编码和输入参数执行计算，不需要调用 `hk-system` 或 Feign。

## 使用方式

```java
CalculationResult result = calculationExpressionExecutor.execute(
        "MATERIAL_COST",
        Map.of("quantity", 10, "price", 12.5)
);
```

Redis 缓存键格式为：

```text
hk:calculation:rule:{ruleCode}
```

## 注意事项

1. Redis 是运行时唯一规则来源，缓存未命中时不会回查数据库，也不会调用 Feign。
2. `hk-system` 启动完成后会清理旧规则缓存，并重新加载全部启用规则。
3. 新增或修改启用规则后覆盖对应缓存；停用或删除规则后删除对应缓存。
4. Redis 只保存公共 `CalculationRuleDefinition` JSON，不保存 `hk-system` 数据库实体。
5. Redis 不可用或规则没有完成加载时，计算会明确失败，业务方不得把空结果当作计算成功。
6. 规则在进入缓存前必须完成表达式、参数定义和返回类型校验。
7. 当前缓存键未包含租户标识；增加多租户规则后必须调整为
   `hk:calculation:rule:{tenantId}:{ruleCode}`，避免不同租户规则互相覆盖。
8. 数字规则通过 `decimalScale` 配置最终结果保留的小数位数，范围为 `0-10`，未配置时默认保留 `2` 位。
9. 最终精度配置只负责对公式结果舍入；公式中显式调用 `round(value, scale)` 会先执行舍入。
   需要统一由规则配置控制精度时，应填写 `pb / 1024`，不要填写 `round(pb / 1024, 2)`。

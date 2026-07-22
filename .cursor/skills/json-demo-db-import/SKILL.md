---
name: json-demo-db-import
description: Import planning JSON hk-files into the local demo SQLite database by clearing the target business tables and remapping item, machine, tool, BOM, demand, order, inventory, cost, and calendar data into demo tables. Use when a user provides a JSON instance hk-file and wants it parsed into `data/demo.db` with deterministic table mappings and audit fields.
---

# JSON Demo DB Import

Use this skill when a user provides a planning-instance JSON hk-file and wants it loaded into
`C:\project\demo\data\demo.db`.

## Workflow

1. Inspect the JSON structure first.
2. Confirm the real field names in the hk-file before importing.
3. Back up `data/demo.db` when the import is destructive.
4. Clear only the target business tables for this import.
5. Import with deterministic mappings and `hk-system` audit fields.
6. Verify row counts and spot-check key tables after commit.

## Current Import Contract

- Source shapes seen so far use `item_list`, `resource_list`, `resource_type_list`, `aux_tool_list`, and `bom_list`.
- Some user specs may mention `itemList`; prefer the actual JSON key.
- If `substitution_list` is missing, clear `biz_item_substitution` and leave it empty.
- If a requested source field is absent:
  use a safe default instead of inventing data.
- Known defaults:
  `phantom=0`, `extra_capacity=0`, missing numeric cost fields become `0` only where the business rule explicitly says
  so.

## Target Tables

This import pattern clears and repopulates these tables:

- `biz_item`
- `biz_machine`
- `biz_tool`
- `biz_item_substitution`
- `biz_process`
- `biz_process_step`
- `biz_process_step_input`
- `biz_process_step_output`
- `biz_machine_tool_relation`
- `biz_item_tool_relation`
- `biz_item_machine_relation`
- `biz_demand`
- `biz_order`
- `biz_inv`
- `biz_item_cost`
- `biz_inv_target_cofing`
- `biz_machine_calendar`
- `biz_tool_calendar`

## Mapping Notes

- `biz_process.process_code`:
  `item_code + "_A"`
- `biz_process_step.process_step_code`:
  `process_code + "_1"`
- `biz_demand`:
  create one row per `item_list[].demand_list[]`
- `biz_demand.demand_code`:
  unique `D_<timestamp>_<seq>`
- `biz_demand.item_code`:
  `item_list[].item_code`
- `biz_demand.quantity`:
  `item_list[].demand_list[].quantity`
- `biz_demand.end_time`:
  current date plus `item_list[].demand_list[].end_time`, stored as `yyyy-MM-dd 00:00:00`
- `biz_order`:
  create one row per `order_list[].order_item_list[]`
- `biz_order.order_code`:
  same `O_<timestamp>_<seq>` for all rows under the same `order_list[]`
- `biz_order.last_due_date`:
  current date plus `order_list[].latest_due_date`, stored as `yyyy-MM-dd 00:00:00`
- `biz_order.item_code`:
  `order_list[].order_item_list[].id`
- `biz_order.quantity`:
  `order_list[].order_item_list[].value`
- `biz_order.priority`:
  `order_list[].priority`
- `biz_order.allow_backlog`:
  `NULL`
- `biz_order.status`:
  `UNSCHEDULED`
- `biz_machine.parallel`:
  map from `resource_type_list[].is_parallel` by `name`
- `biz_item_machine_relation.machine_setup_cost`:
  map `item_list[].machine_setup_cost[].cost.value` through each entry's `id_list[]`
- `biz_item_machine_relation.machine_setup_time`:
  map `item_list[].setup_time[].value` by machine id
- `biz_tool_calendar.remain_capacity`:
  use `aux_tool_list[].capacity.value` by `tool_code`
- `biz_machine_calendar.remain_capacity`:
  use `resource_list[].shift_list[0].capacity.value`

## Audit Rules

- `id`: snowflake id
- `create_by`, `update_by`: `hk-system`
- `create_time`, `update_time`: current timestamp in `yyyy-MM-dd HH:mm:ss`
- If `order_list` is absent in the source hk-file, keep `biz_order` cleared and import `0` rows.

## Implementation

- Prefer the import script:
  [scripts/import_input_bp_k001541.py](C:/project/demo/scripts/import_input_bp_k001541.py)
- Run it with:

```powershell
python scripts/import_input_bp_k001541.py --input "<json-path>" --db "C:\project\demo\data\demo.db" --backup
```

- If the JSON shape differs, update the script instead of doing a fragile one-off SQL rewrite.

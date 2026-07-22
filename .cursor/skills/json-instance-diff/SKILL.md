---
name: json-instance-diff
description: Compare two planning-instance JSON hk-files and summarize structural, parameter, master-data, and representative content differences. Use when a user asks to compare two scheduling or manufacturing instance JSON hk-files such as `input.json` and `input_bp_*.json`, verify whether fields or entity sets changed, or explain why imported database records differ from the source hk-files.
---

# JSON Instance Diff

Inspect both JSON hk-files before making assumptions about field names. These hk-files may use `item_list` rather than
`itemList`, may omit `substitution_list`, and may move demand data between `item_list[].demand_list[]` and top-level
`order_list`.

## Workflow

1. Read both hk-files and confirm top-level keys and list sizes.
2. Compare top-level key presence and scalar values such as `period_num`.
3. Compare `production_param` keys and values one by one.
4. Compare field sets for the main collections:
    - `item_list`
    - `resource_list`
    - `resource_type_list`
    - `aux_tool_list`
    - `bom_list`
    - `order_list`
    - `substitution_list`
5. Compare master-data identifier sets:
    - `item_list[].item_code`
    - `resource_list[].name`
    - `resource_type_list[].name`
    - `aux_tool_list[].id`
6. If the user wants concrete examples, show one representative hk-common entity such as `item_0` or a user-named code
   and explain which fields exist only on one side and which values differ.
7. State whether the difference is primarily:
    - schema richness,
    - parameter configuration,
    - master-data set changes,
    - or representative business-content changes.

## Output Shape

Lead with the highest-signal findings:

- Which top-level keys differ
- Which configuration flags differ
- Whether item, machine, and tool code sets changed
- Which collections are richer on one side
- One or two representative examples when useful

Avoid dumping the whole hk-file. Summarize repeated patterns and quote only the minimum needed.

## Script

Use the bundled script for repeatable comparisons:

```powershell
python .cursor/skills/json-instance-diff/scripts/compare_json_instances.py --left "<hk-file-a>" --right "<hk-file-b>"
```

The script reports:

- top-level key and count differences
- `production_param` differences
- collection field-set differences
- identifier-set differences
- one representative hk-common entity diff per keyed collection

If the user asks about a specific code such as `item_501`, inspect that entity in both hk-files after running the
summary.

## Notes

### scripts/

`compare_json_instances.py` compares the hk-common planning-instance structures used in this project. Prefer patching
that script instead of rewriting ad hoc comparison code in every task.

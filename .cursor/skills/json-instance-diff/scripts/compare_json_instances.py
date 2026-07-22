import argparse
import json
from pathlib import Path

KEY_FIELDS = {
    "item_list": "item_code",
    "resource_list": "name",
    "resource_type_list": "name",
    "aux_tool_list": "id",
}


def load_json(path_text):
    path = Path(path_text)
    return path, json.loads(path.read_text(encoding="utf-8-sig"))


def summarize_scalar(value):
    if isinstance(value, dict):
        return f"dict(keys={','.join(sorted(value.keys()))})"
    if isinstance(value, list):
        return f"list(len={len(value)})"
    return repr(value)


def entity_field_set(rows):
    result = set()
    for row in rows:
        if isinstance(row, dict):
            result.update(row.keys())
    return result


def entity_index(rows, key_field):
    result = {}
    for row in rows:
        if isinstance(row, dict) and row.get(key_field) is not None:
            result[row.get(key_field)] = row
    return result


def print_top_level(left_data, right_data):
    left_keys = set(left_data.keys())
    right_keys = set(right_data.keys())

    print("[top-level keys]")
    print("only_left=" + (",".join(sorted(left_keys - right_keys)) or "<none>"))
    print("only_right=" + (",".join(sorted(right_keys - left_keys)) or "<none>"))
    print("---")

    print("[top-level values]")
    for key in sorted(left_keys | right_keys):
        left_value = left_data.get(key, "<missing>")
        right_value = right_data.get(key, "<missing>")
        left_summary = summarize_scalar(left_value)
        right_summary = summarize_scalar(right_value)
        if left_summary != right_summary:
            print(f"{key}: left={left_summary} | right={right_summary}")
    print("---")


def print_production_param(left_data, right_data):
    left_param = left_data.get("production_param", {})
    right_param = right_data.get("production_param", {})
    print("[production_param]")
    for key in sorted(set(left_param) | set(right_param)):
        left_value = left_param.get(key, "<missing>")
        right_value = right_param.get(key, "<missing>")
        if left_value != right_value:
            print(f"{key}: left={left_value!r} | right={right_value!r}")
    print("---")


def print_collection_field_sets(left_data, right_data):
    collections = [
        "item_list",
        "resource_list",
        "resource_type_list",
        "aux_tool_list",
        "bom_list",
        "order_list",
        "substitution_list",
    ]
    for name in collections:
        left_rows = left_data.get(name, []) if isinstance(left_data.get(name), list) else []
        right_rows = right_data.get(name, []) if isinstance(right_data.get(name), list) else []
        left_fields = entity_field_set(left_rows)
        right_fields = entity_field_set(right_rows)
        print(f"[{name} fields]")
        print("only_left=" + (",".join(sorted(left_fields - right_fields)) or "<none>"))
        print("only_right=" + (",".join(sorted(right_fields - left_fields)) or "<none>"))
        print("---")


def print_identifier_sets(left_data, right_data):
    for name, key_field in KEY_FIELDS.items():
        left_rows = left_data.get(name, []) if isinstance(left_data.get(name), list) else []
        right_rows = right_data.get(name, []) if isinstance(right_data.get(name), list) else []
        left_ids = {row.get(key_field) for row in left_rows if isinstance(row, dict) and row.get(key_field) is not None}
        right_ids = {row.get(key_field) for row in right_rows if
                     isinstance(row, dict) and row.get(key_field) is not None}
        print(f"[{name} ids]")
        print(f"left_count={len(left_ids)}")
        print(f"right_count={len(right_ids)}")
        print("only_left=" + (",".join(sorted(left_ids - right_ids)[:10]) or "<none>"))
        print("only_right=" + (",".join(sorted(right_ids - left_ids)[:10]) or "<none>"))
        print("---")


def print_representative_entities(left_data, right_data):
    for name, key_field in KEY_FIELDS.items():
        left_rows = left_data.get(name, []) if isinstance(left_data.get(name), list) else []
        right_rows = right_data.get(name, []) if isinstance(right_data.get(name), list) else []
        left_index = entity_index(left_rows, key_field)
        right_index = entity_index(right_rows, key_field)
        common_ids = sorted(set(left_index) & set(right_index))
        if not common_ids:
            continue
        entity_id = common_ids[0]
        left_row = left_index[entity_id]
        right_row = right_index[entity_id]
        left_keys = set(left_row.keys())
        right_keys = set(right_row.keys())
        print(f"[sample {name}:{entity_id}]")
        print("only_left=" + (",".join(sorted(left_keys - right_keys)) or "<none>"))
        print("only_right=" + (",".join(sorted(right_keys - left_keys)) or "<none>"))
        changed = []
        for key in sorted(left_keys & right_keys):
            left_value = summarize_scalar(left_row.get(key))
            right_value = summarize_scalar(right_row.get(key))
            if left_value != right_value:
                changed.append(f"{key}: left={left_value} | right={right_value}")
        if changed:
            for line in changed[:12]:
                print(line)
        else:
            print("scalar_diff=<none>")
        print("---")


def main():
    parser = argparse.ArgumentParser(description="Compare two planning-instance JSON files.")
    parser.add_argument("--left", required=True, help="Left JSON file path")
    parser.add_argument("--right", required=True, help="Right JSON file path")
    args = parser.parse_args()

    left_path, left_data = load_json(args.left)
    right_path, right_data = load_json(args.right)

    print("left=" + str(left_path))
    print("right=" + str(right_path))
    print("---")
    print_top_level(left_data, right_data)
    print_production_param(left_data, right_data)
    print_collection_field_sets(left_data, right_data)
    print_identifier_sets(left_data, right_data)
    print_representative_entities(left_data, right_data)


if __name__ == "__main__":
    main()

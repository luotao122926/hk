#!/usr/bin/env bash
# 无参数重启全部，指定服务名仅重启对应服务。
set -euo pipefail
DEPLOY_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "$DEPLOY_DIR/modules.sh"
case "${1:-}" in
  -h|--help)
    echo "用法：./run.sh [服务名...]"
    echo "      ./run.sh start|stop|restart|status|logs [服务名...]"
    echo "无参数重启全部；./run.sh gateway 仅重启 gateway"
    echo "服务：${BACKEND_MODULES[*]}"
    exit 0 ;;
esac
action=restart
case "${1:-}" in
  start|stop|restart|status|logs) action="$1"; shift ;;
esac
modules=("$@")
if (( ${#modules[@]} == 0 )); then modules=("${BACKEND_MODULES[@]}"); fi
# 执行前校验全部服务名与 JAR，避免误停止现有服务。
for name in "${modules[@]}"; do backend_module "$name" >/dev/null; done
if [[ "$action" == logs && ${#modules[@]} != 1 ]]; then
  echo "查看日志请指定单个服务：./run.sh logs gateway" >&2
  exit 1
fi
if [[ "$action" == start || "$action" == restart ]]; then
  for name in "${modules[@]}"; do
    jar_name="$(backend_jar_name "$name")"
    if [[ ! -f "$DEPLOY_DIR/backend/$name/$jar_name" && ! -f "$DEPLOY_DIR/artifacts/backend/$name/$jar_name" ]]; then
      echo "缺少 $name 的 $jar_name，未执行任何启停操作" >&2
      exit 1
    fi
  done
fi
if [[ "$action" == stop ]]; then
  reversed=()
  for ((i=${#modules[@]}-1; i>=0; i--)); do reversed+=("${modules[i]}"); done
  modules=("${reversed[@]}")
fi
result=0
for name in "${modules[@]}"; do
  if ! bash "$DEPLOY_DIR/backend/$name/run.sh" "$action"; then
    result=1
    if [[ "$action" == start || "$action" == restart ]]; then exit 1; fi
  fi
done
exit "$result"

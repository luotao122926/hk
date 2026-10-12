#!/usr/bin/env bash
set -euo pipefail
DEPLOY_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$DEPLOY_DIR/.." && pwd)"
source "$DEPLOY_DIR/modules.sh"
selected=("$@")
if (( ${#selected[@]} == 0 )); then selected=("${FRONTEND_MODULES[@]}"); fi
cd "$ROOT/hk-ui-next"
for name in "${selected[@]}"; do
  known=false
  for app in "${FRONTEND_MODULES[@]}"; do
    if [[ "$app" == "$name" ]]; then known=true; fi
  done
  if [[ "$known" != true ]]; then echo "未知前端模块：$name" >&2; exit 1; fi
  if [[ -f "apps/$name/package.json" ]]; then
    npm run build --workspace "@hk/$name" -- --mode "${UI_MODE:-prod}"
  elif [[ "$name" == demand && -f apps/demand/dist/index.html ]]; then
    echo "demand 无源码，使用现有预构建 dist；环境配置必须由产物提供方确认"
  else
    echo "$name 缺少源码和可用产物" >&2; exit 1
  fi
  test -f "apps/$name/dist/index.html"
  mkdir -p "$DEPLOY_DIR/artifacts/frontend/$name"
  cp -a "apps/$name/dist/." "$DEPLOY_DIR/artifacts/frontend/$name/"
done


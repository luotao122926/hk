#!/usr/bin/env bash
# 宿主机 Nginx：生成配置与静态文件，不自动覆盖系统 Nginx 配置。
set -euo pipefail
DEPLOY_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$DEPLOY_DIR/modules.sh"
if [[ -f "$DEPLOY_DIR/.env" ]]; then set -a; source "$DEPLOY_DIR/.env"; set +a; fi
export GATEWAY_UPSTREAM="${GATEWAY_UPSTREAM:-127.0.0.1:9999}"
WEB_ROOT="${WEB_ROOT:-/opt/hk/ui}"
mkdir -p "$WEB_ROOT/hk"
selected=("$@")
if (( ${#selected[@]} == 0 )); then selected=("${FRONTEND_MODULES[@]}"); fi
for name in "${selected[@]}"; do
  known=false
  for app in "${FRONTEND_MODULES[@]}"; do
    if [[ "$name" == "$app" ]]; then known=true; fi
  done
  [[ "$known" == true ]] || { echo "未知模块 $name" >&2; exit 1; }
  source_dir="$DEPLOY_DIR/artifacts/frontend/$name"
  test -f "$source_dir/index.html"
  target="$WEB_ROOT/hk/$name"
  if [[ "$name" == platform ]]; then target="$WEB_ROOT/hk"; fi
  mkdir -p "$target"
  cp -a "$source_dir/." "$target/"
done
# 仅替换网关变量，保留 Nginx 自身的 $uri/$host 等变量。
envsubst '${GATEWAY_UPSTREAM}' < "$DEPLOY_DIR/frontend/nginx.conf.template" \
  | sed "s|root /usr/share/nginx/html;|root $WEB_ROOT;|" > "$DEPLOY_DIR/runtime-nginx.conf"
echo "配置已生成：$DEPLOY_DIR/runtime-nginx.conf"
echo "将其复制到 Nginx conf.d，执行 nginx -t && nginx -s reload"

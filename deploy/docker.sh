#!/usr/bin/env bash
set -euo pipefail
DEPLOY_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$DEPLOY_DIR"
test -f .env || { echo "请先 cp .env.example .env 并核对配置" >&2; exit 1; }
action="${1:-up}"
shift || true
case "$action" in
  build) docker compose -f compose.yml build "$@" ;;
  up) docker compose -f compose.yml up -d "$@" ;;
  stop) docker compose -f compose.yml stop "$@" ;;
  down) docker compose -f compose.yml down ;;
  restart) docker compose -f compose.yml restart "$@" ;;
  logs) docker compose -f compose.yml logs --tail=100 -f "$@" ;;
  status) docker compose -f compose.yml ps "$@" ;;
  *) echo "用法：docker.sh build|up|stop|down|restart|logs|status [模块...]" >&2; exit 1 ;;
esac


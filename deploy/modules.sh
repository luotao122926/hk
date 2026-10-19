#!/usr/bin/env bash
# 仅记录可独立运行的服务；common/api/core 为构建依赖。
BACKEND_MODULES=(system auth basic-data demand algorithm integration gateway)
backend_jar_name() {
  case "$1" in
    system|auth|basic-data|demand|algorithm|integration|gateway) printf 'hk-%s.jar' "$1" ;;
    *) echo "未知后端模块：$1" >&2; return 1 ;;
  esac
}
FRONTEND_MODULES=(platform auth system basic-data demand)
backend_module() {
  case "$1" in
    system|auth|basic-data|demand|algorithm|integration|gateway) printf 'hk-%s' "$1" ;;
    *) echo "未知后端模块：$1" >&2; return 1 ;;
  esac
}
backend_port() {
  case "$1" in
    auth) echo 8200 ;; system) echo 8201 ;; basic-data) echo 8204 ;;
    algorithm) echo 8206 ;;
    demand) echo 8208 ;; integration) echo 8209 ;; gateway) echo 9999 ;;
    *) return 1 ;;
  esac
}

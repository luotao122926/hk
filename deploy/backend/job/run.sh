#!/usr/bin/env bash
# 独立 Linux JAR 服务脚本，可与 hk-job.jar 一起部署。
set -euo pipefail
SERVICE_NAME=job
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPLOY_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
ACTION="${1:-restart}"
PORT="${PORT:-8205}"
JAVA_OPTS="${JAVA_OPTS:--Xms256m -Xmx1024m}"
SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-prod}"
START_TIMEOUT="${START_TIMEOUT:-120}"
STOP_TIMEOUT="${STOP_TIMEOUT:-30}"
if [[ -f "$DEPLOY_DIR/.env" ]]; then
  set -a
  source "$DEPLOY_DIR/.env"
  set +a
fi
if [[ -f "$SCRIPT_DIR/service.env" ]]; then
  set -a
  source "$SCRIPT_DIR/service.env"
  set +a
fi
# 优先使用同目录 JAR，也兼容整体部署收集的产物。
JAR="$SCRIPT_DIR/hk-job.jar"
if [[ ! -f "$JAR" && -f "$DEPLOY_DIR/artifacts/backend/$SERVICE_NAME/hk-job.jar" ]]; then
  JAR="$DEPLOY_DIR/artifacts/backend/$SERVICE_NAME/hk-job.jar"
fi
JAR_DIR="$(dirname "$JAR")"
LOG_DIR="$JAR_DIR/log"
BACKUP_DIR="$JAR_DIR/backend"
PID_FILE="$SCRIPT_DIR/app.pid"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
case "$ACTION" in
  start|restart|stop|status|logs) ;;
  -h|--help)
    echo "用法：./run.sh [start|restart|stop|status|logs]"
    echo "默认重启 $SERVICE_NAME；JAR=$JAR；日志=$LOG_DIR"
    exit 0 ;;
  *) echo "不支持的操作：$ACTION" >&2; exit 1 ;;
esac
mkdir -p "$LOG_DIR" "$SCRIPT_DIR/config"
if [[ "$ACTION" != logs ]]; then
  exec 9> "$SCRIPT_DIR/service.lock"
  flock -n 9 || { echo "$SERVICE_NAME 正在进行另一项管理操作" >&2; exit 1; }
fi
running() {
  [[ -f "$PID_FILE" ]] || return 1
  PID="$(<"$PID_FILE")"
  [[ "$PID" =~ ^[0-9]+$ ]] || return 1
  kill -0 "$PID" 2>/dev/null || return 1
  [[ -r "/proc/$PID/cmdline" ]] || return 1
  tr '\0' '\n' < "/proc/$PID/cmdline" | grep -Fxq "$JAR"
}
check_start() {
  test -f "$JAR" || { echo "缺少 $JAR，请上传可执行 JAR" >&2; return 1; }
  command -v "$JAVA_BIN" >/dev/null || { echo "找不到 Java：$JAVA_BIN" >&2; return 1; }
}
start() {
  if running; then
    echo "$SERVICE_NAME 已运行，PID=$PID"
    return
  fi
  check_start
  if (echo > "/dev/tcp/127.0.0.1/$PORT") 2>/dev/null; then
    echo "$PORT 已占用，拒绝启动 $SERVICE_NAME" >&2
    return 1
  fi
  read -r -a java_args <<< "$JAVA_OPTS"
  if [[ -z "${LOG:-}" ]]; then
    prepare_launch
  fi
  cd "$SCRIPT_DIR"
  nohup "$JAVA_BIN" "${java_args[@]}" "-DLOG_HOME=$LOG_DIR" "-DLOG_TIMESTAMP=$STARTUP_TIMESTAMP" -jar "$JAR" \
    "--spring.profiles.active=$SPRING_PROFILES_ACTIVE" "--server.port=$PORT" \
    "--logging.file.path=$LOG_DIR" "--logging.file.name=$LOG_DIR/application-$STARTUP_TIMESTAMP.log" \
    "--spring.config.additional-location=optional:file:$SCRIPT_DIR/config/" \
    > "$LOG" 2>&1 < /dev/null 9>&- &
  PID=$!
  echo "$PID" > "$PID_FILE"
  for ((i=0; i<START_TIMEOUT; i++)); do
    if ! running; then
      echo "$SERVICE_NAME 启动退出，请查看 $LOG" >&2
      return 1
    fi
    if (echo > "/dev/tcp/127.0.0.1/$PORT") 2>/dev/null; then
      echo "$SERVICE_NAME 已监听 $PORT，PID=$PID，日志=$LOG"
      return
    fi
    sleep 1
  done
  echo "$SERVICE_NAME 启动等待超时，进程保留；请检查 $LOG" >&2
  return 1
}
prepare_launch() {
  mkdir -p "$LOG_DIR" "$BACKUP_DIR"
  while true; do
    STARTUP_TIMESTAMP="$(date '+%Y-%m-%d_%H-%M-%S')"
    LOG="$LOG_DIR/console-$STARTUP_TIMESTAMP.log"
    BACKUP="$BACKUP_DIR/$(basename "$JAR" .jar)-$STARTUP_TIMESTAMP.jar"
    if [[ ! -e "$LOG" && ! -e "$BACKUP" && ! -e "$LOG_DIR/hk-job-$STARTUP_TIMESTAMP.log" ]]; then
      break
    fi
    sleep 1
  done
  # 使用真实文件副本；备份失败时不停止当前服务。
  cp -- "$JAR" "$BACKUP"
  # 停止旧进程前确认控制台日志和应用日志都可以创建。
  : > "$LOG"
  : > "$LOG_DIR/hk-job-$STARTUP_TIMESTAMP.log"
  echo "$SERVICE_NAME JAR 备份：$BACKUP"
}
stop() {
  if ! running; then
    echo "$SERVICE_NAME 未运行"
    return
  fi
  kill -TERM "$PID"
  for ((i=0; i<STOP_TIMEOUT; i++)); do
    if ! running; then
      rm -f "$PID_FILE"
      echo "$SERVICE_NAME 已停止"
      return
    fi
    sleep 1
  done
  echo "$SERVICE_NAME 未在 $STOP_TIMEOUT 秒内退出，未强制终止" >&2
  return 1
}
case "$ACTION" in
  start) start ;;
  restart) check_start; prepare_launch; stop; start ;;
  stop) stop ;;
  status)
    if running; then echo "$SERVICE_NAME PID=$PID"; else echo "$SERVICE_NAME 未运行"; exit 1; fi ;;
  logs)
    shopt -s nullglob
    logs=("$LOG_DIR"/console-*.log)
    if (( ${#logs[@]} == 0 )); then echo "$SERVICE_NAME 尚无控制台日志" >&2; exit 1; fi
    tail -n 100 -F "${logs[@]}" ;;
esac

#!/bin/sh
set -e

APP_NAME="job"
APP_PORT="8205"

APP_HOME="${APP_HOME:-/home/luogu/app/hk/job}"
LOG_DIR="${LOG_DIR:-${LOG_HOME:-${APP_HOME}/log}}"

JAR_FILE="${APP_HOME}/hk-job.jar"
PID_FILE="${APP_HOME}/job.pid"

JAVA_BIN="${JAVA_BIN:-java}"
JAVA_OPTS="${JAVA_OPTS:--Xms512m -Xmx1024m}"

# 日志目录和启动时间戳同时传给 Logback，避免应用日志写入其他目录。
mkdir -p "${APP_HOME}" "${LOG_DIR}"
LOG_DIR="$(cd "${LOG_DIR}" && pwd)"
while true; do
  LOG_TIMESTAMP="$(date '+%Y-%m-%d_%H-%M-%S')"
  STDOUT_LOG="${LOG_DIR}/${APP_NAME}-${LOG_TIMESTAMP}.log"
  ERROR_LOG="${LOG_DIR}/${APP_NAME}-error-${LOG_TIMESTAMP}.log"
  APPLICATION_LOG="${LOG_DIR}/hk-job-${LOG_TIMESTAMP}.log"
  if [ ! -e "${STDOUT_LOG}" ] && [ ! -e "${ERROR_LOG}" ] && [ ! -e "${APPLICATION_LOG}" ]; then
    break
  fi
  sleep 1
done

# 日志无法创建时直接退出，不停止当前仍在运行的服务。
: > "${STDOUT_LOG}"
: > "${ERROR_LOG}"
: > "${APPLICATION_LOG}"

echo "========================================"
echo "Starting ${APP_NAME}"
echo "Time: $(date '+%Y-%m-%d %H:%M:%S')"
echo "Jar: ${JAR_FILE}"
echo "Port: ${APP_PORT}"
echo "Stdout log: ${STDOUT_LOG}"
echo "Error log: ${ERROR_LOG}"
echo "Application log: ${APPLICATION_LOG}"
echo "========================================"

if [ ! -f "${JAR_FILE}" ]; then
  echo "ERROR: jar file not found: ${JAR_FILE}"
  exit 1
fi

echo "Stopping old app process by pid file..."

if [ -f "${PID_FILE}" ]; then
  OLD_PID="$(cat "${PID_FILE}" || true)"

  if [ -n "${OLD_PID}" ] && kill -0 "${OLD_PID}" 2>/dev/null; then
    echo "Killing old pid: ${OLD_PID}"
    kill "${OLD_PID}" || true
    sleep 5

    if kill -0 "${OLD_PID}" 2>/dev/null; then
      echo "Force killing old pid: ${OLD_PID}"
      kill -9 "${OLD_PID}" || true
    fi
  fi

  rm -f "${PID_FILE}"
fi

echo "Stopping old app process by jar name..."

PIDS="$(pgrep -f "${JAR_FILE}" || true)"
if [ -n "${PIDS}" ]; then
  echo "Killing jar processes: ${PIDS}"
  kill ${PIDS} || true
  sleep 5

  PIDS="$(pgrep -f "${JAR_FILE}" || true)"
  if [ -n "${PIDS}" ]; then
    echo "Force killing jar processes: ${PIDS}"
    kill -9 ${PIDS} || true
  fi
fi

echo "Checking port ${APP_PORT}..."

PORT_PIDS="$(lsof -tiTCP:${APP_PORT} -sTCP:LISTEN || true)"
if [ -z "${PORT_PIDS}" ]; then
  PORT_PIDS="$(ss -lntp 2>/dev/null | awk -v port=":${APP_PORT}" '$4 ~ port {print $NF}' | sed -n 's/.*pid=\([0-9]*\).*/\1/p' | sort -u || true)"
fi

if [ -n "${PORT_PIDS}" ]; then
  echo "Port ${APP_PORT} is occupied by pid(s): ${PORT_PIDS}"
  kill ${PORT_PIDS} || true
  sleep 5

  for PID in ${PORT_PIDS}; do
    if kill -0 "${PID}" 2>/dev/null; then
      echo "Force killing port pid: ${PID}"
      kill -9 "${PID}" || true
    fi
  done
fi

echo "Starting application..."

cd "${APP_HOME}"

nohup "${JAVA_BIN}" \
  ${JAVA_OPTS} \
  "-DLOG_HOME=${LOG_DIR}" \
  "-DLOG_TIMESTAMP=${LOG_TIMESTAMP}" \
  -Dserver.port="${APP_PORT}" \
  -jar "${JAR_FILE}" \
  >> "${STDOUT_LOG}" 2>> "${ERROR_LOG}" < /dev/null &

NEW_PID="$!"
echo "${NEW_PID}" > "${PID_FILE}"

echo "New pid: ${NEW_PID}"
echo "Waiting for startup..."

sleep 10

if ! kill -0 "${NEW_PID}" 2>/dev/null; then
  echo "ERROR: application process exited."
  echo "Last 100 lines of stdout log:"
  tail -n 100 "${STDOUT_LOG}" || true
  echo "Last 100 lines of error log:"
  tail -n 100 "${ERROR_LOG}" || true
  exit 1
fi

if command -v ss >/dev/null 2>&1; then
  if ss -lnt | grep -q ":${APP_PORT} "; then
    echo "Application started and listening on port ${APP_PORT}."
  else
    echo "WARNING: process is running, but port ${APP_PORT} is not listening yet."
    echo "Check stdout log: ${STDOUT_LOG}"
    echo "Check error log: ${ERROR_LOG}"
  fi
fi

echo "Startup completed."
echo "PID file: ${PID_FILE}"
echo "Stdout log: ${STDOUT_LOG}"
echo "Error log: ${ERROR_LOG}"

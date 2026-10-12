#!/bin/sh
set -eu
exec java -DLOG_HOME=/app/logs -jar /app/app.jar \
  "--spring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}" \
  "--server.port=${PORT:?缺少服务端口}" \
  "--spring.config.additional-location=optional:file:/app/config/"


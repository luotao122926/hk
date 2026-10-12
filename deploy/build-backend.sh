#!/usr/bin/env bash
set -euo pipefail
DEPLOY_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$DEPLOY_DIR/.." && pwd)"
source "$DEPLOY_DIR/modules.sh"
selected=("$@")
if (( ${#selected[@]} == 0 )); then selected=("${BACKEND_MODULES[@]}"); fi
for name in "${selected[@]}"; do
  module="$(backend_module "$name")"
  echo "构建后端：$name ($module)"
  args=(-f "$ROOT/pom.xml" -pl "$module" -am package)
  if [[ "${SKIP_TESTS:-false}" == true ]]; then args+=(-DskipTests); fi
  mvn "${args[@]}"
  jars=()
  while IFS= read -r -d '' jar; do
    if unzip -p "$jar" META-INF/MANIFEST.MF | grep -q '^Start-Class:'; then jars+=("$jar"); fi
  done < <(find "$ROOT/$module/target" -maxdepth 1 -type f -name '*.jar' -print0)
  if (( ${#jars[@]} != 1 )); then
    echo "$name 应有且仅有一个 Spring Boot 可执行 JAR，实际：${#jars[@]}" >&2
    exit 1
  fi
  mkdir -p "$DEPLOY_DIR/artifacts/backend/$name"
  jar_name="$(backend_jar_name "$name")"
  if [[ "$(basename "${jars[0]}")" != "$jar_name" ]]; then
    echo "$name 的实际产物名称与部署配置不一致：${jars[0]}，预期 $jar_name" >&2
    exit 1
  fi
  cp "${jars[0]}" "$DEPLOY_DIR/artifacts/backend/$name/$jar_name"
done

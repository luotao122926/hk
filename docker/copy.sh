#!/bin/sh

# 复制项目的文件到对应docker路径，便于一键生成镜像。
usage() {
	echo "Usage: sh copy.sh"
	exit 1
}


# copy sql
echo "begin copy sql "
cp ../sql/ry_20260402.sql ./mysql/db
cp ../sql/ry_config_20260311.sql ./mysql/db

# copy html
echo "begin copy hk-ui-next html "
for app in platform auth demand basic-data job system; do
	if [ ! -f "../hk-ui-next/apps/$app/dist/index.html" ]; then
		echo "missing hk-ui-next/apps/$app/dist/index.html, run npm run build:all first"
		exit 1
	fi
done
mkdir -p ./nginx/html/dist/hk
mkdir -p ./nginx/html/dist/hk/auth
mkdir -p ./nginx/html/dist/hk/demand
mkdir -p ./nginx/html/dist/hk/basic-data
mkdir -p ./nginx/html/dist/hk/job
mkdir -p ./nginx/html/dist/hk/system
cp -r ../hk-ui-next/apps/platform/dist/. ./nginx/html/dist/hk/
cp -r ../hk-ui-next/apps/auth/dist/. ./nginx/html/dist/hk/auth/
cp -r ../hk-ui-next/apps/demand/dist/. ./nginx/html/dist/hk/demand/
cp -r ../hk-ui-next/apps/basic-data/dist/. ./nginx/html/dist/hk/basic-data/
cp -r ../hk-ui-next/apps/job/dist/. ./nginx/html/dist/hk/job/
cp -r ../hk-ui-next/apps/system/dist/. ./nginx/html/dist/hk/system/


# copy jar
echo "begin copy hk-gateway "
cp ../hk-gateway/target/hk-gateway.jar ./hk/gateway/jar

echo "begin copy hk-auth "
cp ../hk-auth/target/hk-auth.jar ./hk/auth/jar

echo "begin copy hk-modules-system "
cp ../hk-system/target/hk-modules-system.jar ./hk/modules/system/jar

echo "begin copy hk-modules-file "
cp ../hk-file/target/hk-modules-file.jar ./hk/modules/file/jar

echo "begin copy hk-modules-job "
cp ../hk-job/target/hk-modules-job.jar ./hk/modules/job/jar



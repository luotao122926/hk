# HK 分模块 JAR 与 Docker 部署

本目录提供两种 Linux 部署方式：直接运行构建后的 Spring Boot JAR，或者把同一份 JAR 放进 Docker 镜像。Docker
不在镜像内编译源码。公共组件、Feign API、job-core、workflow-core 等依赖库随业务 JAR 打包，不作为独立进程启动。旧 docker/
目录不属于这套新流程。

## 模块清单

| 服务     | Maven 模块                        | Spring 服务名  | 部署端口 |
|--------|---------------------------------|-------------|------|
| 系统     | hk-system                       | system      | 8201 |
| 认证     | hk-auth                         | auth        | 8200 |
| 基础数据   | hk-basic-data                   | basic-data  | 8204 |
| 需求     | hk-mps                       | mps      | 8208 |
| 算法     | hk-algorithm                    | algorithm   | 8206 |
| 第三方对接  | hk-integration                  | integration | 8209 |
| 任务调度中心 | hk-job/hk-job-admin             | job         | 8205 |
| 工作流    | hk-workflow/hk-workflow-service | workflow    | 8207 |
| 网关     | hk-gateway                      | gateway     | 9999 |

原配置 mps/job 同为 8205，integration/workflow 同为 8207，本方案仅通过启动参数覆盖冲突端口。检查 Nacos 中是否还有显式
URL、外部调用方端口配置需要同步；按服务名负载均衡的调用不需要改服务名。PORT 可以在宿主机的服务环境文件中覆盖；Docker 修改对应
Compose environment.PORT。

| 前端模块       | 独立构建目录               | 访问路径            |
|------------|----------------------|-----------------|
| platform   | apps/platform/dist   | /hk/            |
| auth       | apps/auth/dist       | /hk/auth/       |
| system     | apps/system/dist     | /hk/system/     |
| basic-data | apps/basic-data/dist | /hk/basic-data/ |
| job        | apps/job/dist        | /hk/job/        |
| workflow   | apps/workflow/dist   | /hk/workflow/   |
| mps     | apps/mps/dist     | /hk/mps/     |

mps 当前没有 package.json/源码，脚本使用已有 dist，并检查 index.html。不能为该产物重新注入编译期环境变量。algorithm/integration
当前没有独立前端 workspace。

## 1. 准备依赖与配置

构建机：JDK 17、Maven、Node.js（匹配当前前端依赖）、npm、Bash、unzip。
宿主机：Linux、JRE 17、Bash、flock（util-linux）、Nginx、envsubst（gettext），且支持 /proc 与 /dev/tcp。
Docker：Linux Docker Engine、Compose v2+；本方案使用 host 网络，不用于 Windows Docker Desktop 网络部署。

先准备现有数据库与租户数据库、Redis、Nacos；启用的 RocketMQ/Kafka/MinIO/远程文件服务器也要先可用。SQL
按项目各模块的迁移脚本执行，不由启动脚本重复初始化数据库。

在项目根目录：

```bash
cp deploy/.env.example deploy/.env
# 编辑 .env，确认 Nacos 地址、namespace、group 和 profile。
# 认证开启时设置 SPRING_CLOUD_NACOS_USERNAME / SPRING_CLOUD_NACOS_PASSWORD。
cd hk-ui
npm ci
cd ..
```

.env 不提交 Git；宿主机通过 Bash 加载，Docker 通过 env_file 加载。
配置中心需要存在 application-{服务名}-prod.yml 与 application-common-prod.yml（以各模块 bootstrap-prod.yml 的实际 import
为准）。.env 的 profile 必须与已发布 Data ID 一致。

各服务允许在 deploy/backend/{模块}/config/ 放 application-prod.yml 或 bootstrap-prod.yml，覆盖当前部署所需配置；也可以继续全部使用
Nacos。宿主机可复制 service.env.example 为 service.env，设置 JVM 内存/端口。Docker 使用 Compose 的环境变量，不读取
service.env。

算法执行文件、输入输出目录、文件存储本地路径要指向实际 Linux 路径。Docker 将 work/files/logs 分别挂载在
/app/work、/app/files、/app/logs；算法文件可放在对应宿主机 runtime/algorithm/work。Windows exe 不能直接在 Linux
执行，必须提供适配平台的算法程序与命令。job 执行器若绑定额外监听端口（如 9201），同机各服务必须使用不同的执行器端口，并填写可达的注册地址。

## 2. 分模块构建

```bash
bash deploy/build-backend.sh                         # 全部后端，默认执行测试
bash deploy/build-backend.sh system                 # 单独 system，同时构建 Maven 依赖
bash deploy/build-backend.sh auth gateway            # 指定多个后端
SKIP_TESTS=true bash deploy/build-backend.sh system   # 显式跳过测试
bash deploy/build-frontend.sh                        # 六个源码模块 + mps 现成产物
bash deploy/frontend/system/build.sh                 # 单独构建 system
UI_MODE=prod bash deploy/build-frontend.sh platform auth
```

JAR 收集到 deploy/artifacts/backend/{模块}/{实际JAR文件名}；前端收集到 deploy/artifacts/frontend/{模块}/。
JAR 检查 Manifest 的 Start-Class，拒绝选择普通依赖 JAR 或多个历史可执行 JAR。target 中有多个旧版本时，先清理对应模块 target
后再构建。
前端采用根目录 .env.prod，API 地址 /hk/api。不同域名等编译期变量必须在构建前设置。
重复发布时建议在新的发布目录构建与复制，避免旧的散列资源长期积累。
服务器无需源码：上传 deploy/（包含 artifacts、脚本、配置）即可。镜像构建需要将 deploy/ 放在一个父目录内，Compose build context
指向该父目录。

## 3. 直接 JAR 部署

建议复制部署目录到 /opt/hk/deploy；脚本根据自身位置定位，不依赖调用工作目录。

```bash
cd /opt/hk/deploy
chmod +x run.sh backend/*/run.sh
./run.sh                         # 重启全部服务；首次执行则启动全部
./run.sh gateway                 # 只重启 gateway
./run.sh system auth             # 只重启 system、auth
./run.sh start                   # 启动全部，已运行的服务保持运行
./run.sh stop                    # 停止全部
./run.sh status gateway          # 查看单个服务状态
./run.sh logs gateway            # 查看该服务日志
./backend/gateway/run.sh         # 模块入口：只重启 gateway
./backend/gateway/run.sh stop    # 模块入口：停止 gateway
```

启动顺序为 system → auth → basic-data → mps → algorithm → integration → job → workflow → gateway；停止顺序相反。基础设施必须事先启动。
每个模块的 run.sh 都是完整的 Linux 脚本，直接通过 nohup java -jar 启动服务，不调用 Docker，也不转调公共运行脚本。优先读取同目录
{实际JAR文件名}；不存在时兼容 deploy/artifacts/backend/{服务名}/{实际JAR文件名}。日志写入实际 JAR 所在目录的
log/console-yyyy-MM-dd HH:mm:ss.log，标准输出和错误输出同时保存；应用日志通过 LOG_HOME、logging.file.path 指向同一 log
目录，文件名也携带启动时间戳。PID、锁文件、config/ 均放在脚本目录。所有 run.sh 只执行 JAR，不执行 Maven 打包。总入口会先检查所有指定服务名和
JAR，检查失败不执行任何启停操作。停止使用 SIGTERM，超时不会强制杀进程。启动等待本机 TCP 端口开放，超时保留进程便于排查；端口开放仅代表进程监听，仍须检查
Nacos 注册与业务接口。

单服务也可脱离整体部署目录：把对应的 run.sh、可执行 {实际JAR文件名}、可选的 service.env/config/ 放在同一服务目录，进入该目录执行
./run.sh 即可启动或重启，执行 ./run.sh logs 查看日志。不需要 modules.sh 或其他模块脚本。批量入口 ./run.sh gateway 仍然调用
gateway 自身的独立脚本。

每次实际启动以及每次重启，都会在实际 JAR 同级的 backend/ 中备份当前待运行的 JAR，例如 backend/hk-gateway-2026-10-12 15:30:
01.jar。备份成功后才允许重启停止旧进程；备份失败则终止操作。同一秒重复运行时等待下一秒，避免覆盖同名日志和备份。start
遇到已运行服务时保持运行，不重复备份。时间戳含空格和冒号，按 Linux 文件系统使用，操作路径时需加引号。备份的是本次待运行
JAR，若需要保留被替换的旧版本，应在上传覆盖旧 JAR 前保留旧产物。

应用内置 logback 配置已同步增加启动时间戳，需重新打包对应服务后生效；旧 JAR 仍可获得时间戳控制台日志和正确的 log
路径，但旧内置配置的 info/error 文件名不会自动改变。日志与 JAR 备份的保留及清理周期由运维制定，脚本不自动删除。
job 的日志与备份统一使用 `yyyy-MM-dd_HH-mm-ss`，例如 `log/console-2026-11-03_16-00-00.log`、
`log/hk-job-2026-11-03_16-00-00.log` 和 `backend/hk-job-2026-11-03_16-00-00.jar`；
job 启动脚本会在停止旧进程之前检查控制台日志、应用日志是否可以创建。详细规则见[任务调度服务](../doc/服务业务/任务调度服务.md)。
运行脚本不会自动启动 Nginx，也不会设置开机自启；长期运行可将模块脚本纳入现有 systemd 运维体系。

发布前端：

```bash
WEB_ROOT=/opt/hk/ui bash /opt/hk/deploy/frontend/run.sh
# 也可只发布一个子模块：
WEB_ROOT=/opt/hk/ui bash /opt/hk/deploy/frontend/run.sh system
sudo cp /opt/hk/deploy/runtime-nginx.conf /etc/nginx/conf.d/hk.conf
sudo nginx -t
sudo nginx -s reload
```

这是 server 片段，应放在 Nginx http 中 include 的 conf.d，不直接替换主 nginx.conf。
同端口的旧 HK server 配置需要移除/替换，避免重复虚拟主机。
访问 http://服务器IP:8088/hk/，接口 /hk/api/ 去掉前缀后转发网关。
History 刷新回退至当前模块 index.html，缺失静态资源返回 404，避免回退循环造成 500。

## 4. Docker JAR 部署

Dockerfile 每个后端一份，均 COPY 已构建的 {实际JAR文件名}。前端镜像统一收集各模块的独立构建产物，共享同域
Nginx；只需更新某个前端源码时，独立打包该模块后重建 frontend 镜像，其余 artifacts 保留。

```bash
bash deploy/docker.sh build
bash deploy/docker.sh up system auth basic-data mps algorithm integration job workflow
# 确认业务服务成功注册后：
bash deploy/docker.sh up gateway frontend
bash deploy/docker.sh status
bash deploy/docker.sh logs system
bash deploy/docker.sh stop system
bash deploy/docker.sh down
```

Compose 不通过 depends_on 假装业务已经就绪：注册中心、服务依赖和数据库均需实际确认。单服务升级：

```bash
bash deploy/build-backend.sh system
bash deploy/docker.sh build system
bash deploy/docker.sh up system
```

修改 JAR 后必须 build 再 up，仅 restart 不会刷新镜像中的 JAR。
backend 环境 JVM 选项通过 JAVA_TOOL_OPTIONS（默认 -Xms256m -Xmx1024m）传入。
每个服务的 runtime/{模块}/logs、work、files 保存在宿主机；文件服务器地址等仍由外部配置提供。容器以默认用户运行，生产环境可按已有文件权限规范调整
UID。
Linux host 网络让 Nacos 注册的主机端口可直接访问；多网卡环境应配置实际可达的 discovery IP，而非回环地址。网络与防火墙同时需要允许
Nacos、MQ 和任务执行器的实际通信端口。
前端容器使用 8088，不能与宿主机 Nginx 的 8088 同时启动；两种部署方式也不能同时占用相同后端端口。

## 5. 启动后核验

1. 查看每个模块日志，无数据库、Redis、Nacos、MQ 连接错误。
2. Nacos 服务列表包含上述服务名，IP/端口与部署方案一致。
3. 从实际用户网络打开 /hk/，登录后访问系统、基础数据、job、workflow 等页面并刷新。
4. 浏览器接口走 /hk/api/，不应把前端页面路径代理到后端。
5. job 触发已有任务并查看日志；algorithm 使用 Linux 可执行程序测试输入输出、配置上传路径。
6. 退出前核对运行目录日志轮转与磁盘保留策略。Docker 控制台已设大小轮转，宿主机控制台及应用文件日志须交由运维清理策略管理。

脚本只生成部署文件和产物，不自动向服务器发布、不替换数据库或配置中心内容。

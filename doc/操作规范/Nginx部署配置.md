# Nginx 部署配置

本文对应当前 `hk-ui` 分模块前端和 Spring Cloud Gateway 部署。配置文件为 [Nginx配置.conf](./Nginx配置.conf)，以 Linux
宿主机部署为例。

## 1. 访问入口与路径

默认服务器为 `192.168.164.69`，Nginx 监听 `8088`，网关与 Nginx 同机并监听 `127.0.0.1:9999`
。浏览器访问 `http://192.168.164.69:8088/hk/`。

| 浏览器路径                                        | 实际文件或服务                               |
|----------------------------------------------|---------------------------------------|
| `/hk/`、`/hk/organizations`、`/hk/items` 等平台路由 | `/opt/hk/ui/hk/index.html`            |
| `/hk/auth/` 及其页面路由                           | `/opt/hk/ui/hk/auth/index.html`       |
| `/hk/system/` 及其页面路由                         | `/opt/hk/ui/hk/system/index.html`     |
| `/hk/basic-data/` 及其页面路由                     | `/opt/hk/ui/hk/basic-data/index.html` |
| `/hk/job/` 及其页面路由                            | `/opt/hk/ui/hk/job/index.html`        |
| `/hk/workflow/` 及其页面路由                       | `/opt/hk/ui/hk/workflow/index.html`   |
| `/hk/demand/` 及其页面路由                         | `/opt/hk/ui/hk/demand/index.html`     |
| `/hk/api/<服务名>/...`                          | 网关 `http://127.0.0.1:9999/<服务名>/...`  |

平台动态页面按最终 URL 匹配。例如 `/hk/organizations?systemId=100&menuId=2072&pageId=2077`
返回平台入口，参数由浏览器保留并交给前端处理；不会因为对应基础数据功能就回退到 `/hk/basic-data/index.html`。

`/hk/api/` 使用独立代理规则，不进入前端回退。`proxy_pass http://hk_gateway/;` 尾部斜杠会移除 `/hk/api/`
，保留服务名前缀、后续路径、查询参数及请求体。例如 `/hk/api/system/user/list?pageNum=1` 转发为 `/system/user/list?pageNum=1`
，再由网关选择 system 服务并去掉 `/system` 前缀。这与现有 [部署模板](../../deploy/frontend/nginx.conf.template) 和网关
`/system/**` 等路由一致。

## 2. 发布前端文件

在构建机项目根目录执行：

```bash
cd /path/to/hk/hk-ui
npm ci
cd ..
bash deploy/build-frontend.sh
```

默认按 `.env.prod` 构建，API 入口为 `/hk/api`。`demand` 当前没有独立源码，脚本使用现有 `dist`，不能通过重新构建修改其环境变量。构建输出为
`deploy/artifacts/frontend/<模块名>/`，需随部署目录传到服务器。

在服务器准备 `/opt/hk/deploy` 部署目录后执行：

```bash
cd /opt/hk
WEB_ROOT=/opt/hk/ui bash deploy/frontend/run.sh
```

该脚本把平台产物直接复制到 `ui/hk/`，其他模块放入 `ui/hk/<模块名>/`。Nginx 的 `root` 是 `/opt/hk/ui`，不是 `/opt/hk/ui/hk`
，也不是源码目录 `/opt/hk/hk-ui`。

```text
/opt/hk/ui/
└── hk/
    ├── index.html
    ├── assets/
    ├── auth/{index.html,assets/}
    ├── system/{index.html,assets/}
    ├── basic-data/{index.html,assets/}
    ├── job/{index.html,assets/}
    ├── workflow/{index.html,assets/}
    └── demand/{index.html,assets/}
```

Nginx worker 用户需要对目录有遍历权限、对文件有读取权限；不要使用 `chmod -R 777`。平台模块更新时不要清空整个 `ui/hk`
，以免连同子应用一起删除。

## 3. 安装配置

[Nginx配置.conf](./Nginx配置.conf) 包含 `upstream` 与 `server`，应由主配置的 `http {}` 中 include，不是完整的主
`nginx.conf`。主配置还应已加载系统的 `mime.types`，确保 JS/CSS 返回正确类型。

确认以下内容与目标服务器一致：

| 配置                                | 默认值                       | 调整场景                      |
|-----------------------------------|---------------------------|---------------------------|
| `listen`                          | `8088`                    | 对外端口发生变化                  |
| `server_name`                     | `192.168.164.69`          | 改用域名或其他服务器地址              |
| `root`                            | `/opt/hk/ui`              | `WEB_ROOT` 指定其他发布目录       |
| `upstream hk_gateway` 中的 `server` | `127.0.0.1:9999`          | 网关分机部署或使用其他端口             |
| `access_log`、`error_log`          | `/var/log/nginx/hk-*.log` | 自定义 Nginx 日志目录            |
| `client_max_body_size`            | `100m`                    | 实际上传需求超过 100 MiB；还需同步后端限制 |

以下命令假设服务器上保留了项目的 `doc/` 目录。覆盖已有 HK 配置前先备份；移除同一端口、同一主机名的重复 HK 配置，备份文件放到
include 目录之外。

```bash
cd /opt/hk
sudo install -d /var/log/nginx
sudo install -d /var/backups/nginx
if [ -f /etc/nginx/conf.d/hk.conf ]; then
    sudo cp /etc/nginx/conf.d/hk.conf "/var/backups/nginx/hk-$(date +%Y%m%d_%H%M%S).conf"
fi
sudo cp doc/操作规范/Nginx配置.conf /etc/nginx/conf.d/hk.conf
sudo nginx -t
# 只在上一步校验成功后执行：
sudo nginx -s reload
```

通过 `sudo nginx -T` 核对实际生效的 include、root、listen 和网关地址。如果 Nginx 使用自定义安装目录或 systemd 参数，应对同一套主配置执行
`-t`、`-T` 和 reload。

`deploy/frontend/run.sh` 还会生成 `deploy/runtime-nginx.conf`。本说明采用文档提供的配置作为已安装配置；不要再把生成文件作为第二个
HK server 同时加载。现有 Docker 部署仍使用原来的模板和 `/usr/share/nginx/html`，不能原样套用这里的宿主机 root。

## 4. 验证与缓存

```bash
# 平台首页和浏览器刷新入口：应返回 200、Content-Type: text/html。
curl -I 'http://192.168.164.69:8088/hk/'
curl -I 'http://192.168.164.69:8088/hk/organizations?systemId=100&menuId=2072&pageId=2077'

# 独立应用的 history 路由：应返回对应应用入口。
curl -I 'http://192.168.164.69:8088/hk/auth/login'
curl -I 'http://192.168.164.69:8088/hk/workflow/route-refresh-check'

# 缺失的构建资源：应返回 404，不应返回 HTML 或 500。
curl -I 'http://192.168.164.69:8088/hk/assets/not-exist.js'
curl -I 'http://192.168.164.69:8088/hk/system/assets/not-exist.js'

# 网关转发：响应应来自后端；未登录的受保护接口允许返回 401。
curl -i 'http://192.168.164.69:8088/hk/api/system/user/list?pageNum=1&pageSize=10'
```

实际业务可访问性还需在登录后检查角色权限和服务状态。刷新时保留 `systemId`、`menuId`、`pageId`，Nginx 不负责生成或修改这些权限参数。

入口 HTML 使用 `Cache-Control: no-store`，带内容哈希的 `assets` 使用七天缓存。发布时保留必要的旧哈希资源，避免已打开的页面懒加载旧文件时报
404。入口文件缺失时返回 404，不反复回退到自身；后端的 401、403、404、500 保持后端响应，不转换成前端页面。

## 5. 常见问题

| 现象                                | 检查位置                                               |
|-----------------------------------|----------------------------------------------------|
| 刷新 `/hk/organizations` 失败         | `/opt/hk/ui/hk/index.html` 是否存在；是否命中平台 `try_files` |
| 日志提示 `internal redirection cycle` | 是否加载了旧规则；index 的精确匹配是否使用 `try_files $uri =404`     |
| 子应用加载成平台页面                        | 子应用目录是否正确发布；对应 `location ^~ /hk/<模块>/` 是否存在        |
| JS 返回 HTML 或 MIME 类型错误            | 请求是否进入 `assets` 的 404 规则；主配置是否加载 `mime.types`      |
| 接口返回 Nginx 502                    | 网关是否监听 9999；upstream 地址、网络是否正确                     |
| 接口返回后端 404                        | `proxy_pass` 的尾部斜杠及网关实际加载的路由是否匹配                   |
| 返回 413                            | Nginx 上传上限以及网关、后端 multipart 限制                     |
| 修改后没有生效                           | `nginx -T`、实际主配置路径、reload 结果及重复虚拟主机                |

该配置是 HTTP 部署示例。需要 HTTPS 时由实际域名和证书确定 `443 ssl` 入口，并保持上述前端路径与 API 转发规则。

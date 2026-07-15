## 开发

```bash
# 克隆项目
git clone https://gitee.com/y_project/Hk-Vue

# 进入项目目录
cd hk-ui

# 安装依赖
npm install

# 建议不要直接使用 cnpm 安装依赖，会有各种诡异的 bug。可以通过如下操作解决 npm 下载速度慢的问题
npm install --registry=https://registry.npmmirror.com

# 启动本地环境
npm run dev

# 启动开发环境
npm run dev:dev

# 启动测试环境
npm run dev:test

# 启动生产配置环境
npm run dev:prod
```

浏览器默认访问当前环境变量中配置的 `VUE_APP_PORT`

## 发布

```bash
# 构建本地环境
npm run build:local

# 构建开发环境
npm run build:dev

# 构建测试环境
npm run build:test

# 构建生产环境
npm run build:prod
```

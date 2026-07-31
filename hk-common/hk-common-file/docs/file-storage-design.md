# hk-common-file 文件存储模块设计方案

## 一、设计目标

hk-common-file 模块统一提供文件上传、下载、删除能力。模块内部按照“存储客户端接口 + 抽象基类 + Spring 上下文缓存 + 工具门面”的方式组织代码，业务模块只需要传入文件服务器存储类型，就可以调用对应的本地、MinIO、杉岩或后续扩展存储实现。

核心目标如下：

1. 文件业务目录和文件服务器类型分离。
2. 所有存储实现使用统一接口对外提供上传、下载、删除方法。
3. 各存储实现只关注自身差异逻辑，公共校验、文件标识生成、地址拼接等逻辑下沉到抽象基类。
4. Spring 启动时自动收集所有文件存储客户端，并缓存到上下文中。
5. 业务代码可以通过 FileService 或 FileUploadUtils 按存储类型获取实例并执行文件操作。

## 二、模块结构

```text
hk-common/hk-common-file
└── src/main/java/com/hk/common/file
    ├── client
    │   ├── FileStorageTyped.java
    │   ├── FileStorageClient.java
    │   └── AbstractFileStorageClient.java
    ├── context
    │   └── FileStorageContext.java
    ├── core
    │   ├── FileService.java
    │   ├── FileStorageRegistry.java
    │   └── FileExecutor.java
    ├── strategy
    │   ├── AbstractFileStorageStrategy.java
    │   ├── local
    │   │   └── LocalFileStorageStrategy.java
    │   ├── minio
    │   │   └── MinioFileStorageStrategy.java
    │   └── sandstone
    │       └── SandstoneFileStorageStrategy.java
    ├── utils
    │   ├── FileUploadUtils.java
    │   └── FileUploadUtils.java
    ├── domain
    │   ├── FileUploadRequest.java
    │   ├── FileDownloadRequest.java
    │   ├── FileInfo.java
    │   └── FileDownloadResult.java
    └── enums
        ├── FileStorageType.java
        └── FileStorageEnum.java
```

## 三、核心对象职责

| 对象 | 职责 |
| --- | --- |
| FileStorageTyped | 提供存储类型方法，明确当前实现对应 local、minio、sandstone 等类型。 |
| FileStorageClient | 提供统一上传、下载、删除接口。 |
| AbstractFileStorageClient | 提取上传校验、下载校验、文件标识生成、目标文件标识规范化、访问地址拼接等公共方法。 |
| LocalFileStorageStrategy | 实现本地文件服务器上传、下载、删除。 |
| MinioFileStorageStrategy | 实现 MinIO 文件服务器上传、下载、删除。 |
| SandstoneFileStorageStrategy | 预留杉岩文件服务器上传、下载、删除接入点。 |
| FileStorageContext | Spring 启动时收集所有 FileStorageClient，并按照 FileStorageType 缓存。 |
| FileService | 业务推荐入口，负责文件操作日志和存储客户端分发。 |
| FileUploadUtils | 静态工具入口，可按 FileStorageType 获取具体存储实例并执行文件操作。 |
| FileStorageRegistry | 兼容旧策略注册器调用方式，内部委托 FileStorageContext。 |

## 四、整体流程图

```mermaid
flowchart TD
    A["业务模块"] --> B{"调用入口"}
    B --> C["FileService"]
    B --> D["FileUploadUtils"]
    C --> E["FileExecutor<br/>记录上传/下载/删除过程日志"]
    E --> F["FileStorageContext"]
    D --> F
    F --> G["Map<FileStorageType, FileStorageClient>"]
    G --> H["LocalFileStorageStrategy"]
    G --> I["MinioFileStorageStrategy"]
    G --> J["SandstoneFileStorageStrategy"]
    H --> K["AbstractFileStorageClient<br/>公共校验/Key生成/URL拼接"]
    I --> K
    J --> K
    H --> L["本地磁盘"]
    I --> M["MinIO"]
    J --> N["杉岩文件服务"]
```

## 五、Spring 启动注册流程

```mermaid
sequenceDiagram
    participant Spring as Spring 容器
    participant Client as FileStorageClient 实现
    participant Context as FileStorageContext
    participant Utils as FileUploadUtils

    Spring->>Client: 扫描 Local/MinIO/Sandstone 存储实现
    Spring->>Context: 注入 List<FileStorageClient>
    Context->>Context: 按 FileStorageType 写入 EnumMap 缓存
    Context->>Utils: 设置静态 FileStorageContext
    Spring-->>Spring: 文件存储模块初始化完成
```

## 六、上传代码流转过程

```mermaid
sequenceDiagram
    participant Biz as 业务代码
    participant Service as FileService
    participant Executor as FileExecutor
    participant Context as FileStorageContext
    participant Client as FileStorageClient
    participant Base as AbstractFileStorageClient
    participant Server as 文件服务器

    Biz->>Service: upload(FileUploadRequest)
    Service->>Executor: execute(UPLOAD)
    Executor->>Service: 执行上传逻辑
    Service->>Context: getClient(request.storageType)
    Context-->>Service: 返回对应存储客户端
    Service->>Client: upload(request)
    Client->>Base: validateUploadRequest(request)
    Client->>Base: buildFileKey(request, file)
    Client->>Server: 执行具体上传
    Server-->>Client: 返回存储结果
    Client-->>Service: FileInfo
    Service-->>Executor: 写入 fileKey/fileUrl
    Executor-->>Biz: 返回 FileInfo
```

业务调用示例：

```java
FileInfo fileInfo = fileService.upload(file, FileStorageEnum.AVATAR, FileStorageType.MINIO);
```

或通过工具类获取具体实例：

```java
FileStorageClient client = FileUploadUtils.getClient(FileStorageType.LOCAL);
FileInfo fileInfo = client.upload(request);
```

## 七、下载代码流转过程

```mermaid
sequenceDiagram
    participant Biz as 业务代码
    participant Service as FileService
    participant Context as FileStorageContext
    participant Client as FileStorageClient
    participant Base as AbstractFileStorageClient
    participant Server as 文件服务器

    Biz->>Service: download(FileDownloadRequest)
    Service->>Context: getClient(request.storageType)
    Context-->>Service: 返回对应存储客户端
    Service->>Client: download(request)
    Client->>Base: validateDownloadRequest(request)
    Client->>Server: 读取文件流
    Server-->>Client: 返回 InputStream
    Client-->>Service: FileDownloadResult
    Service-->>Biz: 返回 FileDownloadResult
```

业务调用示例：

```java
FileDownloadResult result = fileService.download(fileKey, FileStorageEnum.COMMON, FileStorageType.LOCAL);
```

## 八、删除代码流转过程

```mermaid
sequenceDiagram
    participant Biz as 业务代码
    participant Service as FileService
    participant Context as FileStorageContext
    participant Client as FileStorageClient
    participant Server as 文件服务器

    Biz->>Service: delete(fileKey, storageType)
    Service->>Service: 校验文件路径
    Service->>Context: getClient(storageType)
    Context-->>Service: 返回对应存储客户端
    Service->>Client: delete(fileKey)
    Client->>Server: 删除文件
    Server-->>Client: 删除完成
    Client-->>Service: 删除完成
    Service-->>Biz: 删除完成
```

## 九、扩展新文件服务器方式

新增其他文件服务器时，只需要完成以下步骤：

1. 在 `FileStorageType` 中新增类型，例如 `ALIYUN_OSS("aliyunOss")`。
2. 新增实现类并继承 `AbstractFileStorageClient` 或兼容继承 `AbstractFileStorageStrategy`。
3. 使用 `@Component` 标记实现类。
4. 实现 `getStorageType()`、`upload()`、`download()`、`delete()`。
5. 如需要专有客户端，在自动配置中按配置条件创建客户端 Bean。

示例结构：

```java
@Component
public class AliyunOssFileStorageStrategy extends AbstractFileStorageStrategy {

    @Override
    public FileStorageType getStorageType() {
        return FileStorageType.ALIYUN_OSS;
    }

    @Override
    public FileInfo upload(FileUploadRequest request) throws Exception {
        return null;
    }

    @Override
    public FileDownloadResult download(FileDownloadRequest request) throws Exception {
        return null;
    }

    @Override
    public void delete(String fileKey) throws Exception {
    }
}
```

Spring 启动后会自动把该实现放入 `FileStorageContext`，业务方无需修改 `FileService` 或 `FileUploadUtils`。

## 十、设计边界说明

1. `FileStorageType` 表示文件服务器类型，例如 local、minio、sandstone。
2. `FileStorageEnum` 表示业务相对目录，例如 common、avatar、import、export。
3. 默认存储类型仍由 `hk.file.storage-type` 控制。
4. 请求对象中的 `storageType` 优先级高于默认配置。
5. 推荐业务代码优先使用 `FileService`，因为它会统一记录文件操作日志。
6. `FileUploadUtils` 用于少量需要直接获取具体存储实例的场景。
7. 各存储客户端启动时只注册策略实例，不在启动阶段强制校验第三方配置。
8. 第三方配置采用运行时懒校验，只有真正调用对应存储类型上传、下载、删除时才校验配置并创建客户端。

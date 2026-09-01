# hk-common-file 文件存储模块设计方案

## 一、设计目标

hk-common-file 模块统一提供文件上传、下载、删除能力。模块内部按照“存储客户端接口 + 抽象基类 + Spring 上下文缓存 +
工具门面”的方式组织代码，业务模块只需要传入文件服务器存储类型，就可以调用对应的本地、MinIO、杉岩、远程SFTP或后续扩展存储实现。

核心目标如下：

1. 文件业务目录和文件服务器类型分离。
2. 所有存储实现使用统一接口对外提供上传、下载、删除方法。
3. 各存储实现只关注自身差异逻辑，公共校验、文件标识生成、地址拼接等逻辑下沉到抽象基类。
4. Spring 启动时自动收集所有文件存储客户端，并缓存到上下文中。
5. 业务代码统一通过 FileUploadUtils 执行文件操作，不注入内部执行服务。

## 二、模块结构

```text
hk-common/hk-common-file
└── src/main/java/com/hk/common/file
    ├── client
    │   ├── FileStorageClient.java
    │   ├── AbstractFileStorageClient.java
    │   ├── local
    │   │   └── LocalFileStorageClient.java
    │   ├── minio
    │   │   └── MinioFileStorageClient.java
    │   ├── sandstone
    │   │   └── SandstoneFileStorageClient.java
    │   └── remote
    │       └── RemoteServerFileStorageClient.java
    ├── context
    │   └── FileStorageContext.java
    ├── utils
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

| 对象                            | 职责                                                       |
|-------------------------------|----------------------------------------------------------|
| FileStorageClient             | 提供存储类型、上传、下载、删除统一接口。                                     |
| AbstractFileStorageClient     | 提取上传校验、下载校验、文件标识生成、目标文件标识规范化、访问地址拼接等公共方法。                |
| LocalFileStorageClient        | 实现本地文件服务器上传、下载、删除。                                       |
| MinioFileStorageClient        | 实现 MinIO 文件服务器上传、下载、删除。                                  |
| SandstoneFileStorageClient    | 预留杉岩文件服务器上传、下载、删除接入点。                                    |
| RemoteServerFileStorageClient | 通过SFTP实现远程服务器上传、下载、删除，实际调用时才建立连接。                        |
| FileStorageContext            | Spring 启动时收集所有 FileStorageClient，并按照 FileStorageType 缓存。 |
| FileUploadUtils               | 唯一业务入口，负责请求标准化、客户端分发、异常转换和文件操作日志。                        |

## 四、整体流程图

```mermaid
flowchart TD
    A["业务模块"] --> D["FileUploadUtils"]
    D --> E["统一校验、异常转换和操作日志"]
    E --> F["FileStorageContext"]
    F --> G["Map<FileStorageType, FileStorageClient>"]
    G --> H["LocalFileStorageClient"]
    G --> I["MinioFileStorageClient"]
    G --> J["SandstoneFileStorageClient"]
    G --> O["RemoteServerFileStorageClient"]
    H --> K["AbstractFileStorageClient<br/>公共校验/Key生成/URL拼接"]
    I --> K
    J --> K
    H --> L["本地磁盘"]
    I --> M["MinIO"]
    J --> N["杉岩文件服务"]
    O --> K
    O --> P["远程SFTP服务器"]
```

## 五、Spring 启动注册流程

```mermaid
sequenceDiagram
    participant Spring as Spring 容器
    participant Client as FileStorageClient 实现
    participant Context as FileStorageContext
    participant Utils as FileUploadUtils

    Spring->>Client: 扫描 Local/MinIO/Sandstone/RemoteServer 存储实现
    Spring->>Context: 注入 List<FileStorageClient>
    Context->>Context: 按 FileStorageType 写入 EnumMap 缓存
    Context->>Utils: 设置静态 FileStorageContext
    Spring-->>Spring: 文件存储模块初始化完成
```

## 六、上传代码流转过程

```mermaid
sequenceDiagram
    participant Biz as 业务代码
    participant Utils as FileUploadUtils
    participant Context as FileStorageContext
    participant Client as FileStorageClient
    participant Base as AbstractFileStorageClient
    participant Server as 文件服务器

    Biz->>Utils: upload(FileUploadRequest)
    Utils->>Utils: 标准化请求并开始记录UPLOAD日志
    Utils->>Context: getClient(request.storageType)
    Context-->>Utils: 返回对应存储客户端
    Utils->>Client: upload(request)
    Client->>Base: validateUploadRequest(request)
    Client->>Base: buildFileKey(request, file)
    Client->>Server: 执行具体上传
    Server-->>Client: 返回存储结果
    Client-->>Utils: FileInfo
    Utils->>Utils: 写入fileKey/fileUrl并完成日志
    Utils-->>Biz: 返回FileInfo
```

业务调用示例：

```java
FileInfo fileInfo = FileUploadUtils.upload(file, FileStorageEnum.AVATAR, FileStorageType.MINIO);
```

## 七、下载代码流转过程

```mermaid
sequenceDiagram
    participant Biz as 业务代码
    participant Utils as FileUploadUtils
    participant Context as FileStorageContext
    participant Client as FileStorageClient
    participant Base as AbstractFileStorageClient
    participant Server as 文件服务器

    Biz->>Utils: download(FileDownloadRequest)
    Utils->>Context: getClient(request.storageType)
    Context-->>Utils: 返回对应存储客户端
    Utils->>Client: download(request)
    Client->>Base: validateDownloadRequest(request)
    Client->>Server: 读取文件流
    Server-->>Client: 返回 InputStream
    Client-->>Utils: FileDownloadResult
    Utils-->>Biz: 返回 FileDownloadResult
```

业务调用示例：

```java
FileDownloadResult result = FileUploadUtils.download(
        fileKey, FileStorageEnum.COMMON, FileStorageType.LOCAL);
```

远程服务器配置样例：

```yaml
hk:
  file:
    remote-server:
      host: 192.168.1.10
      port: 22
      username: file-user
      password: change-me
      base-path: /data/hk-files
      domain: https://files.example.com
      connect-timeout-millis: 5000
      strict-host-key-checking: true
      known-hosts-path: /etc/ssh/ssh_known_hosts
```

使用远程服务器时传入 `FileStorageType.REMOTE_SERVER`。未使用该类型时，配置为空不会影响服务启动。

## 八、删除代码流转过程

```mermaid
sequenceDiagram
    participant Biz as 业务代码
    participant Utils as FileUploadUtils
    participant Context as FileStorageContext
    participant Client as FileStorageClient
    participant Server as 文件服务器

    Biz->>Utils: delete(fileKey, storageType)
    Utils->>Utils: 校验文件路径并开始记录DELETE日志
    Utils->>Context: getClient(storageType)
    Context-->>Utils: 返回对应存储客户端
    Utils->>Client: delete(fileKey)
    Client->>Server: 删除文件
    Server-->>Client: 删除完成
    Client-->>Utils: 删除完成
    Utils-->>Biz: 删除完成
```

## 九、扩展新文件服务器方式

新增其他文件服务器时，只需要完成以下步骤：

1. 在 `FileStorageType` 中新增类型，例如 `ALIYUN_OSS("aliyunOss")`。
2. 新增客户端实现类并继承 `AbstractFileStorageClient`。
3. 使用 `@Component` 标记实现类。
4. 实现 `getStorageType()`、`upload()`、`download()`、`delete()`。
5. 如需要专有客户端，在自动配置中按配置条件创建客户端 Bean。

示例结构：

```java
@Component
public class AliyunOssFileStorageClient extends AbstractFileStorageClient {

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

Spring 启动后会自动把该实现放入 `FileStorageContext`，业务方无需修改 `FileUploadUtils`。

## 十、设计边界说明

1. `FileStorageType` 表示文件服务器类型，例如 local、minio、sandstone、remote-server。
2. `FileStorageEnum` 表示业务相对目录，例如 common、avatar、import、export。
3. 默认存储类型仍由 `hk.file.storage-type` 控制。
4. 请求对象中的 `storageType` 优先级高于默认配置。
5. 业务代码只使用 `FileUploadUtils`，上传、下载、删除、导入和导出统一记录操作日志。
6. `FileStorageContext` 与 `FileStorageClient` 属于模块内部扩展链路，不作为业务调用入口。
7. 各存储客户端启动时只注册客户端实例，不在启动阶段强制校验第三方配置。
8. 第三方配置采用运行时懒校验，只有真正调用对应存储类型上传、下载、删除时才校验配置并创建客户端。
9. 文件操作日志的实体、Mapper、XML 和 SQL 均由公共文件组件持有，和文件存储能力保持同一模块边界。
10. `FileOperationLogService` 在文件组件内部完成数据库写入，数据库不可用时降级为应用日志，避免文件操作主流程失败。

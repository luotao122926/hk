package com.hk.common.file.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 公共文件组件配置属性。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Setter
@Getter
@ConfigurationProperties(prefix = "hk.file")
public class FileProperties {
    /**
     * 当前使用的存储策略类型。
     */
    private String storageType = "local";

    /**
     * 当前使用的下载策略类型。
     */
    private String downloadType = "stream";

    /**
     * 是否启用文件执行日志。
     */
    private boolean enableLog = true;

    /**
     * 本地文件存储配置。
     */
    private Local local = new Local();

    /**
     * MinIO 文件存储配置。
     */
    private Minio minio = new Minio();

    /**
     * 杉岩文件存储配置。
     */
    private Sandstone sandstone = new Sandstone();

    /**
     * 防盗链配置。
     */
    private Referer referer = new Referer();

    /**
     * 本地文件存储配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
    @Setter
    @Getter
    public static class Local {
        /**
         * 本地文件访问域名。
         */
        private String domain = "";

        /**
         * 本地文件访问前缀。
         */
        private String prefix = "/statics";

        /**
         * 本地文件保存根路径。
         */
        private String path = "uploadPath";

    }

    /**
     * MinIO 文件存储配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
    @Setter
    @Getter
    public static class Minio {
        /**
         * MinIO 服务地址。
         */
        private String endpoint;

        /**
         * MinIO 访问标识。
         */
        private String accessKey;

        /**
         * MinIO 访问密钥。
         */
        private String secretKey;

        /**
         * MinIO 存储桶名称。
         */
        private String bucketName;

        /**
         * MinIO 文件访问域名。
         */
        private String domain;

    }

    /**
     * 杉岩文件存储配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
    @Setter
    @Getter
    public static class Sandstone {
        /**
         * 杉岩服务地址。
         */
        private String endpoint;

        /**
         * 杉岩访问标识。
         */
        private String accessKey;

        /**
         * 杉岩访问密钥。
         */
        private String secretKey;

        /**
         * 杉岩存储桶名称。
         */
        private String bucketName;

        /**
         * 杉岩文件访问域名。
         */
        private String domain;

    }

    /**
     * 防盗链配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
    @Setter
    @Getter
    public static class Referer {
        /**
         * 是否启用防盗链校验。
         */
        private boolean enabled;

        /**
         * 允许访问文件资源的域名列表。
         */
        private List<String> allowedDomains = new ArrayList<>();

    }
}

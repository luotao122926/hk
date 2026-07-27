package com.hk.common.file.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 公共文件组件配置属性。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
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

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getDownloadType() {
        return downloadType;
    }

    public void setDownloadType(String downloadType) {
        this.downloadType = downloadType;
    }

    public boolean isEnableLog() {
        return enableLog;
    }

    public void setEnableLog(boolean enableLog) {
        this.enableLog = enableLog;
    }

    public Local getLocal() {
        return local;
    }

    public void setLocal(Local local) {
        this.local = local;
    }

    public Minio getMinio() {
        return minio;
    }

    public void setMinio(Minio minio) {
        this.minio = minio;
    }

    public Sandstone getSandstone() {
        return sandstone;
    }

    public void setSandstone(Sandstone sandstone) {
        this.sandstone = sandstone;
    }

    public Referer getReferer() {
        return referer;
    }

    public void setReferer(Referer referer) {
        this.referer = referer;
    }

    /**
     * 本地文件存储配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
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

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }

        public String getPrefix() {
            return prefix;
        }

        public void setPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }

    /**
     * MinIO 文件存储配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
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

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getAccessKey() {
            return accessKey;
        }

        public void setAccessKey(String accessKey) {
            this.accessKey = accessKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public String getBucketName() {
            return bucketName;
        }

        public void setBucketName(String bucketName) {
            this.bucketName = bucketName;
        }

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }
    }

    /**
     * 杉岩文件存储配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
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

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getAccessKey() {
            return accessKey;
        }

        public void setAccessKey(String accessKey) {
            this.accessKey = accessKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public String getBucketName() {
            return bucketName;
        }

        public void setBucketName(String bucketName) {
            this.bucketName = bucketName;
        }

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }
    }

    /**
     * 防盗链配置。
     *
     * @author hk
     * @date 2026-07-27 11:00:00
     */
    public static class Referer {
        /**
         * 是否启用防盗链校验。
         */
        private boolean enabled;

        /**
         * 允许访问文件资源的域名列表。
         */
        private List<String> allowedDomains = new ArrayList<>();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<String> getAllowedDomains() {
            return allowedDomains;
        }

        public void setAllowedDomains(List<String> allowedDomains) {
            this.allowedDomains = allowedDomains;
        }
    }
}

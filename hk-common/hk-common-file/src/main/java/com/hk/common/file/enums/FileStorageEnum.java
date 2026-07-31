package com.hk.common.file.enums;

import lombok.Getter;

/**
 * 文件业务存储目录枚举。
 *
 * @author hk
 * @date 2026-07-27 11:30:00
 */
@Getter
public enum FileStorageEnum {

    /**
     * 通用文件存储目录。
     */
    COMMON("common", "common"),

    /**
     * 用户头像文件存储目录。
     */
    AVATAR("avatar", "avatar"),

    /**
     * 导入文件存储目录。
     */
    IMPORT("import", "import"),

    /**
     * 导出文件存储目录。
     */
    EXPORT("export", "export"),

    /**
     * 临时文件存储目录。
     */
    TEMP("temp", "temp"),

    /**
     * 算法文件存储目录。
     */
    ALGORITHM("algorithm", "algorithm")

    ;

    /**
     * 文件业务类型。
     */
    private final String type;

    /**
     * 文件存储相对路径。
     */
    private final String relativePath;

    FileStorageEnum(String type, String relativePath) {
        this.type = type;
        this.relativePath = relativePath;
    }

}

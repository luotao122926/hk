package com.hk.common.file.constant;

/**
 * 远程服务器文件存储常量。
 *
 * @author hk
 * @date 2026-08-28 11:20:00
 */
public final class FileConstants {

    /**
     * SFTP通道类型。
     */
    public static final String SFTP_CHANNEL_TYPE = "sftp";

    /**
     * SSH主机密钥校验配置项。
     */
    public static final String STRICT_HOST_KEY_CHECKING = "StrictHostKeyChecking";

    /**
     * SSH配置启用值。
     */
    public static final String SSH_OPTION_ENABLED = "yes";

    /**
     * SSH配置停用值。
     */
    public static final String SSH_OPTION_DISABLED = "no";

    /**
     * 空路径值。
     */
    public static final String EMPTY_PATH = "";

    /**
     * Unix路径分隔符。
     */
    public static final String PATH_SEPARATOR = "/";

    /**
     * Unix路径分隔字符。
     */
    public static final char PATH_SEPARATOR_CHAR = '/';

    /**
     * Windows路径分隔字符。
     */
    public static final char WINDOWS_PATH_SEPARATOR_CHAR = '\\';

    /**
     * 路径协议或盘符分隔符。
     */
    public static final String PATH_SCHEME_SEPARATOR = ":";

    /**
     * 当前目录标识。
     */
    public static final String CURRENT_DIRECTORY = ".";

    /**
     * 上级目录标识。
     */
    public static final String PARENT_DIRECTORY = "..";

    /**
     * 空字符。
     */
    public static final char NULL_CHARACTER = '\0';

    /**
     * 禁止实例化远程服务器文件存储常量类。
     */
    private FileConstants() {
    }
}

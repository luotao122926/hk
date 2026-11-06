package com.hk.job.core.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.util.Enumeration;

/**
 * Job 执行器地址和端口发现工具。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class JobNetworkUtils {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(JobNetworkUtils.class);

    /**
     * 最小有效端口。
     */
    private static final int MIN_PORT = 1;

    /**
     * 最大有效端口。
     */
    private static final int MAX_PORT = 65535;

    /**
     * 缓存的本机地址。
     */
    private static volatile InetAddress localAddress;

    /**
     * 禁止实例化工具类。
     */
    private JobNetworkUtils() {
    }

    /**
     * 从指定端口开始向上、再向下查找可绑定端口。
     *
     * @param preferredPort 首选端口
     * @return 可用端口
     */
    public static synchronized int getAvailablePort(int preferredPort) {
        for (int port = Math.max(preferredPort, MIN_PORT); port <= MAX_PORT; port++) {
            if (isPortAvailable(port)) {
                return port;
            }
        }
        for (int port = Math.min(preferredPort - 1, MAX_PORT); port >= MIN_PORT; port--) {
            if (isPortAvailable(port)) {
                return port;
            }
        }
        throw new IllegalStateException("没有可用端口");
    }

    /**
     * 获取首个可用的非回环本机 IPv4 地址。
     *
     * @return 本机地址；没有可用地址时返回空值
     */
    public static String getIp() {
        InetAddress address = getLocalAddress();
        return address == null ? null : address.getHostAddress();
    }

    /**
     * 将主机和端口转换为执行器地址字符串。
     *
     * @param host 主机地址
     * @param port 端口
     * @return 主机端口字符串
     */
    public static String toAddressString(String host, int port) {
        return host + ":" + port;
    }

    /**
     * 检查端口能否在当前主机绑定。
     *
     * @param port 端口
     * @return 是否可用
     */
    private static boolean isPortAvailable(int port) {
        try (ServerSocket ignored = new ServerSocket(port)) {
            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    /**
     * 获取并缓存首个可用本机地址。
     *
     * @return 本机地址或空值
     */
    private static InetAddress getLocalAddress() {
        InetAddress cached = localAddress;
        if (cached != null) {
            return cached;
        }
        synchronized (JobNetworkUtils.class) {
            if (localAddress == null) {
                localAddress = findLocalAddress();
            }
            return localAddress;
        }
    }

    /**
     * 遍历活动物理网卡查找可路由 IPv4 地址，并以本地主机地址兜底。
     *
     * @return 本机地址或空值
     */
    private static InetAddress findLocalAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface network = interfaces.nextElement();
                if (!network.isUp() || network.isLoopback() || network.isVirtual()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = network.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (isUsableAddress(address) && isReachable(address)) {
                        return address;
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.warn("枚举本机网卡失败", exception);
        }
        try {
            InetAddress address = InetAddress.getLocalHost();
            return isUsableAddress(address) ? address : null;
        } catch (Exception exception) {
            LOGGER.warn("读取本地主机地址失败", exception);
            return null;
        }
    }

    /**
     * 判断地址是否为非回环、非任意地址的 IPv4 地址。
     *
     * @param address 地址
     * @return 是否可用
     */
    private static boolean isUsableAddress(InetAddress address) {
        return address instanceof Inet4Address
                && !address.isLoopbackAddress()
                && !address.isAnyLocalAddress();
    }

    /**
     * 在一百毫秒内检查地址可达性。
     *
     * @param address 地址
     * @return 是否可达
     */
    private static boolean isReachable(InetAddress address) {
        try {
            return address.isReachable(100);
        } catch (IOException exception) {
            return false;
        }
    }
}

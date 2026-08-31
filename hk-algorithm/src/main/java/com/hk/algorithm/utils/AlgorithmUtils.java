package com.hk.algorithm.utils;

import java.util.Locale;

public class AlgorithmUtils {

    /**
     * 判断当前操作系统是否为 Windows。
     *
     * @return 当前操作系统为 Windows 时返回 true
     */
    public static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }
}

package com.hk.system.resource.utils;

import com.hk.system.resource.domain.Page;
import net.sourceforge.pinyin4j.PinyinHelper;

import java.util.Locale;

/**
 * 根据页面名称生成持久化搜索拼音，不在浏览器执行转写。
 *
 * @author hk
 * @date 2026-11-26 10:00:00
 */
public final class PageSearchUtils {

    /**
     * 禁止实例化工具类。
     */
    private PageSearchUtils() {
    }

    /**
     * 生成无声调的完整拼音和首字母，保留名称中的英文及数字。
     *
     * @param page 需要生成搜索索引的页面
     */
    public static void populate(Page page) {
        if (page.getPageName() == null) {
            return;
        }
        StringBuilder pinyin = new StringBuilder();
        StringBuilder initials = new StringBuilder();
        for (char character : page.getPageName().toLowerCase(Locale.ROOT).toCharArray()) {
            String[] readings = PinyinHelper.toHanyuPinyinStringArray(character);
            if (readings != null && readings.length > 0) {
                String syllable = readings[0].replaceAll("[1-5]", "").replace("u:", "v");
                pinyin.append(syllable);
                initials.append(syllable.charAt(0));
            } else if (Character.isLetterOrDigit(character)) {
                pinyin.append(character);
                initials.append(character);
            }
        }
        page.setSearchPinyin(pinyin.toString());
        page.setSearchInitials(initials.toString());
    }
}

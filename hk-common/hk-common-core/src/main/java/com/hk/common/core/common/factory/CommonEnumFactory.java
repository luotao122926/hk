package com.hk.common.core.common.factory;

import com.hk.common.core.enums.BaseCodeEnum;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.stereotype.Component;

/**
 * 公共枚举工厂
 */
@Component
public class CommonEnumFactory {
    private static final String BASE_PACKAGE = "com.hk";

    private final Map<String, List<BaseCodeEnum>> enumCache = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        loadEnumCache();
    }

    public List<BaseCodeEnum> getByName(String enumName) {
        return enumCache.getOrDefault(enumName, Collections.emptyList());
    }

    public Map<String, List<BaseCodeEnum>> getAll() {
        return Collections.unmodifiableMap(enumCache);
    }

    public List<String> getEnumTypes() {
        return List.copyOf(enumCache.keySet());
    }

    private void loadEnumCache() {
        enumCache.clear();
        ClassPathScanningCandidateComponentProvider scanner =
            new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(BaseCodeEnum.class));
        scanner.findCandidateComponents(BASE_PACKAGE).forEach(candidate -> {
            try {
                Class<?> clazz = Class.forName(candidate.getBeanClassName());
                if (!clazz.isEnum() || !BaseCodeEnum.class.isAssignableFrom(clazz)) {
                    return;
                }
                BaseCodeEnum[] values = (BaseCodeEnum[]) clazz.getEnumConstants();
                enumCache.put(clazz.getSimpleName(), Arrays.asList(values));
            } catch (ClassNotFoundException ignored) {
            }
        });
    }
}

package com.hk.system;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.user.controller.UserController;
import com.hk.system.user.domain.User;
import com.hk.system.user.service.impl.UserServiceImpl;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.mapper.ClassPathMapperScanner;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 系统服务业务目录迁移后的映射、扫描与 API 契约回归检查。
 *
 * @author hk
 * @date 2026-11-04 14:45:00
 */
class SystemBusinessRegistrationTest {

    /**
     * 解析全部真实映射，确认跨业务引用完整并可按启动类配置注册 Mapper 代理。
     *
     * @throws Exception 映射解析或代理注册失败时抛出
     */
    @Test
    void registersAllBusinessMappersFromApplicationScanPaths() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:system_registration;MODE=MySQL");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        var resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:mapper/system/**/*.xml");
        assertEquals(35, resources.length);
        Set<String> mapperNames = new HashSet<>();
        Set<String> groups = new HashSet<>();
        for (var resource : resources) {
            String path = resource.getURL().toString();
            String relative = path.substring(path.indexOf("mapper/system/") + "mapper/system/".length());
            String group = relative.substring(0, relative.indexOf('/'));
            String mapperName = "com.hk.system." + group + ".mapper."
                    + resource.getFilename().replace(".xml", "");
            mapperNames.add(mapperName);
            groups.add(group);
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
            }
            assertTrue(configuration.hasMapper(Class.forName(mapperName)), mapperName);
        }
        assertEquals(Set.of("user", "organization", "permission", "resource", "tenant", "dictionary",
                "configuration", "datasource", "notice", "log", "calculation"), groups);
        assertFalse(configuration.getMappedStatementNames().isEmpty());
        assertFalse(configuration.getResultMapNames().isEmpty());
        SqlSessionFactory factory = new MybatisSqlSessionFactoryBuilder().build(configuration);
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean("sqlSessionFactory", SqlSessionFactory.class, () -> factory);
            var scanner = new ClassPathMapperScanner(context, context.getEnvironment());
            scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");
            scanner.registerFilters();
            assertEquals(35, scanner.scan(HkSystemApplication.class.getAnnotation(MapperScan.class).basePackages()));
            context.refresh();
            for (String mapperName : mapperNames) {
                assertNotNull(context.getBean(Class.forName(mapperName)), mapperName);
            }
        }
    }

    /**
     * 启动类所在根包的组件扫描应覆盖全部领域，并识别迁移后的用户接口与实现。
     */
    @Test
    void discoversBusinessComponentsAndGroupedApiModels() {
        var scanner = new ClassPathScanningCandidateComponentProvider(true);
        Set<String> names = scanner.findCandidateComponents(HkSystemApplication.class.getPackageName()).stream()
                .map(definition -> definition.getBeanClassName())
                .collect(Collectors.toSet());
        assertTrue(names.contains(UserController.class.getName()));
        assertTrue(names.contains(UserServiceImpl.class.getName()));
        for (String group : Set.of("user", "organization", "permission", "resource", "tenant", "dictionary",
                "configuration", "datasource", "notice", "message", "log", "calculation")) {
            assertTrue(names.stream().anyMatch(name -> name.startsWith("com.hk.system." + group + ".")), group);
        }
        assertEquals("com.hk.system.api.user.domain.dto", UserDTO.class.getPackageName());
        assertEquals("com.hk.system.api.user.domain.vo", UserVO.class.getPackageName());
        assertEquals("com.hk.system.user.domain", User.class.getPackageName());
    }
}

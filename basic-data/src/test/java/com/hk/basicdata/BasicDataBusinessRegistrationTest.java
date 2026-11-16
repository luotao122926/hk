package com.hk.basicdata;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.common.core.web.service.impl.CommonServiceImpl;
import com.hk.basicdata.api.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.service.IItemService;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.mapper.ClassPathMapperScanner;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证业务目录中的全部 Mapper 映射和启动类扫描路径，防止新增业务遗漏注册。
 *
 * @author hk
 * @date 2026-11-04 12:20:00
 */
class BasicDataBusinessRegistrationTest {

    /**
     * 加载全部真实 XML，验证新命名空间、结果映射与业务目录对应且均可注册代理。
     *
     * @throws Exception 映射解析或扫描注册失败时抛出
     */
    @Test
    void registersAllBusinessMappersFromApplicationScanPaths() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:basic_data_registration;MODE=MySQL");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        var resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:mapper/basicdata/**/*.xml");
        assertEquals(34, resources.length);
        Set<String> mapperNames = new HashSet<>();
        Set<String> groups = new HashSet<>();
        for (var resource : resources) {
            String path = resource.getURL().toString();
            String relative = path.substring(path.indexOf("mapper/basicdata/") + "mapper/basicdata/".length());
            String group = relative.substring(0, relative.indexOf('/'));
            String name = resource.getFilename().replace(".xml", "");
            String mapperName = "com.hk.basicdata." + group + ".mapper." + name;
            groups.add(group);
            mapperNames.add(mapperName);
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
            }
            assertTrue(configuration.hasMapper(Class.forName(mapperName)), mapperName);
            assertTrue(configuration.hasStatement(mapperName + ".executeBatchInsert"), mapperName);
            assertTrue(configuration.hasStatement(mapperName + ".executeBatchUpdate"), mapperName);
            assertNotNull(configuration.getResultMap(mapperName + "." + name.replace("Mapper", "Result")));
        }
        assertEquals(Set.of("material", "organization", "planning", "resource", "calendar", "inventory", "demand", "customer", "supplier"), groups);
        SqlSessionFactory factory = new MybatisSqlSessionFactoryBuilder().build(configuration);
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean("sqlSessionFactory", SqlSessionFactory.class, () -> factory);
            var scanner = new ClassPathMapperScanner(context);
            scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");
            scanner.registerFilters();
            assertEquals(resources.length, scanner.scan(HkBasicDataApplication.class.getAnnotation(MapperScan.class).basePackages()));
            context.refresh();
            for (String mapperName : mapperNames) {
                assertNotNull(context.getBean(Class.forName(mapperName)), mapperName);
            }
        }
    }

    /**
     * 公共远程接口收到按业务分组的 API 模型时，仍能解析到服务内实体和业务接口。
     */
    @Test
    void resolvesGroupedApiModelsForCommonRemoteOperations() {
        Object metadata = ReflectionTestUtils.invokeMethod(new CommonServiceImpl(null), "resolveMetadata", ItemDTO.class);
        assertNotNull(metadata);
        assertEquals(Item.class, ReflectionTestUtils.getField(metadata, "entityClass"));
        Class<?> dtoClass = (Class<?>) ReflectionTestUtils.getField(metadata, "dtoClass");
        Class<?> voClass = (Class<?>) ReflectionTestUtils.getField(metadata, "voClass");
        assertNotNull(dtoClass);
        assertNotNull(voClass);
        assertEquals("com.hk.basicdata.material.domain.dto.ItemDTO", dtoClass.getName());
        assertEquals("com.hk.basicdata.api.domain.vo.ItemVO", voClass.getName());
        assertEquals(IItemService.class, ReflectionTestUtils.getField(metadata, "serviceClass"));
    }
}

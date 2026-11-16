package com.hk.basicdata;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.common.core.web.service.impl.CommonServiceImpl;
import com.hk.basicdata.api.domain.dto.ItemDTO;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.service.IItemService;
import com.hk.basicdata.material.domain.SupplyMethod;
import com.hk.basicdata.material.enums.SupplyMethodType;
import com.hk.basicdata.material.mapper.SupplyMethodMapper;
import com.hk.basicdata.inventory.domain.ItemWarehouse;
import com.hk.basicdata.inventory.domain.Warehouse;
import com.hk.basicdata.inventory.mapper.ItemWarehouseMapper;
import com.hk.basicdata.inventory.mapper.WarehouseMapper;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.mapper.RoutingMapper;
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
     * 验证工序独立目录的映射与应用扫描路径，避免迁移后残留旧资源或遗漏代理。
     *
     * @throws Exception 映射读取、解析或代理注册失败时抛出
     */
    @Test
    void registersRoutingMapperInOwnDomain() throws Exception {
        var configuration = new MybatisConfiguration();
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:routing_registration;MODE=MySQL");
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        var resolver = new PathMatchingResourcePatternResolver();
        String path = "classpath:mapper/basicdata/routing/RoutingMapper.xml";
        try (var input = resolver.getResource(path).getInputStream()) {
            new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
        }
        String namespace = RoutingMapper.class.getName();
        assertEquals(Routing.class, configuration.getResultMap(namespace + ".RoutingResult").getType());
        assertTrue(configuration.hasStatement(namespace + ".selectRoutingList"));
        assertTrue(configuration.hasStatement(namespace + ".executeBatchInsert"));
        assertTrue(configuration.hasStatement(namespace + ".executeBatchUpdate"));
        assertFalse(resolver.getResource("classpath:mapper/basicdata/material/RoutingMapper.xml").exists());
        var factory = new MybatisSqlSessionFactoryBuilder().build(configuration);
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean("sqlSessionFactory", SqlSessionFactory.class, () -> factory);
            var scanner = new ClassPathMapperScanner(context);
            scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");
            scanner.registerFilters();
            scanner.scan(HkBasicDataApplication.class.getAnnotation(MapperScan.class).basePackages());
            context.refresh();
            assertNotNull(context.getBean(RoutingMapper.class));
        }
    }

    /**
     * 验证物料供应方法迁入物料目录后，真实映射、实体及业务枚举仍可正常加载。
     *
     * @throws Exception 资源读取或映射解析失败时抛出
     */
    @Test
    void registersSupplyMethodMapperInMaterial() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        BaseSql.register(configuration);
        var resolver = new PathMatchingResourcePatternResolver();
        String path = "classpath:mapper/basicdata/material/SupplyMethodMapper.xml";
        try (var input = resolver.getResource(path).getInputStream()) {
            new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
        }
        String namespace = SupplyMethodMapper.class.getName();
        assertTrue(configuration.hasMapper(SupplyMethodMapper.class));
        assertTrue(configuration.hasStatement(namespace + ".selectSupplyMethodList"));
        assertTrue(configuration.hasStatement(namespace + ".executeBatchInsert"));
        assertTrue(configuration.hasStatement(namespace + ".executeBatchUpdate"));
        assertEquals(SupplyMethod.class, configuration.getResultMap(namespace + ".SupplyMethodResult").getType());
        assertEquals("MK", SupplyMethodType.MANUFACTURE.getCode());
        assertFalse(resolver.getResource("classpath:mapper/basicdata/planning/SupplyMethodMapper.xml").exists());
    }

    /**
     * 验证仓库及物料仓库关系迁入库存目录后，真实 XML 的模型和 Mapper 仍可正确注册。
     *
     * @throws Exception 资源读取或映射解析失败时抛出
     */
    @Test
    void registersWarehouseMappersInInventory() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        BaseSql.register(configuration);
        var resolver = new PathMatchingResourcePatternResolver();
        for (Class<?> mapper : new Class<?>[]{WarehouseMapper.class, ItemWarehouseMapper.class}) {
            String name = mapper.getSimpleName();
            String path = "classpath:mapper/basicdata/inventory/" + name + ".xml";
            var resource = resolver.getResource(path);
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
            }
            assertTrue(configuration.hasMapper(mapper));
            assertTrue(configuration.hasStatement(mapper.getName() + ".executeBatchInsert"));
            assertTrue(configuration.hasStatement(mapper.getName() + ".executeBatchUpdate"));
        }
        assertEquals(Warehouse.class, configuration.getResultMap(
                WarehouseMapper.class.getName() + ".WarehouseResult").getType());
        assertEquals(ItemWarehouse.class, configuration.getResultMap(
                ItemWarehouseMapper.class.getName() + ".ItemWarehouseResult").getType());
        assertFalse(resolver.getResource("classpath:mapper/basicdata/organization/WarehouseMapper.xml").exists());
        assertFalse(resolver.getResource("classpath:mapper/basicdata/material/ItemWarehouseMapper.xml").exists());
    }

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
        assertEquals(35, resources.length);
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
        assertEquals(Set.of("material", "organization", "planning", "resource", "calendar", "inventory", "demand", "customer", "supplier", "routing"), groups);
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

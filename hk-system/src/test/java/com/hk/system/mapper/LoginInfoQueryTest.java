package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.datasource.handler.AuditMetaObjectHandler;
import com.hk.common.security.permission.DataPermissionSqlInterceptor;
import com.hk.common.security.permission.DataPermissionSqlUtils;
import com.hk.system.api.RemoteLogService;
import com.hk.system.api.domain.dto.LoginInfoDTO;
import com.hk.system.api.domain.vo.LoginInfoVO;
import com.hk.system.api.model.LoginUser;
import com.hk.system.convert.LoginInfoConvert;
import com.hk.system.controller.LoginInfoController;
import com.hk.system.domain.LoginInfo;
import com.hk.system.service.impl.LoginInfoServiceImpl;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.InputStream;
import java.sql.Statement;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 登录日志字段值权限、分页、审计填充与远程路径回归测试。
 *
 * @author hk
 * @date 2026-11-02 10:30:00
 */
class LoginInfoQueryTest {

    /**
     * 隔离内存数据库会话。
     */
    private SqlSession session;

    /**
     * 登录日志业务实现。
     */
    private LoginInfoServiceImpl service;

    /**
     * 登录日志真实数据访问接口。
     */
    private LoginInfoMapper mapper;

    /**
     * 加载真实映射和公共审计、权限、分页处理器。
     *
     * @throws Exception 映射加载或建表失败时抛出
     */
    @BeforeEach
    void initialize() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("login-info-test", new JdbcTransactionFactory(),
                new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "")));
        GlobalConfigUtils.getGlobalConfig(configuration).setMetaObjectHandler(new AuditMetaObjectHandler());
        configuration.addInterceptor(new PageInterceptor());
        configuration.addInterceptor(new DataPermissionSqlInterceptor());
        String resource = "mapper/system/LoginInfoMapper.xml";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(LoginInfoMapper.class);
        service = new LoginInfoServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "loginInfoMapper", mapper);
        ReflectionTestUtils.setField(service, "loginInfoConvert", Mappers.getMapper(LoginInfoConvert.class));
        ReflectionTestUtils.setField(service, "permissionQueryExecutor", new DataPermissionSqlUtils.QueryExecutor());
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("""
                    create table sys_logininfor (
                        id bigint auto_increment primary key, user_name varchar(50), ipaddr varchar(128),
                        status char(1), msg varchar(255), access_time timestamp, create_by varchar(64),
                        create_time timestamp, update_by varchar(64), update_time timestamp, remark varchar(500))
                    """);
            statement.execute("""
                    insert into sys_logininfor values
                    (1,'alice','10.0.0.1','0','成功','2026-11-02 10:15:10','alice','2026-11-02 10:15:10','alice','2026-11-02 10:15:10','保留'),
                    (2,'bob','10.0.0.2','1','失败','2026-11-02 10:15:40','bob','2026-11-02 10:15:40','bob','2026-11-02 10:16:20','待核实'),
                    (3,'carol','10.0.0.3','0','成功','2026-11-02 11:00:00','carol','2026-11-02 11:00:00','carol','2026-11-02 11:00:00','保留')
                    """);
        }
    }

    /**
     * 清理分页、权限线程上下文及内存库连接。
     */
    @AfterEach
    void cleanup() {
        PageHelper.clearPage();
        SecurityContextHolder.remove();
        if (session != null) {
            session.close();
        }
    }

    /**
     * 隐藏状态列仍按状态过滤，计数和翻页同步受限，多角色条件完整合并。
     */
    @Test
    void filtersHiddenColumnBeforePaginationAndCombinesRoleBranches() {
        login(List.of(branch("status", "1")));
        PageHelper.startPage(1, 1).setOrderBy("id asc");
        List<LoginInfoVO> rows = service.selectLoginInfoList(new LoginInfoDTO());
        assertEquals(1, new PageInfo<>(rows).getTotal());
        assertEquals(List.of(2L), rows.stream().map(LoginInfoVO::getId).toList());
        PageHelper.startPage(2, 1);
        List<LoginInfoVO> next = service.selectLoginInfoList(new LoginInfoDTO());
        assertTrue(next.isEmpty());
        assertEquals(1, new PageInfo<>(next).getTotal());

        login(List.of(branch("status", "1"), branch("userName", "carol")));
        PageHelper.startPage(1, 10).setOrderBy("id asc");
        assertEquals(List.of(2L, 3L), service.selectLoginInfoList(new LoginInfoDTO()).stream()
                .map(LoginInfoVO::getId).toList());

        login(List.of(branch("unknownField", "value")));
        PageHelper.startPage(1, 10);
        assertThrows(RuntimeException.class, () -> service.selectLoginInfoList(new LoginInfoDTO()));
        assertNull(PageHelper.getLocalPage());
        login(List.of());
        assertEquals(3, service.selectLoginInfoList(new LoginInfoDTO()).size());
    }

    /**
     * 校验基础字段完整返回且筛选生效，日期时间控件按分钟匹配。
     */
    @Test
    void returnsAndFiltersAuditFields() {
        login(List.of());
        LoginInfoDTO query = new LoginInfoDTO();
        query.setCreateBy("bo");
        query.setUpdateBy("bo");
        query.setRemark("核实");
        WebDataBinder binder = new WebDataBinder(query);
        new LoginInfoController().initBinder(binder);
        binder.bind(new MutablePropertyValues(Map.of(
                "accessTime", "2026-11-02 10:15",
                "createTime", "2026-11-02 10:15",
                "updateTime", "2026-11-02 10:16",
                "createTimeStart", "2026-11-02 10:15:30",
                "createTimeEnd", "2026-11-02 10:15:59",
                "updateTimeStart", "2026-11-02 10:16:00",
                "updateTimeEnd", "2026-11-02 10:16:59")));
        assertFalse(binder.getBindingResult().hasErrors());
        assertEquals(DateUtils.parseDateTime("2026-11-02 10:15:00"), query.getAccessTime());
        List<LoginInfoVO> rows = service.selectLoginInfoList(query);
        assertEquals(1, rows.size());
        LoginInfoVO row = rows.get(0);
        assertEquals(2L, row.getId());
        assertEquals("bob", row.getCreateBy());
        assertEquals("bob", row.getUpdateBy());
        assertNotNull(row.getCreateTime());
        assertNotNull(row.getUpdateTime());
        assertEquals("待核实", row.getRemark());
        query.setCreateBy("alice");
        assertTrue(service.selectLoginInfoList(query).isEmpty());
    }

    /**
     * 未登录的认证回调由公共处理器填充时间，访问账号承接审计人员，远程接口指向真实保存地址。
     *
     * @throws Exception 远程方法解析失败时抛出
     */
    @Test
    void fillsAuditFieldsWithoutLoginAndUsesMatchingFeignPath() throws Exception {
        SecurityContextHolder.remove();
        LoginInfoDTO request = new LoginInfoDTO();
        request.setId(99L);
        request.setUserName("new-user");
        request.setStatus("1");
        request.setCreateBy("forged");
        request.setUpdateBy("forged");
        request.setCreateTime(new Date(0));
        request.setUpdateTime(new Date(0));
        request.setRemark("认证记录");
        assertTrue(service.saveLoginInfo(request));
        LoginInfo saved = mapper.selectOne(new QueryWrapper<LoginInfo>()
                .eq("user_name", "new-user"));
        assertNotEquals(99L, saved.getId());
        assertEquals("new-user", saved.getCreateBy());
        assertEquals("new-user", saved.getUpdateBy());
        assertTrue(saved.getCreateTime().getTime() > 0);
        assertTrue(saved.getUpdateTime().getTime() > 0);
        assertNotNull(saved.getAccessTime());
        assertEquals("1", saved.getStatus());
        assertEquals("认证记录", saved.getRemark());
        assertArrayEquals(new String[]{"/loginInfo/add"}, RemoteLogService.class
                .getMethod("saveLoginInfo", LoginInfoDTO.class, String.class).getAnnotation(PostMapping.class).value());
    }

    /**
     * 创建当前登录日志页面的字段授权分支。
     *
     * @param field 过滤字段
     * @param value 允许值
     * @return 全部部门范围附加字段条件的授权分支
     */
    private DataScopePermissionBranch branch(String field, String value) {
        DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
        condition.setPageId(501L);
        condition.setFieldCode(field);
        condition.setDataType("STRING");
        condition.setOperator("EQ");
        condition.setValueType("FIXED");
        condition.setValues(List.of(value));
        DataScopePermissionBranch branch = new DataScopePermissionBranch();
        branch.setAllData(true);
        branch.getConditions().add(condition);
        return branch;
    }

    /**
     * 设置可信用户及当前页面上下文，展示权限仅包含用户账号列。
     *
     * @param branches 完整数据权限分支
     */
    private void login(List<DataScopePermissionBranch> branches) {
        LoginUser user = new LoginUser();
        user.setUserid(99L);
        user.setUsername("operator");
        DataScopePermission permission = new DataScopePermission();
        permission.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        permission.setUserId(99L);
        permission.setBranches(branches);
        user.setDataPermission(permission);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:108:501");
        SecurityContextHolder.set(SecurityConstants.COLUMN_PERMISSION_SCOPES,
                Map.of("100:108:501", List.of("userName")));
    }
}

package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.domain.User;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.defaults.DefaultSqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户资料修改与密码重置的数据库写入边界测试。
 *
 * @author hk
 * @date 2026-10-16 17:30:00
 */
class UserPasswordUpdateTest {

    /**
     * 普通编辑忽略任何密码入参，仅专用重置方法更新密码且不会影响其他账号。
     *
     * @throws Exception 数据库初始化或查询失败
     */
    @Test
    void profileUpdatesPreservePasswordsAndResetStillWorks() throws Exception {
        UnpooledDataSource source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        String originalHash = SecurityUtils.encryptPassword("original-password");
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    create table sys_user(id bigint primary key, nick_name varchar(30), password varchar(100),
                        pwd_update_date timestamp, update_time timestamp)
                    """);
            try (var insert = connection.prepareStatement("""
                    insert into sys_user(id,nick_name,password,pwd_update_date)
                    values(?,'原昵称',?,timestamp '2026-01-01 00:00:00')
                    """)) {
                insert.setLong(1, 1L);
                insert.setString(2, originalHash);
                insert.executeUpdate();
                insert.setLong(1, 100L);
                insert.executeUpdate();
            }
        }
        Configuration configuration = new Configuration(new Environment("user-password-test",
                new JdbcTransactionFactory(), source));
        String resource = "mapper/system/UserMapper.xml";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (SqlSession session = new DefaultSqlSessionFactory(configuration).openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            User user = new User(1L);
            user.setNickName("修改后昵称");
            for (String password : Arrays.asList(null, "", "unexpected-password")) {
                user.setPassword(password);
                assertEquals(1, mapper.updateUserInfo(user));
                try (Statement statement = session.getConnection().createStatement(); ResultSet rows = statement.executeQuery(
                        "select password, pwd_update_date, nick_name from sys_user where id=1")) {
                    assertTrue(rows.next());
                    assertEquals(originalHash, rows.getString(1));
                    assertEquals("2026-01-01 00:00:00.0", rows.getTimestamp(2).toString());
                    assertEquals("修改后昵称", rows.getString(3));
                }
            }
            String resetHash = SecurityUtils.encryptPassword("123456");
            assertEquals(1, mapper.resetUserPwd(1L, resetHash));
            try (Statement statement = session.getConnection().createStatement(); ResultSet rows = statement.executeQuery(
                    "select id,password from sys_user order by id")) {
                assertTrue(rows.next());
                assertEquals(1L, rows.getLong(1));
                assertTrue(SecurityUtils.matchesPassword("123456", rows.getString(2)));
                assertTrue(rows.next());
                assertEquals(100L, rows.getLong(1));
                assertEquals(originalHash, rows.getString(2));
            }
        }
    }
}

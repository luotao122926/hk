package com.hk.system.mapper;

import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.api.domain.vo.UserVO;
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
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户列表和详情的部门关联映射回归测试。
 *
 * @author hk
 * @date 2026-10-16 16:00:00
 */
class UserDepartmentMappingTest {

    /**
     * 验证部门名称和标识进入视图对象，未绑定或已失效的关联不会虚构部门。
     *
     * @throws Exception 数据库初始化或查询失败
     */
    @Test
    void mapsDepartmentForListAndDetailWithoutChangingPersistenceEntity() throws Exception {
        UnpooledDataSource source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    create table sys_user (
                        user_id bigint primary key, dept_id bigint, dept_name varchar(30), user_name varchar(30), user_type varchar(2),
                        nick_name varchar(30), email varchar(50), avatar varchar(100), phonenumber varchar(11),
                        password varchar(100), sex varchar(1), status varchar(1), del_flag varchar(1),
                        login_ip varchar(50), login_date timestamp, pwd_update_date timestamp,
                        create_by varchar(30), create_time timestamp, update_by varchar(30), update_time timestamp,
                        remark varchar(100))
                    """);
            statement.execute("create table sys_dept(dept_id bigint primary key, dept_name varchar(30), leader varchar(30))");
            statement.execute("insert into sys_dept values(10, '研发部门', 'leader')");
            statement.execute("""
                    insert into sys_user(user_id, dept_id, user_name, nick_name, del_flag)
                    values(1,10,'admin','管理员','0'),(2,null,'user2','未绑定','0'),(3,99,'user3','失效关联','0')
                    """);
        }
        Configuration configuration = new Configuration(new Environment("user-department-test",
                new JdbcTransactionFactory(), source));
        String resource = "mapper/system/UserMapper.xml";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (SqlSession session = new DefaultSqlSessionFactory(configuration).openSession()) {
            UserMapper mapper = session.getMapper(UserMapper.class);
            UserDTO query = new UserDTO();
            query.setUserId(1L);
            List<UserVO> rows = mapper.selectUserList(query);
            assertEquals(1, rows.size());
            assertEquals(10L, rows.get(0).getDeptId());
            assertEquals("研发部门", rows.get(0).getDept().getDeptName());
            assertEquals(10L, rows.get(0).getDept().getDeptId());
            UserVO detail = mapper.selectUserDetailById(1L);
            assertEquals("研发部门", detail.getDept().getDeptName());
            assertEquals("leader", detail.getDept().getLeader());
            assertNull(mapper.selectUserDetailById(2L).getDept());
            assertNull(mapper.selectUserDetailById(3L).getDept());
            assertNull(mapper.selectUserDetailById(999L));
            UserDTO batchQuery = new UserDTO();
            batchQuery.setUserIds(List.of(1L, 3L));
            assertEquals(List.of(1L, 3L), mapper.selectUserList(batchQuery).stream()
                    .map(UserVO::getUserId).sorted().toList());
            batchQuery.setUserIds(List.of());
            assertTrue(mapper.selectUserList(batchQuery).isEmpty());
        }
    }
}

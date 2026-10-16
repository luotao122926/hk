-- 华中科技大学部门初始化（官网核对日期：2026-10-15）
-- 组织机构：https://www.hust.edu.cn/xxgk/zzjg.htm
-- 院系设置：https://www.hust.edu.cn/yxsz.htm
-- 学校根节点 + 六个官网栏目节点 + 99 个机构节点，共 106 个节点。
-- 学院（系、所）、机关部处、直属单位、产业、附属单位为官网展示分组，不代表额外行政级别。
-- 同济医学院及其三家附属医院按组织机构页栏目展示。
-- 医学院系按院系设置页列入“学院（系、所）”，不推断官网未展示的院内上下级。
-- 保留合署机构全称，不填未经核实的负责人、电话，不调整用户归属和角色授权。
-- 按父节点和名称匹配有效记录，已存在数据不覆盖，重复执行不新增。
-- 在主库 hk 执行，使用同一连接完整运行。所有业务数据写入均在事务内。
USE hk;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
START TRANSACTION;

DROP TEMPORARY TABLE IF EXISTS tmp_hust_dept_seed;
CREATE TEMPORARY TABLE tmp_hust_dept_seed (
    parent_name varchar(30) NOT NULL,
    dept_name varchar(30) NOT NULL,
    order_num int NOT NULL,
    PRIMARY KEY (parent_name, dept_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO tmp_hust_dept_seed (parent_name, dept_name, order_num) VALUES
('', '学院（系、所）', 1),
('学院（系、所）', '数学与统计学院', 1),
('学院（系、所）', '物理学院', 2),
('学院（系、所）', '化学与化工学院', 3),
('学院（系、所）', '生命科学与技术学院', 4),
('学院（系、所）', '机械科学与工程学院', 5),
('学院（系、所）', '材料科学与工程学院', 6),
('学院（系、所）', '能源与动力工程学院', 7),
('学院（系、所）', '中欧清洁与可再生能源学院', 8),
('学院（系、所）', '电气与电子工程学院', 9),
('学院（系、所）', '船舶与海洋工程学院', 10),
('学院（系、所）', '电子信息与通信学院', 11),
('学院（系、所）', '光学与电子信息学院', 12),
('学院（系、所）', '未来技术学院', 13),
('学院（系、所）', '工程科学学院', 14),
('学院（系、所）', '集成电路学院', 15),
('学院（系、所）', '人工智能与自动化学院', 16),
('学院（系、所）', '计算机科学与技术学院', 17),
('学院（系、所）', '航空航天学院', 18),
('学院（系、所）', '建筑与城市规划学院', 19),
('学院（系、所）', '土木与水利工程学院', 20),
('学院（系、所）', '环境科学与工程学院', 21),
('学院（系、所）', '网络空间安全学院', 22),
('学院（系、所）', '软件学院', 23),
('学院（系、所）', '设计学院', 24),
('学院（系、所）', '管理学院', 25),
('学院（系、所）', '经济学院', 26),
('学院（系、所）', '公共管理学院', 27),
('学院（系、所）', '人文学院', 28),
('学院（系、所）', '哲学学院', 29),
('学院（系、所）', '法学院', 30),
('学院（系、所）', '社会学院', 31),
('学院（系、所）', '马克思主义学院', 32),
('学院（系、所）', '外国语学院', 33),
('学院（系、所）', '新闻与信息传播学院', 34),
('学院（系、所）', '教育科学研究院', 35),
('学院（系、所）', '体育学院', 36),
('学院（系、所）', '艺术学院', 37),
('学院（系、所）', '基础医学院', 38),
('学院（系、所）', '公共卫生学院', 39),
('学院（系、所）', '药学院', 40),
('学院（系、所）', '法医学系', 41),
('学院（系、所）', '医药卫生管理学院', 42),
('学院（系、所）', '护理学院', 43),
('学院（系、所）', '生殖健康研究所', 44),
('学院（系、所）', '口腔医学院', 45),
('学院（系、所）', '第一临床学院', 46),
('学院（系、所）', '第二临床学院', 47),
('学院（系、所）', '第三临床学院', 48),
('学院（系、所）', '医疗装备科学与工程研究院', 49),
('', '机关部处', 2),
('机关部处', '党委办公室、校长办公室', 1),
('机关部处', '纪检监察机构办公室', 2),
('机关部处', '党委巡视工作办公室', 3),
('机关部处', '组织部、党校', 4),
('机关部处', '宣传部、新闻中心', 5),
('机关部处', '统战部', 6),
('机关部处', '党委学生工作部、学生工作处、人民武装部', 7),
('机关部处', '保卫部（处）', 8),
('机关部处', '党委老干部工作部、党委离退休工作部、离退休工作处', 9),
('机关部处', '校团委', 10),
('机关部处', '党委教师工作部、人事处、人才工作办公室', 11),
('机关部处', '党委保密委员会办公室', 12),
('机关部处', '机关党委', 13),
('机关部处', '本科生院（评估办）', 14),
('机关部处', '研究生院', 15),
('机关部处', '国家卓越工程师学院', 16),
('机关部处', '实验室与设备管理处', 17),
('机关部处', '科学技术发展院', 18),
('机关部处', '财务处、国有资产管理委员会办公室', 19),
('机关部处', '审计处', 20),
('机关部处', '国际交流处、港澳台事务办公室', 21),
('机关部处', '基建与规划处', 22),
('机关部处', '房产管理处、住房制度改革办公室', 23),
('机关部处', '总务后勤处', 24),
('机关部处', '校友工作及对外联络办公室、教育发展基金管理处', 25),
('机关部处', '校工会', 26),
('机关部处', '发展规划与学科建设处', 27),
('机关部处', '网络与信息化办公室', 28),
('机关部处', '人文社会科学处', 29),
('机关部处', '经营性资产管理委员会办公室', 30),
('机关部处', '基础与继续教育管理办公室', 31),
('机关部处', '国际医学创新中心办公室', 32),
('机关部处', '国家网络安全人才与创新基地校区综合办公室', 33),
('机关部处', '国际教育科技创新园区建设工作办公室', 34),
('', '直属单位', 3),
('直属单位', '图书馆', 1),
('直属单位', '档案馆', 2),
('直属单位', '校医院', 3),
('直属单位', '校史研究室', 4),
('直属单位', '国际教育学院', 5),
('直属单位', '继续教育学院（教育培训学院）', 6),
('直属单位', '采购与招标中心', 7),
('直属单位', '工程实践创新中心', 8),
('直属单位', '集体所有制人员管理中心', 9),
('', '产业', 4),
('产业', '武汉华中科大资产管理有限公司', 1),
('', '附属单位', 5),
('附属单位', '附属中学', 1),
('附属单位', '附属小学', 2),
('附属单位', '附属幼儿园', 3),
('', '同济医学院', 6),
('同济医学院', '附属协和医院', 1),
('同济医学院', '附属同济医院', 2),
('同济医学院', '附属梨园医院', 3);

SET @hust_before_count = (SELECT COUNT(*) FROM sys_dept);

INSERT INTO sys_dept (
    parent_id, ancestors, dept_name, order_num, status, del_flag,
    create_by, create_time, update_by, update_time
)
SELECT 0, '0', '华中科技大学', 1, '0', '0', 'admin', NOW(), 'admin', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM sys_dept WHERE parent_id = 0 AND dept_name = '华中科技大学' AND del_flag = '0'
);

SET @hust_root_id = (
    SELECT MIN(dept_id) FROM sys_dept
    WHERE parent_id = 0 AND dept_name = '华中科技大学' AND del_flag = '0'
);

-- 先写栏目，ID 全部由数据库生成。
INSERT INTO sys_dept (
    parent_id, ancestors, dept_name, order_num, status, del_flag,
    create_by, create_time, update_by, update_time
)
SELECT root.dept_id, CONCAT(root.ancestors, ',', root.dept_id),
       seed.dept_name, seed.order_num, '0', '0', 'admin', NOW(), 'admin', NOW()
FROM tmp_hust_dept_seed seed
JOIN sys_dept root ON root.dept_id = @hust_root_id
LEFT JOIN sys_dept existing
    ON existing.parent_id = root.dept_id AND existing.dept_name = seed.dept_name AND existing.del_flag = '0'
WHERE seed.parent_name = '' AND existing.dept_id IS NULL;

-- 再写具体机构，使用已生成的栏目 ID 建立父子关系与祖级路径。
INSERT INTO sys_dept (
    parent_id, ancestors, dept_name, order_num, status, del_flag,
    create_by, create_time, update_by, update_time
)
SELECT parent.dept_id, CONCAT(parent.ancestors, ',', parent.dept_id),
       seed.dept_name, seed.order_num, '0', '0', 'admin', NOW(), 'admin', NOW()
FROM tmp_hust_dept_seed seed
JOIN sys_dept parent
    ON parent.parent_id = @hust_root_id AND parent.dept_name = seed.parent_name AND parent.del_flag = '0'
LEFT JOIN sys_dept existing
    ON existing.parent_id = parent.dept_id AND existing.dept_name = seed.dept_name AND existing.del_flag = '0'
WHERE seed.parent_name <> '' AND existing.dept_id IS NULL;

SELECT @hust_root_id AS root_id, COUNT(*) - @hust_before_count AS inserted_count FROM sys_dept;
SELECT parent.dept_name AS category, COUNT(child.dept_id) AS institution_count
FROM sys_dept parent
LEFT JOIN sys_dept child ON child.parent_id = parent.dept_id AND child.del_flag = '0'
WHERE parent.parent_id = @hust_root_id AND parent.del_flag = '0'
GROUP BY parent.dept_id, parent.dept_name, parent.order_num
ORDER BY parent.order_num;

-- 验证：total_nodes 应为 106，其余计数应全部为 0。
WITH RECURSIVE hust_tree AS (
    SELECT dept_id, parent_id, ancestors, dept_name FROM sys_dept WHERE dept_id = @hust_root_id
    UNION ALL
    SELECT child.dept_id, child.parent_id, child.ancestors, child.dept_name
    FROM sys_dept child JOIN hust_tree parent ON child.parent_id = parent.dept_id
    WHERE child.del_flag = '0'
)
SELECT COUNT(*) AS total_nodes,
       SUM(CASE WHEN tree.parent_id <> 0 AND parent.dept_id IS NULL THEN 1 ELSE 0 END) AS orphan_nodes,
       SUM(CASE WHEN tree.parent_id = 0 THEN tree.ancestors <> '0'
                ELSE tree.ancestors <> CONCAT(parent.ancestors, ',', parent.dept_id) END) AS invalid_ancestors,
       COUNT(*) - COUNT(DISTINCT tree.parent_id, tree.dept_name) AS duplicate_nodes
FROM hust_tree tree LEFT JOIN sys_dept parent ON parent.dept_id = tree.parent_id;

DROP TEMPORARY TABLE tmp_hust_dept_seed;
COMMIT;


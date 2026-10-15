/** 公共字段数据类型，与后端 DataType 编码保持一致。 */
export enum DataType {
    STRING = 'STRING',
    NUMBER = 'NUMBER',
    ENUM = 'ENUM',
    ARRAY = 'ARRAY',
    API = 'API',
    BOOLEAN = 'BOOLEAN',
    DATE = 'DATE',
    DATA_INTERVAL = 'DATA_INTERVAL',
    DATETIME = 'DATETIME'
}

/** 页面列接口参数的取值来源。 */
export enum ApiDataSourceParamSource {
    FIXED = 'FIXED',
    QUERY_FIELD = 'QUERY_FIELD',
    FORM_FIELD = 'FORM_FIELD',
    CONTEXT = 'CONTEXT',
    ROUTE = 'ROUTE'
}

/** 部门数据权限范围，与后端 DeptDataScope 的稳定编码一致。 */
export enum DeptDataScope {
    ALL = '1',
    CUSTOM = '2',
    DEPT = '3',
    DEPT_AND_CHILD = '4',
    SELF = '5'
}

/** 数据权限过滤值的取值来源。 */
export enum DataPermissionValueType {
    FIXED = 'FIXED',
    CURRENT_USER = 'CURRENT_USER',
    CURRENT_DEPT = 'CURRENT_DEPT'
}

/** 数据权限运算符，与后端 DataPermissionOperator 编码保持一致。 */
export enum DataPermissionOperator {
    EQ = 'EQ',
    NE = 'NE',
    GT = 'GT',
    GE = 'GE',
    LT = 'LT',
    LE = 'LE',
    IN = 'IN',
    NOT_IN = 'NOT_IN',
    BETWEEN = 'BETWEEN',
    LIKE = 'LIKE',
    IS_NULL = 'IS_NULL',
    IS_NOT_NULL = 'IS_NOT_NULL'
}

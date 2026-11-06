/** 公共字段数据类型，与后端 DataType 编码保持一致。 */
export var DataType;
(function (DataType) {
    DataType["STRING"] = "STRING";
    DataType["NUMBER"] = "NUMBER";
    DataType["ENUM"] = "ENUM";
    DataType["ARRAY"] = "ARRAY";
    DataType["API"] = "API";
    DataType["BOOLEAN"] = "BOOLEAN";
    DataType["DATE"] = "DATE";
    DataType["DATA_INTERVAL"] = "DATA_INTERVAL";
    DataType["DATETIME"] = "DATETIME";
})(DataType || (DataType = {}));
/** 页面列接口参数的取值来源。 */
export var ApiDataSourceParamSource;
(function (ApiDataSourceParamSource) {
    ApiDataSourceParamSource["FIXED"] = "FIXED";
    ApiDataSourceParamSource["QUERY_FIELD"] = "QUERY_FIELD";
    ApiDataSourceParamSource["FORM_FIELD"] = "FORM_FIELD";
    ApiDataSourceParamSource["CONTEXT"] = "CONTEXT";
    ApiDataSourceParamSource["ROUTE"] = "ROUTE";
})(ApiDataSourceParamSource || (ApiDataSourceParamSource = {}));
/** 部门数据权限范围，与后端 DeptDataScope 的稳定编码一致。 */
export var DeptDataScope;
(function (DeptDataScope) {
    DeptDataScope["ALL"] = "1";
    DeptDataScope["CUSTOM"] = "2";
    DeptDataScope["DEPT"] = "3";
    DeptDataScope["DEPT_AND_CHILD"] = "4";
    DeptDataScope["SELF"] = "5";
})(DeptDataScope || (DeptDataScope = {}));
/** 数据权限过滤值的取值来源。 */
export var DataPermissionValueType;
(function (DataPermissionValueType) {
    DataPermissionValueType["FIXED"] = "FIXED";
    DataPermissionValueType["CURRENT_USER"] = "CURRENT_USER";
    DataPermissionValueType["CURRENT_DEPT"] = "CURRENT_DEPT";
})(DataPermissionValueType || (DataPermissionValueType = {}));
/** 数据权限运算符，与后端 DataPermissionOperator 编码保持一致。 */
export var DataPermissionOperator;
(function (DataPermissionOperator) {
    DataPermissionOperator["EQ"] = "EQ";
    DataPermissionOperator["NE"] = "NE";
    DataPermissionOperator["GT"] = "GT";
    DataPermissionOperator["GE"] = "GE";
    DataPermissionOperator["LT"] = "LT";
    DataPermissionOperator["LE"] = "LE";
    DataPermissionOperator["IN"] = "IN";
    DataPermissionOperator["NOT_IN"] = "NOT_IN";
    DataPermissionOperator["BETWEEN"] = "BETWEEN";
    DataPermissionOperator["LIKE"] = "LIKE";
    DataPermissionOperator["IS_NULL"] = "IS_NULL";
    DataPermissionOperator["IS_NOT_NULL"] = "IS_NOT_NULL";
})(DataPermissionOperator || (DataPermissionOperator = {}));

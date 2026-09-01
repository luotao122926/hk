/* 基础数据物料列表主动访问测试配置，不配置鉴权记录。 */
insert into sys_integration_api
(id, channel_code, channel_name, api_code, api_name, direction, operation_type,
 request_method, request_path, base_url, request_header_params, request_body_params,
 batch_enabled, batch_param_position, batch_no_param, batch_size_param, batch_start_no,
 batch_size, max_batch_count, connect_timeout, read_timeout, sort_order, enabled,
 remark, create_by, create_time, update_by, update_time)
values (202608270001, 'BASIC_DATA_LOCAL', '基础数据服务', 'ITEM_LIST', '物料列表', 'OUTBOUND', 'PULL',
        'GET', '/item/list', 'http://127.0.0.1:8204', json_object(), json_object(),
        '0', 'QUERY', 'pageNum', 'pageSize', 1, 20, 1000, 5000, 30000, 0, '1',
        '主动访问基础数据物料列表接口测试配置，无需鉴权', 'hk', now(), 'hk', now()) on duplicate key
update
    channel_name =
values (channel_name), api_name =
values (api_name), request_method =
values (request_method), request_path =
values (request_path), base_url =
values (base_url), request_header_params =
values (request_header_params), request_body_params =
values (request_body_params), batch_enabled =
values (batch_enabled), batch_param_position =
values (batch_param_position), batch_no_param =
values (batch_no_param), batch_size_param =
values (batch_size_param), batch_start_no =
values (batch_start_no), batch_size =
values (batch_size), max_batch_count =
values (max_batch_count), connect_timeout =
values (connect_timeout), read_timeout =
values (read_timeout), sort_order =
values (sort_order), enabled =
values (enabled), remark =
values (remark), update_by =
values (update_by), update_time =
values (update_time);

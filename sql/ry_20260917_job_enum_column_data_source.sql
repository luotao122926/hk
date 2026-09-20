/* 定时任务弹框枚举数据源迁移，可重复执行。 */
start transaction;

update sys_column column_info
    join sys_page page_info on page_info.page_id = column_info.page_id
set column_info.data_type          = 'ENUM',
    column_info.data_source        = case column_info.column_code
                                         when 'scheduleType' then 'ScheduleTypeEnum'
                                         when 'executorRouteStrategy' then 'ExecutorRouteStrategyEnum'
                                         when 'executorBlockStrategy' then 'ExecutorBlockStrategyEnum'
        end,
    column_info.data_source_params = null,
    column_info.update_by          = 'system',
    column_info.update_time        = sysdate()
where page_info.route_name = 'jobs'
  and column_info.column_code in ('scheduleType', 'executorRouteStrategy', 'executorBlockStrategy');

commit;

select column_info.column_id,
       column_info.column_code,
       column_info.column_name,
       column_info.data_type,
       column_info.data_source
from sys_column column_info
         join sys_page page_info on page_info.page_id = column_info.page_id
where page_info.route_name = 'jobs'
  and column_info.column_code in ('scheduleType', 'executorRouteStrategy', 'executorBlockStrategy')
order by column_info.order_num;

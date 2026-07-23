<template>
  <div class="app-container">
    <el-form v-show="showSearch" ref="queryForm" :inline="true" :model="queryParams" label-width="68px" size="small">
      <el-form-item label="任务名称" prop="jobName">
        <el-input v-model="queryParams.jobName" clearable placeholder="请输入任务名称" style="width: 240px"
                  @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <el-form-item label="任务分组" prop="jobGroup">
        <el-select v-model="queryParams.jobGroup" clearable placeholder="请选择任务分组" style="width: 240px">
          <el-option v-for="item in dict.type['sys_hk-job_group']" :key="item.value" :label="item.label"
                     :value="item.value"/>
        </el-select>
      </el-form-item>
      <el-form-item label="执行状态" prop="status">
        <el-select v-model="queryParams.status" clearable placeholder="请选择执行状态" style="width: 240px">
          <el-option v-for="item in dict.type['sys_hk-common_status']" :key="item.value" :label="item.label"
                     :value="item.value"/>
        </el-select>
      </el-form-item>
      <el-form-item label="执行时间">
        <el-date-picker v-model="dateRange" end-placeholder="结束日期" range-separator="-" start-placeholder="开始日期"
                        style="width: 240px" type="daterange" value-format="yyyy-MM-dd"/>
      </el-form-item>
      <el-form-item>
        <el-button icon="el-icon-search" size="mini" type="primary" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button v-hasPermi="['monitor:job:remove']" :disabled="multiple" icon="el-icon-delete" plain size="mini"
                   type="danger"
                   @click="handleDelete">删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button v-hasPermi="['monitor:job:remove']" icon="el-icon-delete" plain size="mini" type="danger"
                   @click="handleClean">清空
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button v-hasPermi="['monitor:job:export']" icon="el-icon-download" plain size="mini" type="warning"
                   @click="handleExport">导出
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button icon="el-icon-close" plain size="mini" type="warning" @click="handleClose">关闭</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="jobLogList" @selection-change="handleSelectionChange">
      <el-table-column align="center" type="selection" width="55"/>
      <el-table-column align="center" label="日志编号" prop="jobLogId" width="80"/>
      <el-table-column :show-overflow-tooltip="true" align="center" label="任务名称" prop="jobName"/>
      <el-table-column :show-overflow-tooltip="true" align="center" label="任务分组" prop="jobGroup">
        <template slot-scope="scope">
          <dict-tag :options="dict.type['sys_hk-job_group']" :value="scope.row.jobGroup"/>
        </template>
      </el-table-column>
      <el-table-column :show-overflow-tooltip="true" align="center" label="调用目标" prop="invokeTarget"/>
      <el-table-column :show-overflow-tooltip="true" align="center" label="日志信息" prop="jobMessage"/>
      <el-table-column align="center" label="执行状态" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type['sys_hk-common_status']" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column align="center" label="执行时间" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" class-name="small-padding fixed-width" label="操作">
        <template slot-scope="scope">
          <el-button v-hasPermi="['monitor:job:query']" icon="el-icon-view" size="mini" type="text"
                     @click="handleView(scope.row)">详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :limit.sync="queryParams.pageSize" :page.sync="queryParams.pageNum" :total="total"
                @pagination="getList"/>

    <job-detail :row="form" :visible.sync="open" type="log"/>
  </div>
</template>

<script>
import {getJob} from '@/hk-api/hk-monitor/job'
import {cleanJobLog, delJobLog, listJobLog} from '@/hk-api/hk-monitor/jobLog'
import JobDetail from './detail'

export default {
  name: 'JobLog',
  components: {JobDetail},
  dicts: ['sys_hk-common_status', 'sys_hk-job_group'],
  data() {
    return {
      loading: true,
      ids: [],
      multiple: true,
      showSearch: true,
      total: 0,
      jobLogList: [],
      open: false,
      dateRange: [],
      form: {},
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        jobName: undefined,
        jobGroup: undefined,
        status: undefined
      }
    }
  },
  created() {
    const jobId = this.$route.params && this.$route.params.jobId
    if (jobId) {
      getJob(jobId).then(response => {
        this.queryParams.jobName = response.data.jobName
        this.queryParams.jobGroup = response.data.jobGroup
        this.getList()
      })
      return
    }
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listJobLog(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
        this.jobLogList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    handleClose() {
      this.$tab.closeOpenPage({path: '/monitor/job'})
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.dateRange = []
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.jobLogId)
      this.multiple = !selection.length
    },
    handleView(row) {
      this.form = row
      this.open = true
    },
    handleDelete() {
      const jobLogIds = this.ids
      this.$modal.confirm('是否确认删除选中的调度日志？').then(() => {
        return delJobLog(jobLogIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {
      })
    },
    handleClean() {
      this.$modal.confirm('是否确认清空所有调度日志？').then(() => {
        return cleanJobLog()
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('清空成功')
      }).catch(() => {
      })
    },
    handleExport() {
      this.download('schedule/job/log/export', {...this.queryParams}, `job_log_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>

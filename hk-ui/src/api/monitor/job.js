import request from '@/utils/request'

export function listJob(query) {
  return request({
    url: '/schedule/job/list',
    method: 'get',
    params: query
  })
}

export function getJob(jobId) {
  return request({
    url: '/schedule/job/' + jobId,
    method: 'get'
  })
}

export function addJob(data) {
  return request({
    url: '/schedule/job',
    method: 'post',
    data
  })
}

export function updateJob(data) {
  return request({
    url: '/schedule/job',
    method: 'put',
    data
  })
}

export function delJob(jobId) {
  return request({
    url: '/schedule/job/' + jobId,
    method: 'delete'
  })
}

export function changeJobStatus(jobId, status) {
  return request({
    url: '/schedule/job/changeStatus',
    method: 'put',
    data: {jobId, status}
  })
}

export function runJob(jobId, jobGroup) {
  return request({
    url: '/schedule/job/run',
    method: 'put',
    data: {jobId, jobGroup}
  })
}

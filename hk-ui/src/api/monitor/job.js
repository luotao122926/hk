import request from '@/utils/request'

export function listJob(query) {
  return request({
    url: '/job/job/list',
    method: 'get',
    params: query
  })
}

export function getJob(jobId) {
  return request({
    url: '/job/job/' + jobId,
    method: 'get'
  })
}

export function addJob(data) {
  return request({
    url: '/job/job',
    method: 'post',
    data
  })
}

export function updateJob(data) {
  return request({
    url: '/job/job',
    method: 'put',
    data
  })
}

export function delJob(jobId) {
  return request({
    url: '/job/job/' + jobId,
    method: 'delete'
  })
}

export function changeJobStatus(jobId, status) {
  return request({
    url: '/job/job/changeStatus',
    method: 'put',
    data: {jobId, status}
  })
}

export function runJob(jobId, jobGroup) {
  return request({
    url: '/job/job/run',
    method: 'put',
    data: {jobId, jobGroup}
  })
}


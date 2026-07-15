import request from '@/utils/request'

export function listJobLog(query) {
  return request({
    url: '/job/job/log/list',
    method: 'get',
    params: query
  })
}

export function delJobLog(jobLogId) {
  return request({
    url: '/job/job/log/' + jobLogId,
    method: 'delete'
  })
}

export function cleanJobLog() {
  return request({
    url: '/job/job/log/clean',
    method: 'delete'
  })
}


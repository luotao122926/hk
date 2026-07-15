export const microApps = [
  {
    id: 'auth',
    name: '认证服务',
    shortName: 'AUTH',
    description: '负责登录、注册、解锁和认证态管理，作为微前端入口服务承接访问控制。',
    color: '#2563eb',
    status: 'integrated',
    route: '/micro/auth',
    routePrefix: '/auth',
    links: [
      { label: '登录页', to: '/login' },
      { label: '注册页', to: '/register' },
      { label: '锁屏页', to: '/lock' }
    ]
  },
  {
    id: 'demand',
    name: '需求服务',
    shortName: 'DEMAND',
    description: '面向需求域的独立前端服务骨架，预留列表、流程、看板和协同入口。',
    color: '#0891b2',
    status: 'planned',
    route: '/micro/demand',
    routePrefix: '/demand',
    links: [
      { label: '服务主页', to: '/micro/demand' }
    ]
  },
  {
    id: 'item',
    name: '商品服务',
    shortName: 'ITEM',
    description: '面向商品、目录和库存域的独立前端服务骨架，预留商品中心与配置入口。',
    color: '#7c3aed',
    status: 'planned',
    route: '/micro/item',
    routePrefix: '/item',
    links: [
      { label: '服务主页', to: '/micro/item' }
    ]
  },
  {
    id: 'job',
    name: '任务服务',
    shortName: 'JOB',
    description: '承载调度任务、执行日志和运维面板，适合作为独立运维子应用拆分。',
    color: '#ea580c',
    status: 'integrated',
    route: '/micro/job',
    routePrefix: '/job',
    links: [
      { label: '服务主页', to: '/micro/job' },
      { label: '任务日志示例', to: '/monitor/job-log/index/1' }
    ]
  },
  {
    id: 'system',
    name: '系统服务',
    shortName: 'SYSTEM',
    description: '集中承载组织、用户、角色、字典与系统级配置，是当前主业务子应用。',
    color: '#16a34a',
    status: 'integrated',
    route: '/micro/system',
    routePrefix: '/system',
    links: [
      { label: '服务主页', to: '/micro/system' },
      { label: '个人中心', to: '/user/profile' }
    ]
  }
]

export function getMicroAppById(id) {
  return microApps.find(item => item.id === id)
}

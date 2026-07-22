import serviceManifest from './service-manifest.json'

const microAppId = process.env.VUE_APP_MICRO_APP || ''
const activeMicroApp = serviceManifest[microAppId] || null
const sharedRoutePaths = new Set(['/', '/index', '/redirect', '/404', '/401', '/login', '/register', '/lock'])

function normalizePath(input = '') {
  if (!input) {
    return '/'
  }
  const normalized = input.replace(/\\/g, '/').replace(/\/+/g, '/')
  if (normalized === '/') {
    return '/'
  }
  return normalized.startsWith('/') ? normalized.replace(/\/$/, '') || '/' : `/${normalized.replace(/\/$/, '')}`
}

function joinRoutePath(parentPath = '', routePath = '') {
  if (!routePath) {
    return normalizePath(parentPath)
  }
  if (routePath.charAt(0) === '/') {
    return normalizePath(routePath)
  }
  return normalizePath(`${normalizePath(parentPath)}/${routePath}`)
}

function matchesPrefix(path, prefixes = []) {
  const normalizedPath = normalizePath(path)
  return prefixes.some(prefix => {
    const normalizedPrefix = normalizePath(prefix)
    return normalizedPath === normalizedPrefix || normalizedPath.startsWith(`${normalizedPrefix}/`)
  })
}

function cloneRoute(route, children) {
  const nextRoute = {...route}
  if (children && children.length) {
    nextRoute.children = children
  } else {
    delete nextRoute.children
    delete nextRoute.redirect
  }
  return nextRoute
}

export function getMicroAppId() {
  return activeMicroApp ? microAppId : ''
}

export function isMicroAppMode() {
  return Boolean(activeMicroApp)
}

export function getMicroAppHomeRoute() {
  return activeMicroApp ? activeMicroApp.entryRoute : '/index'
}

export function getRuntimeAppTitle() {
  const baseTitle = process.env.VUE_APP_TITLE || 'HK Cloud'
  return activeMicroApp ? `${baseTitle} - ${activeMicroApp.title}` : baseTitle
}

export function filterStaticRoutesByMicroApp(routes, parentPath = '') {
  if (!activeMicroApp) {
    return routes
  }

  return routes.reduce((result, route) => {
    const fullPath = joinRoutePath(parentPath, route.path)
    const children = route.children ? filterStaticRoutesByMicroApp(route.children, fullPath) : null
    const metaServiceId = route.meta && route.meta.serviceId
    const matchesCurrentService = metaServiceId
      ? metaServiceId === microAppId
      : matchesPrefix(fullPath, activeMicroApp.pathPrefixes)
    const shouldKeep = sharedRoutePaths.has(fullPath) || matchesCurrentService || (children && children.length > 0)

    if (!shouldKeep) {
      return result
    }

    const nextRoute = cloneRoute(route, children)
    if (nextRoute.path === '/micro') {
      nextRoute.hidden = true
      nextRoute.redirect = activeMicroApp.entryRoute
    }
    result.push(nextRoute)
    return result
  }, [])
}

export function filterMenuRoutesByMicroApp(routes, parentPath = '') {
  if (!activeMicroApp) {
    return routes
  }

  return routes.reduce((result, route) => {
    const fullPath = joinRoutePath(parentPath, route.path)
    const children = route.children ? filterMenuRoutesByMicroApp(route.children, fullPath) : null
    const shouldKeep = matchesPrefix(fullPath, activeMicroApp.menuPrefixes) || (children && children.length > 0)

    if (!shouldKeep) {
      return result
    }

    result.push(cloneRoute(route, children))
    return result
  }, [])
}

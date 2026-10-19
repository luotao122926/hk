import type {RoleResourceGrant, RoleRow, TreeNode} from '@hk/core'

interface ResourceIndex {
    nodes: Map<string, TreeNode>
    parents: Map<string, string>
}

export function createRoleResourceIndex(items: TreeNode[]) {
    const index: ResourceIndex = {
        nodes: new Map<string, TreeNode>(),
        parents: new Map<string, string>()
    }

    function walk(nodes: TreeNode[], parentKey?: string) {
        nodes.forEach((node) => {
            const key = String(node.id)
            index.nodes.set(key, node)
            if (parentKey) {
                index.parents.set(key, parentKey)
            }
            walk(node.children || [], key)
        })
    }

    walk(items)
    return index
}

function collectDescendantKeys(node: TreeNode, keys: Set<string>) {
    keys.add(String(node.id))
    node.children?.forEach((child) => collectDescendantKeys(child, keys))
}

export function toggleRoleResourceKeys(
    items: TreeNode[],
    selectedKeys: string[],
    node: TreeNode,
    checked: boolean
) {
    const index = createRoleResourceIndex(items)
    const next = new Set(selectedKeys)
    const affected = new Set<string>()
    collectDescendantKeys(node, affected)

    if (checked) {
        affected.forEach((key) => next.add(key))
        let parentKey = index.parents.get(String(node.id))
        while (parentKey) {
            next.add(parentKey)
            parentKey = index.parents.get(parentKey)
        }
    } else {
        affected.forEach((key) => next.delete(key))
        let parentKey = index.parents.get(String(node.id))
        while (parentKey) {
            const parent = index.nodes.get(parentKey)
            const hasSelectedChild = parent?.children?.some((child) => next.has(String(child.id))) ?? false
            if (hasSelectedChild) {
                break
            }
            next.delete(parentKey)
            parentKey = index.parents.get(parentKey)
        }
    }

    return [...next]
}

export function collectRoleResourceKeys(items: TreeNode[]) {
    const keys: string[] = []

    function walk(nodes: TreeNode[]) {
        nodes.forEach((node) => {
            if (!node.disabled) {
                keys.push(String(node.id))
            }
            walk(node.children || [])
        })
    }

    walk(items)
    return keys
}

function idsForSegment(selectedKeys: string[], prefix: string) {
    const ids = new Set<number>()
    selectedKeys.forEach((key) => {
        const match = key.match(new RegExp(`(?:^|/)${prefix}:(\\d+)(?:/|$)`))
        if (match) {
            ids.add(Number(match[1]))
        }
    })
    return [...ids]
}

function buildResourceGrants(selectedKeys: string[]): RoleResourceGrant[] {
    const selected = new Set(selectedKeys)
    return selectedKeys.flatMap<RoleResourceGrant>((key) => {
        const menuMatch = key.match(/^system:(\d+)\/menu:(\d+)$/)
        if (!menuMatch) {
            return []
        }
        const [, systemId, menuId] = menuMatch.map(Number)
        const pagePrefix = `${key}/page:`
        const pages = [...selected].flatMap<RoleResourceGrant>((item) => {
            const pageMatch = item.match(new RegExp(`^${pagePrefix}(\\d+)$`))
            if (!pageMatch) {
                return []
            }
            const pageId = Number(pageMatch[1])
            const prefix = `${item}/`
            const resourceIds = (type: 'btn' | 'column') => [...selected]
                .filter((resource) => resource.startsWith(`${prefix}${type}:`))
                .map((resource) => Number(resource.slice(`${prefix}${type}:`.length)))
                .filter(Number.isFinite)
            return [{systemId, menuId, pageId, btnIds: resourceIds('btn'), columnIds: resourceIds('column')}]
        })
        return pages.length ? pages : [{systemId, menuId, btnIds: [], columnIds: []}]
    })
}

export function buildRoleResourceSelection(selectedKeys: string[]): Pick<
    RoleRow,
    'systemIds' | 'menuIds' | 'pageIds' | 'btnIds' | 'columnIds' | 'resourceGrants' | 'resourceKeys'
> {
    return {
        systemIds: idsForSegment(selectedKeys, 'system'),
        menuIds: idsForSegment(selectedKeys, 'menu'),
        pageIds: idsForSegment(selectedKeys, 'page'),
        btnIds: idsForSegment(selectedKeys, 'btn'),
        columnIds: idsForSegment(selectedKeys, 'column'),
        resourceGrants: buildResourceGrants(selectedKeys),
        resourceKeys: [...selectedKeys]
    }
}

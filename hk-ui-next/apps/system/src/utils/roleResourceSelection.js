export function createRoleResourceIndex(items) {
    const index = {
        nodes: new Map(),
        parents: new Map()
    };
    function walk(nodes, parentKey) {
        nodes.forEach((node) => {
            const key = String(node.id);
            index.nodes.set(key, node);
            if (parentKey) {
                index.parents.set(key, parentKey);
            }
            walk(node.children || [], key);
        });
    }
    walk(items);
    return index;
}
function collectDescendantKeys(node, keys) {
    keys.add(String(node.id));
    node.children?.forEach((child) => collectDescendantKeys(child, keys));
}
export function toggleRoleResourceKeys(items, selectedKeys, node, checked) {
    const index = createRoleResourceIndex(items);
    const next = new Set(selectedKeys);
    const affected = new Set();
    collectDescendantKeys(node, affected);
    if (checked) {
        affected.forEach((key) => next.add(key));
        let parentKey = index.parents.get(String(node.id));
        while (parentKey) {
            next.add(parentKey);
            parentKey = index.parents.get(parentKey);
        }
    }
    else {
        affected.forEach((key) => next.delete(key));
        let parentKey = index.parents.get(String(node.id));
        while (parentKey) {
            const parent = index.nodes.get(parentKey);
            const hasSelectedChild = parent?.children?.some((child) => next.has(String(child.id))) ?? false;
            if (hasSelectedChild) {
                break;
            }
            next.delete(parentKey);
            parentKey = index.parents.get(parentKey);
        }
    }
    return [...next];
}
export function collectRoleResourceKeys(items) {
    const keys = [];
    function walk(nodes) {
        nodes.forEach((node) => {
            if (!node.disabled) {
                keys.push(String(node.id));
            }
            walk(node.children || []);
        });
    }
    walk(items);
    return keys;
}
function idsForSegment(selectedKeys, prefix) {
    const ids = new Set();
    selectedKeys.forEach((key) => {
        const match = key.match(new RegExp(`(?:^|/)${prefix}:(\\d+)(?:/|$)`));
        if (match) {
            ids.add(Number(match[1]));
        }
    });
    return [...ids];
}
function buildResourceGrants(selectedKeys) {
    const selected = new Set(selectedKeys);
    return selectedKeys.flatMap((key) => {
        const menuMatch = key.match(/^system:(\d+)\/menu:(\d+)$/);
        if (!menuMatch) {
            return [];
        }
        const [, systemId, menuId] = menuMatch.map(Number);
        const pagePrefix = `${key}/page:`;
        const pages = [...selected].flatMap((item) => {
            const pageMatch = item.match(new RegExp(`^${pagePrefix}(\\d+)$`));
            if (!pageMatch) {
                return [];
            }
            const pageId = Number(pageMatch[1]);
            const prefix = `${item}/`;
            const resourceIds = (type) => [...selected]
                .filter((resource) => resource.startsWith(`${prefix}${type}:`))
                .map((resource) => Number(resource.slice(`${prefix}${type}:`.length)))
                .filter(Number.isFinite);
            return [{ systemId, menuId, pageId, btnIds: resourceIds('btn'), columnIds: resourceIds('column') }];
        });
        return pages.length ? pages : [{ systemId, menuId, btnIds: [], columnIds: [] }];
    });
}
export function buildRoleResourceSelection(selectedKeys) {
    return {
        systemIds: idsForSegment(selectedKeys, 'system'),
        menuIds: idsForSegment(selectedKeys, 'menu'),
        pageIds: idsForSegment(selectedKeys, 'page'),
        btnIds: idsForSegment(selectedKeys, 'btn'),
        columnIds: idsForSegment(selectedKeys, 'column'),
        resourceGrants: buildResourceGrants(selectedKeys),
        resourceKeys: [...selectedKeys]
    };
}

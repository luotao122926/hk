import { ApiDataSourceParamSource } from '@hk/core';
function isEmptyValue(value) {
    return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0);
}
export function parseSystemApiDataSourceParams(value) {
    if (!value?.trim()) {
        return [];
    }
    try {
        const parsed = JSON.parse(value);
        return Array.isArray(parsed) ? parsed : [];
    }
    catch {
        return [];
    }
}
export function resolveSystemApiDataSourceParams(definitions, scopes) {
    const params = {};
    let ready = true;
    definitions.forEach(definition => {
        let value;
        if (definition.source === ApiDataSourceParamSource.FIXED) {
            value = definition.value;
        }
        else if (definition.source === ApiDataSourceParamSource.QUERY_FIELD) {
            value = scopes.query?.[definition.sourceField || ''];
        }
        else if (definition.source === ApiDataSourceParamSource.FORM_FIELD) {
            value = scopes.form?.[definition.sourceField || ''];
        }
        else if (definition.source === ApiDataSourceParamSource.CONTEXT) {
            value = scopes.context?.[definition.sourceField || ''] ?? scopes.routeQuery?.[definition.sourceField || ''];
        }
        else if (definition.source === ApiDataSourceParamSource.ROUTE) {
            value = scopes.routeParams?.[definition.sourceField || ''] ?? scopes.routeQuery?.[definition.sourceField || ''];
        }
        if (isEmptyValue(value)) {
            if (definition.required) {
                ready = false;
            }
            return;
        }
        params[definition.name] = Array.isArray(value) ? value[0] : value;
    });
    const sorted = Object.fromEntries(Object.entries(params).sort(([left], [right]) => left.localeCompare(right)));
    return { params, ready, signature: JSON.stringify(sorted) };
}

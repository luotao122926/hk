# Migration Plan

This folder is the target architecture for the HK frontend upgrade.

## Phase 1

- Keep `hk-ui` running.
- Use `hk-ui-next` to establish the new Vue 3 + Vite workspace.
- Lock service boundaries and gateway prefix rules first.

## Phase 2

- Move auth pages into `apps/auth`.
- Move system admin pages into `apps/system`.
- Move job monitor pages into `apps/job`.

## Phase 3

- Introduce per-app routing, request layer, auth guard and state store.
- Extract shared components from migrated pages into `packages/ui`.
- Extract request, token and permission helpers into a new `packages/core`.

## Phase 4

- Deprecate matching modules in legacy `hk-ui`.
- Switch deployment to independent app build outputs or runtime integration through a shell.

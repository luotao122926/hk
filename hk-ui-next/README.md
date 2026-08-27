# HK UI Next

`hk-ui-next` is the new frontend workspace for the HK platform.

## Goals

- Upgrade the frontend stack to Vue 3 + Vite + TypeScript.
- Split the monolith into service-focused apps.
- Keep environment-driven gateway routing.
- Reuse one shared visual language and one shared service registry.

## Workspace

- `apps/platform`: service hub and platform entry
- `apps/auth`: auth frontend
- `apps/demand`: demand frontend
- `apps/basic-data`: 基础数据前端
- `apps/job`: job frontend
- `apps/system`: system frontend
- `packages/config`: env and gateway prefix helpers
- `packages/ui`: shared theme and layout components

## Install

This workspace is scaffolded in the repo, but the current machine does not yet have the required Vue 3 and Vite
dependencies installed for this new workspace.

After dependencies are available, install from `C:\project\hk\hk-ui-next` and then run one of:

- `npm run dev` or `npm run dev:local`: start all frontend apps with `.env.local`
- `npm run dev:dev`: start all frontend apps with `.env.dev`
- `npm run dev:test`: start all frontend apps with `.env.test`
- `npm run dev:prod`: start all frontend apps with `.env.prod`
- `npm run dev:platform`: start the platform and auth apps required for the platform login flow
- `npm run dev:platform-only`: start only the platform app (the auth app must already be running)
- `npm run dev:auth`
- `npm run dev:system`

## Environment model

All services still go through the `/hk/api` gateway route. Each frontend app reads `VITE_GATEWAY_ORIGIN` and its service
prefix from the environment files:

- `/auth`
- `/system`
- `/job`
- `/file`
- `/basic-data`
- `/demand`
- `/algorithm`
- `/monitor`

## Production routing

The workspace uses HTML5 history routes. Production web servers must return the owning application's `index.html`
when a browser directly requests or refreshes a frontend route.

- `/hk/auth/*` falls back to `/hk/auth/index.html`.
- `/hk/demand/*` falls back to `/hk/demand/index.html`.
- `/hk/basic-data/*` falls back to `/hk/basic-data/index.html`.
- `/hk/job/*` falls back to `/hk/job/index.html`.
- `/hk/system/*` falls back to `/hk/system/index.html`.
- Other `/hk/*` routes, including permission-driven paths such as `/hk/organizations`, fall back to `/hk/index.html`.
- `/hk/api/*` must be proxied to the gateway before applying any frontend fallback rule.

The repository Nginx example in `docker/nginx/conf/nginx.conf` implements these rules. The build deployment layout is
prepared by `docker/copy.sh`.

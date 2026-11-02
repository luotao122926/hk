FROM nginx:1.28-alpine
COPY deploy/frontend/nginx.conf.template /etc/nginx/templates/default.conf.template
COPY deploy/artifacts/frontend/platform/ /usr/share/nginx/html/hk/
COPY deploy/artifacts/frontend/auth/ /usr/share/nginx/html/hk/auth/
COPY deploy/artifacts/frontend/system/ /usr/share/nginx/html/hk/system/
COPY deploy/artifacts/frontend/basic-data/ /usr/share/nginx/html/hk/basic-data/
COPY deploy/artifacts/frontend/job/ /usr/share/nginx/html/hk/job/
COPY deploy/artifacts/frontend/workflow/ /usr/share/nginx/html/hk/workflow/
COPY deploy/artifacts/frontend/demand/ /usr/share/nginx/html/hk/demand/
EXPOSE 8088


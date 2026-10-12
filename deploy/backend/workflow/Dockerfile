FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY deploy/artifacts/backend/workflow/hk-workflow-service.jar /app/app.jar
COPY deploy/docker/backend-entrypoint.sh /app/entrypoint.sh
RUN mkdir -p /app/logs /app/config /app/work /app/files && chmod +x /app/entrypoint.sh
ENV PORT=8207 TZ=Asia/Shanghai
EXPOSE 8207
ENTRYPOINT ["/app/entrypoint.sh"]

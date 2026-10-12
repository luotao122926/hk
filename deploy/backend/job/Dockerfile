FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY deploy/artifacts/backend/job/hk-job-admin-3.5.0-SNAPSHOT.jar /app/app.jar
COPY deploy/docker/backend-entrypoint.sh /app/entrypoint.sh
RUN mkdir -p /app/logs /app/config /app/work /app/files && chmod +x /app/entrypoint.sh
ENV PORT=8205 TZ=Asia/Shanghai
EXPOSE 8205
ENTRYPOINT ["/app/entrypoint.sh"]

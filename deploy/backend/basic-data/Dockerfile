FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY deploy/artifacts/backend/basic-data/hk-basic-data.jar /app/app.jar
COPY deploy/docker/backend-entrypoint.sh /app/entrypoint.sh
RUN mkdir -p /app/logs /app/config /app/work /app/files && chmod +x /app/entrypoint.sh
ENV PORT=8204 TZ=Asia/Shanghai
EXPOSE 8204
ENTRYPOINT ["/app/entrypoint.sh"]

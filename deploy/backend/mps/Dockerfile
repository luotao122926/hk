FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY deploy/artifacts/backend/mps/hk-mps.jar /app/app.jar
COPY deploy/docker/backend-entrypoint.sh /app/entrypoint.sh
RUN mkdir -p /app/logs /app/config /app/work /app/files && chmod +x /app/entrypoint.sh
ENV PORT=8208 TZ=Asia/Shanghai
EXPOSE 8208
ENTRYPOINT ["/app/entrypoint.sh"]

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY deploy/artifacts/backend/gateway/hk-gateway.jar /app/app.jar
COPY deploy/docker/backend-entrypoint.sh /app/entrypoint.sh
RUN mkdir -p /app/logs /app/config /app/work /app/files && chmod +x /app/entrypoint.sh
ENV PORT=9999 TZ=Asia/Shanghai
EXPOSE 9999
ENTRYPOINT ["/app/entrypoint.sh"]

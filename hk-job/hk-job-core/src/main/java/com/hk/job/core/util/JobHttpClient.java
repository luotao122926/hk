package com.hk.job.core.util;

import com.hk.common.core.utils.StringUtils;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Job Admin 与执行器之间的 JSON HTTP 动态代理客户端。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public final class JobHttpClient {

    /**
     * 默认超时时间。
     */
    private static final int DEFAULT_TIMEOUT_MILLIS = 3000;

    /**
     * 兼容既有执行器部署的全信任证书管理器。
     */
    private static final TrustManager[] TRUST_ALL_CERTIFICATES = new TrustManager[]{new X509TrustManager() {

        /**
         * 返回空的受信任证书颁发者列表。
         *
         * @return 空数组
         */
        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }

        /**
         * 兼容既有行为，不校验客户端证书链。
         *
         * @param chain 证书链
         * @param authType 鉴权类型
         */
        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
        }

        /**
         * 兼容既有行为，不校验服务端证书链。
         *
         * @param chain 证书链
         * @param authType 鉴权类型
         */
        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
        }
    }};

    /**
     * 请求基础地址。
     */
    private String baseUrl;

    /**
     * 请求超时时间。
     */
    private int timeoutMillis = DEFAULT_TIMEOUT_MILLIS;

    /**
     * 固定请求头。
     */
    private final Map<String, String> headers = new LinkedHashMap<>();

    /**
     * 创建客户端构建器。
     *
     * @return 客户端构建器
     */
    public static JobHttpClient create() {
        return new JobHttpClient();
    }

    /**
     * 设置请求基础地址。
     *
     * @param baseUrl 请求基础地址
     * @return 当前客户端
     */
    public JobHttpClient url(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    /**
     * 设置连接和读取超时时间。
     *
     * @param timeoutMillis 超时毫秒数
     * @return 当前客户端
     */
    public JobHttpClient timeout(int timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
        return this;
    }

    /**
     * 添加固定请求头。
     *
     * @param name 请求头名称
     * @param value 请求头值
     * @return 当前客户端
     */
    public JobHttpClient header(String name, String value) {
        if (StringUtils.isNotBlank(name) && value != null) {
            headers.put(name, value);
        }
        return this;
    }

    /**
     * 为协议接口创建动态代理。
     *
     * @param serviceInterface 协议接口
     * @param <T> 协议接口类型
     * @return 动态代理
     */
    @SuppressWarnings("unchecked")
    public <T> T proxy(Class<T> serviceInterface) {
        return (T) Proxy.newProxyInstance(serviceInterface.getClassLoader(), new Class<?>[]{serviceInterface},
                (proxy, method, arguments) -> invokeObjectMethod(proxy, method, arguments)
                        ? invokeObject(proxy, method, arguments)
                        : invoke(method, arguments));
    }

    /**
     * 判断是否为 Object 基础方法。
     *
     * @param proxy 动态代理
     * @param method 调用方法
     * @param arguments 调用参数
     * @return 是否为基础方法
     */
    private boolean invokeObjectMethod(Object proxy, Method method, Object[] arguments) {
        return method.getDeclaringClass() == Object.class;
    }

    /**
     * 执行动态代理的 Object 基础方法。
     *
     * @param proxy 动态代理
     * @param method 调用方法
     * @param arguments 调用参数
     * @return 方法结果
     */
    private Object invokeObject(Object proxy, Method method, Object[] arguments) {
        return switch (method.getName()) {
            case "toString" -> "JobHttpClientProxy(" + baseUrl + ")";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == arguments[0];
            default -> throw new IllegalStateException("不支持的基础方法：" + method.getName());
        };
    }

    /**
     * 将协议方法转换为 POST JSON 请求并按完整泛型返回类型反序列化。
     *
     * @param method 协议方法
     * @param arguments 方法参数
     * @return 响应对象
     */
    private Object invoke(Method method, Object[] arguments) {
        if (StringUtils.isBlank(baseUrl)) {
            throw new IllegalStateException("Job HTTP 客户端基础地址不能为空");
        }
        if (timeoutMillis <= 0) {
            throw new IllegalStateException("Job HTTP 客户端超时时间必须大于零");
        }
        String normalizedBaseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
        String requestUrl = normalizedBaseUrl + "/" + method.getName();
        Object requestBody = arguments == null ? null : arguments.length == 1 ? arguments[0] : arguments;
        String responseBody = execute(requestUrl, requestBody);
        if (method.getReturnType() == void.class || StringUtils.isBlank(responseBody)) {
            return null;
        }
        Type responseType = method.getGenericReturnType();
        return JobJsonUtils.fromJson(responseBody, responseType);
    }

    /**
     * 执行 HTTP 请求并返回 UTF-8 响应文本。
     *
     * @param requestUrl 请求地址
     * @param requestBody 请求对象
     * @return 响应文本
     */
    private String execute(String requestUrl, Object requestBody) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(requestUrl).openConnection();
            if (connection instanceof HttpsURLConnection httpsConnection) {
                configureCompatibleTls(httpsConnection);
            }
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Connection", "Keep-Alive");
            connection.setRequestProperty("Accept-Charset", StandardCharsets.UTF_8.name());
            connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            connection.setConnectTimeout(timeoutMillis);
            connection.setReadTimeout(timeoutMillis);
            connection.setUseCaches(false);
            headers.forEach(connection::setRequestProperty);
            connection.connect();
            if (requestBody != null) {
                byte[] body = JobJsonUtils.toJson(requestBody).getBytes(StandardCharsets.UTF_8);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body);
                    output.flush();
                }
            }
            int statusCode = connection.getResponseCode();
            InputStream responseStream = statusCode == HttpURLConnection.HTTP_OK
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            String responseBody = readResponse(responseStream);
            if (statusCode != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("Job HTTP 请求失败，statusCode=" + statusCode
                        + ", url=" + requestUrl + ", response=" + responseBody);
            }
            return responseBody;
        } catch (Exception exception) {
            throw new IllegalStateException("Job HTTP 请求异常，url=" + requestUrl, exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * 读取 UTF-8 HTTP 响应流。
     *
     * @param input 响应流
     * @return 响应文本
     */
    private String readResponse(InputStream input) throws Exception {
        if (input == null) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            return content.toString();
        }
    }

    /**
     * 保持既有自签名执行器兼容性，信任 HTTPS 证书和主机名。
     *
     * @param connection HTTPS 连接
     */
    private void configureCompatibleTls(HttpsURLConnection connection) throws Exception {
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, TRUST_ALL_CERTIFICATES, new SecureRandom());
        connection.setSSLSocketFactory(context.getSocketFactory());
        HostnameVerifier verifier = new HostnameVerifier() {

            /**
             * 兼容既有行为，接受任意主机名。
             *
             * @param hostname 主机名
             * @param session TLS 会话
             * @return 始终返回真
             */
            @Override
            public boolean verify(String hostname, SSLSession session) {
                return true;
            }
        };
        connection.setHostnameVerifier(verifier);
    }
}

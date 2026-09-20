package com.hk.job.core.server;

import com.hk.job.core.constant.Const;
import com.hk.job.core.executor.JobExecutor;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.openapi.executor.dto.IdleBeatRequest;
import com.hk.job.core.openapi.executor.dto.KillRequest;
import com.hk.job.core.openapi.executor.dto.LogRequest;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import com.hk.job.core.openapi.executor.impl.ExecutorBizImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.ExceptionUtil;
import com.hk.job.core.util.JobJsonUtils;
import com.hk.common.core.web.domain.AjaxResult;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.*;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.CharsetUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

/**
 * Copy from : https://github.com/xuxueli/xxl-rpc
 *
 * @author xuxueli 2020-04-11 21:25
 */
public class EmbedServer {
    private static final Logger logger = LoggerFactory.getLogger(EmbedServer.class);

    private ExecutorBiz executorBiz;
    private Thread thread;

    public void start(final JobExecutor jobExecutor) {
        executorBiz = new ExecutorBizImpl();
        thread = new Thread(new Runnable() {
            @Override
            public void run() {
                // param
                EventLoopGroup bossGroup = new NioEventLoopGroup();
                EventLoopGroup workerGroup = new NioEventLoopGroup();
                ThreadPoolExecutor bizThreadPool = new ThreadPoolExecutor(
                        0,
                        200,
                        60L,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(2000),
                        new ThreadFactory() {
                            @Override
                            public Thread newThread(Runnable r) {
                                return new Thread(r, "hk-job, EmbedServer bizThreadPool-" + r.hashCode());
                            }
                        },
                        new RejectedExecutionHandler() {
                            @Override
                            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                                throw new RuntimeException("hk-job, EmbedServer bizThreadPool is EXHAUSTED!");
                            }
                        });
                try {
                    // start server
                    ServerBootstrap bootstrap = new ServerBootstrap();
                    bootstrap.group(bossGroup, workerGroup)
                            .channel(NioServerSocketChannel.class)
                            .childHandler(new ChannelInitializer<SocketChannel>() {
                                @Override
                                public void initChannel(SocketChannel channel) throws Exception {
                                    channel.pipeline()
                                            .addLast(new IdleStateHandler(0, 0, 30 * 3, TimeUnit.SECONDS))  // beat 3N, close if idle
                                            .addLast(new HttpServerCodec())
                                            .addLast(new HttpObjectAggregator(5 * 1024 * 1024))  // merge request & reponse to FULL
                                            .addLast(new EmbedHttpServerHandler(executorBiz, jobExecutor, bizThreadPool));
                                }
                            })
                            .childOption(ChannelOption.SO_KEEPALIVE, true);

                    // bind
                    ChannelFuture future = bootstrap.bind(jobExecutor.getPort()).sync();

                    logger.info(">>>>>>>>>>> hk-job remoting server start success, nettype = {}, port = {}", EmbedServer.class, jobExecutor.getPort());

                    // start registry
                    jobExecutor.getExecutorRegistryThreadHelper().start(jobExecutor);

                    // wait util stop
                    future.channel().closeFuture().sync();

                } catch (InterruptedException e) {
                    logger.info(">>>>>>>>>>> hk-job remoting server stop.");
                } catch (Throwable e) {
                    logger.error(">>>>>>>>>>> hk-job remoting server error.", e);
                } finally {
                    // stop
                    try {
                        workerGroup.shutdownGracefully();
                        bossGroup.shutdownGracefully();
                    } catch (Throwable e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        });
        thread.setDaemon(true);    // daemon, service jvm, user thread leave >>> daemon leave >>> jvm leave
        thread.setName("hk-job, EmbedServer");
        thread.start();
    }

    public void stop(final JobExecutor jobExecutor) throws Exception {
        // destroy server thread
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
        }

        // stop registry
        jobExecutor.getExecutorRegistryThreadHelper().stop(jobExecutor);
        logger.info(">>>>>>>>>>> hk-job remoting server destroy success.");
    }


    // ---------------------- registry ----------------------

    /**
     * netty_http server handler
     *
     * Copy from : https://github.com/xuxueli/xxl-rpc
     *
     * @author xuxueli 2015-11-24 22:25:15
     */
    public static class EmbedHttpServerHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
        private static final Logger logger = LoggerFactory.getLogger(EmbedHttpServerHandler.class);

        private final ExecutorBiz executorBiz;
        private final JobExecutor jobExecutor;
        private final ThreadPoolExecutor bizThreadPool;

        public EmbedHttpServerHandler(final ExecutorBiz executorBiz, final JobExecutor jobExecutor, final ThreadPoolExecutor bizThreadPool) {
            this.executorBiz = executorBiz;
            this.jobExecutor = jobExecutor;
            this.bizThreadPool = bizThreadPool;
        }

        @Override
        protected void channelRead0(final ChannelHandlerContext ctx, FullHttpRequest msg) throws Exception {

            // request parse
            HttpMethod httpMethod = msg.method();
            String uri = msg.uri();
            String requestData = msg.content().toString(CharsetUtil.UTF_8);
            boolean keepAlive = HttpUtil.isKeepAlive(msg);
            String accessToken = msg.headers().get(Const.JOB_ACCESS_TOKEN);
            String appname = msg.headers().get(Const.JOB_APPNAME);

            // invoke
            bizThreadPool.execute(new Runnable() {
                @Override
                public void run() {
                    // do invoke
                    Object responseObj = dispatchRequest(httpMethod, uri, requestData, accessToken, appname);

                    // to json
                    String responseJson = JobJsonUtils.toJson(responseObj);

                    // write response
                    writeResponse(ctx, keepAlive, responseJson);
                }
            });
        }

        /**
         * dispatch request
         */
        private Object dispatchRequest(HttpMethod httpMethod, String uri, String requestData, String accessToken, String appname) {
            // valid
            if (HttpMethod.POST != httpMethod) {
                return AjaxResult.fail("invalid request, HttpMethod not support.");
            }
            if (uri == null || uri.trim().isEmpty()) {
                return AjaxResult.fail( "invalid request, uri-mapping empty.");
            }

            // valid access token
            if (StringUtils.isBlank(accessToken) || StringUtils.isBlank(appname)) {
                return AjaxResult.fail("invalid request, accessToken or appname is empty.");
            }
            if (!(accessToken.equals(jobExecutor.getAccessToken())
                    && appname.equals(jobExecutor.getAppname()))) {
                return AjaxResult.fail("invalid request, accessToken or appname invalid.");
            }

            // services mapping
            try {
                switch (uri) {
                    case "/beat":
                        return executorBiz.beat();
                    case "/idleBeat":
                        IdleBeatRequest idleBeatParam = JobJsonUtils.fromJson(requestData, IdleBeatRequest.class);
                        return executorBiz.idleBeat(idleBeatParam);
                    case "/trigger":
                        TriggerRequest triggerParam = JobJsonUtils.fromJson(requestData, TriggerRequest.class);
                        return executorBiz.trigger(triggerParam);
                    case "/kill":
                        KillRequest killParam = JobJsonUtils.fromJson(requestData, KillRequest.class);
                        return executorBiz.kill(killParam);
                    case "/log":
                        LogRequest logParam = JobJsonUtils.fromJson(requestData, LogRequest.class);
                        return executorBiz.log(logParam);
                    default:
                        return AjaxResult.fail( "invalid request, uri-mapping(" + uri + ") not found.");
                }
            } catch (Throwable e) {
                logger.error(e.getMessage(), e);
                return AjaxResult.fail("request error:" + ExceptionUtil.getExceptionMessage(e));
            }
        }

        /**
         * write response
         */
        private void writeResponse(ChannelHandlerContext ctx, boolean keepAlive, String responseJson) {
            // write response
            FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, Unpooled.copiedBuffer(responseJson, CharsetUtil.UTF_8));   //  Unpooled.wrappedBuffer(responseJson)
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/html;charset=UTF-8");       // HttpHeaderValues.TEXT_PLAIN.toString()
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
            if (keepAlive) {
                response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.KEEP_ALIVE);
            }
            ctx.writeAndFlush(response);
        }

        @Override
        public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {
            ctx.flush();
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            logger.error(">>>>>>>>>>> hk-job provider netty_http server caught exception", cause);
            ctx.close();
        }

        @Override
        public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
            if (evt instanceof IdleStateEvent) {
                ctx.channel().close();      // beat 3N, close if idle
                logger.debug(">>>>>>>>>>> hk-job provider netty_http server close an idle channel.");
            } else {
                super.userEventTriggered(ctx, evt);
            }
        }
    }

}

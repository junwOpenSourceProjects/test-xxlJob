package com.xxl.job.executorbiz;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.xxl.job.core.biz.ExecutorBiz;
import com.xxl.job.core.biz.client.ExecutorBizClient;
import com.xxl.job.core.biz.model.IdleBeatParam;
import com.xxl.job.core.biz.model.KillParam;
import com.xxl.job.core.biz.model.LogParam;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.biz.model.TriggerParam;
import com.xxl.job.core.enums.ExecutorBlockStrategyEnum;
import com.xxl.job.core.glue.GlueTypeEnum;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Executor client protocol tests.
 */
public class ExecutorBizTest {

    private static final String ACCESS_TOKEN = "test-token";
    private static HttpServer server;
    private static String addressUrl;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ExecutorBizTest::respond);
        server.start();
        addressUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static void respond(HttpExchange exchange) throws IOException {
        exchange.getRequestBody().readAllBytes();
        String path = exchange.getRequestURI().getPath();
        String response = switch (path) {
            case "/idleBeat" ->
                    "{\"code\":500,\"msg\":\"job thread is running or has trigger queue.\",\"content\":null}";
            case "/log" ->
                    "{\"code\":200,\"msg\":null,\"content\":{\"fromLineNum\":0,\"toLineNum\":0,\"logContent\":\"\",\"isEnd\":true}}";
            default -> "{\"code\":200,\"msg\":null,\"content\":null}";
        };
        byte[] body = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");
        exchange.sendResponseHeaders(200, body.length);
        try {
            exchange.getResponseBody().write(body);
        } finally {
            exchange.close();
        }
    }

    private static ExecutorBiz client() {
        return new ExecutorBizClient(addressUrl, ACCESS_TOKEN, 1);
    }

    @Test
    public void beat() {
        ReturnT<String> retval = client().beat();

        assertNotNull(retval);
        assertNull(retval.getContent());
        assertEquals(200, retval.getCode());
        assertNull(retval.getMsg());
    }

    @Test
    public void idleBeat() {
        ReturnT<String> retval = client().idleBeat(new IdleBeatParam(0));

        assertNotNull(retval);
        assertNull(retval.getContent());
        assertEquals(500, retval.getCode());
        assertEquals("job thread is running or has trigger queue.", retval.getMsg());
    }

    @Test
    public void run() {
        TriggerParam triggerParam = new TriggerParam();
        triggerParam.setJobId(1);
        triggerParam.setExecutorHandler("demoJobHandler");
        triggerParam.setExecutorParams(null);
        triggerParam.setExecutorBlockStrategy(ExecutorBlockStrategyEnum.COVER_EARLY.name());
        triggerParam.setGlueType(GlueTypeEnum.BEAN.name());
        triggerParam.setGlueSource(null);
        triggerParam.setGlueUpdatetime(System.currentTimeMillis());
        triggerParam.setLogId(1);
        triggerParam.setLogDateTime(System.currentTimeMillis());

        ReturnT<String> retval = client().run(triggerParam);

        assertNotNull(retval);
        assertEquals(200, retval.getCode());
    }

    @Test
    public void kill() {
        ReturnT<String> retval = client().kill(new KillParam(0));

        assertNotNull(retval);
        assertNull(retval.getContent());
        assertEquals(200, retval.getCode());
        assertNull(retval.getMsg());
    }

    @Test
    public void log() {
        ReturnT<?> retval = client().log(new LogParam(0L, 0L, 0));

        assertNotNull(retval);
        assertEquals(200, retval.getCode());
        assertNotNull(retval.getContent());
    }
}

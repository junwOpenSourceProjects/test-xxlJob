package com.xxl.job.adminbiz;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.xxl.job.core.biz.AdminBiz;
import com.xxl.job.core.biz.client.AdminBizClient;
import com.xxl.job.core.biz.model.HandleCallbackParam;
import com.xxl.job.core.biz.model.RegistryParam;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobContext;
import com.xxl.job.core.enums.RegistryConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Admin client protocol tests.
 */
public class AdminBizTest {

    private static final String ACCESS_TOKEN = "test-token";
    private static HttpServer server;
    private static String addressUrl;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/xxl-job-admin/api", AdminBizTest::respondSuccess);
        server.start();
        addressUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/xxl-job-admin/";
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static void respondSuccess(HttpExchange exchange) throws IOException {
        exchange.getRequestBody().readAllBytes();
        byte[] body = "{\"code\":200,\"msg\":\"Success\",\"content\":null}"
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");
        exchange.sendResponseHeaders(200, body.length);
        try {
            exchange.getResponseBody().write(body);
        } finally {
            exchange.close();
        }
    }

    private static AdminBiz client() {
        return new AdminBizClient(addressUrl, ACCESS_TOKEN, 1);
    }

    @Test
    public void callback() {
        HandleCallbackParam param = new HandleCallbackParam();
        param.setLogId(1);
        param.setHandleCode(XxlJobContext.HANDLE_CODE_SUCCESS);

        List<HandleCallbackParam> callbackParamList = Arrays.asList(param);

        ReturnT<String> returnT = client().callback(callbackParamList);

        assertEquals(ReturnT.SUCCESS_CODE, returnT.getCode());
    }

    @Test
    public void registry() {
        RegistryParam registryParam = new RegistryParam(
                RegistryConfig.RegistType.EXECUTOR.name(),
                "xxl-job-executor-example",
                "127.0.0.1:9999");

        ReturnT<String> returnT = client().registry(registryParam);

        assertEquals(ReturnT.SUCCESS_CODE, returnT.getCode());
    }

    @Test
    public void registryRemove() {
        RegistryParam registryParam = new RegistryParam(
                RegistryConfig.RegistType.EXECUTOR.name(),
                "xxl-job-executor-example",
                "127.0.0.1:9999");

        ReturnT<String> returnT = client().registryRemove(registryParam);

        assertEquals(ReturnT.SUCCESS_CODE, returnT.getCode());
    }
}

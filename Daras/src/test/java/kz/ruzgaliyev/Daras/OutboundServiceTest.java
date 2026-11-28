package kz.ruzgaliyev.Daras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpServer;

import kz.ruzgaliyev.Daras.config.OutboundConfig;
import kz.ruzgaliyev.Daras.config.OutboundProperties;
import kz.ruzgaliyev.Daras.service.OutboundService;

/**
 * Practice 6: the outbound client must not hang or throw when the remote service is slow, broken or gone.
 * A real local HTTP server stands in for httpbin, and the RestClient is built by the real OutboundConfig,
 * so the connect and read timeouts under test are the ones the application uses.
 */
class OutboundServiceTest {

    private static final String FALLBACK_PREFIX = "Fallback response";

    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void startRemote() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);

        // normal answer
        server.createContext("/delay/0", exchange -> respond(exchange, 200, "ok"));
        // slow answer: far longer than the read timeout used below
        server.createContext("/delay/5", exchange -> {
            sleep(1500);
            respond(exchange, 200, "too late");
        });
        // broken answer
        server.createContext("/delay/500", exchange -> respond(exchange, 500, "boom"));

        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopRemote() {
        server.stop(0);
    }

    private OutboundService serviceFor(String url) {
        OutboundProperties properties = new OutboundProperties(url, Duration.ofMillis(300), Duration.ofMillis(300));
        RestClient client = new OutboundConfig().restClient(RestClient.builder(), properties);
        return new OutboundService(client);
    }

    @Test
    void remoteAnswers_returnsItsBody() {
        String result = serviceFor(baseUrl).getExternalData(0);

        assertEquals("ok", result);
    }

    @Test
    void remoteTooSlow_readTimeoutFires_andFallbackIsReturned() {
        long start = System.nanoTime();

        String result = serviceFor(baseUrl).getExternalData(5);

        long elapsedMs = Duration.ofNanos(System.nanoTime() - start).toMillis();
        assertTrue(result.startsWith(FALLBACK_PREFIX), "expected fallback but got: " + result);
        assertTrue(elapsedMs < 1200, "timeout should cut the call short, took " + elapsedMs + " ms");
    }

    @Test
    void remoteReturns500_fallbackIsReturned() {
        String result = serviceFor(baseUrl).getExternalData(500);

        assertTrue(result.startsWith(FALLBACK_PREFIX), "expected fallback but got: " + result);
    }

    @Test
    void remoteStopped_connectionRefused_fallbackIsReturned() throws IOException {
        // grab a free port, then close it so nothing listens there
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            closedPort = socket.getLocalPort();
        }

        String result = serviceFor("http://127.0.0.1:" + closedPort).getExternalData(0);

        assertTrue(result.startsWith(FALLBACK_PREFIX), "expected fallback but got: " + result);
    }

    private static void respond(com.sun.net.httpserver.HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

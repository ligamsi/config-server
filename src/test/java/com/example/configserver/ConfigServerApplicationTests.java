package com.example.configserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "eureka.client.enabled=false"
)
class ConfigServerApplicationTests {

    @LocalServerPort
    private int port;

    private HttpResponse<String> getConfiguration(String application) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "http://localhost:" + port + "/" + application + "/default"))
                .GET()
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void shouldReturnUserServiceConfiguration() throws Exception {
        HttpResponse<String> response = getConfiguration("user-service");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("spring.datasource.url"));
        assertTrue(response.body().contains("spring.kafka.bootstrap-servers"));
        assertTrue(response.body().contains("eureka.client.service-url.defaultZone"));
    }

    @Test
    void shouldReturnNotificationServiceConfiguration() throws Exception {
        HttpResponse<String> response = getConfiguration("notification-service");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("smtp.mail.ru"));
        assertTrue(response.body().contains("spring.kafka.consumer.group-id"));
        assertTrue(response.body().contains("eureka.client.service-url.defaultZone"));
    }

    @Test
    void shouldReturnApiGatewayConfiguration() throws Exception {
        HttpResponse<String> response = getConfiguration("api-gateway");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("lb://user-service"));
        assertTrue(response.body().contains("userServiceCircuitBreaker"));
        assertTrue(response.body().contains("forward:/fallback/users"));
        assertTrue(response.body().contains("PreserveHostHeader"));
        assertTrue(response.body().contains("CircuitBreaker"));
        assertTrue(response.body().contains("eureka.client.service-url.defaultZone"));
    }
}

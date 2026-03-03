package com.example.cardmanagement.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.cardmanagement.config.WebClientConfig;
import com.example.cardmanagement.exception.ExternalServiceException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

class BinLookupClientTest {

    private MockWebServer mockWebServer;

    @BeforeEach
    void setUp() throws Exception {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterEach
    void tearDown() throws Exception {
        mockWebServer.shutdown();
    }

    @Test
    void lookupBin_returnsParsedPayload() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        [{
                          "bin":"400000",
                          "brand":"VISA",
                          "type":"Credit",
                          "category":"Traditional",
                          "issuer":"Sample Bank",
                          "iso_code2":"US",
                          "iso_code3":"USA",
                          "country":"United States"
                        }]
                        """));

        BinLookupClient client = newClient(mockWebServer.url("/").toString(), "test-key");

        var response = client.lookupBin("400000");

        assertThat(response.bin()).isEqualTo("400000");
        assertThat(response.brand()).isEqualTo("VISA");
        assertThat(response.issuer()).isEqualTo("Sample Bank");
    }

    @Test
    void lookupBin_throwsWhenApiKeyMissing() {
        BinLookupClient client = newClient(mockWebServer.url("/").toString(), "");

        assertThatThrownBy(() -> client.lookupBin("400000"))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("key is missing");
    }

    @Test
    void lookupBin_throwsWhenResponseIsEmpty() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("[]"));

        BinLookupClient client = newClient(mockWebServer.url("/").toString(), "test-key");

        assertThatThrownBy(() -> client.lookupBin("400000"))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("empty response");
    }

    @Test
    void lookupBin_throwsWhenUpstreamReturnsErrorStatus() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        BinLookupClient client = newClient(mockWebServer.url("/").toString(), "test-key");

        assertThatThrownBy(() -> client.lookupBin("400000"))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessageContaining("status 500");
    }

    private BinLookupClient newClient(String baseUrl, String apiKey) {
        WebClient webClient = new WebClientConfig().binLookupWebClient(WebClient.builder(), baseUrl, 1000);
        BinLookupClient client = new BinLookupClient(webClient);
        ReflectionTestUtils.setField(client, "apiKey", apiKey);
        ReflectionTestUtils.setField(client, "endpoint", "/v1/bin");
        return client;
    }
}

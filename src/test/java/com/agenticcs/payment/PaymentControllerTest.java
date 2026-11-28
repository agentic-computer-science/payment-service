package com.agenticcs.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/** The full app on embedded Tomcat. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentControllerTest {

    @Autowired
    private Environment environment;

    private RestClient client() {
        return RestClient.create("http://localhost:" + environment.getProperty("local.server.port"));
    }

    @Test
    void listsMethods() {
        List<String> methods = client().get().uri("/payment-methods").retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
        assertThat(methods).containsExactly("card", "twint", "invoice");
    }

    @Test
    void quotesCardPayment() {
        PaymentController.Quote quote = client().post().uri("/payments/quote")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new PaymentController.QuoteRequest("card", new BigDecimal("200.00")))
                .retrieve()
                .body(PaymentController.Quote.class);
        assertThat(quote).isNotNull();
        assertThat(quote.fee()).isEqualByComparingTo("3.00");
        assertThat(quote.total()).isEqualByComparingTo("203.00");
    }

    @Test
    void retriedQuoteWithSameKeyIsIdentical() {
        PaymentController.Quote first = quoteWithKey("retry-1", "twint");
        PaymentController.Quote second = quoteWithKey("retry-1", "twint");
        PaymentController.Quote other = quoteWithKey("retry-2", "twint");
        assertThat(second).isEqualTo(first);
        assertThat(other.id()).isNotEqualTo(first.id());
    }

    private PaymentController.Quote quoteWithKey(String key, String method) {
        return client().post().uri("/payments/quote")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new PaymentController.QuoteRequest(method, new BigDecimal("50.00")))
                .retrieve()
                .body(PaymentController.Quote.class);
    }

    @Test
    void unknownMethodIs404() {
        int status = client().post().uri("/payments/quote")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new PaymentController.QuoteRequest("bitcoin", BigDecimal.TEN))
                .exchange((request, response) -> response.getStatusCode().value());
        assertThat(status).isEqualTo(404);
    }
}

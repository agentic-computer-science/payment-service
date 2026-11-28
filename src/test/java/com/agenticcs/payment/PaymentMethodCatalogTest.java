package com.agenticcs.payment;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** Exercises SnakeYAML: typed loading into PaymentMethods. */
class PaymentMethodCatalogTest {

    @Test
    void loadsBundledMethods() {
        PaymentMethodCatalog catalog = new PaymentMethodCatalog();
        assertThat(catalog.all()).extracting(PaymentMethod::getCode).containsExactly("card", "twint", "invoice");
        assertThat(catalog.find("card")).get().extracting(PaymentMethod::getFeePercent)
                .isEqualTo(new BigDecimal("1.5"));
    }

    @Test
    void parsesTypedMethods() {
        String yaml = """
                methods:
                  - code: sepa
                    name: SEPA transfer
                    feePercent: 0.25
                """;
        PaymentMethods parsed = PaymentMethodCatalog.parse(
                new ByteArrayInputStream(yaml.getBytes(StandardCharsets.UTF_8)));
        assertThat(parsed.getMethods()).hasSize(1);
        PaymentMethod method = parsed.getMethods().get(0);
        assertThat(method).isInstanceOf(PaymentMethod.class);
        assertThat(method.getName()).isEqualTo("SEPA transfer");
        assertThat(method.getFeePercent()).isEqualByComparingTo("0.25");
    }

    @Test
    void emptyDocumentHasNoMethods() {
        PaymentMethods parsed = PaymentMethodCatalog.parse(new ByteArrayInputStream(new byte[0]));
        assertThat(parsed.getMethods()).isEmpty();
    }
}

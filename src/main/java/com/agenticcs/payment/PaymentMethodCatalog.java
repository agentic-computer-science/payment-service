package com.agenticcs.payment;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

/** Loads the payment methods the service accepts from payment-methods.yml on the classpath. */
@Component
public class PaymentMethodCatalog {

    private final List<PaymentMethod> methods;

    public PaymentMethodCatalog() {
        this(PaymentMethodCatalog.class.getResourceAsStream("/payment-methods.yml"));
    }

    PaymentMethodCatalog(InputStream yamlSource) {
        if (yamlSource == null) {
            throw new IllegalStateException("payment-methods.yml not found");
        }
        try (InputStream in = yamlSource) {
            this.methods = List.copyOf(parse(in).getMethods());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static PaymentMethods parse(InputStream in) {
        LoaderOptions loaderOptions = new LoaderOptions();
        Constructor constructor = new Constructor(PaymentMethods.class, loaderOptions);
        TypeDescription root = new TypeDescription(PaymentMethods.class);
        root.addPropertyParameters("methods", PaymentMethod.class);
        constructor.addTypeDescription(root);
        PaymentMethods parsed = new Yaml(constructor).load(in);
        return parsed == null ? new PaymentMethods() : parsed;
    }

    public List<PaymentMethod> all() {
        return methods;
    }

    public Optional<PaymentMethod> find(String code) {
        return methods.stream().filter(m -> m.getCode().equals(code)).findFirst();
    }
}

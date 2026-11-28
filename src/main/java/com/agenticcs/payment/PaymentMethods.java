package com.agenticcs.payment;

import java.util.ArrayList;
import java.util.List;

/** Root of payment-methods.yml. */
public class PaymentMethods {

    private List<PaymentMethod> methods = new ArrayList<>();

    public List<PaymentMethod> getMethods() { return methods; }
    public void setMethods(List<PaymentMethod> methods) { this.methods = methods; }
}

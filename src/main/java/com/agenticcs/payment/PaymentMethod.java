package com.agenticcs.payment;

import java.math.BigDecimal;

/** A payment method from payment-methods.yml. A JavaBean, as SnakeYAML maps onto setters. */
public class PaymentMethod {

    private String code;
    private String name;
    private BigDecimal feePercent;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getFeePercent() { return feePercent; }
    public void setFeePercent(BigDecimal feePercent) { this.feePercent = feePercent; }
}

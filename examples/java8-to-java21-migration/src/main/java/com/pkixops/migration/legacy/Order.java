package com.pkixops.migration.legacy;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Java 8 시절 전형적인 POJO. 필드·getter·equals·hashCode·toString을 전부 손으로 썼다.
 */
public class Order {

    private final String id;
    private final String customer;
    private final BigDecimal amount;
    private final Date placedOn;

    public Order(String id, String customer, BigDecimal amount, Date placedOn) {
        this.id = id;
        this.customer = customer;
        this.amount = amount;
        this.placedOn = placedOn;
    }

    public String getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Date getPlacedOn() {
        return placedOn;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Order other = (Order) o;
        if (id != null ? !id.equals(other.id) : other.id != null) {
            return false;
        }
        if (customer != null ? !customer.equals(other.customer) : other.customer != null) {
            return false;
        }
        if (amount != null ? !amount.equals(other.amount) : other.amount != null) {
            return false;
        }
        return placedOn != null ? placedOn.equals(other.placedOn) : other.placedOn == null;
    }

    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (customer != null ? customer.hashCode() : 0);
        result = 31 * result + (amount != null ? amount.hashCode() : 0);
        result = 31 * result + (placedOn != null ? placedOn.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", customer='" + customer + '\'' +
                ", amount=" + amount +
                ", placedOn=" + placedOn +
                '}';
    }
}

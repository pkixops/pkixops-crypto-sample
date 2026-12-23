package com.pkixops.migration.legacy;

import java.math.BigDecimal;

/**
 * "종류 + 값" 두 필드로 세 가지 경우를 다 표현한다. 컴파일러는 이 클래스가 어떤 종류를
 * 빠뜨렸는지 알 수 없어서, amountFor()의 switch에 default를 꼭 넣어야 안전하다.
 */
public class Discount {

    private final DiscountType type;
    private final BigDecimal value;

    public Discount(DiscountType type, BigDecimal value) {
        this.type = type;
        this.value = value;
    }

    public static Discount none() {
        return new Discount(DiscountType.NONE, BigDecimal.ZERO);
    }

    public static Discount flatAmount(BigDecimal amount) {
        return new Discount(DiscountType.FLAT_AMOUNT, amount);
    }

    public static Discount percentage(int percent) {
        return new Discount(DiscountType.PERCENTAGE, BigDecimal.valueOf(percent));
    }

    public BigDecimal amountFor(BigDecimal orderAmount) {
        switch (type) {
            case NONE:
                return BigDecimal.ZERO;
            case FLAT_AMOUNT:
                return value.min(orderAmount);
            case PERCENTAGE:
                return orderAmount.multiply(value).divide(BigDecimal.valueOf(100));
            default:
                throw new IllegalStateException("처리하지 않은 할인 종류: " + type);
        }
    }
}

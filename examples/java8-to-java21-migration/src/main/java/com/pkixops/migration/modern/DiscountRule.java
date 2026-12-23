package com.pkixops.migration.modern;

import java.math.BigDecimal;

/**
 * sealed + record로 "있을 수 있는 경우를 전부 나열"한다. permits에 없는 네 번째 종류는
 * 애초에 만들 수 없고, amountFor()의 switch에서 하나라도 빠뜨리면 컴파일이 실패한다
 * (default 없이도 컴파일러가 전수 검사해준다 — legacy.Discount의 "종류+값" 두 필드 조합과 대조).
 */
public sealed interface DiscountRule {

    record None() implements DiscountRule {
    }

    record FlatAmount(BigDecimal amount) implements DiscountRule {
    }

    record Percentage(int percent) implements DiscountRule {
    }

    static BigDecimal amountFor(DiscountRule rule, BigDecimal orderAmount) {
        return switch (rule) {
            case None ignored -> BigDecimal.ZERO;
            case FlatAmount(BigDecimal amount) -> amount.min(orderAmount);
            case Percentage(int percent) -> orderAmount.multiply(BigDecimal.valueOf(percent))
                    .divide(BigDecimal.valueOf(100));
        };
    }
}

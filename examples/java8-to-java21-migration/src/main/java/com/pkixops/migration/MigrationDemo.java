package com.pkixops.migration;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.pkixops.migration.legacy.Discount;
import com.pkixops.migration.modern.DiscountRule;

/**
 * legacy(Java 8 스타일)와 modern(Java 21 스타일) 두 구현이 같은 입력에 같은 결과를 내는지
 * 눈으로 비교하는 실행 예제. 문법만 바뀌었을 뿐 동작은 똑같다는 걸 보여준다.
 */
public final class MigrationDemo {

    private MigrationDemo() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("---- legacy (Java 8 스타일) ----");
        runLegacy();

        System.out.println("\n---- modern (Java 21 스타일) ----");
        runModern();
    }

    private static void runLegacy() throws Exception {
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd");
        List<com.pkixops.migration.legacy.Order> orders = List.of(
                new com.pkixops.migration.legacy.Order("A-1001", "kim", new BigDecimal("50000"), parser.parse("2026-01-05")),
                new com.pkixops.migration.legacy.Order("A-1002", "lee", new BigDecimal("120000"), parser.parse("2026-01-06")),
                new com.pkixops.migration.legacy.Order("A-1003", "kim", new BigDecimal("30000"), parser.parse("2026-01-07"))
        );
        Map<String, Discount> discounts = Map.of(
                "kim", Discount.percentage(10),
                "lee", Discount.flatAmount(new BigDecimal("20000"))
        );

        com.pkixops.migration.legacy.OrderReportService service = new com.pkixops.migration.legacy.OrderReportService();
        System.out.print(service.buildReport(orders, discounts));
        System.out.println("할인 적용 후 합계: " + service.totalAfterDiscount(orders, discounts));

        service.notifyCustomers(orders, (customer, orderId) ->
                System.out.println("[legacy] " + customer + " 에게 " + orderId + " 알림 전송"));
    }

    private static void runModern() throws Exception {
        List<com.pkixops.migration.modern.Order> orders = List.of(
                new com.pkixops.migration.modern.Order("A-1001", "kim", new BigDecimal("50000"), LocalDate.of(2026, 1, 5)),
                new com.pkixops.migration.modern.Order("A-1002", "lee", new BigDecimal("120000"), LocalDate.of(2026, 1, 6)),
                new com.pkixops.migration.modern.Order("A-1003", "kim", new BigDecimal("30000"), LocalDate.of(2026, 1, 7))
        );
        Map<String, DiscountRule> discounts = Map.of(
                "kim", new DiscountRule.Percentage(10),
                "lee", new DiscountRule.FlatAmount(new BigDecimal("20000"))
        );

        var service = new com.pkixops.migration.modern.OrderReportService();
        System.out.print(service.buildReport(orders, discounts));
        System.out.println("할인 적용 후 합계: " + service.totalAfterDiscount(orders, discounts));

        service.notifyCustomers(orders, (customer, orderId) ->
                System.out.println("[modern] " + customer + " 에게 " + orderId + " 알림 전송"));
    }
}

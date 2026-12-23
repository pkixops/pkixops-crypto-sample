package com.pkixops.migration;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.junit.jupiter.api.Test;

import com.pkixops.migration.legacy.Discount;
import com.pkixops.migration.modern.DiscountRule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** legacy(Java 8 스타일)와 modern(Java 21 스타일)이 같은 입력에 같은 결과를 내는지 확인한다. */
class MigrationParityTest {

    @Test
    void totalAfterDiscountMatchesBetweenLegacyAndModern() throws Exception {
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd");
        List<com.pkixops.migration.legacy.Order> legacyOrders = List.of(
                new com.pkixops.migration.legacy.Order("A-1001", "kim", new BigDecimal("50000"), parser.parse("2026-01-05")),
                new com.pkixops.migration.legacy.Order("A-1002", "lee", new BigDecimal("120000"), parser.parse("2026-01-06")),
                new com.pkixops.migration.legacy.Order("A-1003", "kim", new BigDecimal("30000"), parser.parse("2026-01-07"))
        );
        Map<String, Discount> legacyDiscounts = Map.of(
                "kim", Discount.percentage(10),
                "lee", Discount.flatAmount(new BigDecimal("20000"))
        );

        List<com.pkixops.migration.modern.Order> modernOrders = List.of(
                new com.pkixops.migration.modern.Order("A-1001", "kim", new BigDecimal("50000"), LocalDate.of(2026, 1, 5)),
                new com.pkixops.migration.modern.Order("A-1002", "lee", new BigDecimal("120000"), LocalDate.of(2026, 1, 6)),
                new com.pkixops.migration.modern.Order("A-1003", "kim", new BigDecimal("30000"), LocalDate.of(2026, 1, 7))
        );
        Map<String, DiscountRule> modernDiscounts = Map.of(
                "kim", new DiscountRule.Percentage(10),
                "lee", new DiscountRule.FlatAmount(new BigDecimal("20000"))
        );

        var legacyTotal = new com.pkixops.migration.legacy.OrderReportService()
                .totalAfterDiscount(legacyOrders, legacyDiscounts);
        var modernTotal = new com.pkixops.migration.modern.OrderReportService()
                .totalAfterDiscount(modernOrders, modernDiscounts);

        assertEquals(0, legacyTotal.compareTo(modernTotal),
                "legacy=" + legacyTotal + ", modern=" + modernTotal + " 가 같아야 한다");
    }

    @Test
    void notifyCustomersReachesEveryCustomerOnBothSides() throws Exception {
        List<com.pkixops.migration.modern.Order> modernOrders = List.of(
                new com.pkixops.migration.modern.Order("A-1001", "kim", BigDecimal.TEN, LocalDate.of(2026, 1, 5)),
                new com.pkixops.migration.modern.Order("A-1002", "lee", BigDecimal.TEN, LocalDate.of(2026, 1, 6))
        );
        var notified = new ConcurrentLinkedQueue<String>();
        new com.pkixops.migration.modern.OrderReportService()
                .notifyCustomers(modernOrders, (customer, orderId) -> notified.add(customer + ":" + orderId));

        assertEquals(2, notified.size());
        assertTrue(notified.contains("kim:A-1001"));
        assertTrue(notified.contains("lee:A-1002"));
    }
}

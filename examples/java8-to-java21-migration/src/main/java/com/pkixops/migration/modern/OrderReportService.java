package com.pkixops.migration.modern;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class OrderReportService {

    public interface Notifier {
        void notify(String customer, String orderId);
    }

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DiscountRule discountFor(Order order, Map<String, DiscountRule> discountsByCustomer) {
        return discountsByCustomer.getOrDefault(order.customer(), new DiscountRule.None());
    }

    private BigDecimal discountedAmount(Order order, Map<String, DiscountRule> discountsByCustomer) {
        var discount = discountFor(order, discountsByCustomer);
        return order.amount().subtract(DiscountRule.amountFor(discount, order.amount()));
    }

    public BigDecimal totalAfterDiscount(List<Order> orders, Map<String, DiscountRule> discountsByCustomer) {
        return orders.stream()
                .map(order -> discountedAmount(order, discountsByCustomer))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String buildReport(List<Order> orders, Map<String, DiscountRule> discountsByCustomer) {
        if (orders.isEmpty()) {
            return "주문이 없습니다.";
        }
        var lines = orders.stream()
                .map(order -> "%s | %s | %s | %s".formatted(
                        order.id(), order.customer(),
                        order.placedOn().format(DATE_FORMAT),
                        discountedAmount(order, discountsByCustomer)))
                .collect(Collectors.joining("\n"));

        // List는 Java 21부터 SequencedCollection이라 index 계산 없이 양 끝을 바로 꺼낸다
        var first = orders.getFirst();
        var last = orders.getLast();

        return """
                === 주문 리포트 ===
                %s
                첫 주문: %s, 마지막 주문: %s
                """.formatted(lines, first.id(), last.id());
    }

    /** 가상 스레드는 블로킹 호출(네트워크 알림 등) 하나당 스레드 하나를 공짜로 쓸 수 있어 풀 크기를 고민할 필요가 없다. */
    public void notifyCustomers(List<Order> orders, Notifier notifier) throws InterruptedException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (var order : orders) {
                executor.submit(() -> notifier.notify(order.customer(), order.id()));
            }
        }
    }
}

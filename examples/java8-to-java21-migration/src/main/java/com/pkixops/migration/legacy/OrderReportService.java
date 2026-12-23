package com.pkixops.migration.legacy;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class OrderReportService {

    public interface Notifier {
        void notify(String customer, String orderId);
    }

    private Discount discountFor(Order order, Map<String, Discount> discountsByCustomer) {
        Discount discount = discountsByCustomer.get(order.getCustomer());
        if (discount == null) {
            discount = Discount.none();
        }
        return discount;
    }

    public BigDecimal totalAfterDiscount(List<Order> orders, Map<String, Discount> discountsByCustomer) {
        BigDecimal total = BigDecimal.ZERO;
        for (Order order : orders) {
            Discount discount = discountFor(order, discountsByCustomer);
            BigDecimal discounted = order.getAmount().subtract(discount.amountFor(order.getAmount()));
            total = total.add(discounted);
        }
        return total;
    }

    public String buildReport(List<Order> orders, Map<String, Discount> discountsByCustomer) {
        if (orders.isEmpty()) {
            return "주문이 없습니다.";
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        StringBuilder sb = new StringBuilder();
        sb.append("=== 주문 리포트 ===\n");
        for (Order order : orders) {
            Discount discount = discountFor(order, discountsByCustomer);
            BigDecimal discounted = order.getAmount().subtract(discount.amountFor(order.getAmount()));
            sb.append(order.getId()).append(" | ").append(order.getCustomer()).append(" | ")
                    .append(dateFormat.format(order.getPlacedOn())).append(" | ")
                    .append(discounted).append("\n");
        }
        // 목록의 첫/마지막 요소 — index 계산을 직접 해야 한다
        Order first = orders.get(0);
        Order last = orders.get(orders.size() - 1);
        sb.append("첫 주문: ").append(first.getId()).append(", 마지막 주문: ").append(last.getId()).append("\n");
        return sb.toString();
    }

    /** 각 주문 고객에게 알림을 보낸다(네트워크 호출이라 가정) — 고정 크기 스레드 풀로 병렬 처리. */
    public void notifyCustomers(List<Order> orders, Notifier notifier) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            for (final Order order : orders) {
                executor.submit(new Runnable() {
                    @Override
                    public void run() {
                        notifier.notify(order.getCustomer(), order.getId());
                    }
                });
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}

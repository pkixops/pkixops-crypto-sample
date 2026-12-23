package com.pkixops.migration.modern;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * record 하나로 legacy.Order의 필드·생성자·getter·equals·hashCode·toString을 전부 대체한다.
 */
public record Order(String id, String customer, BigDecimal amount, LocalDate placedOn) {
}

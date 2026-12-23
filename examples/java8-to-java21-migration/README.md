# java8-to-java21-migration

Java 8 스타일로 짠 주문 리포트 기능(`legacy` 패키지)과, 같은 기능을 Java 21 문법으로 다시 짠 버전(`modern` 패키지)을
나란히 둔 예제다. 문법만 바뀌었을 뿐 동작은 똑같다는 걸 `MigrationParityTest`가 숫자로 증명한다.

pkixops-crypto-sample의 메인 Spring Boot 앱(Java 17)과는 완전히 독립된 모듈이다. 메인 앱은 Eclipse 호환 때문에
Java 17로 고정해뒀는데, 이 예제는 Java 21 전용 문법(패턴 매칭 switch, 가상 스레드 등)을 실제로 써야 해서 따로 뺐다 —
한 프로젝트에 묶으면 메인 앱 쪽 Eclipse 빌드가 다시 깨진다.

## 실행
```bash
cd examples/java8-to-java21-migration
./mvnw test                                                          # 동작이 같은지 확인
./mvnw compile exec:java -Dexec.mainClass=com.pkixops.migration.MigrationDemo   # legacy/modern 리포트를 나란히 출력
```
요구 사항: Java 21 이상(이 디렉터리도 Maven Wrapper가 포함돼 있어 Maven 설치는 필요 없음).

## 바뀐 지점

| 주제 | Java 8 (`legacy`) | Java 21 (`modern`) |
|---|---|---|
| 데이터 클래스 | `Order` — 필드·생성자·getter·`equals`·`hashCode`·`toString`을 전부 손으로 작성(`legacy/Order.java`) | `record Order(...)` 한 줄(`modern/Order.java`) |
| 날짜 | `java.util.Date` + `SimpleDateFormat`(스레드 안전하지 않음) | `java.time.LocalDate` + `DateTimeFormatter`(불변·스레드 안전) |
| "경우의 수" 표현 | `enum DiscountType` + "종류 필드 + 값 필드" 조합, `switch`에 `default` 없으면 새 종류를 빠뜨려도 컴파일은 통과(`legacy/Discount.java`) | `sealed interface DiscountRule` + `record` 구현체. `switch`가 모든 경우를 다뤘는지 컴파일러가 검사하고, 레코드 패턴(`case FlatAmount(var amount) ->`)으로 바로 분해(`modern/DiscountRule.java`) |
| 목록의 첫/끝 | `list.get(0)`, `list.get(list.size() - 1)` | `list.getFirst()`, `list.getLast()` (Java 21의 `SequencedCollection`) |
| 문자열 조립 | `StringBuilder`에 `append()` 반복 | 텍스트 블록(`"""..."""`) + `String.formatted()` |
| 동시 알림 발송 | `Executors.newFixedThreadPool(4)` — 풀 크기를 직접 정해야 하고, 익명 클래스로 `Runnable` 작성, `shutdown()`/`awaitTermination()`을 손으로 호출 | `Executors.newVirtualThreadPerTaskExecutor()` — 작업마다 가상 스레드라 풀 크기 고민이 없고, 람다 하나로 끝나며, `ExecutorService`가 `AutoCloseable`이라 try-with-resources로 정리 |
| 지역 변수 타입 | 매번 타입 명시 | `var` |

## 왜 이렇게 바꾸나
- **보일러플레이트 제거**: record 하나가 과거 POJO 30줄을 대체한다.
- **버그 예방**: sealed + 전수 검사 `switch`는 "새 할인 종류를 추가했는데 처리 코드에 반영을 깜빡하는" 실수를 컴파일 타임에 막아준다. `enum` + `default` 조합은 그 실수를 런타임까지 숨긴다.
- **스레드 안전성**: `SimpleDateFormat`은 상태를 가진 객체라 여러 스레드가 공유하면 날짜가 깨질 수 있다. `DateTimeFormatter`는 불변이라 안전하게 공유·재사용할 수 있다.
- **동시성 비용**: 가상 스레드는 블로킹 I/O(알림 발송처럼 대기 시간이 긴 작업)에서 수천 개를 띄워도 OS 스레드를 그만큼 잡아먹지 않는다. 고정 스레드 풀은 풀 크기만큼만 동시에 처리되고 나머지는 큐에서 대기한다.

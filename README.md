# pkixops-crypto-sample

Spring Boot 4.2.1 + Maven + Thymeleaf 기반 암호 알고리즘 테스트 벤치. Base64, Base58, SHA, AES, ECDSA, RSA, Hybrid(RSA+AES) 암호화를 화면에서 바로 돌려본다.

## 요구 사항
- Java 17 이상 (Maven 설치는 필요 없음 — 포함된 Maven Wrapper가 Apache Maven 3.10.2를 자동으로 받아 사용)

## 실행
```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
브라우저에서 http://localhost:8080 을 연다.

## 테스트 / 빌드
```bash
./mvnw test              # 테스트
./mvnw clean package      # target/crypto-sample-0.0.1-SNAPSHOT.jar 생성
```

## 구성
| 경로 | 내용 |
|---|---|
| `pom.xml` | Spring Boot 4.2.1 parent, 의존성(web, thymeleaf, test) |
| `PkixopsCryptoSampleApplication` | 시작 클래스 |
| `web/HomeController` | `/` — 알고리즘 목록 홈 |
| `web/Base64Controller`, `Base58Controller`, `ShaController`, `AesController`, `EcdsaController`, `RsaController`, `HybridController` | 알고리즘별 화면 처리(키/해시 생성 → 암호화·서명 → 복호화·검증) |
| `crypto/*Service` | 알고리즘 로직(JDK 내장 JCA만 사용, 외부 암호 라이브러리 없음) |
| `templates/*.html` | 알고리즘별 Thymeleaf 화면 1장씩 + 공통 네비 `templates/fragments/layout.html` |
| `static/css/style.css` | 화면 스타일 |

Base58은 JDK에 내장 API가 없어 비트코인 스타일(체크섬 없음, 0/O·I/l 제외)로 직접 구현했다. AES는 GCM(인증 암호화, 매 호출마다 새 IV), RSA는 OAEP(SHA-256) 패딩을 쓴다. Hybrid는 데이터를 AES-GCM으로, 그 AES 키만 RSA-OAEP로 감싸는 TLS식 패턴이다. 학습·테스트용 샘플이므로 운영 비밀키를 입력하지 않는다.

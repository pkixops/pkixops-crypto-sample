# pkixops-crypto-sample

Spring Boot 4.2.1 + Maven + Thymeleaf 기반 암호 알고리즘 테스트 벤치. 좌측 사이드바에서 JCA(JDK 내장) / Bouncy Castle / PQC / pkixops-crypto-core / JDK Migration / U2L 여섯 묶음을 골라 우측에서 바로 돌려본다.

![홈 화면](docs/images/home.png)

## 요구 사항
- Java 21 이상 (Maven 설치는 필요 없음 — 포함된 Maven Wrapper가 Apache Maven 3.10.2를 자동으로 받아 사용). `java -version`/`JAVA_HOME`이 21 미만이면 클래스 로딩에서 바로 실패하니, 여러 JDK가 설치돼 있다면 `JAVA_HOME`을 21 이상으로 맞추고 실행한다.
- [pkixops-crypto-core](https://github.com/pkixops/pkixops-crypto-core) — SEED 네이티브(C/JNI) 구현체. Maven Central에 올라가 있지 않아 **먼저 로컬에 설치해야** 이 프로젝트가 빌드된다(현재 OS/아키텍처용 네이티브 라이브러리만 빌드되어 포함됨 — 로컬 실행용으로는 충분).
  ```bash
  git clone https://github.com/pkixops/pkixops-crypto-core.git
  cd pkixops-crypto-core
  ./mvnw -q clean install   # CMake 필요 — 로컬 ~/.m2 에 설치
  ```

## 실행
```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
브라우저에서 http://localhost:9999 를 연다.

## 테스트 / 빌드
```bash
./mvnw test              # 테스트
./mvnw clean package      # target/crypto-sample-0.0.1-SNAPSHOT.jar 생성
```

## 구성
| 경로 | 내용 |
|---|---|
| `pom.xml` | Spring Boot 4.2.1 parent, 의존성(web, thymeleaf, bcprov-jdk18on, crypto-core, test) |
| `PkixopsCryptoSampleApplication` | 시작 클래스 |
| `web/HomeController` | `/` — 전체 알고리즘 목록 홈 |
| `web/Base64Controller`, `Base58Controller`, `ShaController`, `AesController`, `EcdsaController`, `RsaController`, `HybridController` | JCA(JDK 내장) 알고리즘별 화면 처리 |
| `crypto/*Service` | JCA 알고리즘 로직(JDK 내장 JCA만 사용) |
| `bc/BcProviderConfig` | BouncyCastleProvider 등록 |
| `bc/SeedCipherService`, `BcHashService`, `ElGamalService`, `BcEcdsaService` | Bouncy Castle 알고리즘 로직(JDK 기본 provider에 없는 것들) |
| `web/bc/*Controller` | Bouncy Castle 알고리즘별 화면 처리 |
| `nativecore/NativeSeedService` | `pkixops-crypto-core`의 C/JNI SEED를 감싼 서비스 |
| `web/nativecore/NativeSeedCompareController` | `/native/seed-compare` — 같은 키·IV로 BouncyCastle SEED와 네이티브 SEED를 둘 다 돌려 비교 |
| `web/MigrationController` | `/migration` — Java 8 → 21 비교 설명 화면 |
| `templates/*.html`, `templates/bc/*.html` | 알고리즘별 Thymeleaf 화면 1장씩 |
| `templates/fragments/layout.html` | 공통 상단바(`topbar`) + 좌측 사이드바(`sidebar`) 프래그먼트 |
| `static/css/style.css` | 화면 스타일 |

Base58은 JDK에 내장 API가 없어 비트코인 스타일(체크섬 없음, 0/O·I/l 제외)로 직접 구현했다. AES는 GCM(인증 암호화, 매 호출마다 새 IV), RSA는 OAEP(SHA-256) 패딩을 쓴다. Hybrid는 데이터를 AES-GCM으로, 그 AES 키만 RSA-OAEP로 감싸는 TLS식 패턴이다. SEED(한국 국가표준)·RIPEMD160·Whirlpool·ElGamal은 JDK 기본 provider에 아예 없고, ECDSA(Brainpool)는 JDK 기본 provider(SunEC)가 모르는 곡선이라 모두 Bouncy Castle로 돌린다. 학습·테스트용 샘플이므로 운영 비밀키를 입력하지 않는다.

## 예제: Java 8 → Java 21 마이그레이션
[examples/java8-to-java21-migration](examples/java8-to-java21-migration)에 Java 8 스타일 코드와 Java 21로 다시 짠 코드를 나란히 둔 예제가 있다. 메인 앱(Java 21)과는 독립된 모듈이다 — 자세한 내용은 그 안의 README 참고.

## 라이선스
[Apache License 2.0](LICENSE) (Copyright 2026 TaeHeun Lee)

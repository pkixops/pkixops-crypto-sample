# pkixops-crypto-sample

A cryptography algorithm test bench built with Spring Boot 4.2.1 + Maven + Thymeleaf. Pick one of six
groups — JCA (JDK built-in) / Bouncy Castle / PQC / pkixops-crypto-core / JDK Migration / U2L — from the
sidebar and try it out right in the browser.

![Home screen](docs/images/home.png)

## Requirements
- Java 21 or later (no Maven installation needed — the bundled Maven Wrapper fetches Apache Maven 3.10.2 automatically). If `java -version`/`JAVA_HOME` is below 21, class loading fails immediately, so if you have multiple JDKs installed, point `JAVA_HOME` at 21 or later before running.
- [pkixops-crypto-core](https://github.com/pkixops/pkixops-crypto-core) — the native (C/JNI) SEED implementation. It isn't on Maven Central, so **you must install it locally first** for this project to build (only the native library for your current OS/architecture gets built and bundled — that's enough for local runs).
  ```bash
  git clone https://github.com/pkixops/pkixops-crypto-core.git
  cd pkixops-crypto-core
  ./mvnw -q clean install   # requires CMake — installs into your local ~/.m2
  ```

## Run
```bash
# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
Open http://localhost:9999 in a browser.

## Test / build
```bash
./mvnw test              # run tests
./mvnw clean package      # produces target/crypto-sample-0.0.1-SNAPSHOT.jar
```

## Layout
| Path | Contents |
|---|---|
| `pom.xml` | Spring Boot 4.2.1 parent, dependencies (web, thymeleaf, bcprov-jdk18on, crypto-core, test) |
| `PkixopsCryptoSampleApplication` | Entry point class |
| `web/HomeController` | `/` — home page listing all algorithms |
| `web/Base64Controller`, `Base58Controller`, `ShaController`, `AesController`, `EcdsaController`, `RsaController`, `HybridController` | Screens for each JCA (JDK built-in) algorithm |
| `crypto/*Service` | JCA algorithm logic (uses only the JDK's built-in JCA) |
| `bc/BcProviderConfig` | Registers the BouncyCastleProvider |
| `bc/SeedCipherService`, `BcHashService`, `ElGamalService`, `BcEcdsaService` | Bouncy Castle algorithm logic (algorithms the JDK's default provider doesn't have) |
| `web/bc/*Controller` | Screens for each Bouncy Castle algorithm |
| `nativecore/NativeSeedService` | Service wrapping `pkixops-crypto-core`'s C/JNI SEED |
| `web/nativecore/NativeSeedCompareController` | `/native/seed-compare` — runs BouncyCastle SEED and the native SEED with the same key/IV and compares them |
| `web/MigrationController` | `/migration` — Java 8 vs 21 comparison/explanation screen |
| `templates/*.html`, `templates/bc/*.html` | One Thymeleaf screen per algorithm |
| `templates/fragments/layout.html` | Shared top bar (`topbar`) + left sidebar (`sidebar`) fragments |
| `static/css/style.css` | Screen styling |

Base58 has no built-in JDK API, so it's implemented directly in Bitcoin style (no checksum, excludes 0/O and I/l). AES uses GCM (authenticated encryption, a fresh IV every call); RSA uses OAEP (SHA-256) padding. Hybrid encrypts data with AES-GCM and wraps only the AES key with RSA-OAEP — the same pattern TLS uses. SEED (Korea's national standard), RIPEMD160, Whirlpool, and ElGamal aren't in the JDK's default provider at all, and ECDSA (Brainpool) uses a curve the JDK's default provider (SunEC) doesn't know, so all of these run on Bouncy Castle. This is a learning/testing sample — don't enter production secrets.

## Example: Java 8 → Java 21 migration
[examples/java8-to-java21-migration](examples/java8-to-java21-migration) has an example with Java 8-style code sitting side by side with the same feature rewritten in Java 21 style. It's a module independent of the main app (Java 21) — see the README inside it for details.

## License
[Apache License 2.0](LICENSE) (Copyright 2026 TaeHeun Lee)

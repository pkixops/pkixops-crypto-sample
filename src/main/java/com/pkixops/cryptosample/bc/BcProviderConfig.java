package com.pkixops.cryptosample.bc;

import java.security.Security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.context.annotation.Configuration;

/** BouncyCastle은 JDK 기본 제공 provider가 아니라서 직접 등록해야 SEED·ElGamal·RIPEMD160 같은 알고리즘을 쓸 수 있다. */
@Configuration
public class BcProviderConfig {

    public static final String PROVIDER = BouncyCastleProvider.PROVIDER_NAME;

    static {
        if (Security.getProvider(PROVIDER) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }
}

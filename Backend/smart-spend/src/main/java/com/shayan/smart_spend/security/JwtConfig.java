package com.shayan.smart_spend.security;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Configuration class responsible for setting up RSA-based JWT
 * encoding and decoding for the application.
 *
 * <p>The private RSA key is used to sign JWTs, while the public
 * RSA key is used to verify the signature of incoming JWTs.</p>
 *
 * <p>Each key comes from its environment variable ({@code JWT_PRIVATE_KEY},
 * {@code JWT_PUBLIC_KEY}) when that is set, as PEM text or as base64. Otherwise it is
 * read from the PEM file configured in {@code jwt.*-key-location}.</p>
 */
@Slf4j
@Configuration
public class JwtConfig {

    private static final String PEM_MARKER = "-----";

    /**
     * Loads the private key used to sign JWTs.
     *
     * @param keyText  key from the environment, may be empty
     * @param location PEM file used when there is no key text, may be empty
     * @return the RSA private key
     * @throws Exception if no key is configured or it can't be parsed
     */
    @Bean
    public RSAPrivateKey privateKey(
            @Value("${jwt.private-key:}") String keyText,
            @Value("${jwt.private-key-location:}") String location,
            ResourceLoader resourceLoader
    ) throws Exception {
        byte[] keyBytes = readKey("JWT_PRIVATE_KEY", keyText, location, resourceLoader);
        return (RSAPrivateKey) KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
    }

    /**
     * Loads the public key used to verify JWTs.
     *
     * <p>When only the private key is set in the environment, the public key is derived
     * from it, so the two can never mismatch.</p>
     *
     * @param keyText        key from the environment, may be empty
     * @param privateKeyText private key from the environment, may be empty
     * @param location       PEM file used when neither is set, may be empty
     * @return the RSA public key
     * @throws Exception if no key is configured or it can't be parsed
     */
    @Bean
    public RSAPublicKey publicKey(
            @Value("${jwt.public-key:}") String keyText,
            @Value("${jwt.private-key:}") String privateKeyText,
            @Value("${jwt.public-key-location:}") String location,
            RSAPrivateKey privateKey,
            ResourceLoader resourceLoader
    ) throws Exception {
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        if (keyText.isBlank() && !privateKeyText.isBlank()
                && privateKey instanceof RSAPrivateCrtKey crtKey) {
            log.info("Deriving JWT public key from JWT_PRIVATE_KEY");
            return (RSAPublicKey) keyFactory.generatePublic(
                    new RSAPublicKeySpec(crtKey.getModulus(), crtKey.getPublicExponent())
            );
        }

        byte[] keyBytes = readKey("JWT_PUBLIC_KEY", keyText, location, resourceLoader);
        return (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(keyBytes));
    }

    private static byte[] readKey(
            String variable,
            String keyText,
            String location,
            ResourceLoader resourceLoader
    ) throws IOException {
        if (!keyText.isBlank()) {
            log.info("Loading JWT key from the {} environment variable", variable);
            return decodeKey(keyText);
        }
        if (location.isBlank()) {
            throw new IllegalStateException(variable + " is not set.");
        }
        log.info("Loading JWT key from {}", location);
        return decodeKey(resourceLoader.getResource(location)
                .getContentAsString(StandardCharsets.UTF_8));
    }

    /**
     * Accepts PEM text (with real or escaped line breaks), a base64-encoded PEM file,
     * or the bare base64 key.
     */
    private static byte[] decodeKey(String keyText) {
        String text = keyText.replace("\\n", "\n");

        if (!text.contains(PEM_MARKER)) {
            byte[] decoded = Base64.getDecoder().decode(text.replaceAll("\\s+", ""));
            String inner = new String(decoded, StandardCharsets.UTF_8);
            if (!inner.contains(PEM_MARKER)) {
                return decoded;
            }
            text = inner;
        }

        return Base64.getDecoder().decode(text
                .replaceAll("-----(BEGIN|END) [A-Z ]+-----", "")
                .replaceAll("\\s+", ""));
    }

    /**
     * Creates the JWT encoder used to generate signed JWT tokens.
     *
     * <p>The encoder uses an RSA key pair where the private key
     * signs the JWT and the corresponding public key is included
     * in the JWK configuration.</p>
     *
     * @param privateKey RSA private key used to sign JWTs
     * @param publicKey  RSA public key associated with the private key
     * @return configured JWT encoder
     */
    @Bean
    public JwtEncoder jwtEncoder(RSAPrivateKey privateKey, RSAPublicKey publicKey) {
        log.debug("Initializing JWT encoder with RSA key pair");

        JWK jwk = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .build();

        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));

        log.info("JWT encoder initialized successfully");
        return new NimbusJwtEncoder(jwkSource);
    }

    /**
     * Creates the JWT decoder used to validate incoming JWT tokens.
     *
     * <p>The decoder uses the RSA public key to verify that the
     * JWT was signed by the application's private key.</p>
     *
     * @param publicKey RSA public key used to verify JWT signatures
     * @return configured JWT decoder
     */
    @Bean
    public JwtDecoder jwtDecoder(RSAPublicKey publicKey) {
        log.debug("Initializing JWT decoder with RSA public key");

        JwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(publicKey)
                .build();

        log.info("JWT decoder initialized successfully");
        return decoder;
    }
}
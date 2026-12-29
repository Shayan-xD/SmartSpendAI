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
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Configuration class responsible for setting up RSA-based JWT
 * encoding and decoding for the application.
 *
 * <p>The private RSA key is used to sign JWTs, while the public
 * RSA key is used to verify the signature of incoming JWTs.</p>
 *
 * <p>The keys are loaded from the resources configured through
 * {@code jwt.private-key} and {@code jwt.public-key} properties.</p>
 */
@Slf4j
@Configuration
public class JwtConfig {

    /**
     * Resource containing the RSA private key in PEM format.
     */
    @Value("${jwt.private-key}")
    private Resource privateKeyResource;

    /**
     * Resource containing the RSA public key in PEM format.
     */
    @Value("${jwt.public-key}")
    private Resource publicKeyResource;

    /**
     * Loads and converts the RSA private key from the configured
     * PEM resource into an {@link RSAPrivateKey}.
     *
     * <p>The PEM headers and whitespace are removed before the
     * Base64-encoded key is decoded. The resulting bytes are then
     * converted into a PKCS#8 private key.</p>
     *
     * @return the RSA private key used for signing JWTs
     * @throws Exception if the key cannot be read, decoded, or parsed
     */
    @Bean
    public RSAPrivateKey privateKey() throws Exception {
        log.info("Loading RSA private key from: {}", privateKeyResource.getFilename());

        String key = new String(
                privateKeyResource.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );

        key = key
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(keySpec);

        log.info("RSA private key loaded successfully");
        return privateKey;
    }

    /**
     * Loads and converts the RSA public key from the configured
     * PEM resource into an {@link RSAPublicKey}.
     *
     * <p>The PEM headers and whitespace are removed before the
     * Base64-encoded key is decoded. The resulting bytes are then
     * converted into an X.509 public key.</p>
     *
     * @return the RSA public key used for verifying JWT signatures
     * @throws Exception if the key cannot be read, decoded, or parsed
     */
    @Bean
    public RSAPublicKey publicKey() throws Exception {
        log.info("Loading RSA public key from: {}", publicKeyResource.getFilename());

        String key = new String(
                publicKeyResource.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );

        key = key
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");

        byte[] keyBytes = Base64.getDecoder().decode(key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(keySpec);

        log.info("RSA public key loaded successfully");
        return publicKey;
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
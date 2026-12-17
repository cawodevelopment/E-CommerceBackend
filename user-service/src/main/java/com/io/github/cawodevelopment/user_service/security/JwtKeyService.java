package com.io.github.cawodevelopment.user_service.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
public class JwtKeyService {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    @Autowired
    public JwtKeyService(JwtProperties jwtProperties) {
        this.privateKey = loadPrivateKey(jwtProperties.privateKeyLocation());
        this.publicKey = loadPublicKey(jwtProperties.publicKeyLocation());
    }

    public JwtKeyService(PrivateKey privateKey, PublicKey publicKey) {
        this.privateKey = privateKey;
        this.publicKey = publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    private PrivateKey loadPrivateKey(Resource resource) {
        byte[] keyBytes = readPemBytes(resource, "PRIVATE KEY");
        try {
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Failed to parse RSA private key", e);
        }
    }

    private PublicKey loadPublicKey(Resource resource) {
        byte[] keyBytes = readPemBytes(resource, "PUBLIC KEY");
        try {
            return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyBytes));
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Failed to parse RSA public key", e);
        }
    }

    private byte[] readPemBytes(Resource resource, String pemType) {
        if (resource == null || !resource.exists()) {
            throw new IllegalStateException("RSA " + pemType + " resource is missing or does not exist");
        }
        try (InputStream inputStream = resource.getInputStream()) {
            String pem = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            String sanitized = pem
                    .replace("-----BEGIN " + pemType + "-----", "")
                    .replace("-----END " + pemType + "-----", "")
                    .replaceAll("\\s+", "");
            return Base64.getDecoder().decode(sanitized);
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Failed to read RSA " + pemType + " from resource", e);
        }
    }
}

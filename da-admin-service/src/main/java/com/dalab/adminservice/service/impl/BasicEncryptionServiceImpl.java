package com.dalab.adminservice.service.impl;

import com.dalab.adminservice.service.IEncryptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
@Slf4j
public class BasicEncryptionServiceImpl implements IEncryptionService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding"; // ECB is simple but less secure for some uses.

    @Value("${app.encryption.key:DefaultTestEncrKey}") // 16, 24, or 32 bytes for AES-128, AES-192, or AES-256. IMPORTANT: Store securely, not hardcoded/defaulted in prod.
    private String encryptionKeyString;

    private SecretKeySpec getSecretKeySpec() {
        // Ensure the key is the correct length (e.g., 16 bytes for AES-128)
        byte[] keyBytes = new byte[16];
        byte[] providedKeyBytes = encryptionKeyString.getBytes(StandardCharsets.UTF_8);
        System.arraycopy(providedKeyBytes, 0, keyBytes, 0, Math.min(providedKeyBytes.length, keyBytes.length));
        return new SecretKeySpec(keyBytes, ALGORITHM);
    }

    @Override
    public String encrypt(String data) {
        if (data == null) return null;
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKeySpec());
            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            log.error("Error encrypting data", e);
            // In a real app, throw a specific EncryptionException
            throw new RuntimeException("Error encrypting data", e); 
        }
    }

    @Override
    public String decrypt(String encryptedData) {
        if (encryptedData == null) return null;
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getSecretKeySpec());
            byte[] originalBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
            return new String(originalBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Error decrypting data", e);
            // In a real app, throw a specific EncryptionException or return null/empty based on policy
            throw new RuntimeException("Error decrypting data", e); 
        }
    }
} 
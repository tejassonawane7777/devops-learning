package com.dalab.adminservice.service;

/**
 * Service interface for encryption and decryption operations.
 */
public interface IEncryptionService {
    
    /**
     * Encrypt the given data.
     * @param data The data to encrypt
     * @return The encrypted data as a string
     */
    String encrypt(String data);
    
    /**
     * Decrypt the given encrypted data.
     * @param encryptedData The encrypted data to decrypt
     * @return The decrypted data as a string
     */
    String decrypt(String encryptedData);
    
} 
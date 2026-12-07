package com.yashwanth.doctor.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class FileEncryptionUtil {

    private static final String ALGORITHM = "AES";
    private static final String SECRET = "YourSuperSecretKey12345678901234";

    private static SecretKey getKey() {
        return new SecretKeySpec(SECRET.getBytes(), ALGORITHM);
    }

    public static byte[] encrypt(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, getKey());
        return cipher.doFinal(data);
    }

    public static byte[] decrypt(byte[] encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, getKey());
        return cipher.doFinal(encryptedData);
    }
}
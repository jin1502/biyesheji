package com.claim.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class DESUtil {

    private static String SECRET_KEY = "H52L5XLCOmk=";
    private static String SECRET_IV = "Ti6XCPWxfRk=";

    @Value("${des.key}")
    public void setSecretKey(String key) {
        SECRET_KEY = key;
    }

    @Value("${des.iv}")
    public void setSecretIv(String iv) {
        SECRET_IV = iv;
    }

    private static final String ALGORITHM = "DES";
    private static final String TRANSFORMATION = "DES/CBC/PKCS5Padding";

    // 单参数加密（使用默认密钥）
    public static String encrypt(String plainText) {
        return encrypt(plainText, SECRET_KEY, SECRET_IV);
    }

    public static String encrypt(String plainText, String base64Key, String base64Iv) {
        try {
            if (plainText == null || plainText.isEmpty()) return null;
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, ALGORITHM);
            byte[] ivBytes = Base64.getDecoder().decode(base64Iv);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("DES加密失败", e);
        }
    }

    // 单参数解密（使用默认密钥）
    public static String decrypt(String cipherText) {
        return decrypt(cipherText, SECRET_KEY, SECRET_IV);
    }

    // 三参数解密
    public static String decrypt(String cipherText, String base64Key, String base64Iv) {
        // 增加空值判断，避免异常
        if (cipherText == null || cipherText.isEmpty() || base64Key == null || base64Key.isEmpty() || base64Iv == null || base64Iv.isEmpty()) {
            return null;
        }
        try {
            // 清理 Base64 字符串，去除空白字符和控制字符
            String cleanCipherText = cipherText.replaceAll("\\s", "");
            String cleanKey = base64Key.replaceAll("\\s", "");
            String cleanIv = base64Iv.replaceAll("\\s", "");
            
            byte[] keyBytes = Base64.getDecoder().decode(cleanKey);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, ALGORITHM);
            byte[] ivBytes = Base64.getDecoder().decode(cleanIv);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(cleanCipherText));
            return new String(decrypted, "UTF-8");
        } catch (Exception e) {
            // 记录日志，返回 null 避免中断业务
            // System.err.println("DES解密失败: " + e.getMessage());
            return null;
        }
    }

    public static String generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
            keyGen.init(56, new SecureRandom());
            SecretKey secretKey = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (Exception e) {
            throw new RuntimeException("生成密钥失败", e);
        }
    }

    public static String generateIv() {
        byte[] iv = new byte[8];
        new SecureRandom().nextBytes(iv);
        return Base64.getEncoder().encodeToString(iv);
    }
}
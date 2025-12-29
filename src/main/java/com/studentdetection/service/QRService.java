package com.studentdetection.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class QRService {

    @Value("${app.secret-key:StudentDetectionSystemSecretKey123}") // Ensure 32 chars for AES-256 or 16 for AES-128
    private String secretKey;

    private static final String ALGORITHM = "AES";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String generateEncryptedPayload(String collegePin, String deviceId) {
        try {
            long expiry = System.currentTimeMillis() + (12L * 60 * 60 * 1000);

            Map<String, Object> payload = new HashMap<>();
            payload.put("cp", collegePin);
            payload.put("did", deviceId);
            payload.put("exp", expiry);

            String jsonPayload = objectMapper.writeValueAsString(payload);
            String encryptedPayload = encrypt(jsonPayload);

            return "SDS:" + encryptedPayload;

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    public String generateQRCodeBase64(String text, int width, int height) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", out);
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }

    // AES Encryption
    private String encrypt(String value) throws Exception {
        // Fix key length to 16 bytes (128 bit)
        String key = fixKeyLength(secretKey);
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        byte[] encrypted = cipher.doFinal(value.getBytes());
        return Base64.getUrlEncoder().encodeToString(encrypted);
    }

    // AES Decryption (public for AdminController usage, or move to utility)
    public Map<String, Object> decryptQR(String value) throws Exception {
        if (!value.startsWith("SDS:")) {
            throw new IllegalArgumentException("Invalid QR Code Format");
        }
        String encryptedData = value.substring(4);
        
        String key = fixKeyLength(secretKey);
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        byte[] original = cipher.doFinal(Base64.getUrlDecoder().decode(encryptedData));
        
        String json = new String(original);
        return objectMapper.readValue(json, Map.class);
    }

    private String fixKeyLength(String key) {
        if (key.length() < 16) {
            return String.format("%-16s", key).replace(' ', '0');
        }
        return key.substring(0, 16);
    }
}

package uz.azamatkuanov.multi_tenant.telegram;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TelegramAuthValidator {

    public static boolean isValidInitData(String initData, String botToken) {
        try {
            Map<String, String> params = new TreeMap<>();
            String receivedHash = null;

            for (String pair : initData.split("&")) {
                int idx = pair.indexOf('=');
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);

                if ("hash".equals(key)) {
                    receivedHash = value;
                } else {
                    params.put(key, value);
                }
            }

            if (receivedHash == null) return false;

            StringBuilder dataCheckString = new StringBuilder();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!dataCheckString.isEmpty()) dataCheckString.append("\n");
                dataCheckString.append(entry.getKey()).append("=").append(entry.getValue());
            }

            byte[] secretKey = hmacSha256("WebAppData".getBytes(StandardCharsets.UTF_8), botToken.getBytes(StandardCharsets.UTF_8));
            byte[] calculatedHash = hmacSha256(secretKey, dataCheckString.toString().getBytes(StandardCharsets.UTF_8));

            return bytesToHex(calculatedHash).equalsIgnoreCase(receivedHash);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] hmacSha256(byte[] key, byte[] data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
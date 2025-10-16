package com.example.vnpay.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class VnPayUtil {

    public static String hmacSHA512(String key, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA512");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
        mac.init(secretKey);
        byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hash = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hash.append('0');
            hash.append(hex);
        }
        return hash.toString();
    }

    // Xây dựng chuỗi truy vấn từ bản đồ đã sắp xếp (không mã hóa cho việc nối dữ liệu secureHash)
    public static String buildQueryString(Map<String, String> params, boolean urlEncode) {
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    try {
                        if (sb.length() > 0) sb.append('&');
                        String key = entry.getKey();
                        String value = entry.getValue();
                        if (urlEncode) {
                            sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8.toString()))
                                    .append('=')
                                    .append(URLEncoder.encode(value, StandardCharsets.UTF_8.toString()));
                        } else {
                            sb.append(key).append('=').append(value);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
        return sb.toString();
    }
}

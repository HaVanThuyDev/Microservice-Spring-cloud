package com.example.vnpay.service;

import com.example.vnpay.config.VnPayConfig;
import com.example.vnpay.util.VnPayUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Base64;

@Service
public class VnPayService {

    private final VnPayConfig config;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public VnPayService(VnPayConfig config){
        this.config = config;
    }

    public Map<String, Object> createPaymentUrl(String orderId, long amountVnd, String orderInfo, String ipAddr, String bankCode) throws Exception {
        String vnpAmount = String.valueOf(amountVnd * 100);

        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", config.getTmnCode());
        vnpParams.put("vnp_Amount", vnpAmount);
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", orderId);
        vnpParams.put("vnp_OrderInfo", orderInfo);
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_ReturnUrl", config.getReturnUrl());
        vnpParams.put("vnp_IpAddr", ipAddr == null ? "127.0.0.1" : ipAddr);
        vnpParams.put("vnp_CreateDate", LocalDateTime.now().format(dtf));
        if(bankCode != null && !bankCode.isBlank()){
            vnpParams.put("vnp_BankCode", bankCode);
        }
        String hashData = VnPayUtil.buildQueryString(vnpParams, true);
        String secureHash = VnPayUtil.hmacSHA512(config.getHashSecret(), hashData);
        String query = VnPayUtil.buildQueryString(vnpParams, true) + "&vnp_SecureHash=" + secureHash;
        String paymentUrl = config.getVnpUrl() + "?" + query;
        String qrBase64 = generateQrBase64(paymentUrl, 320, 320);
        Map<String, Object> result = new HashMap<>();
        result.put("paymentUrl", paymentUrl);
        result.put("secureHash", secureHash);
        result.put("qrBase64", qrBase64);
        result.put("orderId", orderId);
        return result;
    }

    private String generateQrBase64(String text, int width, int height) throws Exception {
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        byte[] pngData = pngOutputStream.toByteArray();
        String base64 = Base64.getEncoder().encodeToString(pngData);
        return "data:image/png;base64," + base64;
    }
}

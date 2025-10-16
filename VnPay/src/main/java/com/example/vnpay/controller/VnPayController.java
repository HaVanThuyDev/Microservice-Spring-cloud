package com.example.vnpay.controller;

import com.example.vnpay.dto.CreatePaymentRequest;
import com.example.vnpay.service.VnPayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import com.example.vnpay.dto.CreatePaymentRequest;
import java.util.Map;
import java.util.UUID;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/vnpay")
public class VnPayController {

    private final VnPayService vnPayService;

    public VnPayController(VnPayService vnPayService) {
        this.vnPayService = vnPayService;
    }
    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody CreatePaymentRequest req, HttpServletRequest servletRequest) {
        try {
            String orderId = req.getOrderId();
            if(orderId == null || orderId.isBlank()){
                orderId = "ORDER" + System.currentTimeMillis();
            }
            long amount = req.getAmount();
            String ip = servletRequest.getRemoteAddr();
            Map<String,Object> res = vnPayService.createPaymentUrl(orderId, amount, req.getOrderInfo(), ip, req.getBankCode());
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    @GetMapping("/return")
    public String vnpayReturn(@RequestParam Map<String,String> params) {
        // TODO: verify vnp_SecureHash by recomputing using the secret, then check vnp_ResponseCode == "00"
        String responseCode = params.get("vnp_ResponseCode");
        String txnRef = params.get("vnp_TxnRef");
        return "RETURN PAGE - txnRef=" + txnRef + " - responseCode=" + responseCode;
    }
    @PostMapping("/ipn")
    public ResponseEntity<?> vnpayIpn(@RequestParam Map<String,String> params) {
        // TODO: verify secure hash & update order status in DB
        System.out.println("IPN received: " + params);
        return ResponseEntity.ok(Map.of("RspCode","00","Message","Success"));
    }

}

package com.example.vnpay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VnPayConfig {
    @Value("${vnp.vnpUrl}")
    private String vnpUrl;

    @Value("${vnp.returnUrl}")
    private String returnUrl;

    @Value("${vnp.ipnUrl}")
    private String ipnUrl;

    @Value("${vnp.tmnCode}")
    private String tmnCode;

    @Value("${vnp.hashSecret}")
    private String hashSecret;

    @Value("${vnp.version}")
    private String version;

    @Value("${vnp.command}")
    private String command;

    @Value("${vnp.currCode}")
    private String currCode;

    public String getVnpUrl() { return vnpUrl; }
    public String getReturnUrl() { return returnUrl; }
    public String getIpnUrl() { return ipnUrl; }
    public String getTmnCode() { return tmnCode; }
    public String getHashSecret() { return hashSecret; }
    public String getVersion() { return version; }
    public String getCommand() { return command; }
    public String getCurrCode() { return currCode; }
}

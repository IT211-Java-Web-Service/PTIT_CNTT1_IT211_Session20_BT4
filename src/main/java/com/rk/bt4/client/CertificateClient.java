package com.rk.bt4.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

@FeignClient(name = "certificateClient", url = "${certificate.client.url}")
public interface CertificateClient {

    @PostMapping("/certificates")
    Map<String, Object> claimCertificate(@RequestBody Map<String, Object> payload);
}


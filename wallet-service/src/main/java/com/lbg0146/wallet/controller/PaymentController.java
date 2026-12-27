package com.lbg0146.wallet.controller;

import com.lbg0146.wallet.dto.RefundResponse;
import com.lbg0146.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final WalletService walletService;

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<RefundResponse> refund(@PathVariable String paymentId) {
        return ResponseEntity.ok(walletService.refund(paymentId));
    }

}

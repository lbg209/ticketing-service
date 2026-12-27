package com.lbg0146.wallet.controller;


import com.lbg0146.wallet.dto.*;
import com.lbg0146.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wallets")
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/{userId}")
    public ResponseEntity<WalletResponse> get(@PathVariable Long userId) {

        WalletResponse walletResponse = walletService.get(userId);

        return ResponseEntity.ok(walletResponse);
    }

    @PostMapping
    public ResponseEntity<WalletResponse> create(@Valid @RequestBody WalletCreateRequest request) {

        WalletResponse response = walletService.create(request.userId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{userId}/charge")
    public ResponseEntity<WalletResponse> charge(@PathVariable Long userId,
                                                 @Valid @RequestBody ChargeRequest request) {

        WalletResponse charge = walletService.charge(userId, request.amount());

        return ResponseEntity.ok(charge);
    }

    @PostMapping("/{userId}/pay")
    public ResponseEntity<PayResponse> pay(@PathVariable Long userId,
                                                 @Valid @RequestBody PayRequest request) {

        PayResponse pay = walletService.pay(userId, request.amount(), request.idempotencyKey());

        return ResponseEntity.ok(pay);
    }

}

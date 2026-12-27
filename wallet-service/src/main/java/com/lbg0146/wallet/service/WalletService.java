package com.lbg0146.wallet.service;

import com.lbg0146.wallet.dto.PayResponse;
import com.lbg0146.wallet.dto.RefundResponse;
import com.lbg0146.wallet.dto.WalletResponse;
import com.lbg0146.wallet.entity.Payment;
import com.lbg0146.wallet.entity.Wallet;
import com.lbg0146.wallet.exception.BusinessException;
import com.lbg0146.wallet.exception.ErrorCode;
import com.lbg0146.wallet.repository.PaymentRepository;
import com.lbg0146.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public WalletResponse create(Long userId) {

        if (walletRepository.existsByUserId(userId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_WALLET);
        }

        Wallet wallet = Wallet.of(userId);
        walletRepository.save(wallet);

        return WalletResponse.from(wallet);
    }

    public WalletResponse get(Long userId) {

        return walletRepository.findByUserId(userId).map(wallet -> WalletResponse.from(wallet))
                .orElseThrow(() -> new BusinessException(ErrorCode.WALLET_NOT_FOUND));
    }

    @Transactional
    public WalletResponse charge(Long userId, long amount) {

        Wallet wallet = walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WALLET_NOT_FOUND));

        wallet.charge(amount);

        return WalletResponse.from(wallet);
    }

    @Transactional
    public PayResponse pay(Long userId, long amount, String idempotencyKey) {

        Wallet wallet = walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.WALLET_NOT_FOUND));

        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);

        if (existing.isPresent()) {
            return new PayResponse(existing.get().getPaymentId(), wallet.getBalance());
        }


        wallet.pay(amount);

        Payment payment = paymentRepository.save(Payment.of(userId, amount, idempotencyKey));

        return new PayResponse(payment.getPaymentId(), wallet.getBalance());
    }

    @Transactional
    public RefundResponse refund(String paymentId) {

        Payment payment = paymentRepository.findByPaymentIdForUpdate(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        Wallet wallet = walletRepository.findByUserIdForUpdate(payment.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.WALLET_NOT_FOUND));

        if (!payment.isRefunded()) {
            wallet.refund(payment.getAmount());
            payment.refund();
        }

        return new RefundResponse(payment.getPaymentId(), wallet.getBalance());
    }


}

package com.lbg0146.wallet.entity;

import com.lbg0146.wallet.exception.BusinessException;
import com.lbg0146.wallet.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long userId;

    @Column(nullable = false)
    private long balance;

    public static Wallet of(Long userId) {
        Wallet wallet = new Wallet();
        wallet.userId = userId;
        wallet.balance = 0;

        return wallet;
    }

    public void charge(long amount) {
        validateAmount(amount);

        this.balance += amount;
    }

    public void pay(long amount) {

        validateAmount(amount);

        if (this.balance < amount) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
        }

        this.balance -= amount;
    }

    private void validateAmount(long amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_AMOUNT);
        }
    }

    public void refund(long amount) {
        validateAmount(amount);
        this.balance += amount;
    }
}

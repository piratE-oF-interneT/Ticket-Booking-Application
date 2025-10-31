package com.kp.controller;

import com.kp.entities.Wallet;
import com.kp.entities.WalletHold;
import com.kp.repository.WalletRepository;
import com.kp.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService svc;

    private final WalletRepository walletRepo;

    @PostMapping("/{userId}/hold")
    public ResponseEntity<?> hold(@PathVariable Long userId,
                                  @RequestParam Long bookingId,
                                  @RequestParam Long amount,
                                  @RequestParam(required=false) String idempotencyKey) {
        try {
            WalletHold h = svc.hold(userId, bookingId, amount, idempotencyKey);
            return ResponseEntity.ok(h);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{userId}/commit")
    public ResponseEntity<?> commit(@PathVariable Long userId, @RequestParam Long holdId){
        svc.commitHold(userId, holdId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/refund")
    public ResponseEntity<?> refund(@PathVariable Long userId, @RequestParam Long holdId){
        svc.refundHold(userId, holdId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/wallets/{userId}")
    public ResponseEntity<?> createWallet(@PathVariable Long userId,
                                          @RequestParam Long initialBalance) {
        if (walletRepo.existsById(userId)) {
            return ResponseEntity.ok().body("Wallet already exists");
        }
        Wallet w = new Wallet();
        w.setUserId(userId);
        w.setBalance(initialBalance);
        walletRepo.save(w);
        return ResponseEntity.ok().body("Wallet created");
    }

}

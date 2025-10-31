package com.kp.user_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "WALLETSERVICE")
public interface WalletClient {
    @PostMapping("/api/wallets/{userId}")
    void createWallet(@PathVariable("userId") Long userId,
                      @RequestParam("initialBalance") Double initialBalance);
}

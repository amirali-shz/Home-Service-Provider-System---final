package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.WalletService;
import org.example.homeServiceProviderSystemFinal.dto.TransactionRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PreAuthorize("permitAll()")
    @GetMapping(value = "/payment-page", produces = "text/html")
    public String paymentPage(@Value("classPath:/static/PaymentPage.html")Resource htmlPage) throws IOException {
        return htmlPage.getContentAsString(StandardCharsets.UTF_8);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/charge-wallet")
    public ResponseEntity<String> chargeWallet(
            @AuthenticationPrincipal Person customer,
            @RequestBody TransactionRequestDTO dto
    ) {
        walletService.chargeWallet(dto, customer.getId());
        return ResponseEntity.ok("Wallet charged successfully.");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/pay")
    public ResponseEntity<String> payForOrder(
            @AuthenticationPrincipal Person customer,
            @RequestParam Long offerId,
            @RequestBody TransactionRequestDTO dto
    ) {
        walletService.payment(dto, customer.getId(), offerId);
        return ResponseEntity.ok("Payment successful.");
    } //todo return transactionResponseDTO

    @PreAuthorize("permitAll()")
    @GetMapping("/balance")
    public ResponseEntity<Double> getWalletBalance(@AuthenticationPrincipal Person person) {
        Double balance = walletService.showWalletBalance(person.getId());
        return ResponseEntity.ok(balance);
    }

    @PreAuthorize("hasRole('EXPERT')")
    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponseDTO>> getWalletTransactions(@AuthenticationPrincipal Person person, Pageable pageable) {
        Page<TransactionResponseDTO> transactions = walletService.showWalletHistory(person.getId(), pageable);
        return ResponseEntity.ok(transactions);
    }

}


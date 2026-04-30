package org.bartoszm.stockmarket.controller;

import jakarta.validation.Valid;
import org.bartoszm.stockmarket.dto.*;
import org.bartoszm.stockmarket.service.StockMarketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class StockMarketController {

    private final StockMarketService stockMarketService;

    public StockMarketController(StockMarketService stockMarketService) {
        this.stockMarketService = stockMarketService;
    }

    // ENDPOINTY DLA PORTFELA

    @PostMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public ResponseEntity<Void> tradeStock(
            @PathVariable("wallet_id") String walletId,
            @PathVariable("stock_name") String stockName,
            @RequestBody @Valid TradeRequestDto request) {

        stockMarketService.tradeStock(walletId, stockName, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/wallets/{wallet_id}")
    public ResponseEntity<WalletResponseDto> getWallet(@PathVariable("wallet_id") String walletId) {
        return ResponseEntity.ok(stockMarketService.getWallet(walletId));
    }

    @GetMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public ResponseEntity<Integer> getStockQuantityInWallet(
            @PathVariable("wallet_id") String walletId,
            @PathVariable("stock_name") String stockName) {

        return ResponseEntity.ok(stockMarketService.getStockQuantityInWallet(walletId, stockName));
    }

    // ENDPOINTY DLA BANKU

    @GetMapping("/stocks")
    public ResponseEntity<BankResponseDto> getBankState() {
        return ResponseEntity.ok(stockMarketService.getBankState());
    }

    @PostMapping("/stocks")
    public ResponseEntity<Void> setBankState(@RequestBody @Valid BankSetRequestDto request) {
        stockMarketService.setBankState(request);
        return ResponseEntity.ok().build();
    }

    // LOGI AUDYTOWE I CHAOS

    @GetMapping("/log")
    public ResponseEntity<LogResponseDto> getAuditLogs() {
        return ResponseEntity.ok(stockMarketService.getAuditLogs());
    }

    @PostMapping("/chaos")
    public void triggerChaos() {
        System.out.println("FATAL ERROR: Otrzymano komendę /chaos. Zabijam instancję!");
        System.exit(1);
    }
}
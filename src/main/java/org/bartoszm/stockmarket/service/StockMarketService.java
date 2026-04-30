package org.bartoszm.stockmarket.service;

import org.bartoszm.stockmarket.dto.*;
import org.bartoszm.stockmarket.entity.*;
import org.bartoszm.stockmarket.repository.*;
import org.bartoszm.stockmarket.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StockMarketService {

    private final BankStockRepository bankRepo;
    private final WalletRepository walletRepo;
    private final WalletStockRepository walletStockRepo;
    private final AuditLogRepository auditLogRepo;

    public StockMarketService(BankStockRepository bankRepo, WalletRepository walletRepo,
                              WalletStockRepository walletStockRepo, AuditLogRepository auditLogRepo) {
        this.bankRepo = bankRepo;
        this.walletRepo = walletRepo;
        this.walletStockRepo = walletStockRepo;
        this.auditLogRepo = auditLogRepo;
    }

    // --- LOGIKA DLA PORTFELI (KUP/SPRZEDAJ) ---

    public void tradeStock(String walletId, String stockName, TradeRequestDto request) {
        Wallet wallet = walletRepo.findById(walletId)
                .orElseGet(() -> walletRepo.save(new Wallet(walletId)));

        if ("buy".equalsIgnoreCase(request.type())) {
            buyStock(wallet, stockName);
        } else if ("sell".equalsIgnoreCase(request.type())) {
            sellStock(wallet, stockName);
        } else {
            throw new IllegalArgumentException("Nieznany typ operacji. Użyj 'buy' lub 'sell'.");
        }

        auditLogRepo.save(new AuditLog(request.type().toLowerCase(), walletId, stockName));
    }

    private void buyStock(Wallet wallet, String stockName) {
        BankStock bankStock = bankRepo.findById(stockName)
                .orElseThrow(() -> new ResourceNotFoundException("Akcja " + stockName + " nie istnieje."));

        if (bankStock.getQuantity() <= 0) {
            throw new BadRequestException("Brak akcji " + stockName + " w banku.");
        }

        bankStock.setQuantity(bankStock.getQuantity() - 1);
        bankRepo.save(bankStock);

        WalletStock walletStock = walletStockRepo.findByWalletIdAndStockName(wallet.getId(), stockName)
                .orElse(new WalletStock(wallet.getId(), stockName, 0));

        walletStock.setQuantity(walletStock.getQuantity() + 1);
        walletStockRepo.save(walletStock);
    }

    private void sellStock(Wallet wallet, String stockName) {
        WalletStock walletStock = walletStockRepo.findByWalletIdAndStockName(wallet.getId(), stockName)
                .orElseThrow(() -> new BadRequestException("Portfel nie posiada akcji " + stockName));

        if (walletStock.getQuantity() <= 0) {
            throw new BadRequestException("Brak akcji " + stockName + " w portfelu.");
        }

        walletStock.setQuantity(walletStock.getQuantity() - 1);
        walletStockRepo.save(walletStock);

        BankStock bankStock = bankRepo.findById(stockName)
                .orElseThrow(() -> new ResourceNotFoundException("Akcja " + stockName + " nie istnieje w banku."));

        bankStock.setQuantity(bankStock.getQuantity() + 1);
        bankRepo.save(bankStock);
    }

    // --- METODY DO ODCZYTU I INICJALIZACJI ---

    public WalletResponseDto getWallet(String walletId) {
        walletRepo.findById(walletId).orElseThrow(() -> new ResourceNotFoundException("Portfel nie istnieje"));
        List<StockDto> stocks = walletStockRepo.findAllByWalletId(walletId).stream()
                .filter(ws -> ws.getQuantity() > 0)
                .map(ws -> new StockDto(ws.getStockName(), ws.getQuantity()))
                .toList();
        return new WalletResponseDto(walletId, stocks);
    }

    public int getStockQuantityInWallet(String walletId, String stockName) {
        return walletStockRepo.findByWalletIdAndStockName(walletId, stockName)
                .map(WalletStock::getQuantity)
                .orElse(0);
    }

    public BankResponseDto getBankState() {
        List<StockDto> stocks = bankRepo.findAll().stream()
                .map(bs -> new StockDto(bs.getName(), bs.getQuantity()))
                .toList();
        return new BankResponseDto(stocks);
    }

    public void setBankState(BankSetRequestDto request) {
        bankRepo.deleteAll();
        List<BankStock> newStocks = request.stocks().stream()
                .map(dto -> new BankStock(dto.name(), dto.quantity()))
                .toList();
        bankRepo.saveAll(newStocks);
    }

    public LogResponseDto getAuditLogs() {
        List<LogDto> logs = auditLogRepo.findAllByOrderByCreatedAtAsc().stream()
                .map(log -> new LogDto(log.getType(), log.getWalletId(), log.getStockName()))
                .toList();
        return new LogResponseDto(logs);
    }
}
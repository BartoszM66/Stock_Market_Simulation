package org.bartoszm.stockmarket.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; //
    private String walletId;
    private String stockName;

    private Instant createdAt;

    public AuditLog() {}

    public AuditLog(String type, String walletId, String stockName) {
        this.type = type;
        this.walletId = walletId;
        this.stockName = stockName;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getWalletId() { return walletId; }
    public String getStockName() { return stockName; }
    public Instant getCreatedAt() { return createdAt; }
}
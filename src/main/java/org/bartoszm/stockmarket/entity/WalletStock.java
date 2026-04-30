package org.bartoszm.stockmarket.entity;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"walletId", "stockName"})
})
public class WalletStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String walletId;
    private String stockName;
    private int quantity;

    @Version
    private Long version;
    public WalletStock() {}

    public WalletStock(String walletId, String stockName, int quantity) {
        this.walletId = walletId;
        this.stockName = stockName;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public String getWalletId() { return walletId; }
    public void setWalletId(String walletId) { this.walletId = walletId; }
    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
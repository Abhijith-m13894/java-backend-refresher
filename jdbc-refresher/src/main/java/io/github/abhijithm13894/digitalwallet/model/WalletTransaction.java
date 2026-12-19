
package io.github.abhijithm13894.digitalwallet.model;

import java.math.BigDecimal;

public class WalletTransaction {

    private long id;
    private String transactionType;
    private Long fromWalletId;
    private long toWalletId;
    private BigDecimal amount;
    private String status;
    private long createdAt;

    public WalletTransaction(long id, String transactionType,
                             Long fromWalletId, long toWalletId,
                             BigDecimal amount, String status,
                             long createdAt) {
        this.id = id;
        this.transactionType = transactionType;
        this.fromWalletId = fromWalletId;
        this.toWalletId = toWalletId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public Long getFromWalletId() {
        return fromWalletId;
    }

    public long getToWalletId() {
        return toWalletId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "WalletTransaction{" +
                "id=" + id +
                ", type='" + transactionType + '\'' +
                ", fromWalletId=" + fromWalletId +
                ", toWalletId=" + toWalletId +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}

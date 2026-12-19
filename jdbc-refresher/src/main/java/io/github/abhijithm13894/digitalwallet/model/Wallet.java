
package io.github.abhijithm13894.digitalwallet.model;

import java.math.BigDecimal;

public class Wallet {

    private long id;
    private long customerId;
    private BigDecimal balance;
    private long createdAt;
    private long updatedAt;

    public Wallet(long customerId) {
        this.customerId = customerId;
        this.balance = BigDecimal.ZERO;
    }

    public Wallet(long id, long customerId, BigDecimal balance,
                  long createdAt, long updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.balance = balance;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Wallet{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", balance=" + balance +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}

package com.vision.bank.dto;

import java.math.BigDecimal;

public class TransferResponse {

    private String transferRef;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private String status;

    public TransferResponse() {
    }

    public TransferResponse(String transferRef, String fromAccount, String toAccount, BigDecimal amount, String status) {
        this.transferRef = transferRef;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.status = status;
    }

    public String getTransferRef() {
        return transferRef;
    }

    public void setTransferRef(String transferRef) {
        this.transferRef = transferRef;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(String fromAccount) {
        this.fromAccount = fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public void setToAccount(String toAccount) {
        this.toAccount = toAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

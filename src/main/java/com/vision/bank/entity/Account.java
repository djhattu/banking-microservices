package com.vision.bank.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="accounts")
public class Account {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String customerName;
	@Column(unique = true)
	private String accountNumber;
	private String accountType;
	private BigDecimal balance;
	private LocalDateTime createdAt;
	@Version
	private Long version;

	@PrePersist
	public void prePersist() {
		createdAt = LocalDateTime.now();
		if (balance == null)
			balance = BigDecimal.ZERO;
	}

	public Long getId() {
		return id;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String v) {
		customerName = v;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String v) {
		accountNumber = v;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String v) {
		accountType = v;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal v) {
		balance = v;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public Long getVersion() {
		return version;
	}

	public void setVersion(Long version) {
		this.version = version;
	}
}

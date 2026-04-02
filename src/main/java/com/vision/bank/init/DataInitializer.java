package com.vision.bank.init;

import com.vision.bank.entity.*;
import com.vision.bank.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
	private final AppUserRepository users;
	private final CustomerRepository customers;
	private final AccountRepository accounts;
	private final PasswordEncoder encoder;

	public DataInitializer(AppUserRepository users, CustomerRepository customers, AccountRepository accounts,
			PasswordEncoder encoder) {
		this.users = users;
		this.customers = customers;
		this.accounts = accounts;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		AppUser admin = users.findByUsername("admin").orElseGet(() -> {
			AppUser u = new AppUser();
			u.setUsername("admin");
			u.setPassword(encoder.encode("admin@123"));
			u.setEmail("admin@visionbank.local");
			u.setRole("ADMIN");
			u.setEnabled(true);
			u.setCreatedAt(LocalDateTime.now());
			return users.save(u);
		});
		AppUser davi = users.findByUsername("davi").orElseGet(() -> {
			AppUser u = new AppUser();
			u.setUsername("davi");
			u.setPassword(encoder.encode("vision@123"));
			u.setEmail("davi@visionbank.local");
			u.setRole("USER");
			u.setEnabled(true);
			u.setCreatedAt(LocalDateTime.now());
			return users.save(u);
		});
		Customer c1 = customers.findByCustomerCode("CUST1001").orElseGet(() -> {
			Customer c = new Customer();
			c.setCustomerCode("CUST1001");
			c.setFirstName("John");
			c.setLastName("Smith");
			c.setEmail("john.smith@test.com");
			c.setPhone("111-111-1111");
			c.setCity("Toronto");
			c.setProvince("ON");
			c.setCountry("Canada");
			c.setCreatedBy(admin);
			c.setCreatedAt(LocalDateTime.now());
			return customers.save(c);
		});
		Customer c2 = customers.findByCustomerCode("CUST1002").orElseGet(() -> {
			Customer c = new Customer();
			c.setCustomerCode("CUST1002");
			c.setFirstName("Mary");
			c.setLastName("Brown");
			c.setEmail("mary.brown@test.com");
			c.setPhone("222-222-2222");
			c.setCity("Milton");
			c.setProvince("ON");
			c.setCountry("Canada");
			c.setCreatedBy(davi);
			c.setCreatedAt(LocalDateTime.now());
			return customers.save(c);
		});
		accounts.findByAccountNumber("ACC10001").orElseGet(() -> {
			Account a = new Account();
			a.setCustomer(c1);
			a.setAccountNumber("ACC10001");
			a.setAccountType("SAVINGS");
			a.setCurrency("CAD");
			a.setBalance(new BigDecimal("5000.00"));
			a.setStatus("ACTIVE");
			a.setCreatedBy(admin);
			a.setCreatedAt(LocalDateTime.now());
			return accounts.save(a);
		});
		accounts.findByAccountNumber("ACC10002").orElseGet(() -> {
			Account a = new Account();
			a.setCustomer(c2);
			a.setAccountNumber("ACC10002");
			a.setAccountType("CHEQUING");
			a.setCurrency("CAD");
			a.setBalance(new BigDecimal("2500.00"));
			a.setStatus("ACTIVE");
			a.setCreatedBy(davi);
			a.setCreatedAt(LocalDateTime.now());
			return accounts.save(a);
		});
	}
}

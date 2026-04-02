package com.vision.bank.service;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;

@Service
public class MailService {
	
	private static final Logger logger = LoggerFactory.getLogger(MailService.class);
	private final JavaMailSender mailSender;
	@Value("${app.mail.from}")
	private String from;

	public MailService(JavaMailSender sender) {
		this.mailSender = sender;
	}

	public void sendTransferNotification(String to, String subject, String body) {
		SimpleMailMessage msg = new SimpleMailMessage();
		msg.setFrom(from);
		msg.setTo(to);
		msg.setSubject(subject);
		msg.setText(body);
		mailSender.send(msg);
	}
	
    @Retryable(
	        retryFor = { MailException.class, MessagingException.class, RuntimeException.class },
	        maxAttempts = 3,
	        backoff = @Backoff(delay = 2000, multiplier = 2.0)
	    )
	@Async
	public CompletableFuture<Void> sendHtmlTransferNotificationAsync(String to, String subject, String customerName,
			String accountNumber, String amount, String transferRef, String type) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

			helper.setFrom(from);
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText("""
					<html>
					  <body>
					    <h3>Vision Bank Notification</h3>
					    <p>Hello %s,</p>
					    <p>Your account %s has a <b>%s</b> of <b>%s</b>.</p>
					    <p>Transfer Reference: <b>%s</b></p>
					  </body>
					</html>
					""".formatted(customerName, accountNumber, type, amount, transferRef), true);
			
			logger.info("Sending email to={}, subject={}", to, subject);
			mailSender.send(message);
			logger.info("Email sent successfully to={}", to);
			
			return CompletableFuture.completedFuture(null);
		} catch (MessagingException | MailException e) {
			logger.error("Failed to send email to={}", to, e);
			throw new RuntimeException("Failed to send async email", e);
		}
	}
    
    @Recover
    public void recover(Exception ex, String to, String subject, String htmlBody) {
    	
    	logger.error("Email failed after retries for recipient: " + to + ", reason: " + ex.getMessage());
        System.err.println("Email failed after retries for recipient: " + to + ", reason: " + ex.getMessage());
    }
	
}

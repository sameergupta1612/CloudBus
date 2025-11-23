package com.nrifintech.training.backend.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.AbstractMap.SimpleEntry;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.nrifintech.training.backend.dto.EmailRequestDTO;
import com.nrifintech.training.backend.dto.NameDTO;
import com.nrifintech.training.backend.dto.TicketDTO;
import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.exception.EmailNotSentException;
import com.nrifintech.training.backend.exception.UserNotFoundException;
import com.nrifintech.training.backend.model.MailType;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {
	@Value("${mail.date-format}")
	private String DATE_TIME_FORMAT;
	@Value("${mail.bcc}")
	private String[] BCC;
	@Value("${mail.from.name}")
	private String MAIL_FROM_NAME;
	@Value("${mail.from}")
	private String MAIL_FROM_EMAIL;
	@Value("${qr.resource.path}")
	private String QR_RESOURCE_PATH;
	@Value("${mail.resource.template.path}")
	private String MAIL_RESOURCE_TEMPLATE_PATH;
	@Value("${mail.resource.template.ticket-booking-confirmation-cancellation}")
	private String MAIL_RESOURCE_TEMPLATE_TICKET_BOOKING_CONFIRMATION_CANCELLATION;
    private final ResourceLoader resourceLoader;
	private final JavaMailSender emailSender;
	private final TextToQRService textToQRService;

	@Async
	public void sendTicketViaMail(
			TicketDTO ticketDTO,
			UserDTO userDTO,
			MailType mailType
	) throws EmailNotSentException, IOException {
		System.out.println("Sending mail");
		System.out.println(ticketDTO);
		System.out.println(userDTO);
		System.out.println(mailType);
		final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		String to = userDTO.getEmail();
		String subject = "Ticket for booking on " + dateTimeFormatter.format(ticketDTO.getDate());
		String body = formatBookingAndCancellationMail(ticketDTO, userDTO.getName(), mailType);
		EmailRequestDTO emailRequestDTO = EmailRequestDTO.builder().to(to).bcc(BCC).subject(subject).body(body).build();
		List<String> filenames = new ArrayList<>();
		sendMailWithAttachmentsByFileName(filenames, emailRequestDTO, mailType);
	}

	@Async
	public void sendOtpEmail(String to, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset OTP");
        message.setText("Your OTP for password reset is: " + otp);
        emailSender.send(message);
    }

	public void sendMailWithAttachmentsByFileName(
			List<String> filenames,
			EmailRequestDTO emailRequestDTO,
			MailType mailType
	) throws EmailNotSentException {
		Entry<String, String> from = new SimpleEntry<>(MAIL_FROM_NAME, MAIL_FROM_EMAIL);
		MimeMessage mimeMessage = emailSender.createMimeMessage();
		try {
			MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
			mimeMessageHelper.setFrom(from.getValue(), from.getKey());
			mimeMessageHelper.setTo(emailRequestDTO.getTo());
			mimeMessageHelper.setBcc(emailRequestDTO.getBcc());
			mimeMessageHelper.setSubject(emailRequestDTO.getSubject());
			mimeMessageHelper.setText(emailRequestDTO.getBody(), true);
	        if(mailType == MailType.CONFIRMATION) {
	        	String pnr = "35c5df05-457b-454c-9852-1b0abdddb8df";
	        	String path = QR_RESOURCE_PATH + pnr + ".png";
	        	textToQRService.generateQRCode(pnr, path);
	        	filenames.add(path);
	        }
			for (String filename : filenames) {
				File file = new File(filename);
				if (!file.exists()) {
					throw new FileNotFoundException("File not found: " + filename);
				}
				mimeMessageHelper.addAttachment(file.getName(), file);
			}
			emailSender.send(mimeMessage);
		} catch (MessagingException | IOException e) {
			throw new EmailNotSentException();
		}
	}

	public String formatBookingAndCancellationMail(
			TicketDTO ticketDTO,
			NameDTO name,
			MailType mailType
	) throws IOException {
		final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);
		String filepath = MAIL_RESOURCE_TEMPLATE_PATH + "/" + MAIL_RESOURCE_TEMPLATE_TICKET_BOOKING_CONFIRMATION_CANCELLATION;
//		Resource resource = resourceLoader.getResource("classpath:/static" + filepath);
		Resource resource = resourceLoader.getResource(filepath);
		StringBuilder mail = new StringBuilder();
		try (InputStream inputStream = resource.getInputStream();
				BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
				String readvalue="";
				while ((readvalue = reader.readLine()) != null) {
					mail.append(readvalue);
				}
		}
		String datetime = dateTimeFormatter.format(LocalDateTime.now());
		String userName = name.getFirstName() + " " + name.getLastName();
		String srcNameFull = ticketDTO.getSource().getName();
		String destNameFull = ticketDTO.getDestination().getName();
		String pnr = ticketDTO.getPnr();
		String vehicleNumber = ticketDTO.getVehicle().getRegistrationNumber();
		String arrivalTime = dateTimeFormatter.format(ticketDTO.getDate());
		String seatCount = Integer.toString(ticketDTO.getSeatCount());
		String fare = Double.toString(ticketDTO.getFare());
		mail = new StringBuilder(mail.toString().replaceAll("__EMAIL__", this.MAIL_FROM_EMAIL));
		if (mailType == MailType.CONFIRMATION) {
            String bookingConfirmationMessage = "Your booking has been confirmed.";
            mail = new StringBuilder(mail.toString().replace("__BOOKING_CONFIRM_MESSAGE__", bookingConfirmationMessage));
			mail = new StringBuilder(mail.toString().replace("__BOOKING_CANCEL_MESSAGE__", ""));
		} else if (mailType == MailType.CANCELLATION) {
			mail = new StringBuilder(mail.toString().replace("__BOOKING_CONFIRM_MESSAGE__", ""));
            String bookingCancellationMessage = "Your booking has been cancelled.";
            mail = new StringBuilder(mail.toString().replace("__BOOKING_CANCEL_MESSAGE__", bookingCancellationMessage));
		}
		mail = new StringBuilder(mail.toString().replace("__SRC_NAME__", srcNameFull.trim().split("\\s+")[0]));
		mail = new StringBuilder(mail.toString().replace("__DEST_NAME__", destNameFull.trim().split("\\s+")[0]));
		mail = new StringBuilder(mail.toString().replace("__USERNAME__", userName));
		mail = new StringBuilder(mail.toString().replaceAll("__DATETIME__", datetime));
		mail = new StringBuilder(mail.toString().replace("__PNR__", pnr));
		mail = new StringBuilder(mail.toString().replace("__VEHICLE_NUMBER__", vehicleNumber));
		mail = new StringBuilder(mail.toString().replace("__ARRIVAL_TIME__", arrivalTime));
		mail = new StringBuilder(mail.toString().replace("__SEAT_COUNT__", seatCount));
		mail = new StringBuilder(mail.toString().replace("__SRC_NAME_FULL__", srcNameFull));
		mail = new StringBuilder(mail.toString().replace("__DEST_NAME_FULL__", destNameFull));
		mail = new StringBuilder(mail.toString().replace("__FARE__", fare));

		return mail.toString();
	}
}
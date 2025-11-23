package com.nrifintech.training.backend.dto;

import java.util.Map.Entry;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class EmailRequestDTO {
	private Entry<String, String> from; 
	private String to;
	private String[] bcc;
	private String subject;
	private String body;
}

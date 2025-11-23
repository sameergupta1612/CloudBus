package com.nrifintech.training.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nrifintech.training.backend.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private NameDTO name;
    private String email;
    private Role role;
    private String profileURL;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern ="yyyy-MM-dd'T'HH:mm:ss.SSSZZ", locale = "en_IN", timezone = "Asia/Kolkata")
    private Instant createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern ="yyyy-MM-dd'T'HH:mm:ss.SSSZZ", without = JsonFormat.Feature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS, locale = "en_IN", timezone = "Asia/Kolkata")
    private Instant updatedAt;
}
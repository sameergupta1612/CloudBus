package com.nrifintech.training.backend.dto;

import com.nrifintech.training.backend.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignInRequestDTO {
    private String email;
    private String password;
}


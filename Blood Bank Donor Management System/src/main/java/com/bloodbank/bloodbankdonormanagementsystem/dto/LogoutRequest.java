package com.bloodbank.bloodbankdonormanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(@NotBlank String refreshToken) {}
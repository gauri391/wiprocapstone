package com.campus.registration.dto;

import jakarta.validation.constraints.NotNull;

public record RegistrationRequest(@NotNull(message = "workshopId is required") Long workshopId) {
}

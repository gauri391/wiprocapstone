package com.campus.registration.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** The part of a workshop this service needs, as returned by the Workshop Service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WorkshopDto(Long id, String title, String category, String description,
                          String duration, String trainer, BigDecimal fee, Integer seats) {
}

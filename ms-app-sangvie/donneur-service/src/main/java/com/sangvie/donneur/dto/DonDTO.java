package com.sangvie.donneur.dto;

import java.time.LocalDate;

/** Don affiché : date et nom du centre. */
public record DonDTO(Integer id, LocalDate dateDon, String centre) {
}

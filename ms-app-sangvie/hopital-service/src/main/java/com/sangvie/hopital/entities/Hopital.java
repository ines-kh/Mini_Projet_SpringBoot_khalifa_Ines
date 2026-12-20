package com.sangvie.hopital.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Hopital {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank
    private String nom;
    @NotBlank
    private String ville;
    private String telephone;
    /** Email du compte Keycloak de l'hôpital. */
    @NotBlank @Email
    private String email;
}

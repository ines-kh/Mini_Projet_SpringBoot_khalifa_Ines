package com.sangvie.notification.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Trace de chaque alerte envoyée à un donneur. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String destinataire;
    private Integer demandeId;
    private String sujet;
    private String message;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", shape = JsonFormat.Shape.STRING)
    private LocalDateTime dateEnvoi;
    private boolean envoyee;
}

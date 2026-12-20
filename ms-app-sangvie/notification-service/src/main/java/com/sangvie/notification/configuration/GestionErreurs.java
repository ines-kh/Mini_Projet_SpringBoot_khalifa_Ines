package com.sangvie.notification.configuration;

import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/** Traduit les erreurs métier en codes HTTP clairs. */
@RestControllerAdvice
public class GestionErreurs {

    /** Élément absent : 404. */
    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail introuvable(NoSuchElementException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** Règle métier non respectée : 409. */
    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail conflit(IllegalStateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Contrainte de la base violée (doublon ou donnée utilisée) : 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail doublon(DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Cette donnée existe déjà ou est encore utilisée");
    }

    /** Champs non valides : 400 avec la liste des champs. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalide(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    /** Appel Feign en échec : 503. */
    @ExceptionHandler(FeignException.class)
    ProblemDetail serviceIndisponible(FeignException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Un autre service ne répond pas");
    }
}

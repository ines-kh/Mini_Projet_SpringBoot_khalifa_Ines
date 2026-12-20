package com.sangvie.hopital.services;

import com.sangvie.hopital.entities.Hopital;

import java.util.List;

/** Opérations métier sur les hôpitaux. */
public interface IServiceHopital {
    List<Hopital> getAll();
    Hopital getById(int id);
    Hopital getByEmail(String email);
    Hopital ajouter(Hopital hopital);
}

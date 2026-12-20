package com.sangvie.centre.services;

import com.sangvie.centre.entities.CentreCollecte;

import java.util.List;

/** Opérations métier sur les centres de collecte. */
public interface IServiceCentre {
    List<CentreCollecte> getAll();
    CentreCollecte getById(int id);
    CentreCollecte ajouter(CentreCollecte centre);
}

package com.sangvie.donneur.services;

import com.sangvie.donneur.dto.CampagneDTO;
import com.sangvie.donneur.dto.ContactDTO;
import com.sangvie.donneur.entities.Campagne;

import java.util.List;

/** Opérations métier sur les campagnes. */
public interface IServiceCampagne {
    List<CampagneDTO> getAll(String email);
    Campagne getById(int id);
    Campagne ajouter(Campagne campagne);
    List<ContactDTO> participants(int id);
    boolean inscrire(String email, int id);
    boolean desinscrire(String email, int id);
    boolean aUnProfil(String email);
}

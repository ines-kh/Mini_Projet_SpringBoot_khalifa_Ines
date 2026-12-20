package com.sangvie.donneur.services;

import com.sangvie.donneur.model.Centre;

import com.sangvie.donneur.entities.GroupeSanguin;
import com.sangvie.donneur.dto.ContactDTO;
import com.sangvie.donneur.dto.DonDTO;
import com.sangvie.donneur.dto.DonneurDTO;
import org.springframework.data.domain.Page;

import java.util.List;

/** Opérations métier sur les donneurs et les dons. */
public interface IServiceDonneur {
    Page<DonneurDTO> allDonneurs(int page, int size);
    DonneurDTO getById(int id);
    DonneurDTO ajouter(DonneurDTO dto);
    DonneurDTO modifier(int id, DonneurDTO dto);
    DonneurDTO ajouterCentre(int donneurId, int centreId);
    DonneurDTO monProfil(String email);
    DonneurDTO enregistrerMonProfil(String email, DonneurDTO dto);
    List<DonDTO> mesDons(String email);
    List<ContactDTO> donneursCompatibles(GroupeSanguin receveur);
    Centre getCentre(int id);
    DonDTO enregistrerDon(int donneurId, int centreId);
}

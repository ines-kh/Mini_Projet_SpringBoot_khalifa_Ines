package com.sangvie.donneur.services;

import com.sangvie.donneur.dto.CampagneDTO;
import com.sangvie.donneur.dto.ContactDTO;
import com.sangvie.donneur.entities.Campagne;
import com.sangvie.donneur.entities.Donneur;
import com.sangvie.donneur.repository.CampagneRepository;
import com.sangvie.donneur.repository.DonneurRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Inscriptions aux campagnes (relation plusieurs à plusieurs). */
@Service
@AllArgsConstructor
@Transactional
public class ServiceCampagne implements IServiceCampagne {

    private final CampagneRepository campagnes;
    private final DonneurRepository donneurs;

    /** Ajoute à chaque campagne son nombre d'inscrits. */
    @Transactional(readOnly = true)
    public List<CampagneDTO> getAll(String email) {
        Donneur moi = donneurs.findByEmail(email).orElse(null);
        return campagnes.findAllByOrderByDateCampagneAsc().stream()
                .map(c -> new CampagneDTO(c.getId(), c.getTitre(), c.getLieu(), c.getDateCampagne(),
                        donneurs.countByCampagnesId(c.getId()),
                        moi != null && moi.getCampagnes().stream().anyMatch(x -> x.getId().equals(c.getId()))))
                .toList();
    }

    @Transactional(readOnly = true)
    public Campagne getById(int id) {
        return campagnes.findById(id).orElse(null);
    }

    public Campagne ajouter(Campagne campagne) {
        campagne.setId(null);
        return campagnes.save(campagne);
    }

    /** Coordonnées des inscrits. */
    @Transactional(readOnly = true)
    public List<ContactDTO> participants(int id) {
        return donneurs.findByCampagnesIdOrderByNom(id).stream()
                .map(d -> new ContactDTO(d.getId(), d.getPrenom(), d.getNom(), d.getEmail()))
                .toList();
    }

    /** Vrai si le compte a déjà un profil donneur. */
    @Transactional(readOnly = true)
    public boolean aUnProfil(String email) {
        return donneurs.findByEmail(email).isPresent();
    }

    /** Retourne false si le donneur est déjà inscrit. */
    public boolean inscrire(String email, int id) {
        return donneurs.findByEmail(email).orElseThrow()
                .getCampagnes().add(campagnes.findById(id).orElseThrow());
    }

    /** Retourne false si le donneur n'était pas inscrit. */
    public boolean desinscrire(String email, int id) {
        return donneurs.findByEmail(email).orElseThrow()
                .getCampagnes().removeIf(c -> c.getId() == id);
    }
}

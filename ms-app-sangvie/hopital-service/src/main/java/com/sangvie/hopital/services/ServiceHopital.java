package com.sangvie.hopital.services;

import com.sangvie.hopital.entities.Hopital;
import com.sangvie.hopital.repository.HopitalRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Implémentation des opérations sur les hôpitaux. */
@Service
@AllArgsConstructor
public class ServiceHopital implements IServiceHopital {

    private final HopitalRepository repository;

    public List<Hopital> getAll() {
        return repository.findAll();
    }

    public Hopital getById(int id) {
        return repository.findById(id).orElse(null);
    }

    /** Retourne null si aucun hôpital n'a cet email. */
    public Hopital getByEmail(String email) {
        return repository.findByEmail(email).orElse(null);
    }

    /** L'email est stocké en minuscules pour la recherche. */
    public Hopital ajouter(Hopital hopital) {
        hopital.setId(null);
        hopital.setEmail(hopital.getEmail().toLowerCase());
        return repository.save(hopital);
    }
}

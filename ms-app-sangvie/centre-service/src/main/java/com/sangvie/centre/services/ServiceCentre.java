package com.sangvie.centre.services;

import com.sangvie.centre.entities.CentreCollecte;
import com.sangvie.centre.repository.CentreCollecteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Implémentation des opérations sur les centres. */
@Service
@AllArgsConstructor
public class ServiceCentre implements IServiceCentre {

    private final CentreCollecteRepository repository;

    public List<CentreCollecte> getAll() {
        return repository.findAll();
    }

    /** Retourne null si le centre n'existe pas. */
    public CentreCollecte getById(int id) {
        return repository.findById(id).orElse(null);
    }

    /** L'id est toujours généré par la base. */
    public CentreCollecte ajouter(CentreCollecte centre) {
        centre.setId(null);
        return repository.save(centre);
    }
}

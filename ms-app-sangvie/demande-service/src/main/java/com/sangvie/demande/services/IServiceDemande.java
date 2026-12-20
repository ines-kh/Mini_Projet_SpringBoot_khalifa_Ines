package com.sangvie.demande.services;

import com.sangvie.demande.entities.DemandeSang;
import com.sangvie.demande.model.NouvelleDemande;
import org.springframework.data.domain.Page;

import java.util.List;

/** Opérations métier sur les demandes de sang. */
public interface IServiceDemande {
    Page<DemandeSang> allDemandes(int page, int size);
    List<DemandeSang> mesDemandes();
    DemandeSang getById(int id);
    DemandeSang creer(NouvelleDemande demande);
    DemandeSang relancer(int id);
    DemandeSang annuler(int id);
}

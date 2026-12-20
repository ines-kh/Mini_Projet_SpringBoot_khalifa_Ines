package com.sangvie.stock.services;

import com.sangvie.stock.entities.GroupeSanguin;
import com.sangvie.stock.dto.Disponibilite;
import com.sangvie.stock.dto.NouvellePoche;
import com.sangvie.stock.dto.Reservation;
import com.sangvie.stock.entities.PocheSang;
import org.springframework.data.domain.Page;

/** Opérations métier sur le stock. */
public interface IServiceStock {
    Page<PocheSang> allPoches(int page, int size);
    PocheSang ajouter(NouvellePoche poche);
    PocheSang getById(int id);
    PocheSang utiliser(int id);
    Disponibilite disponibilite(GroupeSanguin receveur);
    Disponibilite reserver(Reservation reservation, String hopital);
    void liberer(int demandeId, String hopital);
}

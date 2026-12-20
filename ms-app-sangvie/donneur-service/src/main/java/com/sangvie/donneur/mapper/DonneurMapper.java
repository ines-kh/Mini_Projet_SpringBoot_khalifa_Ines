package com.sangvie.donneur.mapper;

import com.sangvie.donneur.dto.DonneurDTO;
import com.sangvie.donneur.clients.CentreRestClient;
import com.sangvie.donneur.entities.Donneur;
import org.springframework.stereotype.Component;

import feign.FeignException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Conversion entre l'entité Donneur et son DTO (pattern DTO). */
@Component
public class DonneurMapper {

    private final CentreRestClient centres;

    public DonneurMapper(CentreRestClient centres) {
        this.centres = centres;
    }

    /** Nom du centre ; si centre-service est arrêté, on affiche son numéro. */
    public String nomCentre(Integer id) {
        try {
            return centres.getById(id).nom();
        } catch (FeignException e) {
            return "Centre n° " + id;
        }
    }

    /** Convertit un seul donneur. */
    public DonneurDTO toDTO(Donneur d) {
        return toDTO(d, new HashMap<>());
    }

    /** Le cache évite de redemander le même centre pour chaque donneur d'une liste. */
    public DonneurDTO toDTO(Donneur d, Map<Integer, String> cache) {
        return new DonneurDTO(d.getId(), d.getNom(), d.getPrenom(), d.getEmail(), d.getTelephone(), d.getVille(),
                d.getGroupeSanguin(), d.getDateDernierDon(),
                d.getCentreIds().stream().map(id -> cache.computeIfAbsent(id, this::nomCentre)).toList());
    }

    /** Nouvelle entité à partir des données reçues ; l'email est mis en minuscules. */
    public Donneur toEntity(DonneurDTO dto) {
        Donneur d = new Donneur();
        d.setEmail(dto.getEmail() == null ? null : dto.getEmail().toLowerCase());
        copier(dto, d);
        return d;
    }

    /** Convertit une liste de donneurs. */
    public List<DonneurDTO> toDTOList(List<Donneur> donneurs) {
        return donneurs.stream().map(this::toDTO).toList();
    }

    /** Recopie les champs modifiables. L'email, l'id et la date du dernier don ne viennent jamais du client. */
    public void copier(DonneurDTO dto, Donneur d) {
        d.setNom(dto.getNom());
        d.setPrenom(dto.getPrenom());
        d.setTelephone(dto.getTelephone());
        d.setVille(dto.getVille());
        d.setGroupeSanguin(dto.getGroupeSanguin());
    }
}

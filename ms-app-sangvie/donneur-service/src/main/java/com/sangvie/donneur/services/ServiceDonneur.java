package com.sangvie.donneur.services;

import com.sangvie.donneur.clients.CentreRestClient;
import com.sangvie.donneur.model.Centre;
import feign.FeignException;
import java.util.HashMap;
import java.util.Map;
import com.sangvie.donneur.entities.GroupeSanguin;
import com.sangvie.donneur.clients.StockRestClient;
import com.sangvie.donneur.dto.ContactDTO;
import com.sangvie.donneur.dto.DonDTO;
import com.sangvie.donneur.dto.DonneurDTO;
import com.sangvie.donneur.entities.Don;
import com.sangvie.donneur.entities.Donneur;
import com.sangvie.donneur.mapper.DonneurMapper;
import com.sangvie.donneur.model.NouvellePoche;
import com.sangvie.donneur.repository.DonRepository;
import com.sangvie.donneur.repository.DonneurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Logique des donneurs : profil, dons et délai entre deux dons. */
@Service
@Transactional
public class ServiceDonneur implements IServiceDonneur {

    private final DonneurRepository donneurs;
    private final DonRepository dons;
    private final CentreRestClient centres;
    private final DonneurMapper mapper;
    private final StockRestClient stock;
    private final int delaiJours;

    /** Le délai entre deux dons vient de la configuration (90 jours par défaut). */
    public ServiceDonneur(DonneurRepository donneurs, DonRepository dons, CentreRestClient centres,
                          DonneurMapper mapper, StockRestClient stock,
                          @Value("${sangvie.don.delai-jours:90}") int delaiJours) {
        this.donneurs = donneurs;
        this.dons = dons;
        this.centres = centres;
        this.mapper = mapper;
        this.stock = stock;
        this.delaiJours = delaiJours;
    }

    @Transactional(readOnly = true)
    public Page<DonneurDTO> allDonneurs(int page, int size) {
        Map<Integer, String> cache = new HashMap<>();
        return donneurs.findAll(PageRequest.of(page, size, Sort.by("id"))).map(d -> mapper.toDTO(d, cache));
    }

    @Transactional(readOnly = true)
    public DonneurDTO getById(int id) {
        return donneurs.findWithCentresById(id).map(mapper::toDTO).orElse(null);
    }

    /** Retourne null si l'email est déjà utilisé. */
    public DonneurDTO ajouter(DonneurDTO dto) {
        if (donneurs.findByEmail(dto.getEmail().toLowerCase()).isPresent()) {
            return null;
        }
        return mapper.toDTO(donneurs.save(mapper.toEntity(dto)));
    }

    /** Retourne null si le donneur n'existe pas. */
    public DonneurDTO modifier(int id, DonneurDTO dto) {
        var donneur = donneurs.findWithCentresById(id).orElse(null);
        if (donneur == null) {
            return null;
        }
        mapper.copier(dto, donneur);
        return mapper.toDTO(donneur);
    }

    public DonneurDTO ajouterCentre(int donneurId, int centreId) {
        var donneur = donneurs.findWithCentresById(donneurId).orElseThrow();
        donneur.getCentreIds().add(centreId);
        return mapper.toDTO(donneur);
    }

    @Transactional(readOnly = true)
    public DonneurDTO monProfil(String email) {
        return donneurs.findByEmail(email).map(mapper::toDTO).orElse(null);
    }

    /** Le profil est créé au premier enregistrement. */
    public DonneurDTO enregistrerMonProfil(String email, DonneurDTO dto) {
        Donneur donneur = donneurs.findByEmail(email).orElseGet(() -> {
            Donneur nouveau = new Donneur();
            nouveau.setEmail(email);
            return nouveau;
        });
        mapper.copier(dto, donneur);
        return mapper.toDTO(donneurs.save(donneur));
    }

    @Transactional(readOnly = true)
    public List<DonDTO> mesDons(String email) {
        return dons.findByDonneurEmailOrderByDateDonDesc(email).stream().map(this::toDTO).toList();
    }

    /** Seuls les donneurs compatibles qui peuvent redonner sont retenus. */
    @Transactional(readOnly = true)
    public List<ContactDTO> donneursCompatibles(GroupeSanguin receveur) {
        return donneurs.findByGroupeSanguinIn(receveur.donneursCompatibles()).stream()
                .filter(this::peutDonner)
                .map(d -> new ContactDTO(d.getId(), d.getPrenom(), d.getNom(), d.getEmail()))
                .toList();
    }

    /** Retourne null si le dernier don est trop récent. Si stock-service échoue, le don est annulé (rollback). */
    public DonDTO enregistrerDon(int donneurId, int centreId) {
        Donneur donneur = donneurs.findById(donneurId).orElseThrow();
        if (!peutDonner(donneur)) {
            return null;
        }
        LocalDate aujourdhui = LocalDate.now();
        Don don = dons.save(new Don(null, aujourdhui, donneur, centreId));
        donneur.setDateDernierDon(aujourdhui);
        stock.ajouterPoche(new NouvellePoche(donneur.getGroupeSanguin(), aujourdhui, donneur.getId()));
        return toDTO(don);
    }

    /** Retourne null si le centre n'existe pas. */
    @Transactional(readOnly = true)
    public Centre getCentre(int id) {
        try {
            return centres.getById(id);
        } catch (FeignException.NotFound e) {
            return null;
        }
    }

    /** Vrai si le délai depuis le dernier don est écoulé. */
    private boolean peutDonner(Donneur d) {
        return d.getDateDernierDon() == null || !d.getDateDernierDon().plusDays(delaiJours).isAfter(LocalDate.now());
    }

    private DonDTO toDTO(Don don) {
        return new DonDTO(don.getId(), don.getDateDon(), don.getCentreId() == null ? null : mapper.nomCentre(don.getCentreId()));
    }
}

package com.calma.workspace.service;

import com.calma.workspace.dto.TarifRequest;
import com.calma.workspace.dto.TarifResponse;
import com.calma.workspace.entity.Tarif;
import com.calma.workspace.entity.enums.ModeReservation;
import com.calma.workspace.entity.enums.TypeSalle;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.repository.TarifRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Tarifs par type de salle (US4.1) et calcul du prix d'une réservation.
 * Le prix est calculé à la réservation puis figé : une modification ultérieure
 * du tarif ne change pas le montant des réservations existantes.
 */
@Service
@RequiredArgsConstructor
public class TarificationService {

    private final TarifRepository tarifRepository;

    @Transactional(readOnly = true)
    public List<TarifResponse> lister() {
        return Arrays.stream(TypeSalle.values())
                .map(this::tarif)
                .map(TarifResponse::from)
                .toList();
    }

    @Transactional
    public TarifResponse modifier(TypeSalle type, TarifRequest req) {
        if (req.tarifJournalier().compareTo(req.tarifHoraire()) < 0) {
            throw new RegleMetierException("Le tarif journalier ne peut pas être inférieur au tarif horaire");
        }
        Tarif tarif = tarifRepository.findByTypeSalle(type)
                .orElseGet(() -> new Tarif(type, req.tarifHoraire(), req.tarifJournalier()));
        tarif.setTarifHoraire(req.tarifHoraire());
        tarif.setTarifJournalier(req.tarifJournalier());
        return TarifResponse.from(tarifRepository.save(tarif));
    }

    /**
     * Prix d'une réservation :
     * à l'heure = tarif horaire × durée (une demi-heure compte pour 0,5 h) ;
     * à la journée = tarif journalier.
     */
    @Transactional(readOnly = true)
    public BigDecimal calculerPrix(TypeSalle type, ModeReservation mode, LocalDateTime debut, LocalDateTime fin) {
        return prix(tarif(type), mode, Duration.between(debut, fin));
    }

    /** Calcul pur, sans base de données (testé unitairement). */
    static BigDecimal prix(Tarif tarif, ModeReservation mode, Duration duree) {
        if (mode == ModeReservation.JOURNEE) {
            return tarif.getTarifJournalier().setScale(3, RoundingMode.HALF_UP);
        }
        BigDecimal heures = BigDecimal.valueOf(duree.toMinutes()).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
        return tarif.getTarifHoraire().multiply(heures).setScale(3, RoundingMode.HALF_UP);
    }

    private Tarif tarif(TypeSalle type) {
        return tarifRepository.findByTypeSalle(type)
                .orElseThrow(() -> new RegleMetierException("Aucun tarif n'est défini pour le type " + type));
    }
}

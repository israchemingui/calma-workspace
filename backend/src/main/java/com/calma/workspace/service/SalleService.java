package com.calma.workspace.service;

import com.calma.workspace.dto.SalleRequest;
import com.calma.workspace.dto.SalleResponse;
import com.calma.workspace.entity.Equipement;
import com.calma.workspace.entity.Notification;
import com.calma.workspace.entity.Reservation;
import com.calma.workspace.entity.Salle;
import com.calma.workspace.entity.enums.StatutReservation;
import com.calma.workspace.entity.enums.TypeSalle;
import com.calma.workspace.exception.ConflitException;
import com.calma.workspace.exception.RegleMetierException;
import com.calma.workspace.exception.RessourceIntrouvableException;
import com.calma.workspace.repository.EquipementRepository;
import com.calma.workspace.repository.NotificationRepository;
import com.calma.workspace.repository.ReservationRepository;
import com.calma.workspace.repository.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Consultation (US2.1) et administration des salles par le gérant (US2.2, US2.3). */
@Service
@RequiredArgsConstructor
public class SalleService {

    private final SalleRepository salleRepository;
    private final EquipementRepository equipementRepository;
    private final NotificationRepository notificationRepository;
    private final ReservationRepository reservationRepository;
    private final ReglesReservation regles;

    /**
     * @param inclureInactives true uniquement pour le gérant ; les clients ne voient que les salles actives
     */
    @Transactional(readOnly = true)
    public List<SalleResponse> lister(boolean inclureInactives, TypeSalle type, Integer capaciteMin, Long equipementId) {
        return salleRepository.findAllByOrderByNomAsc().stream()
                .filter(s -> inclureInactives || s.isActive())
                .filter(s -> type == null || s.getType() == type)
                .filter(s -> capaciteMin == null || s.getCapacite() >= capaciteMin)
                .filter(s -> equipementId == null
                        || s.getEquipements().stream().anyMatch(e -> e.getId().equals(equipementId)))
                .map(SalleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalleResponse trouver(Long id, boolean inclureInactives) {
        Salle salle = trouverSalle(id);
        if (!salle.isActive() && !inclureInactives) {
            throw introuvable(id);
        }
        return SalleResponse.from(salle);
    }

    @Transactional
    public SalleResponse creer(SalleRequest req) {
        String nom = req.nom().trim();
        if (salleRepository.existsByNomIgnoreCase(nom)) {
            throw new ConflitException("Une salle nommée « %s » existe déjà".formatted(nom));
        }
        verifierCapacite(req.type(), req.capacite());
        Salle salle = new Salle(nom, req.description(), req.type(), req.capacite());
        salle.setEquipements(resoudreEquipements(req.equipementIds()));
        return SalleResponse.from(salleRepository.save(salle));
    }

    @Transactional
    public SalleResponse modifier(Long id, SalleRequest req) {
        Salle salle = trouverSalle(id);
        String nom = req.nom().trim();
        if (salleRepository.existsByNomIgnoreCaseAndIdNot(nom, id)) {
            throw new ConflitException("Une salle nommée « %s » existe déjà".formatted(nom));
        }
        verifierCapacite(req.type(), req.capacite());
        verifierCompatibiliteReservationsAVenir(salle, req.type(), req.capacite());

        salle.setNom(nom);
        salle.setDescription(req.description());
        salle.setType(req.type());
        salle.setCapacite(req.capacite());
        salle.setEquipements(resoudreEquipements(req.equipementIds()));

        reservationsAVenir(salle).stream()
                .map(r -> r.getClient().getEmail())
                .distinct()
                .forEach(email -> notificationRepository.save(new Notification(
                        email,
                        "La salle « %s » que vous avez réservée a été modifiée par le gérant."
                                .formatted(salle.getNom()))));

        return SalleResponse.from(salle);
    }

    @Transactional
    public SalleResponse modifierStatut(Long id, boolean active) {
        Salle salle = trouverSalle(id);
        if (!active) {
            int aVenir = reservationsAVenir(salle).size();
            if (aVenir > 0) {
                throw new ConflitException(
                        "Impossible de désactiver la salle : %d réservation(s) à venir".formatted(aVenir));
            }
        }
        salle.setActive(active);
        return SalleResponse.from(salle);
    }

    /** Suppression définitive, seulement si la salle n'a jamais été réservée ; sinon il faut la désactiver. */
    @Transactional
    public void supprimer(Long id) {
        Salle salle = trouverSalle(id);
        if (reservationRepository.existsBySalleId(id)) {
            throw new ConflitException(
                    "Cette salle a un historique de réservations : désactivez-la au lieu de la supprimer");
        }
        salleRepository.delete(salle);
    }

    Salle trouverSalle(Long id) {
        return salleRepository.findById(id).orElseThrow(() -> introuvable(id));
    }

    private static RessourceIntrouvableException introuvable(Long id) {
        return new RessourceIntrouvableException("Salle introuvable : " + id);
    }

    private static void verifierCapacite(TypeSalle type, int capacite) {
        if (capacite < type.getCapaciteMin() || capacite > type.getCapaciteMax()) {
            throw new RegleMetierException("Une salle de type %s doit avoir une capacité entre %d et %d"
                    .formatted(type, type.getCapaciteMin(), type.getCapaciteMax()));
        }
    }

    /** Une modification ne doit pas rendre invalides les réservations déjà confirmées. */
    private void verifierCompatibiliteReservationsAVenir(Salle salle, TypeSalle nouveauType, int nouvelleCapacite) {
        for (Reservation r : reservationsAVenir(salle)) {
            if (r.getNombrePersonnes() > nouvelleCapacite) {
                throw new ConflitException("Une réservation à venir compte %d personnes : capacité insuffisante"
                        .formatted(r.getNombrePersonnes()));
            }
            if (!nouveauType.accepte(r.getNature())) {
                throw new ConflitException("Une réservation à venir de nature %s n'est pas compatible avec le type %s"
                        .formatted(r.getNature(), nouveauType));
            }
        }
    }

    private List<Reservation> reservationsAVenir(Salle salle) {
        return reservationRepository.findBySalleIdAndStatutAndFinAfter(
                salle.getId(), StatutReservation.CONFIRMEE, regles.maintenant());
    }

    private Set<Equipement> resoudreEquipements(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Equipement> trouves = equipementRepository.findAllById(ids);
        if (trouves.size() != ids.size()) {
            throw new RegleMetierException("Un ou plusieurs équipements sont introuvables");
        }
        return new HashSet<>(trouves);
    }
}

package com.calma.workspace.entity;

import com.calma.workspace.entity.enums.Role;
import com.calma.workspace.entity.enums.TypeProfil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class UtilisateurMappingTest {

    @Autowired
    EntityManager em;

    @Test
    void persisteClientEtPersonnel() {
        Personnel gerant = new Personnel("Ben Ali", "Sami", "Gerant@Calma.tn", "hash", Role.GERANT, null);
        em.persist(gerant);
        Personnel agent = new Personnel("Trabelsi", "Ines", "agent@calma.tn", "hash", Role.AGENT_PAIEMENT, gerant);
        em.persist(agent);
        Client client = new Client("Mejri", "Yassine", "client@mail.tn", "hash",
                TypeProfil.ELEVE_SECONDAIRE, LocalDate.now().minusYears(16));
        em.persist(client);
        em.flush();
        em.clear();

        Utilisateur u = em.find(Utilisateur.class, client.getId());
        assertThat(u).isInstanceOf(Client.class);
        assertThat(((Client) u).isMineur()).isTrue();
        assertThat(u.getDateCreation()).isNotNull();

        Personnel a = em.find(Personnel.class, agent.getId());
        assertThat(a.getCreePar().getId()).isEqualTo(gerant.getId());
        assertThat(em.find(Personnel.class, gerant.getId()).getEmail()).isEqualTo("gerant@calma.tn");
    }

    @Test
    void refuseRolesIncoherents() {
        assertThatThrownBy(() -> new Personnel("a", "b", "c@d.tn", "h", Role.CLIENT, null))
                .isInstanceOf(IllegalArgumentException.class);
        Client c = new Client("a", "b", "x@y.tn", "h", TypeProfil.ETUDIANT, null);
        assertThatThrownBy(() -> c.setRole(Role.GERANT)).isInstanceOf(IllegalArgumentException.class);
    }
}

package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Vérifie check() pour chaque service : entité nulle, entité valide,
 * puis chaque champ obligatoire manquant tour à tour.
 */
class ServiceCheckTests {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    private static <T> void verifierCheck(Predicate<T> check, Supplier<T> valide,
                                          List<Consumer<T>> champsManquants) {
        assertFalse(check.test(null), "une entité nulle doit être refusée");
        assertTrue(check.test(valide.get()), "une entité complète doit être acceptée");

        List<Executable> verifications = new ArrayList<>();
        for (int i = 0; i < champsManquants.size(); i++) {
            T entite = valide.get();
            champsManquants.get(i).accept(entite);
            String message = "le champ obligatoire n°" + (i + 1) + " manquant doit être refusé";
            verifications.add(() -> assertFalse(check.test(entite), message));
        }
        assertAll(verifications);
    }

    private static Agence agence() {
        return Agence.builder().nom("Agence ariana").adresse("1 Rue Hedi")
                .telephone("71585874").ville("Tunis").build();
    }

    private static List<Consumer<Agence>> champsAgence() {
        return List.of(a -> a.setNom(" "), a -> a.setAdresse(null),
                a -> a.setTelephone(null), a -> a.setVille(null));
    }

    @Test
    void checkAgence() {
        AgenceServiceImpl service = new AgenceServiceImpl(null, null, null);
        verifierCheck(a -> service.check(a, true), ServiceCheckTests::agence, champsAgence());
    }

    @Test
    void checkAgenceBasic() {
        BasicAgenceServiceImpl service = new BasicAgenceServiceImpl(null);
        verifierCheck(a -> service.check(a, true), ServiceCheckTests::agence, champsAgence());
    }

    @Test
    void checkVehicule() {
        VehiculeServiceImpl service = new VehiculeServiceImpl(null, null, null, null);
        verifierCheck(v -> service.check(v, true),
                () -> Vehicule.builder().immatriculation("785414TU").marque("Toyota").modele("Yaris")
                        .categorie(CategorieVehicule.CITADINE).statut(StatutVehicule.DISPONIBLE)
                        .tarifJournalier(new BigDecimal("100")).build(),
                List.of(v -> v.setImmatriculation(null), v -> v.setMarque(null), v -> v.setModele(null),
                        v -> v.setCategorie(null), v -> v.setTarifJournalier(null), v -> v.setStatut(null)));
    }

    @Test
    void checkClient() {
        ClientServiceImpl service = new ClientServiceImpl(null);
        verifierCheck(c -> service.check(c, true),
                () -> Client.builder().nom("Trabelsi").prenom("Amel").email("amel@example.com")
                        .telephone("71585874").numPermis("P123").build(),
                List.of(c -> c.setNom(null), c -> c.setPrenom(null), c -> c.setEmail(null),
                        c -> c.setTelephone(null), c -> c.setNumPermis(null)));
    }

    @Test
    void checkContrat() {
        ContratServiceImpl service = new ContratServiceImpl(null);
        verifierCheck(c -> service.check(c, true),
                () -> Contrat.builder().dateSignature(DATE).montantTotal(BigDecimal.TEN).valide(true).build(),
                List.of(c -> c.setDateSignature(null), c -> c.setMontantTotal(null), c -> c.setValide(null)));
    }

    @Test
    void checkEmploye() {
        EmployeServiceImpl service = new EmployeServiceImpl(null);
        verifierCheck(e -> service.check(e, true),
                () -> Employe.builder().nom("Trabelsi").prenom("Amel").role(RoleEmploye.CONSEILLER).build(),
                List.of(e -> e.setNom(null), e -> e.setPrenom(null), e -> e.setRole(null)));
    }

    @Test
    void checkEquipement() {
        EquipementServiceImpl service = new EquipementServiceImpl(null);
        verifierCheck(e -> service.check(e, true),
                () -> Equipement.builder().libelle("GPS").build(),
                List.of(e -> e.setLibelle(null)));
    }

    @Test
    void checkMaintenance() {
        MaintenanceServiceImpl service = new MaintenanceServiceImpl(null);
        verifierCheck(m -> service.check(m, true),
                () -> Maintenance.builder().dateDebut(DATE).description("Vidange").vehicule(new Vehicule()).build(),
                List.of(m -> m.setDateDebut(null), m -> m.setDescription(null), m -> m.setVehicule(null)));
    }

    @Test
    void checkReservation() {
        ReservationServiceImpl service = new ReservationServiceImpl(null);
        verifierCheck(r -> service.check(r, true),
                () -> Reservation.builder().dateDebut(DATE).dateFin(DATE.plusDays(3))
                        .statut(StatutReservation.EN_ATTENTE).vehicule(new Vehicule()).client(new Client()).build(),
                List.of(r -> r.setDateDebut(null), r -> r.setDateFin(null), r -> r.setStatut(null),
                        r -> r.setVehicule(null), r -> r.setClient(null)));
    }

    @Test
    void checkPaiement() {
        PaiementServiceImpl service = new PaiementServiceImpl(null);
        verifierCheck(p -> service.check(p, true), Paiement::new, List.of());
    }
}

package tn.esprit.autoloc.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoiceException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto;
import tn.esprit.autoloc.repository.dto.AgenceNbVehiculesDto;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTests {

    private static final long ID_AGENCE = 5L;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IVehiculeService vehiculeService;

    @Mock
    private IEmployeService employeService;

    private AgenceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AgenceServiceImpl(agenceRepository, vehiculeService, employeService);
    }

    private Agence agenceValide() {
        return Agence.builder()
                .nom("Agence ariana")
                .adresse("1 Rue Hedi")
                .telephone("71585874")
                .ville("Tunis")
                .build();
    }

    private Vehicule vehicule(String immatriculation, String tarif) {
        return Vehicule.builder()
                .immatriculation(immatriculation)
                .marque("Toyota")
                .modele("Yaris")
                .categorie(CategorieVehicule.CITADINE)
                .statut(StatutVehicule.DISPONIBLE)
                .tarifJournalier(new BigDecimal(tarif))
                .build();
    }

    @Test
    void createAvecAgenceValide() {
        Agence agence = agenceValide();
        when(agenceRepository.save(agence)).thenReturn(agence);

        assertSame(agence, service.create(agence));
        verify(agenceRepository).save(agence);
    }

    @Test
    void createAvecIdentifiantRefuse() {
        Agence agence = Agence.builder().idAgence(1L).nom("Agence ariana").build();

        assertThrows(IllegalArgumentException.class, () -> service.create(agence));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void createAvecVerificationEchouee() {
        Agence agence = Agence.builder().nom("Agence ariana").build();

        assertThrows(IllegalArgumentException.class, () -> service.create(agence));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void findByIdIntrouvableLeveResourceNotFound() {
        when(agenceRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(999L));
    }

    @Test
    void findNbEmployesParAgenceRetourneLesDonneesDuDepot() {
        List<AgenceNbEmployesDto> agences = List.of(
                new AgenceNbEmployesDto(1L, "Agence Ariana", 5, 3L),
                new AgenceNbEmployesDto(2L, "Agence Lac", 0, 0L));
        when(agenceRepository.agencesAvecStats()).thenReturn(agences);

        assertEquals(agences, service.findNbEmployesParAgence());
        verify(agenceRepository).agencesAvecStats();
    }

    @Test
    void controlerEffectifsChargeLesStatsDepuisLeDepot() {
        Logger logger = (Logger) LoggerFactory.getLogger(AgenceServiceImpl.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        when(agenceRepository.agencesAvecStats()).thenReturn(List.of(
                new AgenceNbEmployesDto(11L, "Agence ariana", 5, 0L),
                new AgenceNbEmployesDto(12L, "Agence Lac", 2, 2L)));

        try {
            assertDoesNotThrow(() -> service.controlerEffectifs());

            List<ILoggingEvent> warnings = appender.list.stream()
                    .filter(event -> event.getLevel() == Level.WARN)
                    .toList();
            assertEquals(1, warnings.size());
            assertEquals("Incohérence agence 11 (Agence ariana) : effectif = 5, employés réels = 0",
                    warnings.get(0).getFormattedMessage());
            assertTrue(appender.list.stream()
                    .anyMatch(event -> event.getLevel() == Level.INFO
                            && "Agence ariana : effectif déclaré 5, employés réels 0 => INCOHÉRENCE"
                            .equals(event.getFormattedMessage())));
            verify(agenceRepository).agencesAvecStats();
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Test
    void updateAvecAgenceValide() {
        Agence existante = agenceValide();
        existante.setIdAgence(ID_AGENCE);
        existante.setEffectif(3);
        Agence modifiee = Agence.builder()
                .nom("Agence Lac")
                .adresse("2 Rue du Lac")
                .telephone("71123456")
                .ville("Ariana")
                .effectif(5)
                .build();
        when(agenceRepository.findById(ID_AGENCE)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(existante)).thenReturn(existante);

        Agence updated = service.update(ID_AGENCE, modifiee);

        assertEquals("Agence Lac", existante.getNom());
        assertEquals("Ariana", existante.getVille());
        assertEquals(5, existante.getEffectif());
        assertSame(existante, updated);
    }

    @Test
    void deleteByIdAvecAgenceExistante() {
        when(agenceRepository.existsById(ID_AGENCE)).thenReturn(true);

        assertDoesNotThrow(() -> service.deleteById(ID_AGENCE));
        verify(agenceRepository).deleteById(ID_AGENCE);
    }

    @Test
    void simulerCalculeLeTotalDesVehicules() {
        Agence agence = Agence.builder()
                .idAgence(11L)
                .nom("Agence ariana")
                .adresse("1 Rue Hedi")
                .telephone("71585874")
                .ville("Tunis")
                .vehicules(Set.of(vehicule("785414TU", "100"), vehicule("785415TU", "80")))
                .build();
        when(vehiculeService.calculTarif(any(Vehicule.class), eq(3), eq(VehiculeOffre.STANDARD)))
                .thenReturn(300.0, 240.0);

        String rapport = service.simuler(agence, 3, VehiculeOffre.STANDARD);

        assertTrue(rapport.startsWith("Id : 11, Nom : Agence ariana, Tel : 71585874\n"));
        assertTrue(rapport.contains("Total tarif : 540.0"));
    }

    @Test
    void ajouterEmployesMetAJourAgenceEmployesEtEffectif() {
        Agence agence = agenceValide();
        agence.setIdAgence(ID_AGENCE);
        agence.setEmployes(new HashSet<>());
        Agence modifiee = Agence.builder()
                .nom("Agence Lac")
                .adresse("2 Rue du Lac")
                .telephone("71123456")
                .ville("Ariana")
                .build();
        Employe e1 = Employe.builder().nom("Ben Ali").prenom("Sami").role(RoleEmploye.CONSEILLER).build();
        Employe e2 = Employe.builder().nom("Trabelsi").prenom("Amel").role(RoleEmploye.CONSEILLER).build();

        when(agenceRepository.findById(ID_AGENCE)).thenReturn(Optional.of(agence));
        when(agenceRepository.save(agence)).thenReturn(agence);
        when(employeService.save(any(Employe.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        modifiee.setEmployes(Set.of(e1, e2));
        Agence result = service.ajouterEmployes(ID_AGENCE, modifiee);

        assertEquals(2, result.getEffectif());
        assertTrue(result.getEmployes().containsAll(List.of(e1, e2)));
        assertEquals("Agence Lac", result.getNom());
        assertEquals("Ariana", result.getVille());
        verify(employeService).save(e1);
        verify(employeService).save(e2);
        verify(agenceRepository, times(2)).save(agence);
    }

    @Test
    void ajouterEmployesSurAgenceIntrouvableLeveResourceNotFound() {
        when(agenceRepository.findById(999L)).thenReturn(Optional.empty());

        Agence agence = Agence.builder().build();
        assertThrows(ResourceNotFoundException.class, () -> service.ajouterEmployes(999L, agence));
        verify(employeService, never()).save(any());
    }

    @Test
    void findByNomAvecUnSeulResultat() {
        Agence agence = agenceValide();
        when(agenceRepository.findByNom("Agence ariana")).thenReturn(List.of(agence));

        assertSame(agence, service.findByNom("Agence ariana"));
    }

    @Test
    void findByNomIntrouvableLeveResourceNotFound() {
        when(agenceRepository.findByNom("Inconnue")).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> service.findByNom("Inconnue"));
    }

    @Test
    void findByNomNonUniqueLeveMultipleChoice() {
        when(agenceRepository.findByNom("Agence ariana"))
                .thenReturn(List.of(agenceValide(), agenceValide()));

        assertThrows(MultipleChoiceException.class, () -> service.findByNom("Agence ariana"));
    }

    @Test
    void findByAdresseDelegueAuDepot() {
        List<Agence> agences = List.of(agenceValide());
        when(agenceRepository.findByAdresseContainingIgnoreCase("hedi")).thenReturn(agences);

        assertEquals(agences, service.findByAdresse("hedi"));
    }

    @Test
    void findNbVehiculesParAgenceDelegueAuDepot() {
        List<AgenceNbVehiculesDto> stats = List.of(new AgenceNbVehiculesDto(1L, "Agence ariana", 4L));
        when(agenceRepository.compterVehiculesParAgence()).thenReturn(stats);

        assertEquals(stats, service.findNbVehiculesParAgence());
    }

    @Test
    void updateAvecVerificationEchouee() {
        when(agenceRepository.findById(5L)).thenReturn(Optional.of(agenceValide()));
        Agence invalide = Agence.builder().nom("Agence Lac").build();

        assertThrows(IllegalArgumentException.class, () -> service.update(5L, invalide));
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void hasVehiculesRetourneFaux() {
        assertFalse(service.hasVehicules(ID_AGENCE));
    }
}

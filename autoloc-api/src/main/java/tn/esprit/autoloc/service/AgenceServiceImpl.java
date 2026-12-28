package tn.esprit.autoloc.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoiceException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto;
import tn.esprit.autoloc.repository.dto.AgenceNbVehiculesDto;

import java.util.ArrayList;
import java.util.List;

@Service
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService, IAgenceSimulation, IAgenceEmployeService {

    private static final Logger log = LoggerFactory.getLogger(AgenceServiceImpl.class);

    private final IAgenceRepository agenceRepository;
    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository agenceRepository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(agenceRepository);
        this.agenceRepository = agenceRepository;
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }

    // Accès au dépôt spécifique des agences
    private IAgenceRepository getRepository() {
        return agenceRepository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence existing, Agence updated) {
        existing.setNom(updated.getNom());
        existing.setAdresse(updated.getAdresse());
        existing.setTelephone(updated.getTelephone());
        existing.setVille(updated.getVille());
        existing.setEffectif(updated.getEffectif());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        if (agence == null) {
            return false;
        }
        return Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getAdresse())
                && Utils.isNotEmpty(agence.getTelephone())
                && Utils.isNotEmpty(agence.getVille());
    }

    @Override
    public boolean hasVehicules(Long id) {
        return false;
    }

    // Chap 11 - Étape 4 : recherche par nom exact (introuvable -> 404, non unique -> 300)
    @Override
    public Agence findByNom(String nom) {
        var list = getRepository().findByNom(nom);

        if (list.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "le nom", nom);
        }
        if (list.size() > 1) {
            throw new MultipleChoiceException(getEntityName(), "le nom", nom);
        }
        return list.get(0);
    }

    // Chap 11 - Étape 6 : recherche par partie de l'adresse
    @Override
    public List<Agence> findByAdresse(String adresse) {
        return getRepository().findByAdresseContainingIgnoreCase(adresse);
    }

    // Chap 11 - Étape 15 : agences avec leur nombre de véhicules
    @Override
    public List<AgenceNbVehiculesDto> findNbVehiculesParAgence() {
        return getRepository().compterVehiculesParAgence();
    }

    @Override
    public List<AgenceNbEmployesDto> findNbEmployesParAgence() {
        return getRepository().agencesAvecStats();
    }

    @Override
    @ReportBehavior
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        IAgenceReporter rapport = AgenceReporterFactory.createReport(this);

        rapport.putHeader("Id : " + agence.getIdAgence()
                + ", Nom : " + agence.getNom()
                + ", Tel : " + agence.getTelephone() + "\n");

        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }

        rapport.putTarif("Total tarif : " + total);

        return rapport.getString();
    }

    @Override
    @Scheduled(fixedRate = 15000)
    public void controlerEffectifs() {
        log.info("=== Contrôle des effectifs des agences ===");
        agenceRepository.agencesAvecStats().forEach(stats -> {
            boolean incoherent = stats.effectif() != stats.nbEmployes();
            log.info("{} : effectif déclaré {}, employés réels {}{}",
                    stats.nom(), stats.effectif(), stats.nbEmployes(),
                    incoherent ? " => INCOHÉRENCE" : "");
            if (incoherent) {
                log.warn("Incohérence agence {} ({}) : effectif = {}, employés réels = {}",
                        stats.idAgence(), stats.nom(), stats.effectif(), stats.nbEmployes());
            }
        });
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(Long idAgence, Agence donnees) {
        Agence agence = findById(idAgence);

        // 1. mettre à jour l'agence d'abord
        agence.setNom(donnees.getNom());
        agence.setAdresse(donnees.getAdresse());
        agence.setTelephone(donnees.getTelephone());
        agence.setVille(donnees.getVille());
        save(agence);

        // 2. insérer les employés avec le service des employés
        List<Employe> nouveaux = new ArrayList<>(donnees.getEmployes());
        for (Employe e : nouveaux) {
            agence.addEmploye(e);
            employeService.save(e);
        }

        // 3. effectif = taille de la liste
        agence.setEffectif(nouveaux.size());
        return save(agence);
    }
}
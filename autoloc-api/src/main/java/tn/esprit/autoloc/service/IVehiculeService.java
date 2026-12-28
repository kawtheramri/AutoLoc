package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {

    double calculTarif(Vehicule vehicule, int jours, VehiculeOffre offre);

    Vehicule desaffecter(Long idVehicule);

    Vehicule affecterAgence(Long idVehicule, Long idAgence);

    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    List<Vehicule> findByTarifMin(BigDecimal tarif);
    Vehicule findByImmatriculation(String immatriculation);
    List<Vehicule> findByEffectifAgence(int effectif);
    List<String> findMarques();
    List<Vehicule> findTarifSuperieurMoyenne();
}
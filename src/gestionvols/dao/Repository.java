package gestionvols.dao;

import gestionvols.model.Entities.*;
import java.util.List;

/** Accès aux données (implémentations : Oracle via JDBC, ou mémoire pour le mode démo). */
public interface Repository {
    String description();

    // Compagnies
    List<Compagnie> compagnies();
    void insert(Compagnie c);
    void update(Compagnie c);
    void deleteCompagnie(String code);

    // Avions
    List<Avion> avions();
    void insert(Avion a);
    void update(Avion a);
    void deleteAvion(String code);

    // Pilotes
    List<Pilote> pilotes();
    void insert(Pilote p);
    void update(Pilote p);
    void deletePilote(String id);

    // Vols
    List<Vol> vols();
    Vol findVol(String numero);
    void insert(Vol v);
    void update(Vol v);
    void deleteVol(String numero);

    // Utilisateurs
    Utilisateur findUser(String login);
    void insert(Utilisateur u);
}

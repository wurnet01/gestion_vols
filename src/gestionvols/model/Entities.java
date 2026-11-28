package gestionvols.model;

import java.time.LocalDate;

/** Entités métier du diagramme de classes (+ Utilisateur pour l'authentification). */
public final class Entities {
    private Entities() { }

    public static final String PLANIFIE = "PLANIFIE";
    public static final String ANNULE = "ANNULE";
    public static final String ADMIN = "ADMIN";     // Responsable des vols
    public static final String PILOTE = "PILOTE";   // Pilote

    public record Compagnie(String code, String nom, String siegeSocial) {
        @Override public String toString() { return code + " – " + nom; }
    }

    public record Avion(String code, String type, String modele, int nbPassagers) {
        @Override public String toString() { return code + " – " + modele; }
    }

    public record Pilote(String id, String nom, String prenom) {
        public String nomComplet() { return prenom + " " + nom; }
        @Override public String toString() { return id + " – " + nomComplet(); }
    }

    public record Vol(String numero, String villeDepart, String villeArrivee, LocalDate date,
                      String heureDepart, String heureArrivee, String statut,
                      String codeCompagnie, String codeAvion, String idPilote) {
        public boolean annule() { return ANNULE.equals(statut); }
        public Vol avecStatut(String s) {
            return new Vol(numero, villeDepart, villeArrivee, date, heureDepart, heureArrivee, s,
                    codeCompagnie, codeAvion, idPilote);
        }
    }

    public record Utilisateur(String login, String motDePasse, String role, String idPilote) { }
}

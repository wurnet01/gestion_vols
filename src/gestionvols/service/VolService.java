package gestionvols.service;

import gestionvols.dao.Repository;
import gestionvols.model.Entities.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

/** Cas d'utilisation « Programmer un vol » : contrôles de saisie + vérification de disponibilité. */
public final class VolService {
    private static final Pattern HEURE = Pattern.compile("^([01][0-9]|2[0-3]):[0-5][0-9]$");
    private static final DateTimeFormatter FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Repository repo;

    public VolService(Repository repo) { this.repo = repo; }

    /** Règles de gestion identiques aux contraintes CHECK du schéma SQL. */
    public List<String> valider(Vol v) {
        List<String> p = new ArrayList<>();
        if (v.numero() == null || v.numero().isBlank()) p.add("Le numéro de vol est obligatoire.");
        else if (v.numero().length() > 10) p.add("Le numéro de vol ne doit pas dépasser 10 caractères.");
        if (isBlank(v.villeDepart()) || isBlank(v.villeArrivee())) p.add("Les villes de départ et d'arrivée sont obligatoires.");
        else if (v.villeDepart().trim().equalsIgnoreCase(v.villeArrivee().trim()))
            p.add("La ville de départ doit être différente de la ville d'arrivée.");
        if (v.date() == null) p.add("La date du vol est obligatoire.");
        boolean hOk = true;
        if (v.heureDepart() == null || !HEURE.matcher(v.heureDepart()).matches()) { p.add("Heure de départ invalide (format HH:MM)."); hOk = false; }
        if (v.heureArrivee() == null || !HEURE.matcher(v.heureArrivee()).matches()) { p.add("Heure d'arrivée invalide (format HH:MM)."); hOk = false; }
        if (hOk && v.heureDepart().compareTo(v.heureArrivee()) >= 0)
            p.add("L'heure de départ doit être antérieure à l'heure d'arrivée.");
        if (isBlank(v.codeCompagnie())) p.add("La compagnie est obligatoire.");
        if (isBlank(v.codeAvion())) p.add("L'avion est obligatoire.");
        if (isBlank(v.idPilote())) p.add("Le pilote est obligatoire.");
        return p;
    }

    /** Message 5 du diagramme de séquence : vérifier la disponibilité de l'avion et du pilote. */
    public List<String> verifierDisponibilite(Vol v) {
        List<String> p = new ArrayList<>();
        if (v.annule()) return p;
        for (Vol o : repo.vols()) {
            if (o.numero().equals(v.numero()) || o.annule() || !o.date().equals(v.date())) continue;
            if (!chevauche(v, o)) continue;
            String creneau = "le vol " + o.numero() + " (" + o.heureDepart() + "–" + o.heureArrivee()
                    + ") le " + o.date().format(FR);
            if (o.codeAvion().equals(v.codeAvion())) p.add("Avion " + v.codeAvion() + " indisponible : occupé par " + creneau + ".");
            if (o.idPilote().equals(v.idPilote())) p.add("Pilote " + v.idPilote() + " indisponible : déjà affecté à " + creneau + ".");
        }
        return p;
    }

    /**
     * Retourne la liste des problèmes (vide = vol enregistré ; non vide = avertissement, rien n'est écrit).
     */
    public List<String> programmer(Vol v, boolean creation) {
        List<String> p = new ArrayList<>(valider(v));
        if (p.isEmpty() && creation && repo.findVol(v.numero()) != null)
            p.add("Le numéro de vol « " + v.numero() + " » existe déjà.");
        if (p.isEmpty()) p.addAll(verifierDisponibilite(v));
        if (p.isEmpty()) {
            if (creation) repo.insert(v); else repo.update(v);
        }
        return p;
    }

    /** Vols planifiés d'un avion pour une date (Avion.verifierDisponibilite(date)). */
    public List<Vol> volsAvion(String codeAvion, LocalDate date) {
        return repo.vols().stream()
                .filter(v -> !v.annule() && v.codeAvion().equals(codeAvion) && v.date().equals(date)).toList();
    }

    private static boolean chevauche(Vol a, Vol b) {
        return a.heureDepart().compareTo(b.heureArrivee()) < 0 && b.heureDepart().compareTo(a.heureArrivee()) < 0;
    }
    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}

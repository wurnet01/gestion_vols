package gestionvols.dao;

import gestionvols.model.Entities.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;

/** Mode démo : mêmes données que 03_donnees_test.sql, conservées en mémoire. */
public final class MemoryRepository implements Repository {
    private final Map<String, Compagnie> compagnies = new LinkedHashMap<>();
    private final Map<String, Avion> avions = new LinkedHashMap<>();
    private final Map<String, Pilote> pilotes = new LinkedHashMap<>();
    private final Map<String, Vol> vols = new LinkedHashMap<>();
    private final Map<String, Utilisateur> users = new LinkedHashMap<>();

    public MemoryRepository() {
        insert(new Compagnie("AH", "Air Algérie", "Alger"));
        insert(new Compagnie("TS", "Tassili Airlines", "Hassi Messaoud"));
        insert(new Avion("AV001", "Long-courrier", "Airbus A330-200", 264));
        insert(new Avion("AV002", "Moyen-courrier", "Boeing 737-800", 162));
        insert(new Avion("AV003", "Moyen-courrier", "Airbus A320", 150));
        insert(new Avion("AV004", "Régional", "ATR 72-600", 70));
        insert(new Pilote("P001", "Benali", "Karim"));
        insert(new Pilote("P002", "Haddad", "Samir"));
        insert(new Pilote("P003", "Messaoudi", "Nadia"));
        insert(new Vol("AH1001", "Alger", "Béjaïa", LocalDate.of(2026, 12, 2), "08:00", "08:55", "PLANIFIE", "AH", "AV002", "P001"));
        insert(new Vol("AH1002", "Béjaïa", "Alger", LocalDate.of(2026, 12, 2), "10:00", "10:55", "PLANIFIE", "AH", "AV002", "P001"));
        insert(new Vol("AH2001", "Alger", "Paris", LocalDate.of(2026, 12, 3), "07:30", "10:20", "PLANIFIE", "AH", "AV001", "P002"));
        insert(new Vol("TS3001", "Alger", "Oran", LocalDate.of(2026, 12, 3), "09:15", "10:15", "PLANIFIE", "TS", "AV003", "P003"));
        insert(new Vol("TS3002", "Oran", "Constantine", LocalDate.of(2026, 12, 4), "14:00", "15:10", "PLANIFIE", "TS", "AV004", "P003"));
        insert(new Vol("AH2002", "Paris", "Alger", LocalDate.of(2026, 12, 5), "12:00", "14:50", "ANNULE", "AH", "AV001", "P002"));
    }

    @Override public String description() { return "Mode démo (données en mémoire)"; }

    private static <T> void add(Map<String, T> m, String key, T value) {
        if (m.containsKey(key)) throw new DaoException("Un enregistrement avec l'identifiant « " + key + " » existe déjà.");
        m.put(key, value);
    }
    private static <T> void replace(Map<String, T> m, String key, T value) {
        if (!m.containsKey(key)) throw new DaoException("Enregistrement introuvable : " + key);
        m.put(key, value);
    }
    private boolean volRef(Predicate<Vol> p) { return vols.values().stream().anyMatch(p); }
    private static DaoException used(String what) {
        return new DaoException("Suppression impossible : " + what + " est utilisé(e) par des vols.");
    }

    // Compagnies
    @Override public synchronized List<Compagnie> compagnies() { return new ArrayList<>(compagnies.values()); }
    @Override public synchronized void insert(Compagnie c) { add(compagnies, c.code(), c); }
    @Override public synchronized void update(Compagnie c) { replace(compagnies, c.code(), c); }
    @Override public synchronized void deleteCompagnie(String code) {
        if (volRef(v -> v.codeCompagnie().equals(code))) throw used("cette compagnie");
        compagnies.remove(code);
    }

    // Avions
    @Override public synchronized List<Avion> avions() { return new ArrayList<>(avions.values()); }
    @Override public synchronized void insert(Avion a) { add(avions, a.code(), a); }
    @Override public synchronized void update(Avion a) { replace(avions, a.code(), a); }
    @Override public synchronized void deleteAvion(String code) {
        if (volRef(v -> v.codeAvion().equals(code))) throw used("cet avion");
        avions.remove(code);
    }

    // Pilotes
    @Override public synchronized List<Pilote> pilotes() { return new ArrayList<>(pilotes.values()); }
    @Override public synchronized void insert(Pilote p) { add(pilotes, p.id(), p); }
    @Override public synchronized void update(Pilote p) { replace(pilotes, p.id(), p); }
    @Override public synchronized void deletePilote(String id) {
        if (volRef(v -> v.idPilote().equals(id))) throw used("ce pilote");
        users.values().removeIf(u -> id.equals(u.idPilote()));
        pilotes.remove(id);
    }

    // Vols
    @Override public synchronized List<Vol> vols() {
        List<Vol> l = new ArrayList<>(vols.values());
        l.sort(Comparator.comparing(Vol::date).thenComparing(Vol::heureDepart).thenComparing(Vol::numero));
        return l;
    }
    @Override public synchronized Vol findVol(String numero) { return vols.get(numero); }
    private void checkRefs(Vol v) {
        if (!compagnies.containsKey(v.codeCompagnie())) throw new DaoException("Compagnie inexistante : " + v.codeCompagnie());
        if (!avions.containsKey(v.codeAvion())) throw new DaoException("Avion inexistant : " + v.codeAvion());
        if (!pilotes.containsKey(v.idPilote())) throw new DaoException("Pilote inexistant : " + v.idPilote());
    }
    @Override public synchronized void insert(Vol v) { checkRefs(v); add(vols, v.numero(), v); }
    @Override public synchronized void update(Vol v) { checkRefs(v); replace(vols, v.numero(), v); }
    @Override public synchronized void deleteVol(String numero) { vols.remove(numero); }

    // Utilisateurs
    @Override public synchronized Utilisateur findUser(String login) {
        return users.values().stream().filter(u -> u.login().equalsIgnoreCase(login)).findFirst().orElse(null);
    }
    @Override public synchronized void insert(Utilisateur u) { add(users, u.login(), u); }
}

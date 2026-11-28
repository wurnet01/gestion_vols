import gestionvols.dao.*;
import gestionvols.model.Entities.*;
import gestionvols.service.*;
import java.time.LocalDate;
import java.util.List;

/** Test rapide de la logique métier sur le mode démo : java -cp out:test-out SmokeTest */
public class SmokeTest {
    static int fails = 0;
    static void check(String name, boolean ok) { System.out.println((ok ? "OK   " : "FAIL ") + name); if (!ok) fails++; }

    public static void main(String[] a) {
        Repository r = new MemoryRepository();
        AuthService auth = new AuthService(r);
        VolService vs = new VolService(r);
        auth.seedUsers();

        check("login admin", auth.login("admin", "admin123").isPresent());
        check("login admin mauvais mdp", auth.login("admin", "x").isEmpty());
        check("login pilote P001 (casse)", auth.login("P001", "pilote123").map(u -> u.idPilote().equals("P001")).orElse(false));
        check("hash <= 100 car.", r.findUser("admin").motDePasse().length() <= 100);

        LocalDate d = LocalDate.of(2026, 12, 2);
        // Avion AV002 occupé 08:00-08:55 par AH1001
        Vol conflitAvion = new Vol("TS9001", "Alger", "Oran", d, "08:30", "09:30", "PLANIFIE", "TS", "AV002", "P003");
        List<String> p1 = vs.programmer(conflitAvion, true);
        check("conflit avion détecté", p1.size() == 1 && p1.get(0).contains("Avion AV002"));
        check("vol non enregistré", r.findVol("TS9001") == null);

        Vol conflitPilote = new Vol("TS9002", "Alger", "Oran", d, "08:30", "09:30", "PLANIFIE", "TS", "AV003", "P001");
        check("conflit pilote détecté", vs.programmer(conflitPilote, true).get(0).contains("Pilote P001"));

        Vol both = new Vol("TS9003", "Alger", "Oran", d, "08:30", "09:30", "PLANIFIE", "TS", "AV002", "P001");
        check("conflit avion+pilote = 2 messages", vs.programmer(both, true).size() == 2);

        Vol ok = new Vol("TS9004", "Alger", "Oran", d, "08:55", "09:30", "PLANIFIE", "TS", "AV002", "P001");
        check("créneau adjacent accepté", vs.programmer(ok, true).isEmpty() && r.findVol("TS9004") != null);

        // Vol annulé ne bloque pas : AH2002 (annulé) 05/12 12:00-14:50 avion AV001
        Vol surAnnule = new Vol("AH9005", "Alger", "Paris", LocalDate.of(2026, 12, 5), "12:30", "14:00", "PLANIFIE", "AH", "AV001", "P002");
        check("vol annulé ne bloque pas", vs.programmer(surAnnule, true).isEmpty());

        check("doublon numéro refusé", vs.programmer(ok, true).stream().anyMatch(s -> s.contains("existe déjà")));
        check("villes identiques", !vs.valider(new Vol("X1", "Alger", "alger", d, "08:00", "09:00", "PLANIFIE", "AH", "AV001", "P001")).isEmpty());
        check("heure invalide", !vs.valider(new Vol("X1", "A", "B", d, "25:00", "26:00", "PLANIFIE", "AH", "AV001", "P001")).isEmpty());
        check("départ >= arrivée", !vs.valider(new Vol("X1", "A", "B", d, "10:00", "09:00", "PLANIFIE", "AH", "AV001", "P001")).isEmpty());

        // Modification du même vol : pas de conflit avec lui-même
        check("modification sans auto-conflit", vs.programmer(r.findVol("AH1001"), false).isEmpty());
        check("dispo avion AV002 le 02/12 = 3 vols", vs.volsAvion("AV002", d).size() == 3);

        try { r.deletePilote("P001"); check("suppression pilote référencé refusée", false); }
        catch (DaoException e) { check("suppression pilote référencé refusée", true); }
        try { r.deleteCompagnie("AH"); check("suppression compagnie référencée refusée", false); }
        catch (DaoException e) { check("suppression compagnie référencée refusée", true); }

        System.out.println(fails == 0 ? "\nTOUS LES TESTS PASSENT" : "\n" + fails + " ECHEC(S)");
        System.exit(fails);
    }
}

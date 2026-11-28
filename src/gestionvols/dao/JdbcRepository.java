package gestionvols.dao;

import gestionvols.model.Entities.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation Oracle (schéma GESTIOS_VOLS_V1) en JDBC pur.
 * Le pilote ojdbc*.jar doit simplement être présent dans le classpath (dossier lib/).
 */
public final class JdbcRepository implements Repository {
    private final String url, user, password;

    public JdbcRepository(String url, String user, String password) {
        this.url = url; this.user = user; this.password = password;
    }

    @Override public String description() { return "Oracle : " + user + " @ " + url; }

    /** Vérifie la connexion ET la présence du schéma. */
    public void testConnection() {
        run(c -> {
            try (Statement st = c.createStatement()) {
                st.executeQuery("SELECT COUNT(*) FROM vol").close();
                st.executeQuery("SELECT COUNT(*) FROM utilisateur").close();
            }
            return null;
        });
    }

    // ------------------------------------------------------------------ outils JDBC
    private interface Work<R> { R apply(Connection c) throws SQLException; }
    private interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    private <R> R run(Work<R> w) {
        try (Connection c = DriverManager.getConnection(url, user, password)) {
            return w.apply(c);
        } catch (SQLException e) {
            throw new DaoException(friendly(e), e);
        }
    }

    private static String friendly(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage().trim();
        return switch (e.getErrorCode()) {
            case 1 -> "Un enregistrement avec cet identifiant existe déjà.";
            case 2291 -> "Référence inexistante (compagnie, avion ou pilote introuvable).";
            case 2292 -> "Suppression impossible : cet élément est utilisé par d'autres enregistrements (vols, comptes…).";
            case 2290 -> "Une règle de validation de la base est violée.\n" + m;
            case 12899 -> "Une valeur saisie est trop longue pour la colonne concernée.";
            default -> "Erreur base de données : " + m;
        };
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    private static int exec(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    private void write(String sql, Object... params) {
        int n = run(c -> exec(c, sql, params));
        if (n == 0) throw new DaoException("Enregistrement introuvable : aucune ligne modifiée.");
    }

    private <T> List<T> query(String sql, Mapper<T> m, Object... params) {
        return run(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<T> l = new ArrayList<>();
                    while (rs.next()) l.add(m.map(rs));
                    return l;
                }
            }
        });
    }

    // ------------------------------------------------------------------ compagnies
    @Override public List<Compagnie> compagnies() {
        return query("SELECT code_compagnie, nom, siege_social FROM compagnie ORDER BY code_compagnie",
                rs -> new Compagnie(rs.getString(1), rs.getString(2), rs.getString(3)));
    }
    @Override public void insert(Compagnie c) {
        write("INSERT INTO compagnie (code_compagnie, nom, siege_social) VALUES (?, ?, ?)", c.code(), c.nom(), c.siegeSocial());
    }
    @Override public void update(Compagnie c) {
        write("UPDATE compagnie SET nom = ?, siege_social = ? WHERE code_compagnie = ?", c.nom(), c.siegeSocial(), c.code());
    }
    @Override public void deleteCompagnie(String code) { write("DELETE FROM compagnie WHERE code_compagnie = ?", code); }

    // ------------------------------------------------------------------ avions
    @Override public List<Avion> avions() {
        return query("SELECT code_avion, type_avion, modele, nb_passagers FROM avion ORDER BY code_avion",
                rs -> new Avion(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4)));
    }
    @Override public void insert(Avion a) {
        write("INSERT INTO avion (code_avion, type_avion, modele, nb_passagers) VALUES (?, ?, ?, ?)",
                a.code(), a.type(), a.modele(), a.nbPassagers());
    }
    @Override public void update(Avion a) {
        write("UPDATE avion SET type_avion = ?, modele = ?, nb_passagers = ? WHERE code_avion = ?",
                a.type(), a.modele(), a.nbPassagers(), a.code());
    }
    @Override public void deleteAvion(String code) { write("DELETE FROM avion WHERE code_avion = ?", code); }

    // ------------------------------------------------------------------ pilotes
    @Override public List<Pilote> pilotes() {
        return query("SELECT id_pilote, nom, prenom FROM pilote ORDER BY id_pilote",
                rs -> new Pilote(rs.getString(1), rs.getString(2), rs.getString(3)));
    }
    @Override public void insert(Pilote p) {
        write("INSERT INTO pilote (id_pilote, nom, prenom) VALUES (?, ?, ?)", p.id(), p.nom(), p.prenom());
    }
    @Override public void update(Pilote p) {
        write("UPDATE pilote SET nom = ?, prenom = ? WHERE id_pilote = ?", p.nom(), p.prenom(), p.id());
    }
    @Override public void deletePilote(String id) {
        // Supprime d'abord le compte lié, dans la même transaction (annulée si des vols référencent le pilote).
        run(c -> {
            boolean auto = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                exec(c, "DELETE FROM utilisateur WHERE id_pilote = ?", id);
                if (exec(c, "DELETE FROM pilote WHERE id_pilote = ?", id) == 0)
                    throw new DaoException("Enregistrement introuvable : " + id);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(auto);
            }
            return null;
        });
    }

    // ------------------------------------------------------------------ vols
    private static final String VOL_COLS =
            "numero_vol, ville_depart, ville_arrivee, date_vol, heure_depart, heure_arrivee, statut, code_compagnie, code_avion, id_pilote";

    private static Vol vol(ResultSet rs) throws SQLException {
        return new Vol(rs.getString(1), rs.getString(2), rs.getString(3), rs.getDate(4).toLocalDate(),
                rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), rs.getString(10));
    }

    @Override public List<Vol> vols() {
        return query("SELECT " + VOL_COLS + " FROM vol ORDER BY date_vol, heure_depart, numero_vol", JdbcRepository::vol);
    }
    @Override public Vol findVol(String numero) {
        List<Vol> l = query("SELECT " + VOL_COLS + " FROM vol WHERE numero_vol = ?", JdbcRepository::vol, numero);
        return l.isEmpty() ? null : l.get(0);
    }
    @Override public void insert(Vol v) {
        write("INSERT INTO vol (" + VOL_COLS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                v.numero(), v.villeDepart(), v.villeArrivee(), Date.valueOf(v.date()), v.heureDepart(),
                v.heureArrivee(), v.statut(), v.codeCompagnie(), v.codeAvion(), v.idPilote());
    }
    @Override public void update(Vol v) {
        write("UPDATE vol SET ville_depart = ?, ville_arrivee = ?, date_vol = ?, heure_depart = ?, heure_arrivee = ?, "
                + "statut = ?, code_compagnie = ?, code_avion = ?, id_pilote = ? WHERE numero_vol = ?",
                v.villeDepart(), v.villeArrivee(), Date.valueOf(v.date()), v.heureDepart(), v.heureArrivee(),
                v.statut(), v.codeCompagnie(), v.codeAvion(), v.idPilote(), v.numero());
    }
    @Override public void deleteVol(String numero) { write("DELETE FROM vol WHERE numero_vol = ?", numero); }

    // ------------------------------------------------------------------ utilisateurs
    @Override public Utilisateur findUser(String login) {
        List<Utilisateur> l = query("SELECT login, mot_de_passe, role, id_pilote FROM utilisateur WHERE LOWER(login) = LOWER(?)",
                rs -> new Utilisateur(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)), login);
        return l.isEmpty() ? null : l.get(0);
    }
    @Override public void insert(Utilisateur u) {
        write("INSERT INTO utilisateur (login, mot_de_passe, role, id_pilote) VALUES (?, ?, ?, ?)",
                u.login(), u.motDePasse(), u.role(), u.idPilote());
    }
}

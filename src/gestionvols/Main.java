package gestionvols;

import gestionvols.dao.DaoException;
import gestionvols.dao.JdbcRepository;
import gestionvols.dao.MemoryRepository;
import gestionvols.dao.Repository;
import gestionvols.ui.AppContext;
import gestionvols.ui.LoginFrame;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Point d'entrée. Lit config.properties (facultatif) :
 *   db.url, db.user, db.password, mode (oracle | demo)
 * Les valeurs par défaut correspondent aux scripts SQL fournis (GESTIOS_VOLS_V1 sur XEPDB1).
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        Properties cfg = new Properties();
        cfg.setProperty("db.url", "jdbc:oracle:thin:@//localhost:1521/XEPDB1");
        cfg.setProperty("db.user", "gestios_vols_v1");
        cfg.setProperty("db.password", "Vols_2026");
        cfg.setProperty("mode", "oracle");
        try (FileInputStream in = new FileInputStream("config.properties")) {
            cfg.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException ignored) { /* pas de fichier : valeurs par défaut */ }

        Repository repo = null;
        if (!"demo".equalsIgnoreCase(cfg.getProperty("mode").trim())) {
            while (repo == null) {
                JdbcRepository jdbc = new JdbcRepository(cfg.getProperty("db.url").trim(),
                        cfg.getProperty("db.user").trim(), cfg.getProperty("db.password"));
                try {
                    jdbc.testConnection();
                    AppContext.of(jdbc).auth().seedUsers();    // comptes admin + pilotes
                    repo = jdbc;
                } catch (DaoException e) {
                    Object[] options = {"Réessayer", "Mode démo (mémoire)", "Quitter"};
                    int c = JOptionPane.showOptionDialog(null,
                            "Connexion à Oracle impossible :\n" + e.getMessage()
                                    + "\n\nVérifiez que : Oracle est démarré, les scripts 01, 02 et 03 ont été exécutés,\n"
                                    + "et que le pilote ojdbc*.jar est dans le dossier lib/.",
                            "Base de données", JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE,
                            null, options, options[0]);
                    if (c == 1) break;
                    if (c != 0) System.exit(0);
                }
            }
        }
        if (repo == null) {
            repo = new MemoryRepository();
            AppContext.of(repo).auth().seedUsers();
        }
        new LoginFrame(AppContext.of(repo)).setVisible(true);
    }
}

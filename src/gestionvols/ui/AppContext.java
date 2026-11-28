package gestionvols.ui;

import gestionvols.dao.Repository;
import gestionvols.service.AuthService;
import gestionvols.service.VolService;

/** Objets partagés par toutes les fenêtres. */
public record AppContext(Repository repo, AuthService auth, VolService vols) {
    public static AppContext of(Repository repo) {
        return new AppContext(repo, new AuthService(repo), new VolService(repo));
    }
}

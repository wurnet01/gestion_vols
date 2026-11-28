package gestionvols.service;

import gestionvols.dao.Repository;
import gestionvols.model.Entities.*;
import java.util.Optional;

/** Cas d'utilisation « S'authentifier ». */
public final class AuthService {
    public static final String ADMIN_LOGIN = "admin";
    public static final String ADMIN_PASSWORD = "admin123";
    public static final String PILOTE_PASSWORD = "pilote123";

    private final Repository repo;

    public AuthService(Repository repo) { this.repo = repo; }

    /** Comptes créés automatiquement (le script 03 n'en contient pas) : admin + un compte par pilote. */
    public void seedUsers() {
        if (repo.findUser(ADMIN_LOGIN) == null)
            repo.insert(new Utilisateur(ADMIN_LOGIN, PasswordHasher.hash(ADMIN_PASSWORD), gestionvols.model.Entities.ADMIN, null));
        for (Pilote p : repo.pilotes()) ensurePiloteAccount(p);
    }

    public void ensurePiloteAccount(Pilote p) {
        String login = p.id().toLowerCase();
        if (repo.findUser(login) == null)
            repo.insert(new Utilisateur(login, PasswordHasher.hash(PILOTE_PASSWORD), gestionvols.model.Entities.PILOTE, p.id()));
    }

    public Optional<Utilisateur> login(String login, String password) {
        if (login == null || login.isBlank() || password == null) return Optional.empty();
        Utilisateur u = repo.findUser(login.trim());
        if (u == null || !PasswordHasher.verify(password, u.motDePasse())) return Optional.empty();
        return Optional.of(u);
    }

}

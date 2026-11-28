package gestionvols.dao;

/** Erreur d'accès aux données avec un message directement affichable à l'utilisateur. */
public class DaoException extends RuntimeException {
    public DaoException(String message) { super(message); }
    public DaoException(String message, Throwable cause) { super(message, cause); }
}

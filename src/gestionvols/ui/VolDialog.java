package gestionvols.ui;

import gestionvols.model.Entities;
import gestionvols.model.Entities.*;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;

/**
 * Formulaire de vol. Suit le diagramme de séquence « Programmer un vol » :
 * saisie (3) → affectation avion/pilote (4) → vérification (5) → confirmation (6) ou avertissement (7).
 */
final class VolDialog {
    enum Mode { PROGRAMMER, MODIFIER, AFFECTER }

    private VolDialog() { }

    /** Retourne true si un vol a été enregistré. */
    static boolean open(Window owner, AppContext ctx, Vol ex, Mode mode) {
        List<Compagnie> compagnies;
        List<Avion> avions;
        List<Pilote> pilotes;
        try {
            compagnies = ctx.repo().compagnies();
            avions = ctx.repo().avions();
            pilotes = ctx.repo().pilotes();
        } catch (gestionvols.dao.DaoException e) {
            Ui.error(owner, e.getMessage());
            return false;
        }
        if (compagnies.isEmpty() || avions.isEmpty() || pilotes.isEmpty()) {
            Ui.warn(owner, "Pour programmer un vol, il faut au moins une compagnie, un avion et un pilote.");
            return false;
        }

        String title = switch (mode) {
            case PROGRAMMER -> "Programmer un vol";
            case MODIFIER -> "Modifier le vol " + ex.numero();
            case AFFECTER -> "Affecter avion et pilote – vol " + ex.numero();
        };
        FormDialog d = new FormDialog(owner, title);
        boolean full = mode != Mode.AFFECTER;

        JTextField numero = d.row("N° de vol *", new JTextField(ex == null ? "" : ex.numero(), 22));
        JTextField depart = d.row("Ville de départ *", new JTextField(ex == null ? "" : ex.villeDepart(), 22));
        JTextField arrivee = d.row("Ville d'arrivée *", new JTextField(ex == null ? "" : ex.villeArrivee(), 22));
        JTextField date = d.row("Date * (jj/mm/aaaa)", new JTextField(Ui.DATE.format(ex == null ? LocalDate.now() : ex.date()), 22));
        JTextField hDep = d.row("Heure de départ * (HH:MM)", new JTextField(ex == null ? "08:00" : ex.heureDepart(), 22));
        JTextField hArr = d.row("Heure d'arrivée * (HH:MM)", new JTextField(ex == null ? "09:00" : ex.heureArrivee(), 22));
        JComboBox<Compagnie> cbComp = d.row("Compagnie *", new JComboBox<>(compagnies.toArray(new Compagnie[0])));
        JComboBox<Avion> cbAvion = d.row("Avion *", new JComboBox<>(avions.toArray(new Avion[0])));
        JComboBox<Pilote> cbPilote = d.row("Pilote *", new JComboBox<>(pilotes.toArray(new Pilote[0])));
        JComboBox<String> cbStatut = d.row("Statut", new JComboBox<>(new String[]{Entities.PLANIFIE, Entities.ANNULE}));

        if (ex != null) {
            compagnies.stream().filter(c -> c.code().equals(ex.codeCompagnie())).findFirst().ifPresent(cbComp::setSelectedItem);
            avions.stream().filter(a -> a.code().equals(ex.codeAvion())).findFirst().ifPresent(cbAvion::setSelectedItem);
            pilotes.stream().filter(p -> p.id().equals(ex.idPilote())).findFirst().ifPresent(cbPilote::setSelectedItem);
            cbStatut.setSelectedItem(ex.statut());
        }
        numero.setEnabled(mode == Mode.PROGRAMMER);
        for (JComponent c : new JComponent[]{depart, arrivee, date, hDep, hArr, cbComp}) c.setEnabled(full);
        cbStatut.setEnabled(mode == Mode.MODIFIER);

        d.onSave(() -> {
            LocalDate dt;
            try {
                dt = Ui.parseDate(date.getText());
            } catch (DateTimeParseException e) {
                Ui.warn(d, "Date invalide. Format attendu : jj/mm/aaaa (ex. 02/12/2026).");
                return false;
            }
            Vol v = new Vol(numero.getText().trim().toUpperCase(), depart.getText().trim(), arrivee.getText().trim(), dt,
                    hDep.getText().trim(), hArr.getText().trim(), (String) cbStatut.getSelectedItem(),
                    ((Compagnie) cbComp.getSelectedItem()).code(), ((Avion) cbAvion.getSelectedItem()).code(),
                    ((Pilote) cbPilote.getSelectedItem()).id());
            try {
                List<String> problemes = ctx.vols().programmer(v, mode == Mode.PROGRAMMER);
                if (!problemes.isEmpty()) {
                    // Message 7 : avertissement (le vol n'est pas enregistré)
                    Ui.warn(d, "Le vol ne peut pas être enregistré :\n\n• " + String.join("\n• ", problemes));
                    return false;
                }
            } catch (gestionvols.dao.DaoException e) {
                Ui.error(d, e.getMessage());
                return false;
            }
            // Message 6 : confirmation
            Ui.info(d, mode == Mode.PROGRAMMER ? "Programmation du vol " + v.numero() + " confirmée."
                    : "Vol " + v.numero() + " enregistré.");
            return true;
        });
        return d.open();
    }
}

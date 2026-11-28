package gestionvols.ui;

import gestionvols.model.Entities.Avion;
import gestionvols.model.Entities.Vol;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;

/** BF03 – Gérer les avions (+ vérifier leur disponibilité). */
final class AvionPanel extends CrudPanel<Avion> {
    AvionPanel(AppContext ctx) {
        super(ctx, new String[]{"Code", "Type", "Modèle", "Passagers"}, "Ajouter");
        toolbar.add(Ui.button("Vérifier la disponibilité", this::disponibilite));
    }

    @Override protected List<Avion> fetch() { return ctx.repo().avions(); }
    @Override protected Object[] toRow(Avion a) { return new Object[]{a.code(), a.type(), a.modele(), a.nbPassagers()}; }
    @Override protected void onAdd() { edit(null); }
    @Override protected void onEdit(Avion a) { edit(a); }

    @Override protected void onDelete(Avion a) {
        if (Ui.confirm(this, "Supprimer l'avion « " + a + " » ?")
                && Ui.guard(this, () -> ctx.repo().deleteAvion(a.code()))) refresh();
    }

    private void disponibilite() {
        Avion a = selected();
        if (a == null) return;
        String s = JOptionPane.showInputDialog(this, "Date à vérifier (jj/mm/aaaa) :", Ui.DATE.format(LocalDate.now()));
        if (s == null) return;
        try {
            LocalDate date = Ui.parseDate(s);
            List<Vol> occupe = ctx.vols().volsAvion(a.code(), date);
            if (occupe.isEmpty()) {
                Ui.info(this, "L'avion " + a + " est DISPONIBLE toute la journée du " + Ui.DATE.format(date) + ".");
            } else {
                StringBuilder sb = new StringBuilder("L'avion " + a + " est occupé le " + Ui.DATE.format(date) + " :\n");
                for (Vol v : occupe) sb.append("  • ").append(v.numero()).append("  ").append(v.heureDepart()).append("–")
                        .append(v.heureArrivee()).append("  ").append(v.villeDepart()).append(" → ").append(v.villeArrivee()).append('\n');
                Ui.warn(this, sb.toString());
            }
        } catch (DateTimeParseException e) {
            Ui.error(this, "Date invalide. Format attendu : jj/mm/aaaa.");
        } catch (gestionvols.dao.DaoException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void edit(Avion ex) {
        FormDialog d = new FormDialog(owner(), ex == null ? "Ajouter un avion" : "Modifier l'avion");
        JTextField code = d.row("Code *", new JTextField(ex == null ? "" : ex.code(), 22));
        JComboBox<String> type = d.row("Type *", new JComboBox<>(new String[]{"Long-courrier", "Moyen-courrier", "Régional"}));
        type.setEditable(true);
        type.setSelectedItem(ex == null ? "Moyen-courrier" : ex.type());
        JTextField modele = d.row("Modèle *", new JTextField(ex == null ? "" : ex.modele(), 22));
        JSpinner pax = d.row("Nb passagers *", new JSpinner(new SpinnerNumberModel(ex == null ? 150 : ex.nbPassagers(), 1, 9999, 1)));
        code.setEnabled(ex == null);
        d.onSave(() -> {
            String t = String.valueOf(type.getSelectedItem());
            if (!Ui.required(d, "Code", code.getText(), 10) || !Ui.required(d, "Type", t, 50)
                    || !Ui.required(d, "Modèle", modele.getText(), 50)) return false;
            Avion a = new Avion(code.getText().trim().toUpperCase(), t.trim(), modele.getText().trim(), (Integer) pax.getValue());
            return Ui.guard(d, () -> { if (ex == null) ctx.repo().insert(a); else ctx.repo().update(a); });
        });
        if (d.open()) refresh();
    }
}

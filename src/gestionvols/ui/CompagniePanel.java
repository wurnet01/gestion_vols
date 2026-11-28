package gestionvols.ui;

import gestionvols.model.Entities.Compagnie;
import java.util.List;
import javax.swing.JTextField;

/** BF02 – Gérer les compagnies. */
final class CompagniePanel extends CrudPanel<Compagnie> {
    CompagniePanel(AppContext ctx) {
        super(ctx, new String[]{"Code", "Nom", "Siège social"}, "Ajouter");
    }

    @Override protected List<Compagnie> fetch() { return ctx.repo().compagnies(); }
    @Override protected Object[] toRow(Compagnie c) { return new Object[]{c.code(), c.nom(), c.siegeSocial()}; }
    @Override protected void onAdd() { edit(null); }
    @Override protected void onEdit(Compagnie c) { edit(c); }

    @Override protected void onDelete(Compagnie c) {
        if (Ui.confirm(this, "Supprimer la compagnie « " + c + " » ?")
                && Ui.guard(this, () -> ctx.repo().deleteCompagnie(c.code()))) refresh();
    }

    private void edit(Compagnie ex) {
        FormDialog d = new FormDialog(owner(), ex == null ? "Ajouter une compagnie" : "Modifier la compagnie");
        JTextField code = d.row("Code *", new JTextField(ex == null ? "" : ex.code(), 22));
        JTextField nom = d.row("Nom *", new JTextField(ex == null ? "" : ex.nom(), 22));
        JTextField siege = d.row("Siège social *", new JTextField(ex == null ? "" : ex.siegeSocial(), 22));
        code.setEnabled(ex == null);
        d.onSave(() -> {
            if (!Ui.required(d, "Code", code.getText(), 10) || !Ui.required(d, "Nom", nom.getText(), 100)
                    || !Ui.required(d, "Siège social", siege.getText(), 150)) return false;
            Compagnie c = new Compagnie(code.getText().trim().toUpperCase(), nom.getText().trim(), siege.getText().trim());
            return Ui.guard(d, () -> { if (ex == null) ctx.repo().insert(c); else ctx.repo().update(c); });
        });
        if (d.open()) refresh();
    }
}

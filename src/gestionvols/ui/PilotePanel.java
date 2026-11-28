package gestionvols.ui;

import gestionvols.model.Entities.Pilote;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JTextField;

/** BF04 – Gérer les pilotes (+ consulter leur planning). */
final class PilotePanel extends CrudPanel<Pilote> {
    PilotePanel(AppContext ctx) {
        super(ctx, new String[]{"Identifiant", "Nom", "Prénom"}, "Ajouter");
        toolbar.add(Ui.button("Consulter le planning", this::planning));
    }

    @Override protected List<Pilote> fetch() { return ctx.repo().pilotes(); }
    @Override protected Object[] toRow(Pilote p) { return new Object[]{p.id(), p.nom(), p.prenom()}; }
    @Override protected void onAdd() { edit(null); }
    @Override protected void onEdit(Pilote p) { edit(p); }

    @Override protected void onDelete(Pilote p) {
        if (Ui.confirm(this, "Supprimer le pilote « " + p + " » (et son compte) ?")
                && Ui.guard(this, () -> ctx.repo().deletePilote(p.id()))) refresh();
    }

    private void planning() {
        Pilote p = selected();
        if (p == null) return;
        JDialog dlg = new JDialog(owner(), "Planning – " + p.nomComplet(), java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        PlanningPanel pp = new PlanningPanel(ctx, p.id());
        dlg.setContentPane(pp);
        dlg.setPreferredSize(new Dimension(960, 420));
        dlg.pack();
        dlg.setLocationRelativeTo(owner());
        pp.refresh();
        dlg.setVisible(true);
    }

    private void edit(Pilote ex) {
        FormDialog d = new FormDialog(owner(), ex == null ? "Ajouter un pilote" : "Modifier le pilote");
        JTextField id = d.row("Identifiant *", new JTextField(ex == null ? "" : ex.id(), 22));
        JTextField nom = d.row("Nom *", new JTextField(ex == null ? "" : ex.nom(), 22));
        JTextField prenom = d.row("Prénom *", new JTextField(ex == null ? "" : ex.prenom(), 22));
        id.setEnabled(ex == null);
        d.onSave(() -> {
            if (!Ui.required(d, "Identifiant", id.getText(), 10) || !Ui.required(d, "Nom", nom.getText(), 60)
                    || !Ui.required(d, "Prénom", prenom.getText(), 60)) return false;
            Pilote p = new Pilote(id.getText().trim().toUpperCase(), nom.getText().trim(), prenom.getText().trim());
            return Ui.guard(d, () -> {
                if (ex == null) {
                    ctx.repo().insert(p);
                    ctx.auth().ensurePiloteAccount(p);   // compte de connexion du pilote
                } else ctx.repo().update(p);
            });
        });
        if (d.open()) {
            if (ex == null) Ui.info(this, "Compte créé pour ce pilote : login « " + id.getText().trim().toLowerCase()
                    + " », mot de passe « " + gestionvols.service.AuthService.PILOTE_PASSWORD + " ».");
            refresh();
        }
    }
}

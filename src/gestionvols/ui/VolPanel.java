package gestionvols.ui;

import gestionvols.model.Entities;
import gestionvols.model.Entities.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** BF05 à BF08 – Gérer les vols, programmer un vol, affecter avion et pilote. */
final class VolPanel extends CrudPanel<Vol> {
    private Map<String, Pilote> pilotes = new HashMap<>();
    private Map<String, Avion> avions = new HashMap<>();

    VolPanel(AppContext ctx) {
        super(ctx, new String[]{"N° vol", "Départ", "Arrivée", "Date", "H. départ", "H. arrivée",
                "Statut", "Compagnie", "Avion", "Pilote"}, "Programmer un vol");
        toolbar.add(Ui.button("Affecter avion / pilote", this::affecter));
        toolbar.add(Ui.button("Annuler le vol", this::annuler));
        table.getColumnModel().getColumn(6).setCellRenderer(Ui.statutRenderer(6));
        int[] w = {70, 100, 100, 85, 75, 75, 80, 80, 190, 170};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    @Override protected List<Vol> fetch() {
        pilotes = new HashMap<>();
        ctx.repo().pilotes().forEach(p -> pilotes.put(p.id(), p));
        avions = new HashMap<>();
        ctx.repo().avions().forEach(a -> avions.put(a.code(), a));
        return ctx.repo().vols();
    }

    @Override protected Object[] toRow(Vol v) {
        Avion a = avions.get(v.codeAvion());
        Pilote p = pilotes.get(v.idPilote());
        return new Object[]{v.numero(), v.villeDepart(), v.villeArrivee(), Ui.DATE.format(v.date()),
                v.heureDepart(), v.heureArrivee(), v.statut(), v.codeCompagnie(),
                a == null ? v.codeAvion() : a.toString(), p == null ? v.idPilote() : p.toString()};
    }

    @Override protected void onAdd() { if (VolDialog.open(owner(), ctx, null, VolDialog.Mode.PROGRAMMER)) refresh(); }
    @Override protected void onEdit(Vol v) { if (VolDialog.open(owner(), ctx, v, VolDialog.Mode.MODIFIER)) refresh(); }

    private void affecter() {
        Vol v = selected();
        if (v != null && VolDialog.open(owner(), ctx, v, VolDialog.Mode.AFFECTER)) refresh();
    }

    private void annuler() {
        Vol v = selected();
        if (v == null) return;
        if (v.annule()) { Ui.info(this, "Le vol " + v.numero() + " est déjà annulé."); return; }
        if (Ui.confirm(this, "Annuler le vol " + v.numero() + " ?")
                && Ui.guard(this, () -> ctx.repo().update(v.avecStatut(Entities.ANNULE)))) refresh();
    }

    @Override protected void onDelete(Vol v) {
        if (Ui.confirm(this, "Supprimer définitivement le vol " + v.numero() + " ?")
                && Ui.guard(this, () -> ctx.repo().deleteVol(v.numero()))) refresh();
    }
}

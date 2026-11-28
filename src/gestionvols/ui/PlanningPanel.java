package gestionvols.ui;

import gestionvols.dao.DaoException;
import gestionvols.model.Entities.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** BF09 – Consulter le planning des vols (filtrable ; verrouillé sur un pilote si fixedPilote est fourni). */
final class PlanningPanel extends JPanel {
    private static final String TOUS = "Tous";

    private final AppContext ctx;
    private final String fixedPilote;
    private final JComboBox<Object> cbPilote = new JComboBox<>();
    private final JComboBox<Object> cbAvion = new JComboBox<>();
    private final JTextField tfDate = new JTextField(10);
    private final JCheckBox cbAnnules = new JCheckBox("Afficher les vols annulés", true);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{
            "Date", "H. départ", "H. arrivée", "N° vol", "Trajet", "Compagnie", "Avion", "Pilote", "Statut"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel count = new JLabel(" ");

    private List<Vol> all = new ArrayList<>();
    private Map<String, Pilote> pilotes = new HashMap<>();
    private Map<String, Avion> avions = new HashMap<>();

    PlanningPanel(AppContext ctx, String fixedPilote) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.fixedPilote = fixedPilote;

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        if (fixedPilote == null) { filters.add(new JLabel("Pilote :")); filters.add(cbPilote); }
        filters.add(new JLabel("Avion :")); filters.add(cbAvion);
        filters.add(new JLabel("Date (jj/mm/aaaa) :")); filters.add(tfDate);
        filters.add(cbAnnules);
        filters.add(Ui.button("Filtrer", this::apply));
        filters.add(Ui.button("Réinitialiser", this::reset));
        filters.add(Ui.button("Actualiser", this::refresh));
        add(filters, BorderLayout.NORTH);

        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(8).setCellRenderer(Ui.statutRenderer(8));
        add(new JScrollPane(table), BorderLayout.CENTER);
        count.setBorder(new EmptyBorder(4, 10, 4, 10));
        add(count, BorderLayout.SOUTH);
    }

    /** Recharge les données depuis la base puis réapplique les filtres. */
    void refresh() {
        try {
            pilotes = new HashMap<>();
            ctx.repo().pilotes().forEach(p -> pilotes.put(p.id(), p));
            avions = new HashMap<>();
            ctx.repo().avions().forEach(a -> avions.put(a.code(), a));
            all = ctx.repo().vols();
        } catch (DaoException e) {
            Ui.error(this, e.getMessage());
            return;
        }
        fill(cbPilote, new ArrayList<Object>(pilotes.values()));
        fill(cbAvion, new ArrayList<Object>(avions.values()));
        apply();
    }

    private static void fill(JComboBox<Object> cb, List<Object> values) {
        Object sel = cb.getSelectedItem();
        cb.removeAllItems();
        cb.addItem(TOUS);
        values.forEach(cb::addItem);
        cb.setSelectedItem(sel != null && values.contains(sel) ? sel : TOUS);
    }

    private void reset() {
        cbPilote.setSelectedItem(TOUS);
        cbAvion.setSelectedItem(TOUS);
        tfDate.setText("");
        cbAnnules.setSelected(true);
        apply();
    }

    private void apply() {
        LocalDate date = null;
        if (!tfDate.getText().isBlank()) {
            try { date = Ui.parseDate(tfDate.getText()); }
            catch (DateTimeParseException e) { Ui.warn(this, "Date invalide. Format attendu : jj/mm/aaaa."); return; }
        }
        String idPilote = fixedPilote != null ? fixedPilote
                : cbPilote.getSelectedItem() instanceof Pilote p ? p.id() : null;
        String codeAvion = cbAvion.getSelectedItem() instanceof Avion a ? a.code() : null;
        final LocalDate d = date;

        List<Vol> rows = all.stream()
                .filter(v -> idPilote == null || v.idPilote().equals(idPilote))
                .filter(v -> codeAvion == null || v.codeAvion().equals(codeAvion))
                .filter(v -> d == null || v.date().equals(d))
                .filter(v -> cbAnnules.isSelected() || !v.annule())
                .sorted(Comparator.comparing(Vol::date).thenComparing(Vol::heureDepart).thenComparing(Vol::numero))
                .toList();

        model.setRowCount(0);
        for (Vol v : rows) {
            Avion a = avions.get(v.codeAvion());
            Pilote p = pilotes.get(v.idPilote());
            model.addRow(new Object[]{Ui.DATE.format(v.date()), v.heureDepart(), v.heureArrivee(), v.numero(),
                    v.villeDepart() + " → " + v.villeArrivee(), v.codeCompagnie(),
                    a == null ? v.codeAvion() : a.modele(), p == null ? v.idPilote() : p.nomComplet(), v.statut()});
        }
        count.setText(rows.size() + " vol(s) affiché(s)");
    }
}

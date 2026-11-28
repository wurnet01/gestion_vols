package gestionvols.ui;

import gestionvols.dao.DaoException;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Panneau générique : tableau + recherche + boutons Ajouter / Modifier / Supprimer / Actualiser. */
abstract class CrudPanel<T> extends JPanel {
    protected final AppContext ctx;
    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JTextField search = new JTextField(16);
    private List<T> items = new ArrayList<>();

    CrudPanel(AppContext ctx, String[] columns, String addLabel) {
        super(new BorderLayout());
        this.ctx = ctx;
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        toolbar.add(Ui.button(addLabel, this::onAdd));
        toolbar.add(Ui.button("Modifier", this::editSelected));
        toolbar.add(Ui.button("Supprimer", this::deleteSelected));
        toolbar.add(Ui.button("Actualiser", this::refresh));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        right.add(new JLabel("Rechercher :"));
        right.add(search);
        JPanel north = new JPanel(new BorderLayout());
        north.add(toolbar, BorderLayout.WEST);
        north.add(right, BorderLayout.EAST);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) editSelected();
            }
        });
    }

    protected abstract List<T> fetch();
    protected abstract Object[] toRow(T item);
    protected abstract void onAdd();
    protected abstract void onEdit(T item);
    protected abstract void onDelete(T item);

    private void filter() {
        String t = search.getText().trim();
        sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
    }

    public final void refresh() {
        try {
            items = new ArrayList<>(fetch());
        } catch (DaoException e) {
            Ui.error(this, e.getMessage());
            return;
        }
        model.setRowCount(0);
        for (T t : items) model.addRow(toRow(t));
    }

    /** Élément sélectionné, ou null (avec message) si aucune ligne n'est sélectionnée. */
    protected final T selected() {
        int v = table.getSelectedRow();
        if (v < 0) { Ui.info(this, "Veuillez d'abord sélectionner une ligne dans le tableau."); return null; }
        return items.get(table.convertRowIndexToModel(v));
    }

    protected final Window owner() { return SwingUtilities.getWindowAncestor(this); }

    private void editSelected() { T t = selected(); if (t != null) onEdit(t); }
    private void deleteSelected() { T t = selected(); if (t != null) onDelete(t); }
}

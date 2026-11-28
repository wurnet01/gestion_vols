package gestionvols.ui;

import gestionvols.dao.DaoException;
import gestionvols.model.Entities;
import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

/** Utilitaires d'interface. */
final class Ui {
    private Ui() { }

    static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    static final Color ANNULE_COLOR = new Color(0xB00020);

    static LocalDate parseDate(String s) { return LocalDate.parse(s.trim(), DATE); }

    static void error(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Erreur", JOptionPane.ERROR_MESSAGE); }
    static void warn(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Avertissement", JOptionPane.WARNING_MESSAGE); }
    static void info(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Information", JOptionPane.INFORMATION_MESSAGE); }
    static boolean confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Confirmation", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Champ obligatoire (non vide, longueur max). Affiche un message sinon. */
    static boolean required(Component p, String label, String value, int max) {
        if (value == null || value.isBlank()) { warn(p, "Le champ « " + label + " » est obligatoire."); return false; }
        if (value.trim().length() > max) { warn(p, "Le champ « " + label + " » ne doit pas dépasser " + max + " caractères."); return false; }
        return true;
    }

    /** Exécute une action en affichant proprement les erreurs de base de données. */
    static boolean guard(Component p, Runnable r) {
        try { r.run(); return true; }
        catch (DaoException e) { error(p, e.getMessage()); return false; }
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    /** Affiche en rouge les lignes dont la colonne (index du modèle) vaut ANNULE. */
    static TableCellRenderer statutRenderer(int statutCol) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                Object s = t.getModel().getValueAt(t.convertRowIndexToModel(r), statutCol);
                comp.setForeground(sel ? t.getSelectionForeground()
                        : Entities.ANNULE.equals(s) ? ANNULE_COLOR : t.getForeground());
                return comp;
            }
        };
    }
}

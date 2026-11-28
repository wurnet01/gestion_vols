package gestionvols.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Boîte de dialogue de formulaire : libellé + champ, boutons Enregistrer / Annuler. */
final class FormDialog extends JDialog {
    private final JPanel form = new JPanel(new GridBagLayout());
    private int rowIdx = 0;
    private BooleanSupplier saveAction = () -> true;
    private boolean saved = false;

    FormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        form.setBorder(new EmptyBorder(12, 12, 6, 12));
        JButton ok = new JButton("Enregistrer");
        JButton cancel = new JButton("Annuler");
        ok.addActionListener(e -> { if (saveAction.getAsBoolean()) { saved = true; dispose(); } });
        cancel.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        south.add(ok);
        south.add(cancel);
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    <C extends JComponent> C row(String label, C field) {
        GridBagConstraints l = new GridBagConstraints();
        l.gridx = 0; l.gridy = rowIdx; l.anchor = GridBagConstraints.WEST; l.insets = new Insets(5, 4, 5, 12);
        form.add(new JLabel(label), l);
        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 1; f.gridy = rowIdx; f.fill = GridBagConstraints.HORIZONTAL; f.weightx = 1; f.insets = new Insets(5, 0, 5, 4);
        form.add(field, f);
        rowIdx++;
        return field;
    }

    /** L'action retourne true pour fermer le dialogue, false pour le garder ouvert. */
    void onSave(BooleanSupplier action) { this.saveAction = action; }

    /** Affiche le dialogue (modal) ; retourne true si l'enregistrement a réussi. */
    boolean open() {
        pack();
        setMinimumSize(new Dimension(420, getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }
}

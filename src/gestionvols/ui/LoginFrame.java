package gestionvols.ui;

import gestionvols.model.Entities.Utilisateur;
import java.awt.*;
import java.util.Optional;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** BF01 – S'authentifier (messages 1 et 2 du diagramme de séquence). */
public final class LoginFrame extends JFrame {
    private final JTextField login = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);

    public LoginFrame(AppContext ctx) {
        super("Authentification – Gestion des Vols");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Système de Gestion des Vols", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(new EmptyBorder(16, 10, 8, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(6, 24, 6, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.gridx = 0; g.gridy = 0; g.anchor = GridBagConstraints.WEST; form.add(new JLabel("Identifiant"), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; form.add(login, g);
        g.gridx = 0; g.gridy = 1; g.fill = GridBagConstraints.NONE; g.weightx = 0; form.add(new JLabel("Mot de passe"), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; form.add(password, g);

        JButton ok = new JButton("Se connecter");
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        btn.add(ok);

        JLabel hint = new JLabel("<html><center>Comptes de démonstration :<br>admin / admin123 &nbsp;•&nbsp; p001 / pilote123</center></html>",
                SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        JLabel mode = new JLabel(ctx.repo().description(), SwingConstants.CENTER);
        mode.setForeground(Color.GRAY);
        JPanel south = new JPanel(new GridLayout(0, 1, 0, 4));
        south.setBorder(new EmptyBorder(0, 10, 10, 10));
        south.add(btn); south.add(hint); south.add(mode);

        getContentPane().add(title, BorderLayout.NORTH);
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);

        Runnable submit = () -> {
            Optional<Utilisateur> u;
            try {
                u = ctx.auth().login(login.getText(), new String(password.getPassword()));
            } catch (gestionvols.dao.DaoException e) {
                Ui.error(this, e.getMessage());
                return;
            }
            if (u.isPresent()) {
                dispose();
                new MainFrame(ctx, u.get()).setVisible(true);
            } else {
                Ui.error(this, "Identifiant ou mot de passe incorrect.");
                password.setText("");
                password.requestFocusInWindow();
            }
        };
        ok.addActionListener(e -> submit.run());

        pack();
        setMinimumSize(new Dimension(400, getHeight()));
        setResizable(false);
        setLocationRelativeTo(null);
    }
}

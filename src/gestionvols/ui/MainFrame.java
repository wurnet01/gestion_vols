package gestionvols.ui;

import gestionvols.model.Entities;
import gestionvols.model.Entities.Utilisateur;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Fenêtre principale : Responsable des vols (tous les onglets) ou Pilote (planning seulement). */
public final class MainFrame extends JFrame {
    public MainFrame(AppContext ctx, Utilisateur user) {
        super("Système de Gestion des Vols");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        boolean admin = Entities.ADMIN.equals(user.role());
        JTabbedPane tabs = new JTabbedPane();
        Runnable refreshAll;

        if (admin) {
            VolPanel vols = new VolPanel(ctx);
            CompagniePanel comp = new CompagniePanel(ctx);
            AvionPanel av = new AvionPanel(ctx);
            PilotePanel pil = new PilotePanel(ctx);
            PlanningPanel plan = new PlanningPanel(ctx, null);
            tabs.addTab("Vols", vols);
            tabs.addTab("Compagnies", comp);
            tabs.addTab("Avions", av);
            tabs.addTab("Pilotes", pil);
            tabs.addTab("Planning des vols", plan);
            refreshAll = () -> { vols.refresh(); comp.refresh(); av.refresh(); pil.refresh(); plan.refresh(); };
            // Recharge l'onglet à chaque changement pour refléter les modifications faites ailleurs.
            tabs.addChangeListener(e -> {
                Component c = tabs.getSelectedComponent();
                if (c == vols) vols.refresh(); else if (c == comp) comp.refresh(); else if (c == av) av.refresh();
                else if (c == pil) pil.refresh(); else if (c == plan) plan.refresh();
            });
        } else if (user.idPilote() != null) {
            PlanningPanel plan = new PlanningPanel(ctx, user.idPilote());
            tabs.addTab("Mon planning", plan);
            refreshAll = plan::refresh;
        } else {
            tabs.addTab("Planning", new JLabel("Aucun pilote n'est associé à ce compte.", SwingConstants.CENTER));
            refreshAll = () -> { };
        }

        JLabel who = new JLabel("Connecté : " + user.login() + "  (" + (admin ? "Responsable des vols" : "Pilote") + ")");
        JButton logout = Ui.button("Déconnexion", () -> {
            dispose();
            new LoginFrame(ctx).setVisible(true);
        });
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(6, 10, 6, 10));
        header.add(who, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        JLabel status = new JLabel(ctx.repo().description());
        status.setBorder(new EmptyBorder(3, 10, 3, 10));
        status.setForeground(Color.GRAY);

        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(status, BorderLayout.SOUTH);

        setSize(1100, 600);
        setMinimumSize(new Dimension(900, 450));
        setLocationRelativeTo(null);
        refreshAll.run();
    }
}

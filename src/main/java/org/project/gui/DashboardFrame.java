package org.project.gui;
import org.project.model.User;
import org.project.repository.DocumentRepo;
import org.project.observer.DocumentObserver;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
public class DashboardFrame extends JFrame{
    private final User user;
    private final DocumentObserver guiObserver;
    private final Color SIDEBAR_COLOR = new Color(28, 39, 56);
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private final Color ACCENT_COLOR = new Color(59, 130, 246);

    private JLabel documentCountLabel;


    public DashboardFrame(User user) {
        this.user = user;
        this.guiObserver = new GuiNotificationObserver(this);

        DocumentRepo.getInstance().addObserver(guiObserver);
        setTitle("Document Management System");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        refreshStatistics();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                DocumentRepo.getInstance().removeObserver(guiObserver);
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DocumentRepo.getInstance().removeObserver(guiObserver);
            }
        });
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 20, 20));

        JLabel logo = new JLabel("DMS SYSTEM");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 21));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(50));

        JButton dashboardButton = createSidebarButton("Dashboard");
        JButton documentsButton = createSidebarButton("Documents");
        JButton logoutButton = createSidebarButton("Logout");

        dashboardButton.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "You are already on Dashboard")
        );

        documentsButton.addActionListener(e -> {

            JFrame documentsFrame = new JFrame("Documents Management");

            documentsFrame.setSize(950, 600);
            documentsFrame.setLocationRelativeTo(this);
            documentsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            documentsFrame.setContentPane(new DocumentsPanel(user));

            // Update dashboard count when documents window closes
            documentsFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    refreshStatistics();
                }
            });

            documentsFrame.setVisible(true);
        });


        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(documentsButton);

        sidebar.add(Box.createVerticalGlue());

        sidebar.add(logoutButton);

        return sidebar;
    }

    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(190, 45));
        button.setPreferredSize(new Dimension(190, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(SIDEBAR_COLOR);

        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createMainContent() {

        JPanel content = new JPanel(new BorderLayout(20, 25));
        content.setBackground(BACKGROUND_COLOR);
        content.setBorder(new EmptyBorder(35, 40, 35, 40));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(new Color(30, 41, 59));

        JLabel welcome = new JLabel(
                "Welcome back, " + user.getName() + "!"
        );
        welcome.setFont(new Font("Arial", Font.PLAIN, 16));
        welcome.setForeground(Color.GRAY);

        JLabel role = new JLabel("Document Management System");
        role.setFont(new Font("Arial", Font.PLAIN, 14));
        role.setForeground(ACCENT_COLOR);

        header.add(title);
        header.add(Box.createVerticalStrut(10));
        header.add(welcome);
        header.add(Box.createVerticalStrut(5));
        header.add(role);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        cardsPanel.setOpaque(false);

        JPanel documentsCard = createCard(
                "Total Documents",
                "0",
                "Stored in the system"
        );

        documentCountLabel = (JLabel) documentsCard.getClientProperty("valueLabel");

        JPanel usersCard = createCard(
                "Current User",
                user.getName(),
                "Logged in successfully"
        );

        cardsPanel.add(documentsCard);
        cardsPanel.add(usersCard);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(cardsPanel, BorderLayout.NORTH);

        content.add(header, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        return content;
    }

    private JPanel createCard(String title, String value, String description) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 235, 242)),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 30));
        valueLabel.setForeground(new Color(30, 41, 59));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        descriptionLabel.setForeground(Color.GRAY);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(descriptionLabel);

        card.putClientProperty("valueLabel", valueLabel);

        return card;
    }




    private void refreshStatistics() {

        int count = DocumentRepo.getInstance().getDocumentCount();

        if (documentCountLabel != null) {
            documentCountLabel.setText(String.valueOf(count));
        }
    }
}

package org.project.gui;
import org.project.factory.UserFactory;
import org.project.model.User;
import org.project.model.UserRole;

import javax.swing.*;
import java.awt.*;


public class LoginFrame extends JFrame {
    private JComboBox<UserRole> roleCombo;
    private JTextField nameField;

    public LoginFrame() {

        setTitle("Document Management System");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Document Management System");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to continue");
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(350, 40));

        roleCombo = new JComboBox<>(UserRole.values());
        roleCombo.setMaximumSize(new Dimension(350, 40));

        JButton loginButton = new JButton("Login");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(350, 40));

        loginButton.addActionListener(e -> login());

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(new JLabel("User Name"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(nameField);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(new JLabel("User Role"));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(roleCombo);
        mainPanel.add(Box.createVerticalStrut(25));
        mainPanel.add(loginButton);

        add(mainPanel);
    }

    private void login() {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name");
            return;
        }

        UserRole role = (UserRole) roleCombo.getSelectedItem();

        User user = UserFactory.createUser(
                1,
                name,
                role
        );

        new DashboardFrame(user).setVisible(true);
        dispose();
    }
}

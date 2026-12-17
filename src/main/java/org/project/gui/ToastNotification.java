
package org.project.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ToastNotification {

    public static void showToast(JFrame parent, String message) {

        JWindow window = new JWindow(parent);

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(new Color(35, 40, 45));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 75, 80)),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel icon = new JLabel("✓");
        icon.setFont(new Font("Arial", Font.BOLD, 22));
        icon.setForeground(new Color(80, 220, 130));

        JLabel text = new JLabel(message);
        text.setFont(new Font("Arial", Font.PLAIN, 14));
        text.setForeground(Color.WHITE);

        panel.add(icon, BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);

        window.add(panel);
        window.setSize(320, 75);
        window.setAlwaysOnTop(true);

        // Position at bottom-right of screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        int x = screenSize.width - window.getWidth() - 20;
        int y = screenSize.height - window.getHeight() - 50;

        window.setLocation(x, y);
        window.setVisible(true);

        // Auto-hide after 3 seconds
        Timer timer = new Timer(3000, e -> window.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}

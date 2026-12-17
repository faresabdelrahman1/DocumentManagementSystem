package org.project;

import org.project.database.DatabaseConnection;
import org.project.model.*;
import org.project.factory.*;
import org.project.repository.*;
import org.project.service.*;
import org.project.observer.*;
import org.project.decorator.*;




import org.project.gui.LoginFrame;

import javax.swing.SwingUtilities;

        public class Main {
            public static void main(String[] args) {
                SwingUtilities.invokeLater(() -> {
                    new LoginFrame().setVisible(true);
                });

//                DatabaseConnection.testConnection();
            }
        }


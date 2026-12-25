
package com.roomlensar;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.roomlensar.ui.ProjectHomeScreen;

public class App {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {

            ProjectHomeScreen home =
                    new ProjectHomeScreen();

            home.setVisible(true);

        });
    }
}

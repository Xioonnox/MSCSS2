package com.musicschool;

import com.musicschool.ui.MainFrame;
import com.musicschool.util.FileDb;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        try {
            FileDb.seedIfNew();   // creates the data folder with starter instruments and rooms
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Cannot create the data folder:\n" + e.getMessage(),
                    "Storage error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

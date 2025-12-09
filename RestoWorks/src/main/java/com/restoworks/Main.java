package com.restoworks;

import com.formdev.flatlaf.FlatLightLaf;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Устанавливаем современную тему
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("Ошибка загрузки темы: " + e.getMessage());
        }

        // Запускаем приложение в потоке Swing
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}

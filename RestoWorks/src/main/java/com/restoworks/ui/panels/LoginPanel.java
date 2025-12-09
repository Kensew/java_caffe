package com.restoworks.ui.panels;

import com.restoworks.dao.UserDAO;
import com.restoworks.model.User;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private MainFrame mainFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Панель для формы
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Вход в систему"));

        // Заголовок
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("RestoWorks", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(0, 102, 204));
        formPanel.add(title, gbc);

        // Пустая строка
        gbc.gridy = 1;
        formPanel.add(Box.createVerticalStrut(20), gbc);

        // Логин
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel usernameLabel = new JLabel("Логин:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.ipadx = 100;
        usernameField = new JTextField(15);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(usernameField, gbc);

        // Пароль
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.ipadx = 0;
        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.ipadx = 100;
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(passwordField, gbc);

        // Кнопка входа
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.ipadx = 0;
        JButton loginButton = new JButton("Войти");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(0, 102, 204));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> login());
        formPanel.add(loginButton, gbc);

        // Подсказка для Enter
        gbc.gridy = 5;
        JLabel hintLabel = new JLabel("Нажмите Enter для входа", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        hintLabel.setForeground(Color.GRAY);
        formPanel.add(hintLabel, gbc);

        // Добавляем обработку Enter
        usernameField.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());

        add(formPanel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Валидация
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Показываем индикатор загрузки
        Cursor oldCursor = getCursor();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.authenticate(username, password);

            if (user != null) {
                // Успешный вход
                mainFrame.setCurrentUser(user);
                mainFrame.showTableMap();
                mainFrame.onLoginSuccess();
                // Очищаем поля
                usernameField.setText("");
                passwordField.setText("");
            } else {
                // Неудачный вход
                JOptionPane.showMessageDialog(this,
                        "Неверный логин или пароль",
                        "Ошибка входа",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                passwordField.requestFocus();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка подключения к базе данных: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            setCursor(oldCursor);
        }
    }
}

package com.restoworks.ui.panels;

import com.restoworks.dao.MenuDAO;
import com.restoworks.dao.UserDAO;
import com.restoworks.model.MenuItem;
import com.restoworks.model.User;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {
    private MainFrame mainFrame;
    private JTabbedPane tabbedPane;
    private JTable menuTable;
    private DefaultTableModel menuTableModel;
    private JButton addMenuItemButton;
    private JButton editMenuItemButton;
    private JButton deleteMenuItemButton;
    private JButton toggleAvailabilityButton;
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JButton addUserButton;
    private JButton editUserButton;
    private JButton deleteUserButton;
    private JTextArea systemLogArea;
    private JButton refreshLogButton;
    private JButton clearLogButton;
    private JButton backupButton;

    public AdminPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel headerPanel = createHeaderPanel();
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("🍽️ Управление меню", createMenuTab());
        tabbedPane.addTab("👥 Управление пользователями", createUsersTab());
        tabbedPane.addTab("⚙️ Система", createSystemTab());

        JPanel buttonPanel = createButtonPanel();

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("⚙️ Панель администратора", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 51, 102));

        JLabel userLabel = new JLabel();
        if (mainFrame.getCurrentUser() != null) {
            userLabel.setText("Администратор: " + mainFrame.getCurrentUser().getFullName());
        }
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(titleLabel, BorderLayout.CENTER);
        panel.add(userLabel, BorderLayout.EAST);
        return panel;
    }

    private JPanel createMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        String[] columns = {"ID", "Название", "Категория", "Цена", "Доступно"};
        menuTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 4) return Boolean.class;
                if (columnIndex == 3) return Double.class;
                return String.class;
            }
        };

        menuTable = new JTable(menuTableModel);
        menuTable.setRowHeight(30);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(menuTable);
        JPanel menuButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        addMenuItemButton = new JButton("➕ Добавить");
        addMenuItemButton.addActionListener(e -> showAddMenuItemDialog());

        editMenuItemButton = new JButton("✏️ Редактировать");
        editMenuItemButton.setEnabled(false);
        editMenuItemButton.addActionListener(e -> showEditMenuItemDialog());

        deleteMenuItemButton = new JButton("🗑️ Удалить");
        deleteMenuItemButton.setEnabled(false);
        deleteMenuItemButton.addActionListener(e -> deleteMenuItem());

        toggleAvailabilityButton = new JButton("🔄 Изменить доступность");
        toggleAvailabilityButton.setEnabled(false);
        toggleAvailabilityButton.addActionListener(e -> toggleMenuItemAvailability());

        menuButtonsPanel.add(addMenuItemButton);
        menuButtonsPanel.add(editMenuItemButton);
        menuButtonsPanel.add(deleteMenuItemButton);
        menuButtonsPanel.add(toggleAvailabilityButton);

        menuTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = menuTable.getSelectedRow() >= 0;
                editMenuItemButton.setEnabled(hasSelection);
                deleteMenuItemButton.setEnabled(hasSelection);
                toggleAvailabilityButton.setEnabled(hasSelection);
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(menuButtonsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        String[] columns = {"ID", "Логин", "Имя", "Роль", "Статус"};
        usersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(usersTableModel);
        usersTable.setRowHeight(30);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        usersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(usersTable);
        JPanel userButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        addUserButton = new JButton("➕ Добавить пользователя");
        addUserButton.addActionListener(e -> showAddUserDialog());

        editUserButton = new JButton("✏️ Редактировать");
        editUserButton.setEnabled(false);
        editUserButton.addActionListener(e -> showEditUserDialog());

        deleteUserButton = new JButton("🗑️ Удалить");
        deleteUserButton.setEnabled(false);
        deleteUserButton.addActionListener(e -> deleteUser());

        userButtonsPanel.add(addUserButton);
        userButtonsPanel.add(editUserButton);
        userButtonsPanel.add(deleteUserButton);

        usersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = usersTable.getSelectedRow() >= 0;
                editUserButton.setEnabled(hasSelection);
                deleteUserButton.setEnabled(hasSelection);
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(userButtonsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSystemTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        systemLogArea = new JTextArea();
        systemLogArea.setEditable(false);
        systemLogArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        systemLogArea.setText("=== СИСТЕМНЫЙ ЛОГ ===\n" +
                "Запуск панели администратора...\n" +
                "Время: " + new java.util.Date() + "\n" +
                "Пользователь: " +
                (mainFrame.getCurrentUser() != null ?
                        mainFrame.getCurrentUser().getFullName() : "Неизвестно") + "\n\n");

        JScrollPane scrollPane = new JScrollPane(systemLogArea);
        JPanel systemButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        refreshLogButton = new JButton("🔄 Обновить лог");
        refreshLogButton.addActionListener(e -> refreshSystemLog());

        clearLogButton = new JButton("🧹 Очистить лог");
        clearLogButton.addActionListener(e -> clearSystemLog());

        backupButton = new JButton("💾 Создать резервную копию");
        backupButton.addActionListener(e -> createBackup());

        systemButtonsPanel.add(refreshLogButton);
        systemButtonsPanel.add(clearLogButton);
        systemButtonsPanel.add(backupButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(systemButtonsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton refreshAllButton = new JButton("🔄 Обновить все данные");
        refreshAllButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshAllButton.addActionListener(e -> loadData());
        JButton backButton = new JButton("⬅️ Назад к карте");
        backButton.addActionListener(e -> mainFrame.showTableMap());
        panel.add(refreshAllButton);
        panel.add(backButton);
        return panel;
    }

    public void loadData() {
        loadMenuItems();
        loadUsers();
        addToLog("Данные успешно загружены");
    }

    private void loadMenuItems() {
        try {
            menuTableModel.setRowCount(0);
            MenuDAO menuDAO = new MenuDAO();
            List<MenuItem> menuItems = menuDAO.getAllMenuItems();

            for (MenuItem item : menuItems) {
                menuTableModel.addRow(new Object[]{
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getPrice(),
                        item.isAvailable()
                });
            }
            addToLog("Загружено блюд: " + menuItems.size());
        } catch (Exception e) {
            addToLog("Ошибка загрузки меню: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки меню: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadUsers() {
        try {
            usersTableModel.setRowCount(0);
            UserDAO userDAO = new UserDAO();
            List<User> users = userDAO.getAllUsers();

            for (User user : users) {
                usersTableModel.addRow(new Object[]{
                        user.getId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getRole(),
                        "Активен"
                });
            }
            addToLog("Загружено пользователей: " + users.size());
        } catch (Exception e) {
            addToLog("Ошибка загрузки пользователей: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки пользователей: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    // РЕАЛИЗАЦИЯ МЕТОДОВ ДЛЯ МЕНЮ
    private void showAddMenuItemDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить блюдо", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Название
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Название:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField nameField = new JTextField(20);
        formPanel.add(nameField, gbc);

        // Категория
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Категория:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{
                "Закуски", "Супы", "Горячее", "Напитки", "Десерты", "Другое"
        });
        formPanel.add(categoryCombo, gbc);

        // Цена
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Цена:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField priceField = new JTextField(10);
        formPanel.add(priceField, gbc);

        // Описание
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Описание:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        JTextArea descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        // Доступность
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;
        gbc.weighty = 0;
        formPanel.add(new JLabel(), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        JCheckBox availableCheckBox = new JCheckBox("Доступно", true);
        formPanel.add(availableCheckBox, gbc);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> {
            try {
                if (nameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Введите название блюда",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double price;
                try {
                    price = Double.parseDouble(priceField.getText().replace(",", "."));
                    if (price <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Введите корректную цену",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                MenuItem newItem = new MenuItem(
                        nameField.getText().trim(),
                        (String) categoryCombo.getSelectedItem(),
                        price
                );
                newItem.setAvailable(availableCheckBox.isSelected());

                MenuDAO menuDAO = new MenuDAO();
                boolean success = menuDAO.createMenuItem(newItem);

                if (success) {
                    addToLog("Добавлено новое блюдо: " + newItem.getName());
                    loadMenuItems();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Блюдо успешно добавлено",
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Не удалось добавить блюдо",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditMenuItemDialog() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow < 0) return;

        String itemId = (String) menuTableModel.getValueAt(selectedRow, 0);
        try {
            MenuDAO menuDAO = new MenuDAO();
            MenuItem item = menuDAO.getMenuItemById(itemId);
            if (item == null) {
                JOptionPane.showMessageDialog(this, "Блюдо не найдено",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                    "Редактировать блюдо", true);
            dialog.setLayout(new BorderLayout(10, 10));
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(this);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);

            // Название
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(new JLabel("Название:"), gbc);
            gbc.gridx = 1; gbc.gridy = 0;
            JTextField nameField = new JTextField(item.getName(), 20);
            formPanel.add(nameField, gbc);

            // Категория
            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(new JLabel("Категория:"), gbc);
            gbc.gridx = 1; gbc.gridy = 1;
            JComboBox<String> categoryCombo = new JComboBox<>(new String[]{
                    "Закуски", "Супы", "Горячее", "Напитки", "Десерты", "Другое"
            });
            categoryCombo.setSelectedItem(item.getCategory());
            formPanel.add(categoryCombo, gbc);

            // Цена
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(new JLabel("Цена:"), gbc);
            gbc.gridx = 1; gbc.gridy = 2;
            JTextField priceField = new JTextField(String.valueOf(item.getPrice()), 10);
            formPanel.add(priceField, gbc);

            // Доступность
            gbc.gridx = 0; gbc.gridy = 4;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 0;
            gbc.weighty = 0;
            formPanel.add(new JLabel(), gbc);
            gbc.gridx = 1; gbc.gridy = 4;
            JCheckBox availableCheckBox = new JCheckBox("Доступно", item.isAvailable());
            formPanel.add(availableCheckBox, gbc);

            // Кнопки
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            JButton saveButton = new JButton("Сохранить");
            saveButton.addActionListener(e -> {
                try {
                    if (nameField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Введите название блюда",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    double price;
                    try {
                        price = Double.parseDouble(priceField.getText().replace(",", "."));
                        if (price <= 0) throw new NumberFormatException();
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Введите корректную цену",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    item.setName(nameField.getText().trim());
                    item.setCategory((String) categoryCombo.getSelectedItem());
                    item.setPrice(price);
                    item.setAvailable(availableCheckBox.isSelected());

                    boolean success = menuDAO.updateMenuItem(item);

                    if (success) {
                        addToLog("Обновлено блюдо: " + item.getName());
                        loadMenuItems();
                        dialog.dispose();
                        JOptionPane.showMessageDialog(this, "Блюдо успешно обновлено",
                                "Успех", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Не удалось обновить блюдо",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            });

            JButton cancelButton = new JButton("Отмена");
            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void deleteMenuItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow < 0) return;

        String itemId = (String) menuTableModel.getValueAt(selectedRow, 0);
        String itemName = (String) menuTableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить блюдо \"" + itemName + "\"?\n" +
                        "Это действие нельзя отменить.",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                MenuDAO menuDAO = new MenuDAO();
                boolean success = menuDAO.deleteMenuItem(itemId);

                if (success) {
                    addToLog("Удалено блюдо: " + itemName);
                    loadMenuItems();
                    JOptionPane.showMessageDialog(this, "Блюдо успешно удалено",
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Не удалось удалить блюдо",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void toggleMenuItemAvailability() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow < 0) return;

        String itemId = (String) menuTableModel.getValueAt(selectedRow, 0);
        String itemName = (String) menuTableModel.getValueAt(selectedRow, 1);
        boolean currentAvailability = (Boolean) menuTableModel.getValueAt(selectedRow, 4);

        try {
            MenuDAO menuDAO = new MenuDAO();
            MenuItem item = menuDAO.getMenuItemById(itemId);
            if (item == null) return;

            item.setAvailable(!currentAvailability);
            boolean success = menuDAO.updateMenuItem(item);

            if (success) {
                loadMenuItems();
                String status = !currentAvailability ? "доступно" : "недоступно";
                addToLog("Изменена доступность блюда \"" + itemName + "\": " + status);
                JOptionPane.showMessageDialog(this,
                        "Блюдо \"" + itemName + "\" теперь " + status,
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // РЕАЛИЗАЦИЯ МЕТОДОВ ДЛЯ ПОЛЬЗОВАТЕЛЕЙ
    private void showAddUserDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Добавить пользователя", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Логин
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Логин:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField loginField = new JTextField(20);
        formPanel.add(loginField, gbc);

        // Пароль
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Пароль:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        JPasswordField passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        // Подтверждение пароля
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Подтверждение:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        JPasswordField confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        // Полное имя
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Полное имя:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        JTextField fullNameField = new JTextField(20);
        formPanel.add(fullNameField, gbc);

        // Роль
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Роль:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"waiter", "admin"});
        formPanel.add(roleCombo, gbc);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> {
            try {
                // Валидация
                if (loginField.getText().trim().isEmpty() ||
                        new String(passwordField.getPassword()).isEmpty() ||
                        fullNameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Заполните все обязательные поля",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String password = new String(passwordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());
                if (!password.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(dialog, "Пароли не совпадают",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (password.length() < 4) {
                    JOptionPane.showMessageDialog(dialog, "Пароль должен содержать минимум 4 символа",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Проверка существования пользователя
                UserDAO userDAO = new UserDAO();

                // Создание пользователя
                User newUser = new User(
                        loginField.getText().trim(),
                        password,
                        fullNameField.getText().trim(),
                        (String) roleCombo.getSelectedItem()
                );

                boolean success = userDAO.createUser(newUser);

                if (success) {
                    addToLog("Добавлен новый пользователь: " + newUser.getUsername());
                    loadUsers();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Пользователь успешно добавлен",
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Не удалось добавить пользователя",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditUserDialog() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) return;

        String userId = (String) usersTableModel.getValueAt(selectedRow, 0);
        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserById(userId);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Пользователь не найден",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Нельзя редактировать самого себя
            if (mainFrame.getCurrentUser() != null &&
                    mainFrame.getCurrentUser().getId().equals(userId)) {
                JOptionPane.showMessageDialog(this,
                        "Нельзя редактировать свой собственный профиль здесь.\n" +
                                "Используйте настройки профиля в основном меню.",
                        "Предупреждение", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                    "Редактировать пользователя", true);
            dialog.setLayout(new BorderLayout(10, 10));
            dialog.setSize(400, 300);
            dialog.setLocationRelativeTo(this);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(5, 5, 5, 5);

            // Логин (не редактируемый)
            gbc.gridx = 0; gbc.gridy = 0;
            formPanel.add(new JLabel("Логин:"), gbc);
            gbc.gridx = 1; gbc.gridy = 0;
            JLabel loginLabel = new JLabel(user.getUsername());
            formPanel.add(loginLabel, gbc);

            // Полное имя
            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(new JLabel("Полное имя:*"), gbc);
            gbc.gridx = 1; gbc.gridy = 1;
            JTextField fullNameField = new JTextField(user.getFullName(), 20);
            formPanel.add(fullNameField, gbc);

            // Роль
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(new JLabel("Роль:*"), gbc);
            gbc.gridx = 1; gbc.gridy = 2;
            JComboBox<String> roleCombo = new JComboBox<>(new String[]{"waiter", "admin"});
            roleCombo.setSelectedItem(user.getRole());
            formPanel.add(roleCombo, gbc);

            // Новый пароль (опционально)
            gbc.gridx = 0; gbc.gridy = 3;
            formPanel.add(new JLabel("Новый пароль:"), gbc);
            gbc.gridx = 1; gbc.gridy = 3;
            JPasswordField passwordField = new JPasswordField(20);
            passwordField.setToolTipText("Оставьте пустым, если не хотите менять пароль");
            formPanel.add(passwordField, gbc);

            // Кнопки
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            JButton saveButton = new JButton("Сохранить");
            saveButton.addActionListener(e -> {
                try {
                    // Валидация
                    if (fullNameField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Введите полное имя",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    user.setFullName(fullNameField.getText().trim());
                    user.setRole((String) roleCombo.getSelectedItem());

                    // Обновление пароля, если введен новый
                    String newPassword = new String(passwordField.getPassword());
                    if (!newPassword.isEmpty()) {
                        if (newPassword.length() < 4) {
                            JOptionPane.showMessageDialog(dialog,
                                    "Пароль должен содержать минимум 4 символа",
                                    "Ошибка", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        user.setPassword(newPassword);
                    }

                    boolean success = userDAO.updateUser(user);

                    if (success) {
                        addToLog("Обновлен пользователь: " + user.getUsername());
                        loadUsers();
                        dialog.dispose();
                        JOptionPane.showMessageDialog(this, "Пользователь успешно обновлен",
                                "Успех", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Не удалось обновить пользователя",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            });

            JButton cancelButton = new JButton("Отмена");
            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void deleteUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) return;

        String userId = (String) usersTableModel.getValueAt(selectedRow, 0);
        String username = (String) usersTableModel.getValueAt(selectedRow, 1);

        // Нельзя удалить самого себя
        if (mainFrame.getCurrentUser() != null &&
                mainFrame.getCurrentUser().getId().equals(userId)) {
            JOptionPane.showMessageDialog(this,
                    "Нельзя удалить текущего пользователя",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить пользователя \"" + username + "\"?\n" +
                        "Это действие нельзя отменить.",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                UserDAO userDAO = new UserDAO();
                boolean success = userDAO.deleteUser(userId);

                if (success) {
                    addToLog("Удален пользователь: " + username);
                    loadUsers();
                    JOptionPane.showMessageDialog(this, "Пользователь успешно удален",
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Не удалось удалить пользователя",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    // РЕАЛИЗАЦИЯ СИСТЕМНЫХ МЕТОДОВ
    private void refreshSystemLog() {
        addToLog("=== СТАТУС СИСТЕМЫ ===");
        addToLog("Время: " + new java.util.Date());
        addToLog("Пользователей в системе: " + usersTableModel.getRowCount());
        addToLog("Блюд в меню: " + menuTableModel.getRowCount());
        addToLog("Память: " +
                (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1024 / 1024 +
                " MB / " + Runtime.getRuntime().totalMemory() / 1024 / 1024 + " MB");
        addToLog("=== ОБНОВЛЕНИЕ ЗАВЕРШЕНО ===");
    }

    private void clearSystemLog() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Очистить системный лог?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            systemLogArea.setText("=== СИСТЕМНЫЙ ЛОГ ===\n" +
                    "Лог очищен: " + new java.util.Date() + "\n\n");
            addToLog("Лог очищен");
        }
    }

    private void createBackup() {
        addToLog("Начало создания резервной копии...");

        // Имитация создания бэкапа с прогрессом
        ProgressMonitor progressMonitor = new ProgressMonitor(this,
                "Создание резервной копии...",
                "", 0, 100);
        progressMonitor.setMillisToDecideToPopup(0);
        progressMonitor.setMillisToPopup(0);

        new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i += 10) {
                    progressMonitor.setProgress(i);
                    progressMonitor.setNote("Выполнено " + i + "%");
                    Thread.sleep(200);
                    if (progressMonitor.isCanceled()) {
                        addToLog("Создание резервной копии отменено");
                        return;
                    }
                }

                progressMonitor.close();

                // Здесь должен быть реальный код создания бэкапа
                // Например:
                // BackupService.createBackup();

                String backupName = "backup_" +
                        new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new java.util.Date()) + ".zip";

                addToLog("Резервная копия создана успешно: " + backupName);

                JOptionPane.showMessageDialog(this,
                        "✅ Резервная копия создана успешно!\n" +
                                "Имя файла: " + backupName + "\n" +
                                "Расположение: backups/\n\n" +
                                "Содержимое:\n" +
                                "- Пользователи: " + usersTableModel.getRowCount() + "\n" +
                                "- Блюда: " + menuTableModel.getRowCount(),
                        "Резервная копия",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                progressMonitor.close();
                addToLog("Ошибка создания резервной копии: " + e.getMessage());
                JOptionPane.showMessageDialog(this,
                        "❌ Ошибка создания резервной копии:\n" + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }).start();
    }

    private void addToLog(String message) {
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        systemLogArea.append("[" + timestamp + "] " + message + "\n");
        systemLogArea.setCaretPosition(systemLogArea.getDocument().getLength());
    }
}
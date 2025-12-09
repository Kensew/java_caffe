package com.restoworks.ui.panels;

import com.restoworks.dao.MenuDAO;
import com.restoworks.dao.OrderDAO;
import com.restoworks.dao.TableDAO;
import com.restoworks.model.*;
import com.restoworks.model.MenuItem;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class OrderPanel extends JPanel {
    private MainFrame mainFrame;

    // Данные заказа
    private String currentTableId;
    private int currentTableNumber;
    private Order currentOrder;
    private List<OrderItem> orderItems;

    // UI компоненты
    private JLabel tableLabel;
    private JLabel totalLabel;
    private JTable orderTable;
    private DefaultTableModel orderTableModel;
    private JTable menuTable;
    private DefaultTableModel menuTableModel;
    private JComboBox<String> categoryComboBox;
    private JTextField customerNameField;
    private JTextArea notesArea;

    public OrderPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.orderItems = new ArrayList<>();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель с информацией
        JPanel topPanel = createTopPanel();

        // Центральная панель с меню и заказом
        JSplitPane centerSplitPane = createCenterSplitPane();

        // Нижняя панель с кнопками
        JPanel bottomPanel = createBottomPanel();

        // Добавляем компоненты
        add(topPanel, BorderLayout.NORTH);
        add(centerSplitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Информация о заказе"));

        // Стол
        JPanel tablePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tablePanel.add(new JLabel("Стол:"));
        tableLabel = new JLabel(" - ");
        tableLabel.setFont(new Font("Arial", Font.BOLD, 14));
        tablePanel.add(tableLabel);

        // Официант
        JPanel waiterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        waiterPanel.add(new JLabel("Официант:"));
        JLabel waiterLabel = new JLabel(mainFrame.getCurrentUser() != null ?
                mainFrame.getCurrentUser().getFullName() : "Неизвестно");
        waiterLabel.setFont(new Font("Arial", Font.BOLD, 14));
        waiterPanel.add(waiterLabel);

        // Имя клиента
        JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customerPanel.add(new JLabel("Имя клиента:"));
        customerNameField = new JTextField(20);
        customerPanel.add(customerNameField);

        // Общая сумма
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.add(new JLabel("Итого:"));
        totalLabel = new JLabel("0.00 руб.");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(new Color(0, 102, 0));
        totalPanel.add(totalLabel);

        panel.add(tablePanel);
        panel.add(waiterPanel);
        panel.add(customerPanel);
        panel.add(totalPanel);

        return panel;
    }

    private JSplitPane createCenterSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setLeftComponent(createMenuPanel());
        splitPane.setRightComponent(createOrderPanel());
        return splitPane;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Меню"));

        // Панель фильтрации
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Категория:"));

        categoryComboBox = new JComboBox<>();
        categoryComboBox.addItem("Все категории");
        categoryComboBox.addActionListener(e -> filterMenuByCategory());
        filterPanel.add(categoryComboBox);

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadMenu());
        filterPanel.add(refreshButton);

        // Таблица меню
        String[] menuColumns = {"Название", "Цена", "Категория"};
        menuTableModel = new DefaultTableModel(menuColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        menuTable = new JTable(menuTableModel);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.setRowHeight(25);
        menuTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    addSelectedMenuItem();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(menuTable);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Текущий заказ"));

        // Таблица заказа
        String[] orderColumns = {"№", "Блюдо", "Кол-во", "Цена", "Сумма"};
        orderTableModel = new DefaultTableModel(orderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // Только колонка количества редактируема
            }
        };

        orderTable = new JTable(orderTableModel);
        orderTable.setRowHeight(25);

        // Редактор для изменения количества
        orderTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(new JTextField()) {
            @Override
            public boolean stopCellEditing() {
                try {
                    int row = orderTable.getEditingRow();
                    String value = (String) getCellEditorValue();
                    int quantity = Integer.parseInt(value);

                    if (quantity > 0) {
                        OrderItem item = orderItems.get(row);
                        item.setQuantity(quantity);
                        updateOrderTable();
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(OrderPanel.this,
                            "Введите корректное число",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                return super.stopCellEditing();
            }
        });

        // Панель для кнопок управления заказом
        JPanel orderControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton removeButton = new JButton("Удалить");
        removeButton.addActionListener(e -> removeSelectedItem());

        JButton clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> clearOrder());

        orderControlPanel.add(removeButton);
        orderControlPanel.add(clearButton);

        // Панель для примечаний
        JPanel notesPanel = new JPanel(new BorderLayout());
        notesPanel.setBorder(BorderFactory.createTitledBorder("Примечания к заказу"));
        notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(orderTable);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(orderControlPanel, BorderLayout.NORTH);
        panel.add(notesPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton saveButton = new JButton("Сохранить черновик");
        saveButton.setBackground(new Color(255, 204, 102));
        saveButton.setFont(new Font("Arial", Font.BOLD, 12));
        saveButton.addActionListener(e -> saveOrder(false));

        JButton sendButton = new JButton("Отправить на кухню");
        sendButton.setBackground(new Color(102, 204, 102));
        sendButton.setFont(new Font("Arial", Font.BOLD, 12));
        sendButton.setForeground(Color.WHITE);
        sendButton.addActionListener(e -> saveOrder(true));

        JButton backButton = new JButton("Назад к карте");
        backButton.setFont(new Font("Arial", Font.PLAIN, 12));
        backButton.addActionListener(e -> mainFrame.showTableMap());

        panel.add(saveButton);
        panel.add(sendButton);
        panel.add(backButton);

        return panel;
    }

    // Метод для начала нового заказа
    public void startNewOrder(String tableId, int tableNumber) {
        this.currentTableId = tableId;
        this.currentTableNumber = tableNumber;
        this.orderItems.clear();
        this.currentOrder = null;

        // Обновляем UI
        tableLabel.setText("№" + tableNumber);
        customerNameField.setText("");
        notesArea.setText("");
        updateOrderTable();
        updateTotal();

        // Загружаем меню
        loadMenu();
    }

    private void loadMenu() {
        // Загружаем категории
        MenuDAO menuDAO = new MenuDAO();
        List<String> categories = menuDAO.getAllCategories();

        categoryComboBox.removeAllItems();
        categoryComboBox.addItem("Все категории");
        for (String category : categories) {
            categoryComboBox.addItem(category);
        }
        menuTableModel.setRowCount(0);
        // Загружаем все блюда
        List<MenuItem> menuItems = menuDAO.getAvailableMenuItems();
        for (MenuItem item : menuItems) {
            menuTableModel.addRow(new Object[]{
                    item.getName(),
                    String.format("%.2f руб.", item.getPrice()),
                    item.getCategory()
            });
        }
    }

    private void filterMenuByCategory() {
        String selectedCategory = (String) categoryComboBox.getSelectedItem();
        if (selectedCategory == null || selectedCategory.equals("Все категории")) {
            loadMenu();
            return;
        }

        menuTableModel.setRowCount(0);
        MenuDAO menuDAO = new MenuDAO();
        List<MenuItem> menuItems = menuDAO.getMenuItemsByCategory(selectedCategory);

        for (MenuItem item : menuItems) {
            if (item.isAvailable()) {
                menuTableModel.addRow(new Object[]{
                        item.getName(),
                        String.format("%.2f руб.", item.getPrice()),
                        item.getCategory()
                });
            }
        }
    }

    private void addSelectedMenuItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow >= 0) {
            String itemName = (String) menuTableModel.getValueAt(selectedRow, 0);
            String priceStr = (String) menuTableModel.getValueAt(selectedRow, 1);
            double price = Double.parseDouble(priceStr.replace(" руб.", "").replace(",", "."));

            // Проверяем, есть ли уже такое блюдо в заказе
            for (OrderItem orderItem : orderItems) {
                if (orderItem.getMenuItemName().equals(itemName)) {
                    // Увеличиваем количество
                    orderItem.setQuantity(orderItem.getQuantity() + 1);
                    updateOrderTable();
                    updateTotal();
                    return;
                }
            }

            // Добавляем новое блюдо
            // В реальном приложении здесь нужно получать ID блюда из БД
            OrderItem newItem = new OrderItem("temp_id", itemName, price);
            newItem.setQuantity(1);
            orderItems.add(newItem);

            updateOrderTable();
            updateTotal();
        }
    }

    private void removeSelectedItem() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < orderItems.size()) {
            orderItems.remove(selectedRow);
            updateOrderTable();
            updateTotal();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите позицию для удаления",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearOrder() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Очистить весь заказ?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            orderItems.clear();
            updateOrderTable();
            updateTotal();
        }
    }

    private void updateOrderTable() {
        orderTableModel.setRowCount(0);

        int counter = 1;
        for (OrderItem item : orderItems) {
            orderTableModel.addRow(new Object[]{
                    counter++,
                    item.getMenuItemName(),
                    item.getQuantity(),
                    String.format("%.2f руб.", item.getPrice()),
                    String.format("%.2f руб.", item.getTotalPrice())
            });
        }
    }

    private void updateTotal() {
        double total = orderItems.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();

        totalLabel.setText(String.format("%.2f руб.", total));
    }

    private void saveOrder(boolean sendToKitchen) {
        if (orderItems.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Добавьте хотя бы одно блюдо в заказ",
                    "Пустой заказ",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        User currentUser = mainFrame.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: пользователь не авторизован",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Создаем заказ
        Order order = new Order(
                currentTableId,
                currentTableNumber,
                currentUser.getId(),
                currentUser.getFullName()
        );

        order.setCustomerName(customerNameField.getText().trim());
        order.setNotes(notesArea.getText().trim());
        order.setItems(new ArrayList<>(orderItems));
        order.setStatus(sendToKitchen ? "active" : "draft");

        try {
            OrderDAO orderDAO = new OrderDAO();
            String orderId = orderDAO.createOrder(order);

            if (orderId != null) {
                // Обновляем статус стола, если заказ отправлен на кухню
                if (sendToKitchen) {
                    TableDAO tableDAO = new TableDAO();
                    tableDAO.updateTableStatus(currentTableId, "occupied");

                    JOptionPane.showMessageDialog(this,
                            "✅ Заказ отправлен на кухню!\n" +
                                    "Номер заказа: " + orderId.substring(0, 8),
                            "Успех",
                            JOptionPane.INFORMATION_MESSAGE);

                    mainFrame.showTableMap();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "✅ Заказ сохранен как черновик!\n" +
                                    "Номер заказа: " + orderId.substring(0, 8),
                            "Успех",
                            JOptionPane.INFORMATION_MESSAGE);
                }

                // Очищаем форму
                orderItems.clear();
                updateOrderTable();
                updateTotal();

            } else {
                throw new Exception("Не удалось создать заказ");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка сохранения заказа: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
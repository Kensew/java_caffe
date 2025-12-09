package com.restoworks.ui.panels;

import com.restoworks.dao.OrderDAO;
import com.restoworks.model.Order;
import com.restoworks.model.OrderItem;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

public class OrderListPanel extends JPanel {
    private MainFrame mainFrame;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JButton refreshButton;
    private JButton viewDetailsButton;
    private JButton payButton;
    private JButton backButton;

    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public OrderListPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
        loadOrders();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Заголовок
        JPanel headerPanel = createHeaderPanel();

        // Таблица заказов
        JPanel tablePanel = createTablePanel();

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();

        // Статус бар
        JPanel statusPanel = createStatusPanel();

        // Добавляем компоненты
        add(headerPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        add(statusPanel, BorderLayout.WEST);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Заголовок
        JLabel titleLabel = new JLabel("📋 Список заказов", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 51, 102));

        // Подзаголовок с фильтрами
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JLabel filterLabel = new JLabel("Статус:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JComboBox<String> statusFilter = new JComboBox<>(new String[]{
                "Все заказы", "Активные", "Черновики", "Закрытые"
        });
        statusFilter.addActionListener(e -> filterOrders((String) statusFilter.getSelectedItem()));

        filterPanel.add(filterLabel);
        filterPanel.add(statusFilter);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(filterPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Заказы"));

        // Создаем таблицу
        String[] columns = {
                "ID", "Стол", "Клиент", "Позиций", "Сумма", "Статус", "Создан", "Официант"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 3 || columnIndex == 4 ? Integer.class : String.class;
            }
        };

        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.setAutoCreateRowSorter(true);
        ordersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        ordersTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Настраиваем ширину колонок
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
        ordersTable.getColumnModel().getColumn(1).setPreferredWidth(50);  // Стол
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Клиент
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(60);  // Позиций
        ordersTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Сумма
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Статус
        ordersTable.getColumnModel().getColumn(6).setPreferredWidth(100); // Создан
        ordersTable.getColumnModel().getColumn(7).setPreferredWidth(120); // Официант

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        // Кнопка обновления
        refreshButton = new JButton("🔄 Обновить");
        refreshButton.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshButton.addActionListener(e -> loadOrders());

        // Кнопка просмотра деталей
        viewDetailsButton = new JButton("👁️ Просмотр");
        viewDetailsButton.setFont(new Font("Arial", Font.PLAIN, 12));
        viewDetailsButton.setEnabled(false);
        viewDetailsButton.addActionListener(e -> viewOrderDetails());

        // Кнопка оплаты
        payButton = new JButton("💳 Оплатить");
        payButton.setFont(new Font("Arial", Font.PLAIN, 12));
        payButton.setBackground(new Color(0, 153, 0));
        payButton.setForeground(Color.WHITE);
        payButton.setEnabled(false);
        payButton.addActionListener(e -> paySelectedOrder());

        // Кнопка закрытия заказа
        JButton closeButton = new JButton("✅ Закрыть");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 12));
        closeButton.setBackground(new Color(102, 178, 255));
        closeButton.setForeground(Color.WHITE);
        closeButton.addActionListener(e -> closeSelectedOrder());

        // Кнопка возврата
        backButton = new JButton("⬅️ Назад");
        backButton.setFont(new Font("Arial", Font.PLAIN, 12));
        backButton.addActionListener(e -> mainFrame.showTableMap());

        panel.add(refreshButton);
        panel.add(viewDetailsButton);
        panel.add(payButton);
        panel.add(closeButton);
        panel.add(backButton);

        // Обработчик выбора строки в таблице
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = ordersTable.getSelectedRow() >= 0;
                viewDetailsButton.setEnabled(hasSelection);
                payButton.setEnabled(hasSelection);
            }
        });

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Статистика"));
        panel.setPreferredSize(new Dimension(200, 100));

        statusLabel = new JLabel("Загрузка...");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Панель со статистикой
        JPanel statsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel totalLabel = new JLabel("Всего заказов: 0");
        JLabel activeLabel = new JLabel("Активных: 0");
        JLabel draftLabel = new JLabel("Черновиков: 0");
        JLabel closedLabel = new JLabel("Закрытых: 0");

        totalLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        activeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        draftLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        closedLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        statsPanel.add(totalLabel);
        statsPanel.add(activeLabel);
        statsPanel.add(draftLabel);
        statsPanel.add(closedLabel);

        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    public void loadOrders() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private List<Order> orders;
            private String errorMessage;

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    OrderDAO orderDAO = new OrderDAO();
                    orders = orderDAO.getOrders();
                    errorMessage = null;
                } catch (Exception e) {
                    errorMessage = e.getMessage();
                    orders = null;
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    if (errorMessage != null) {
                        JOptionPane.showMessageDialog(OrderListPanel.this,
                                "Ошибка загрузки заказов: " + errorMessage,
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Очищаем таблицу
                    tableModel.setRowCount(0);

                    if (orders != null && !orders.isEmpty()) {
                        // Заполняем таблицу
                        for (Order order : orders) {
                            String statusText = getStatusText(order.getStatus());
                            String statusIcon = getStatusIcon(order.getStatus());

                            // Форматируем сумму
                            String sumText = String.format("%.2f руб.", order.getTotalAmount());

                            // Форматируем дату
                            String dateText = "";
                            if (order.getCreatedAt() != null) {
                                dateText = timeFormat.format(order.getCreatedAt()) + " " +
                                        dateFormat.format(order.getCreatedAt());
                            }

                            // Считаем количество позиций
                            int itemsCount = order.getItems() != null ? order.getItems().size() : 0;

                            // Добавляем строку в таблицу
                            tableModel.addRow(new Object[]{
                                    order.getId().substring(0, 8) + "...", // Укороченный ID
                                    String.valueOf(order.getTableNumber()),
                                    order.getCustomerName() != null ? order.getCustomerName() : "Гость",
                                    itemsCount,
                                    sumText,
                                    statusIcon + " " + statusText,
                                    dateText,
                                    order.getWaiterName()
                            });
                        }

                        statusLabel.setText("Загружено заказов: " + orders.size());

                    } else {
                        statusLabel.setText("Нет активных заказов");
                    }

                    // Обновляем статистику
                    updateStatistics();

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(OrderListPanel.this,
                            "Ошибка: " + e.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
        };

        worker.execute();
    }

    private void filterOrders(String filter) {
        OrderDAO orderDAO = new OrderDAO();
        List<Order> orders = new ArrayList<>();
        String filterParsed = "all";
        if(Objects.equals(filter, "Активные")) filterParsed = "active";
        if(Objects.equals(filter, "Черновики")) filterParsed = "draft";
        if(Objects.equals(filter, "Закрытые")) filterParsed = "closed";
        if(Objects.equals(filter, "Все заказы")) orders = orderDAO.getOrders();
        else orders = orderDAO.getOrdersByStatus(filterParsed);

        try {
            // Очищаем таблицу
            tableModel.setRowCount(0);

            if (orders != null && !orders.isEmpty()) {
                for (Order order : orders) {
                    String statusText = getStatusText(order.getStatus());
                    String statusIcon = getStatusIcon(order.getStatus());

                    // Форматируем сумму
                    String sumText = String.format("%.2f руб.", order.getTotalAmount());

                    // Форматируем дату
                    String dateText = "";
                    if (order.getCreatedAt() != null) {
                        dateText = timeFormat.format(order.getCreatedAt()) + " " +
                                dateFormat.format(order.getCreatedAt());
                    }

                    // Считаем количество позиций
                    int itemsCount = order.getItems() != null ? order.getItems().size() : 0;

                    // Добавляем строку в таблицу
                    tableModel.addRow(new Object[]{
                            order.getId().substring(0, 8) + "...", // Укороченный ID
                            String.valueOf(order.getTableNumber()),
                            order.getCustomerName() != null ? order.getCustomerName() : "Гость",
                            itemsCount,
                            sumText,
                            statusIcon + " " + statusText,
                            dateText,
                            order.getWaiterName()
                    });
                }

                statusLabel.setText("Загружено заказов: " + orders.size());

            } else {
                statusLabel.setText("Нет активных заказов");
            }

            // Обновляем статистику
            updateStatistics();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(OrderListPanel.this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateStatistics() {
        int total = tableModel.getRowCount();
        int active = 0;
        int draft = 0;
        int closed = 0;

        for (int i = 0; i < total; i++) {
            String status = (String) tableModel.getValueAt(i, 5);
            if (status.contains("Активный") || status.contains("🟢")) active++;
            else if (status.contains("Черновик") || status.contains("🟡")) draft++;
            else if (status.contains("Закрыт") || status.contains("🔴")) closed++;
        }

        // Обновляем статус панель
        JPanel statsPanel = (JPanel) ((JPanel) getComponent(3)).getComponent(0);
        ((JLabel) statsPanel.getComponent(0)).setText("Всего заказов: " + total);
        ((JLabel) statsPanel.getComponent(1)).setText("Активных: " + active);
        ((JLabel) statsPanel.getComponent(2)).setText("Черновиков: " + draft);
        ((JLabel) statsPanel.getComponent(3)).setText("Закрытых: " + closed);
    }

    private String getStatusText(String status) {
        return switch (status.toLowerCase()) {
            case "draft" -> "Черновик";
            case "active" -> "Активный";
            case "closed" -> "Закрыт";
            default -> "Неизвестно";
        };
    }

    private String getStatusIcon(String status) {
        return switch (status.toLowerCase()) {
            case "draft" -> "🟡";
            case "active" -> "🟢";
            case "closed" -> "🔴";
            default -> "⚫";
        };
    }

    private void viewOrderDetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Выберите заказ для просмотра",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Получаем ID заказа из таблицы
            String shortId = (String) tableModel.getValueAt(selectedRow, 0);
            String fullId = findOrderIdByShortId(shortId);

            if (fullId == null) {
                JOptionPane.showMessageDialog(this,
                        "Не удалось найти полный ID заказа",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Загружаем заказ из БД
            OrderDAO orderDAO = new OrderDAO();
            Order order = orderDAO.getOrderById(fullId);

            if (order == null) {
                JOptionPane.showMessageDialog(this,
                        "Заказ не найден в базе данных",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Показываем детали заказа
            showOrderDetailsDialog(order);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String findOrderIdByShortId(String shortId) {
        try {
            OrderDAO orderDAO = new OrderDAO();
            List<Order> orders = orderDAO.getOrders();

            for (Order order : orders) {
                if (order.getId().startsWith(shortId.replace("...", ""))) {
                    return order.getId();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void showOrderDetailsDialog(Order order) {
        JDialog detailsDialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Детали заказа №" + order.getId().substring(0, 8),
                true
        );

        detailsDialog.setLayout(new BorderLayout(10, 10));
        detailsDialog.setSize(600, 500);
        detailsDialog.setLocationRelativeTo(this);

        // Основная информация
        JPanel infoPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Основная информация"));

        infoPanel.add(new JLabel("ID заказа:"));
        infoPanel.add(new JLabel(order.getId()));

        infoPanel.add(new JLabel("Стол:"));
        infoPanel.add(new JLabel("№" + order.getTableNumber()));

        infoPanel.add(new JLabel("Клиент:"));
        infoPanel.add(new JLabel(order.getCustomerName() != null ? order.getCustomerName() : "Не указан"));

        infoPanel.add(new JLabel("Официант:"));
        infoPanel.add(new JLabel(order.getWaiterName()));

        infoPanel.add(new JLabel("Статус:"));
        infoPanel.add(new JLabel(getStatusText(order.getStatus())));

        infoPanel.add(new JLabel("Создан:"));
        infoPanel.add(new JLabel(order.getCreatedAt() != null ?
                dateFormat.format(order.getCreatedAt()) + " " + timeFormat.format(order.getCreatedAt()) : "Неизвестно"));

        // Детализация заказа
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBorder(BorderFactory.createTitledBorder("Позиции заказа"));

        String[] columns = {"Блюдо", "Кол-во", "Цена", "Сумма"};
        DefaultTableModel itemsTableModel = new DefaultTableModel(columns, 0);

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                itemsTableModel.addRow(new Object[]{
                        item.getMenuItemName(),
                        item.getQuantity(),
                        String.format("%.2f руб.", item.getPrice()),
                        String.format("%.2f руб.", item.getTotalPrice())
                });
            }
        }

        JTable itemsTable = new JTable(itemsTableModel);
        itemsTable.setRowHeight(25);
        JScrollPane itemsScroll = new JScrollPane(itemsTable);

        // Итоги
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(new JLabel("Общая сумма:"));
        JLabel totalLabel = new JLabel(String.format("%.2f руб.", order.getTotalAmount()));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalLabel.setForeground(new Color(0, 102, 0));
        totalPanel.add(totalLabel);

        // Примечания
        JPanel notesPanel = new JPanel(new BorderLayout());
        notesPanel.setBorder(BorderFactory.createTitledBorder("Примечания"));

        JTextArea notesArea = new JTextArea(order.getNotes() != null ? order.getNotes() : "Нет примечаний");
        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setRows(3);

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> detailsDialog.dispose());

        buttonPanel.add(closeButton);

        // Собираем диалог
        itemsPanel.add(itemsScroll, BorderLayout.CENTER);
        itemsPanel.add(totalPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(infoPanel, BorderLayout.NORTH);
        centerPanel.add(itemsPanel, BorderLayout.CENTER);
        centerPanel.add(notesPanel, BorderLayout.SOUTH);

        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        detailsDialog.add(centerPanel, BorderLayout.CENTER);
        detailsDialog.add(buttonPanel, BorderLayout.SOUTH);

        detailsDialog.setVisible(true);
    }

    private void paySelectedOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Выберите заказ для оплаты",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Получаем ID заказа
            String shortId = (String) tableModel.getValueAt(selectedRow, 0);
            String fullId = findOrderIdByShortId(shortId);

            if (fullId == null) {
                JOptionPane.showMessageDialog(this,
                        "Не удалось найти ID заказа",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Проверяем статус заказа
            String status = (String) tableModel.getValueAt(selectedRow, 5);
            if (status.contains("Закрыт") || status.contains("🔴")) {
                JOptionPane.showMessageDialog(this,
                        "Этот заказ уже закрыт и оплачен",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (status.contains("Черновик") || status.contains("🟡")) {
                JOptionPane.showMessageDialog(this,
                        "Этот заказ является черновиком",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Переходим к оплате
            mainFrame.showPaymentPanel(fullId);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void closeSelectedOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Выберите заказ для закрытия",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Получаем ID заказа
            String shortId = (String) tableModel.getValueAt(selectedRow, 0);
            String fullId = findOrderIdByShortId(shortId);

            if (fullId == null) {
                JOptionPane.showMessageDialog(this,
                        "Не удалось найти ID заказа",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Подтверждение
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите закрыть этот заказ?\n" +
                            "Это действие нельзя отменить.",
                    "Подтверждение закрытия",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                OrderDAO orderDAO = new OrderDAO();
                boolean success = orderDAO.closeOrder(fullId);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "Заказ успешно закрыт",
                            "Успех",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Обновляем список
                    loadOrders();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Не удалось закрыть заказ",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Метод для обновления данных (может вызываться извне)
    public void refreshData() {
        loadOrders();
    }
}
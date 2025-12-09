package com.restoworks.ui.panels;

import com.restoworks.model.User;
import com.restoworks.model.Order;
import com.restoworks.dao.OrderDAO;
import com.restoworks.ui.panels.*;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;

    // Панели
    private LoginPanel loginPanel;
    private TableMapPanel tableMapPanel;
    private OrderPanel orderPanel;
    private OrderListPanel orderListPanel;
    private PaymentPanel paymentPanel;
    private StatisticsPanel statisticsPanel;
    private AdminPanel adminPanel;

    public MainFrame() {
        initUI();
    }

    public void onLoginSuccess() {
        createMenuBar();
    }

    private void initUI() {
        setTitle("RestoWorks - Приложение для официантов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Создаем основную панель с CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Инициализируем панели
        loginPanel = new LoginPanel(this);
        tableMapPanel = new TableMapPanel(this);
        orderPanel = new OrderPanel(this);
        orderListPanel = new OrderListPanel(this);
        paymentPanel = new PaymentPanel(this);
        statisticsPanel = new StatisticsPanel(this);
        adminPanel = new AdminPanel(this);


        // Добавляем панели в mainPanel
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(tableMapPanel, "TABLE_MAP");
        mainPanel.add(orderPanel, "ORDER");
        mainPanel.add(orderListPanel, "ORDER_LIST");
        mainPanel.add(paymentPanel, "PAYMENT");
        mainPanel.add(statisticsPanel, "STATISTICS");
        mainPanel.add(adminPanel, "ADMIN");


        add(mainPanel, BorderLayout.CENTER);

        // Показываем панель логина
        showLoginPanel();
    }

    public void showAdminPanel() {
        adminPanel.loadData();
        cardLayout.show(mainPanel, "ADMIN");
        updateTitle();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Меню "Файл"
        JMenu fileMenu = new JMenu("Файл");

        JMenuItem backItem = new JMenuItem("Назад к карте");
        backItem.addActionListener(e -> showTableMap());

        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(backItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // Меню "Заказы"
        JMenu orderMenu = new JMenu("Заказы");

        JMenuItem newOrderItem = new JMenuItem("Новый заказ");
        newOrderItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Для создания заказа выберите стол на карте");
        });

        JMenuItem viewOrdersItem = new JMenuItem("Все заказы");
        viewOrdersItem.addActionListener(e -> showOrderList());

        // Оплата заказа
        JMenuItem paymentItem = new JMenuItem("Оплата заказа");
        paymentItem.addActionListener(e -> {
            String orderId = JOptionPane.showInputDialog(this,
                    "Введите ID заказа для оплаты:",
                    "Оплата заказа",
                    JOptionPane.QUESTION_MESSAGE);

            if (orderId != null && !orderId.trim().isEmpty()) {
                showPaymentPanel(orderId.trim());
            }
        });

        if (currentUser != null && currentUser.getRole().equals("admin")) {
            JMenu adminMenu = new JMenu("Администрирование");

            JMenuItem adminPanelItem = new JMenuItem("Панель администратора");
            adminPanelItem.addActionListener(e -> showAdminPanel());

            JMenuItem manageMenuItem = new JMenuItem("Управление меню");
            manageMenuItem.addActionListener(e -> {
                showAdminPanel();
                // Можно добавить переключение на вкладку меню
                JOptionPane.showMessageDialog(this,
                        "Перейдите во вкладку 'Управление меню'",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
            });

            adminMenu.add(adminPanelItem);
            adminMenu.add(manageMenuItem);
            menuBar.add(adminMenu);
        }

        orderMenu.add(newOrderItem);
        orderMenu.addSeparator();
        orderMenu.add(viewOrdersItem);
        orderMenu.add(paymentItem);
        menuBar.add(orderMenu);

        // Меню "Аналитика"
        JMenu analyticsMenu = new JMenu("Аналитика");

        JMenuItem statisticsItem = new JMenuItem("Статистика");
        statisticsItem.addActionListener(e -> showStatistics());

        analyticsMenu.add(statisticsItem);
        menuBar.add(analyticsMenu);

        // Меню "Справка"
        JMenu helpMenu = new JMenu("Справка");

        JMenuItem paymentHelpItem = new JMenuItem("Как оплатить заказ");
        paymentHelpItem.addActionListener(e -> showPaymentHelp());

        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "RestoWorks v1.0\nПриложение для официантов\n\n" +
                                "Функции:\n" +
                                "1. Вход в систему\n" +
                                "2. Карта столов\n" +
                                "3. Создание заказов\n" +
                                "4. Управление заказами\n" +
                                "5. Оплата\n" +
                                "6. Статистика",
                        "О программе",
                        JOptionPane.INFORMATION_MESSAGE)
        );

        helpMenu.add(paymentHelpItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // ========== МЕТОДЫ ДЛЯ ПЕРЕКЛЮЧЕНИЯ МЕЖДУ ПАНЕЛЯМИ ==========

    public void showLoginPanel() {
        cardLayout.show(mainPanel, "LOGIN");
        setTitle("RestoWorks - Вход в систему");
    }

    public void showTableMap() {
        tableMapPanel.refreshTables();
        cardLayout.show(mainPanel, "TABLE_MAP");
        updateTitle();
    }

    public void showOrderPanel(String tableId, int tableNumber) {
        orderPanel.startNewOrder(tableId, tableNumber);
        cardLayout.show(mainPanel, "ORDER");
        updateTitle();
    }

    public void showOrderList() {
        orderListPanel.loadOrders();
        cardLayout.show(mainPanel, "ORDER_LIST");
        updateTitle();
    }

    public void showPaymentPanel(String orderId) {
        if (orderId != null && !orderId.trim().isEmpty()) {
            paymentPanel.loadOrderForPayment(orderId);
        }
        cardLayout.show(mainPanel, "PAYMENT");
        updateTitle();
    }

    public void showStatistics() {
        statisticsPanel.loadStatistics();
        cardLayout.show(mainPanel, "STATISTICS");
        updateTitle();
    }

    public void showPaymentByTableNumber(int tableNumber) {
        // Этот метод будет искать заказ по номеру стола
        // Пока что просто показываем панель оплаты
        cardLayout.show(mainPanel, "PAYMENT");
        updateTitle();

        // Можно добавить поиск заказа автоматически
        JOptionPane.showMessageDialog(this,
                "Поиск заказа для стола №" + tableNumber + "\n" +
                        "Введите ID заказа в поле ниже",
                "Поиск заказа",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==========

    public void setCurrentUser(User user) {
        this.currentUser = user;
        updateTitle();
    }

    private void updateTitle() {
        if (currentUser != null) {
            setTitle("RestoWorks - " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        } else {
            setTitle("RestoWorks - Приложение для официантов");
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    private void showPaymentHelp() {
        String helpText = """
            🧾 ИНСТРУКЦИЯ ПО ОПЛАТЕ
            
            1️⃣ Способ 1: Через карту столов
               • Нажмите на ЗАНЯТЫЙ стол (красный)
               • Выберите "Оплатить заказ"
            
            2️⃣ Способ 2: Через меню
               • Меню → Заказы → Оплата заказа
               • Введите ID заказа
            
            3️⃣ Способ 3: Через список заказов
               • Меню → Заказы → Все заказы
               • Выберите заказ из списка
            
            💡 Как получить ID заказа:
            • При создании заказа система показывает ID
            • В списке заказов можно увидеть информацию
            • У администратора есть полный список
            
            🔍 ID заказа выглядит так: 656a1b2c3d4e5f6a7b8c9d
            
            ⚠️ Если заказ не найден:
            • Проверьте правильность ID
            • Убедитесь, что заказ не оплачен
            • Обратитесь к администратору
            """;

        JTextArea textArea = new JTextArea(helpText);
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(textArea),
                "Справка по оплате",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== ГЕТТЕРЫ ДЛЯ ПАНЕЛЕЙ ==========

    public TableMapPanel getTableMapPanel() {
        return tableMapPanel;
    }

    public OrderPanel getOrderPanel() {
        return orderPanel;
    }

    public PaymentPanel getPaymentPanel() {
        return paymentPanel;
    }
}
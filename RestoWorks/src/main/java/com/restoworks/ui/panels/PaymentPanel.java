package com.restoworks.ui.panels;

import com.restoworks.dao.BillDAO;
import com.restoworks.dao.OrderDAO;
import com.restoworks.dao.TableDAO;
import com.restoworks.model.Bill;
import com.restoworks.model.Order;
import com.restoworks.model.OrderItem;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;

public class PaymentPanel extends JPanel {
    private MainFrame mainFrame;
    private Order currentOrder;
    private Bill currentBill;

    // UI компоненты
    private JLabel orderInfoLabel;
    private JLabel totalAmountLabel;
    private JLabel finalAmountLabel;
    private JTextField discountField;
    private JTable orderItemsTable;
    private DefaultTableModel itemsTableModel;
    private ButtonGroup paymentMethodGroup;
    private JRadioButton cashRadioButton;
    private JRadioButton cardRadioButton;
    private JRadioButton splitRadioButton;

    public PaymentPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.currentOrder = null;
        this.currentBill = null;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель с информацией
        JPanel topPanel = createTopPanel();

        // Центральная панель с детализацией
        JPanel centerPanel = createCenterPanel();

        // Нижняя панель с оплатой
        JPanel bottomPanel = createBottomPanel();

        // Добавляем компоненты
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Информация о заказе"));

        // Информация о заказе
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel("Заказ:"));
        orderInfoLabel = new JLabel("не выбран");
        orderInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(orderInfoLabel);

        // Суммы
        JPanel amountsPanel = new JPanel(new GridLayout(1, 3, 10, 0));

        // Общая сумма
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.add(new JLabel("Общая сумма:"));
        totalAmountLabel = new JLabel("0.00 руб.");
        totalAmountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        totalPanel.add(totalAmountLabel);

        // Скидка
        JPanel discountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        discountPanel.add(new JLabel("Скидка:"));
        discountField = new JTextField(10);
        discountField.setText("0");
        discountPanel.add(discountField);
        JButton applyDiscountButton = new JButton("Применить");
        applyDiscountButton.addActionListener(e -> applyDiscount());
        discountPanel.add(applyDiscountButton);

        // К оплате
        JPanel finalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        finalPanel.add(new JLabel("К оплате:"));
        finalAmountLabel = new JLabel("0.00 руб.");
        finalAmountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        finalAmountLabel.setForeground(new Color(0, 102, 0));
        finalPanel.add(finalAmountLabel);

        amountsPanel.add(totalPanel);
        amountsPanel.add(discountPanel);
        amountsPanel.add(finalPanel);

        panel.add(infoPanel);
        panel.add(amountsPanel);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Детализация заказа"));

        // Таблица с позициями заказа
        String[] columns = {"Блюдо", "Кол-во", "Цена", "Сумма"};
        itemsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderItemsTable = new JTable(itemsTableModel);
        orderItemsTable.setRowHeight(25);
        orderItemsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(orderItemsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Оплата"));

        // Метод оплаты
        JPanel paymentMethodPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        paymentMethodGroup = new ButtonGroup();

        cashRadioButton = new JRadioButton("Наличные");
        cardRadioButton = new JRadioButton("Банковская карта");
        splitRadioButton = new JRadioButton("Раздельный счет");

        paymentMethodGroup.add(cashRadioButton);
        paymentMethodGroup.add(cardRadioButton);
        paymentMethodGroup.add(splitRadioButton);

        cashRadioButton.setSelected(true);

        paymentMethodPanel.add(cashRadioButton);
        paymentMethodPanel.add(cardRadioButton);
        paymentMethodPanel.add(splitRadioButton);

        // Панель кнопок
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton printBillButton = new JButton("Печать счета");
        printBillButton.setBackground(new Color(102, 178, 255));
        printBillButton.setForeground(Color.WHITE);
        printBillButton.addActionListener(e -> printBill());

        JButton processPaymentButton = new JButton("Провести оплату");
        processPaymentButton.setBackground(new Color(0, 153, 0));
        processPaymentButton.setForeground(Color.WHITE);
        processPaymentButton.setFont(new Font("Arial", Font.BOLD, 12));
        processPaymentButton.addActionListener(e -> processPayment());

        JButton backButton = new JButton("Назад к карте");
        backButton.addActionListener(e -> mainFrame.showTableMap());

        buttonPanel.add(printBillButton);
        buttonPanel.add(processPaymentButton);
        buttonPanel.add(backButton);

        panel.add(paymentMethodPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Основной метод для загрузки заказа
    public void loadOrderForPayment(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            showOrderSelectionDialog();
            return;
        }

        try {
            OrderDAO orderDAO = new OrderDAO();
            currentOrder = orderDAO.getOrderById(orderId);

            if (currentOrder == null) {
                JOptionPane.showMessageDialog(this,
                        "Заказ с ID '" + orderId + "' не найден",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Загружаем или создаем счет
            BillDAO billDAO = new BillDAO();
            currentBill = billDAO.getBillByOrderId(orderId);

            if (currentBill == null) {
                // Создаем новый счет
                currentBill = new Bill(
                        orderId,
                        currentOrder.getTotalAmount(),
                        mainFrame.getCurrentUser() != null ? mainFrame.getCurrentUser().getId() : "unknown"
                );
                String billId = billDAO.createBill(currentBill);
                currentBill.setId(billId);
            }

            updateUI();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки заказа: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Метод для выбора заказа из списка
    public void showOrderSelectionDialog() {
        try {
            OrderDAO orderDAO = new OrderDAO();
            List<Order> activeOrders = orderDAO.getActiveOrders();

            if (activeOrders.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Нет активных заказов для оплаты",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Создаем массив для отображения
            String[] orderOptions = new String[activeOrders.size()];
            for (int i = 0; i < activeOrders.size(); i++) {
                Order order = activeOrders.get(i);
                String customerName = order.getCustomerName() != null ? order.getCustomerName() : "Гость";
                orderOptions[i] = String.format("Стол №%d | %s | %.2f руб.",
                        order.getTableNumber(),
                        customerName,
                        order.getTotalAmount());
            }

            // Диалог выбора
            String selectedOrder = (String) JOptionPane.showInputDialog(
                    this,
                    "Выберите заказ для оплаты:",
                    "Выбор заказа",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    orderOptions,
                    orderOptions[0]
            );

            if (selectedOrder != null) {
                // Находим выбранный заказ
                int selectedIndex = -1;
                for (int i = 0; i < orderOptions.length; i++) {
                    if (orderOptions[i].equals(selectedOrder)) {
                        selectedIndex = i;
                        break;
                    }
                }

                if (selectedIndex >= 0 && selectedIndex < activeOrders.size()) {
                    Order selected = activeOrders.get(selectedIndex);
                    loadOrderForPayment(selected.getId());
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки заказов: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public void updateUI() {
        if (currentOrder == null || currentBill == null) {
            clearUI();
            return;
        }

        // Обновляем информацию о заказе
        String orderIdShort = currentOrder.getId().length() > 8 ?
                currentOrder.getId().substring(0, 8) : currentOrder.getId();

        String customerName = currentOrder.getCustomerName() != null ?
                currentOrder.getCustomerName() : "Не указано";

        orderInfoLabel.setText(String.format(
                "№%s | Стол %d | Клиент: %s",
                orderIdShort,
                currentOrder.getTableNumber(),
                customerName
        ));

        // Обновляем суммы
        DecimalFormat df = new DecimalFormat("#.00");
        totalAmountLabel.setText(df.format(currentBill.getTotalAmount()) + " руб.");
        discountField.setText(df.format(currentBill.getDiscount()));
        finalAmountLabel.setText(df.format(currentBill.getFinalAmount()) + " руб.");

        // Обновляем таблицу с позициями
        updateItemsTable();
    }

    private void clearUI() {
        // Проверяем, что компоненты инициализированы
        if (orderInfoLabel != null) {
            orderInfoLabel.setText("не выбран");
        }
        if (totalAmountLabel != null) {
            totalAmountLabel.setText("0.00 руб.");
        }
        if (discountField != null) {
            discountField.setText("0");
        }
        if (finalAmountLabel != null) {
            finalAmountLabel.setText("0.00 руб.");
        }
        if (itemsTableModel != null) {
            itemsTableModel.setRowCount(0);
        }
    }

    private void updateItemsTable() {
        if (itemsTableModel == null) return;

        itemsTableModel.setRowCount(0);

        if (currentOrder != null && currentOrder.getItems() != null) {
            for (OrderItem item : currentOrder.getItems()) {
                itemsTableModel.addRow(new Object[]{
                        item.getMenuItemName(),
                        item.getQuantity(),
                        String.format("%.2f руб.", item.getPrice()),
                        String.format("%.2f руб.", item.getTotalPrice())
                });
            }
        }
    }

    private void applyDiscount() {
        try {
            String discountText = discountField.getText().trim();
            if (discountText.isEmpty()) {
                discountText = "0";
            }

            double discount = Double.parseDouble(discountText.replace(",", "."));

            if (discount < 0) {
                JOptionPane.showMessageDialog(this,
                        "Скидка не может быть отрицательной",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                discountField.setText("0");
                return;
            }

            if (currentBill != null) {
                if (discount > currentBill.getTotalAmount()) {
                    JOptionPane.showMessageDialog(this,
                            "Скидка не может превышать сумму заказа",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                    DecimalFormat df = new DecimalFormat("#.00");
                    discountField.setText(df.format(currentBill.getDiscount()));
                    return;
                }

                BillDAO billDAO = new BillDAO();
                boolean success = billDAO.applyDiscount(currentBill.getId(), discount);

                if (success) {
                    currentBill.setDiscount(discount);
                    currentBill.setFinalAmount(currentBill.getTotalAmount() - discount);

                    DecimalFormat df = new DecimalFormat("#.00");
                    finalAmountLabel.setText(df.format(currentBill.getFinalAmount()) + " руб.");

                    JOptionPane.showMessageDialog(this,
                            "Скидка применена успешно",
                            "Успех",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Введите корректное число для скидки",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            discountField.setText("0");
        }
    }

    private void printBill() {
        if (currentOrder == null || currentBill == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите заказ для оплаты",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Формируем текст чека
        StringBuilder billText = new StringBuilder();
        billText.append("=================================\n");
        billText.append("           RestoWorks\n");
        billText.append("        Кафе-ресторан\n");
        billText.append("=================================\n");

        // Информация о заказе
        String orderIdShort = currentOrder.getId().length() > 8 ?
                currentOrder.getId().substring(0, 8) : currentOrder.getId();

        billText.append("Чек #").append(orderIdShort).append("\n");
        billText.append("Стол: ").append(currentOrder.getTableNumber()).append("\n");
        billText.append("Официант: ").append(currentOrder.getWaiterName()).append("\n");

        if (currentOrder.getCustomerName() != null && !currentOrder.getCustomerName().isEmpty()) {
            billText.append("Клиент: ").append(currentOrder.getCustomerName()).append("\n");
        }

        billText.append("Дата: ").append(new Date()).append("\n");
        billText.append("=================================\n");

        // Детализация
        billText.append(String.format("%-20s %3s %8s %8s\n", "Наименование", "Кол", "Цена", "Сумма"));
        billText.append("---------------------------------\n");

        DecimalFormat df = new DecimalFormat("#.00");

        if (currentOrder.getItems() != null) {
            for (OrderItem item : currentOrder.getItems()) {
                billText.append(String.format("%-20s %3d %8s %8s\n",
                        truncate(item.getMenuItemName(), 20),
                        item.getQuantity(),
                        df.format(item.getPrice()),
                        df.format(item.getTotalPrice())));
            }
        }

        billText.append("=================================\n");

        // Итоги
        billText.append(String.format("%-31s %8s\n", "Итого:", df.format(currentBill.getTotalAmount())));
        billText.append(String.format("%-31s %8s\n", "Скидка:", df.format(currentBill.getDiscount())));
        billText.append(String.format("%-31s %8s\n", "К оплате:", df.format(currentBill.getFinalAmount())));

        billText.append("=================================\n");
        billText.append("Спасибо за посещение!\n");
        billText.append("Ждем Вас снова!\n");
        billText.append("=================================\n");

        // Показываем чек в диалоговом окне
        JTextArea textArea = new JTextArea(billText.toString(), 25, 40);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(textArea),
                "Предварительный чек",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Вспомогательный метод для обрезания строк
    private String truncate(String text, int length) {
        if (text.length() <= length) {
            return text;
        }
        return text.substring(0, length - 3) + "...";
    }

    private void processPayment() {
        if (currentOrder == null || currentBill == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите заказ для оплаты",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Получаем метод оплаты
        String paymentMethod = "";
        if (cashRadioButton.isSelected()) paymentMethod = "cash";
        else if (cardRadioButton.isSelected()) paymentMethod = "card";
        else if (splitRadioButton.isSelected()) paymentMethod = "split";

        if (paymentMethod.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Выберите метод оплаты",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Для раздельного счета - особый диалог
        if (paymentMethod.equals("split")) {
            showSplitPaymentDialog();
            return;
        }

        // Подтверждение оплаты
        String methodText = paymentMethod.equals("cash") ? "наличными" : "банковской картой";

        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Подтвердить оплату %.2f руб. %s?\n\nСтол №%d",
                        currentBill.getFinalAmount(),
                        methodText,
                        currentOrder.getTableNumber()),
                "Подтверждение оплаты",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Обновляем статус оплаты в БД
                BillDAO billDAO = new BillDAO();
                boolean paymentSuccess = billDAO.updatePaymentStatus(
                        currentBill.getId(),
                        "paid",
                        paymentMethod
                );

                if (!paymentSuccess) {
                    throw new Exception("Не удалось обновить статус оплаты");
                }

                // Закрываем заказ
                OrderDAO orderDAO = new OrderDAO();
                boolean orderClosed = orderDAO.closeOrder(currentOrder.getId());

                if (!orderClosed) {
                    throw new Exception("Не удалось закрыть заказ");
                }

                // Освобождаем стол
                TableDAO tableDAO = new TableDAO();
                boolean tableFreed = tableDAO.updateTableStatus(
                        currentOrder.getTableId(),
                        "free"
                );

                if (!tableFreed) {
                    throw new Exception("Не удалось освободить стол");
                }

                // Успех
                JOptionPane.showMessageDialog(this,
                        String.format("✅ Оплата успешно проведена!\n\n" +
                                        "Сумма: %.2f руб.\n" +
                                        "Метод: %s\n" +
                                        "Стол №%d освобожден",
                                currentBill.getFinalAmount(),
                                getPaymentMethodText(paymentMethod),
                                currentOrder.getTableNumber()),
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

                // Возвращаемся к карте столов
                mainFrame.showTableMap();

                // Сбрасываем текущие данные
                currentOrder = null;
                currentBill = null;
                clearUI();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка проведения оплаты: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private String getPaymentMethodText(String method) {
        return switch (method) {
            case "cash" -> "Наличные";
            case "card" -> "Банковская карта";
            case "split" -> "Раздельный счет";
            default -> "Неизвестно";
        };
    }

    private void showSplitPaymentDialog() {
        JDialog splitDialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Раздельный счет",
                true
        );
        splitDialog.setLayout(new BorderLayout());
        splitDialog.setSize(400, 300);
        splitDialog.setLocationRelativeTo(this);

        JTextArea infoArea = new JTextArea();
        infoArea.setText("Функция раздельного счета будет реализована в следующей версии.\n\n" +
                "Текущий заказ:\n" +
                String.format("Стол №%d\n", currentOrder.getTableNumber()) +
                String.format("Общая сумма: %.2f руб.\n\n", currentBill.getFinalAmount()) +
                "Сейчас можно:\n" +
                "1. Оплатить наличными\n" +
                "2. Оплатить картой\n\n" +
                "Для раздельной оплаты обратитесь к администратору.");
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 12));
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> splitDialog.dispose());

        JButton payCashButton = new JButton("Оплатить наличными");
        payCashButton.addActionListener(e -> {
            splitDialog.dispose();
            cashRadioButton.setSelected(true);
            processPayment();
        });

        JButton payCardButton = new JButton("Оплатить картой");
        payCardButton.addActionListener(e -> {
            splitDialog.dispose();
            cardRadioButton.setSelected(true);
            processPayment();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(payCashButton);
        buttonPanel.add(payCardButton);
        buttonPanel.add(okButton);

        splitDialog.add(new JScrollPane(infoArea), BorderLayout.CENTER);
        splitDialog.add(buttonPanel, BorderLayout.SOUTH);

        splitDialog.setVisible(true);
    }
}
package com.restoworks.ui.panels;

import com.restoworks.dao.OrderDAO;
import com.restoworks.dao.TableDAO;
import com.restoworks.model.Order;
import com.restoworks.model.Table;
import com.restoworks.ui.panels.MainFrame;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class TableMapPanel extends JPanel {
    private MainFrame mainFrame;
    private List<Table> tables;
    private JPanel tableMapPanel;

    public TableMapPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Панель с картой
        tableMapPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawTableMap(g);
            }
        };
        tableMapPanel.setBackground(new Color(240, 240, 240));
        tableMapPanel.setPreferredSize(new Dimension(800, 600));

        // Обработка кликов по столам
        tableMapPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleTableClick(e.getX(), e.getY());
            }
        });

        // Панель управления
        JPanel controlPanel = createControlPanel();

        // Добавляем компоненты
        add(controlPanel, BorderLayout.NORTH);
        add(new JScrollPane(tableMapPanel), BorderLayout.CENTER);

        // Загружаем столы
        refreshTables();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Кнопка обновления
        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> refreshTables());

        // Кнопка выхода
        JButton logoutButton = new JButton("Выйти");
        logoutButton.addActionListener(e -> mainFrame.showLoginPanel());

        // Статус
        JLabel statusLabel = new JLabel("Карта зала");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));

        panel.add(statusLabel);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(refreshButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(logoutButton);

        return panel;
    }

    public void refreshTables() {
        TableDAO tableDAO = new TableDAO();
        tables = tableDAO.getAllTables();
        tableMapPanel.repaint();
    }

    private void drawTableMap(Graphics g) {
        if (tables == null || tables.isEmpty()) {
            g.setColor(Color.RED);
            g.drawString("Нет данных о столах", 50, 50);
            return;
        }

        // Рисуем каждый стол
        for (Table table : tables) {
            drawTable(g, table);
        }

        // Легенда
        drawLegend(g);
    }

    private void drawTable(Graphics g, Table table) {
        int x = table.getX();
        int y = table.getY();
        int width = 80;
        int height = 60;

        // Выбираем цвет в зависимости от статуса
        Color color = switch (table.getStatus()) {
            case "free" -> new Color(144, 238, 144); // Светло-зеленый
            case "occupied" -> new Color(255, 182, 193); // Светло-красный
            case "reserved" -> new Color(255, 255, 153); // Светло-желтый
            default -> Color.LIGHT_GRAY;
        };

        // Рисуем прямоугольник стола
        g.setColor(color);
        g.fillRoundRect(x, y, width, height, 15, 15);
        g.setColor(Color.BLACK);
        g.drawRoundRect(x, y, width, height, 15, 15);

        // Номер стола
        g.setFont(new Font("Arial", Font.BOLD, 14));
        String tableText = "Стол " + table.getNumber();
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(tableText);
        int textX = x + (width - textWidth) / 2;
        int textY = y + 20;
        g.drawString(tableText, textX, textY);

        // Количество мест
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        String seatsText = table.getCapacity() + " мест";
        textWidth = fm.stringWidth(seatsText);
        textX = x + (width - textWidth) / 2;
        textY = y + 40;
        g.drawString(seatsText, textX, textY);

        // Статус
        String statusText = getStatusText(table.getStatus());
        g.setFont(new Font("Arial", Font.ITALIC, 10));
        fm = g.getFontMetrics();
        textWidth = fm.stringWidth(statusText);
        textX = x + (width - textWidth) / 2;
        textY = y + height + 15;
        g.drawString(statusText, textX, textY);
    }

    private String getStatusText(String status) {
        return switch (status) {
            case "free" -> "Свободен";
            case "occupied" -> "Занят";
            default -> "Неизвестно";
        };
    }

    private void drawLegend(Graphics g) {
        int x = 20;
        int y = 400;
        int boxSize = 20;
        int spacing = 30;

        g.setFont(new Font("Arial", Font.PLAIN, 12));

        // Свободен
        g.setColor(new Color(144, 238, 144));
        g.fillRect(x, y, boxSize, boxSize);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, boxSize, boxSize);
        g.drawString("Свободен", x + boxSize + 10, y + 15);

        // Занят
        y += spacing;
        g.setColor(new Color(255, 182, 193));
        g.fillRect(x, y, boxSize, boxSize);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, boxSize, boxSize);
        g.drawString("Занят", x + boxSize + 10, y + 15);
    }

    private void handleTableClick(int clickX, int clickY) {
        if (tables == null) return;

        for (Table table : tables) {
            int tableX = table.getX();
            int tableY = table.getY();
            int tableWidth = 80;
            int tableHeight = 60;

            // Проверяем, попал ли клик в область стола
            if (clickX >= tableX && clickX <= tableX + tableWidth &&
                    clickY >= tableY && clickY <= tableY + tableHeight + 20) { // +20 для статуса

                // Показываем диалог с информацией о столе
                showTableDialog(table);
                break;
            }
        }
    }

    private void showTableDialog(Table table) {
        String[] options;
        String message = "Стол №" + table.getNumber() +
                "\nМест: " + table.getCapacity() +
                "\nСтатус: " + getStatusText(table.getStatus());

        if ("free".equals(table.getStatus())) {
            options = new String[]{"Создать заказ", "Закрыть"};
        } else {
            options = new String[]{"Оплатить заказ", "Закрыть"};
        }

        int choice = JOptionPane.showOptionDialog(this,
                message,
                "Управление столом",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            if ("free".equals(table.getStatus())) {
                // Создать заказ
                mainFrame.showOrderPanel(table.getId(), table.getNumber());
            } else {
                // Оплатить заказ
                payOrderForTable(table);
            }
        }
    }

    private void payOrderForTable(Table table) {
        try {
            // Ищем активный заказ для этого стола
            OrderDAO orderDAO = new OrderDAO();
            Order order = orderDAO.getActiveOrderForTable(table.getNumber());

            if (order != null) {
                // Переходим к оплате
                mainFrame.showPaymentPanel(order.getId());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Активный заказ для стола №" + table.getNumber() + " не найден.\n" +
                                "Возможно заказ уже оплачен или удален.",
                        "Заказ не найден",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createOrderForTable(Table table) {
        JOptionPane.showMessageDialog(this,
                "Создание заказа для стола №" + table.getNumber() +
                        "\n(Эта функция будет реализована позже)",
                "Создание заказа",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
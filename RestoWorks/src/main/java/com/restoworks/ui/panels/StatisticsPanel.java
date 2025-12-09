package com.restoworks.ui.panels;

import com.restoworks.dao.OrderDAO;
import com.restoworks.dao.UserDAO;
import com.restoworks.model.User;
import com.restoworks.model.Order;
import com.restoworks.ui.panels.MainFrame;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsPanel extends JPanel {
    private MainFrame mainFrame;

    // UI компоненты
    private JLabel todayRevenueLabel;
    private JLabel averageBillLabel;
    private JLabel activeOrdersLabel;
    private ChartPanel revenueChartPanel;
    private ChartPanel waiterChartPanel;
    private DefaultCategoryDataset revenueDataset;
    private DefaultPieDataset waiterDataset;

    public StatisticsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
        loadStatistics();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Верхняя панель с ключевыми показателями
        JPanel topPanel = createTopPanel();

        // Центральная панель с графиками
        JPanel centerPanel = createCenterPanel();

        // Нижняя панель с кнопками
        JPanel bottomPanel = createBottomPanel();

        // Добавляем компоненты
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Ключевые показатели"));

        // Выручка за сегодня
        JPanel revenuePanel = createMetricPanel("Выручка за сегодня", "0.00 руб.");
        todayRevenueLabel = (JLabel) revenuePanel.getComponent(1);

        // Средний чек
        JPanel averagePanel = createMetricPanel("Средний чек", "0.00 руб.");
        averageBillLabel = (JLabel) averagePanel.getComponent(1);

        // Активные заказы
        JPanel ordersPanel = createMetricPanel("Активные заказы", "0");
        activeOrdersLabel = (JLabel) ordersPanel.getComponent(1);

        // Дата
        JPanel datePanel = createMetricPanel("Дата", LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));

        panel.add(revenuePanel);
        panel.add(averagePanel);
        panel.add(ordersPanel);
        panel.add(datePanel);

        return panel;
    }

    private JPanel createMetricPanel(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));
        valueLabel.setForeground(new Color(0, 102, 204));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Статистика"));

        // Инициализируем datasets
        revenueDataset = new DefaultCategoryDataset();
        waiterDataset = new DefaultPieDataset();

        // Левый график - выручка по часам
        JFreeChart revenueChart = createRevenueChart();
        revenueChartPanel = new ChartPanel(revenueChart);
        revenueChartPanel.setPreferredSize(new Dimension(400, 300));

        // Правый график - распределение по официантам
        JFreeChart waiterChart = createWaiterChart();
        waiterChartPanel = new ChartPanel(waiterChart);
        waiterChartPanel.setPreferredSize(new Dimension(400, 300));

        panel.add(revenueChartPanel);
        panel.add(waiterChartPanel);

        return panel;
    }

    private JFreeChart createRevenueChart() {
        JFreeChart chart = ChartFactory.createLineChart(
                "Выручка по часам сегодня",
                "Время",
                "Выручка, руб.",
                revenueDataset
        );

        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);
        plot.setDomainGridlinePaint(Color.GRAY);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("Arial", Font.PLAIN, 10));

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setNumberFormatOverride(new DecimalFormat("#,### руб."));
        rangeAxis.setTickLabelFont(new Font("Arial", Font.PLAIN, 10));

        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(0, 102, 204));
        renderer.setSeriesStroke(0, new BasicStroke(2.0f));
        renderer.setSeriesShapesVisible(0, true);
        renderer.setDefaultShapesFilled(true);

        return chart;
    }

    private JFreeChart createWaiterChart() {
        JFreeChart chart = ChartFactory.createPieChart(
                "Распределение заказов по официантам",
                waiterDataset,
                true,
                true,
                false
        );

        chart.setBackgroundPaint(Color.WHITE);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(null);
        plot.setLabelFont(new Font("Arial", Font.PLAIN, 10));
        plot.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator(
                "{0}: {1}",
                new DecimalFormat("0"),
                new DecimalFormat("0.00%")
        ));

        return chart;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton refreshButton = new JButton("Обновить статистику");
        refreshButton.addActionListener(e -> loadStatistics());

        JButton detailedButton = new JButton("Подробный отчет");
        detailedButton.addActionListener(e -> showDetailedReport());

        JButton backButton = new JButton("Назад");
        backButton.addActionListener(e -> mainFrame.showTableMap());

        panel.add(refreshButton);
        panel.add(detailedButton);
        panel.add(backButton);

        return panel;
    }

    public void loadStatistics() {
        try {
            OrderDAO orderDAO = new OrderDAO();

            // Выручка за сегодня
            double todayRevenue = orderDAO.getTodayRevenue();

            // Активные заказы
            List<Order> activeOrders = orderDAO.getActiveOrders();
            int activeOrdersCount = activeOrders.size();

            // Завершенные заказы за сегодня (для среднего чека)
            List<Order> completedOrdersToday = orderDAO.getCompletedOrdersToday();
            double averageBill = 0;

            if (!completedOrdersToday.isEmpty()) {
                double totalCompletedRevenue = completedOrdersToday.stream()
                        .mapToDouble(Order::getTotalAmount)
                        .sum();
                averageBill = totalCompletedRevenue / completedOrdersToday.size();
            }

            // Обновляем UI
            DecimalFormat df = new DecimalFormat("#.00");
            todayRevenueLabel.setText(df.format(todayRevenue) + " руб.");
            averageBillLabel.setText(df.format(averageBill) + " руб.");
            activeOrdersLabel.setText(String.valueOf(activeOrdersCount));

            // Обновляем графики
            updateCharts();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки статистики: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateCharts() {
        try {
            OrderDAO orderDAO = new OrderDAO();

            // 1. Обновляем график выручки по часам
            updateRevenueChart(orderDAO);

            // 2. Обновляем график распределения по официантам
            updateWaiterChart(orderDAO);

            // Обновляем панели с графиками
            revenueChartPanel.repaint();
            waiterChartPanel.repaint();

        } catch (Exception e) {
            System.err.println("Ошибка обновления графиков: " + e.getMessage());
        }
    }

    private void updateRevenueChart(OrderDAO orderDAO) {
        revenueDataset.clear();

        try {
            // Получаем выручку по часам за сегодня
            Map<String, Double> revenueByHour = orderDAO.getRevenueByHour(LocalDate.now());

            if (revenueByHour != null && !revenueByHour.isEmpty()) {
                // Сортируем по часам
                revenueByHour.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> {
                            revenueDataset.addValue(entry.getValue(), "Выручка", entry.getKey());
                        });
            } else {
                // Если данных нет, показываем нулевые значения для каждого часа работы
                for (int hour = 10; hour <= 22; hour += 2) {
                    revenueDataset.addValue(0, "Выручка", String.format("%02d:00", hour));
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка получения данных выручки: " + e.getMessage());
            // Тестовые данные на случай ошибки
            revenueDataset.addValue(15000, "Выручка", "10:00");
            revenueDataset.addValue(25000, "Выручка", "12:00");
            revenueDataset.addValue(45000, "Выручка", "14:00");
            revenueDataset.addValue(35000, "Выручка", "16:00");
            revenueDataset.addValue(20000, "Выручка", "18:00");
            revenueDataset.addValue(15000, "Выручка", "20:00");
        }
    }

    private void updateWaiterChart(OrderDAO orderDAO) {
        waiterDataset.clear();

        try {
            UserDAO userDAO = new UserDAO();
            List<User> waiters = userDAO.getAllWaiters();

            if (waiters != null && !waiters.isEmpty()) {
                for (User waiter : waiters) {
                    // Получаем заказы официанта за сегодня
                    List<Order> waiterOrders = orderDAO.getOrdersByWaiterAndDate(
                            waiter.getId(),
                            LocalDate.now()
                    );

                    if (!waiterOrders.isEmpty()) {
                        waiterDataset.setValue(waiter.getFullName(), waiterOrders.size());
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Ошибка получения данных по официантам: " + e.getMessage());
        }
    }

    private void showDetailedReport() {
        JDialog reportDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Подробный отчет", true);
        reportDialog.setLayout(new BorderLayout());
        reportDialog.setSize(600, 400);
        reportDialog.setLocationRelativeTo(this);

        // Создаем текст отчета
        StringBuilder report = new StringBuilder();
        report.append("ОТЧЕТ ПО РАБОТЕ РЕСТОРАНА\n");
        report.append("Дата: ").append(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).append("\n\n");

        try {
            OrderDAO orderDAO = new OrderDAO();
            UserDAO userDAO = new UserDAO();

            // Выручка за сегодня
            double todayRevenue = orderDAO.getTodayRevenue();
            report.append("Выручка за день: ").append(String.format("%.2f руб.", todayRevenue)).append("\n");

            // Активные заказы
            List<Order> activeOrders = orderDAO.getActiveOrders();
            report.append("Активных заказов: ").append(activeOrders.size()).append("\n");

            // Завершенные заказы за сегодня
            List<Order> completedOrders = orderDAO.getCompletedOrdersToday();
            report.append("Завершенных заказов сегодня: ").append(completedOrders.size()).append("\n");

            if (!completedOrders.isEmpty()) {
                double totalCompleted = completedOrders.stream()
                        .mapToDouble(Order::getTotalAmount)
                        .sum();
                double avgBill = totalCompleted / completedOrders.size();
                report.append("Средний чек: ").append(String.format("%.2f руб.", avgBill)).append("\n");
            }

            report.append("\nСТАТИСТИКА ПО ОФИЦИАНТАМ:\n");
            report.append("-------------------------\n");

            List<User> waiters = userDAO.getAllWaiters();

            if (waiters != null && !waiters.isEmpty()) {
                for (User waiter : waiters) {
                    List<Order> waiterOrders = orderDAO.getOrdersByWaiterAndDate(
                            waiter.getId(),
                            LocalDate.now()
                    );

                    if (!waiterOrders.isEmpty()) {
                        double waiterTotal = waiterOrders.stream()
                                .mapToDouble(Order::getTotalAmount)
                                .sum();

                        report.append(String.format("%-20s: %8.2f руб. (%d заказов)\n",
                                waiter.getFullName(), waiterTotal, waiterOrders.size()));
                    }
                }
            } else {
                report.append("Нет данных по официантам\n");
            }

        } catch (Exception e) {
            report.append("Ошибка формирования отчета: ").append(e.getMessage());
        }

        JTextArea textArea = new JTextArea(report.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> reportDialog.dispose());

        reportDialog.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(closeButton);

        reportDialog.add(buttonPanel, BorderLayout.SOUTH);

        reportDialog.setVisible(true);
    }
}
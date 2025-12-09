package com.restoworks.dao;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.*;
import com.restoworks.model.Order;
import com.restoworks.model.OrderItem;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class OrderDAO {
    private final MongoCollection<Document> ordersCollection;

    public OrderDAO() {
        this.ordersCollection = DatabaseConnection.getDatabase().getCollection("orders");
    }

    // СОЗДАНИЕ НОВОГО ЗАКАЗА (работает)
    public String createOrder(Order order) {
        try {
            Document doc = orderToDocument(order);
            ordersCollection.insertOne(doc);

            String orderId = doc.getObjectId("_id").toString();
            System.out.println("✅ Заказ создан: ID=" + orderId + ", стол №" + order.getTableNumber());
            return orderId;

        } catch (Exception e) {
            System.err.println("❌ Ошибка создания заказа: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public List<Order> getOrders() {
        List<Order> orders = new ArrayList<>();

        try {
            ordersCollection.find().forEach(doc -> {
                Order order = documentToOrder(doc);
                if(order != null) {
                    orders.add(order);
                }
            });
            System.out.println("✅ Загружено заказов: " + orders.size());
        }
        catch (Exception e) {
            System.err.println("❌ Ошибка получения заказов: " + e.getMessage());
        }
        return orders;
    }

    public List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        try {
            ordersCollection.find(Filters.eq("status", status))
                    .forEach(doc -> {
                        Order order = documentToOrder(doc);
                        if (order != null) {
                            orders.add(order);
                        }
                    });
            System.out.println("✅ Загружено заказов: " + orders.size());
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения заказов: " + e.getMessage());
        }
        return orders;
    }
    // ПОЛУЧЕНИЕ ЗАКАЗА ПО ID (работает)
    public Order getOrderById(String orderId) {
        try {
            System.out.println("Getting order by ID: " + orderId);

            Document orderDoc = ordersCollection.find(Filters.eq("_id", new ObjectId(orderId))).first();

            if (orderDoc != null) {
                System.out.println("Order document found: " + orderDoc.toJson());
                Order order = new Order();
                order.setId(orderDoc.getObjectId("_id").toString());
                order.setTableId(orderDoc.getString("tableId"));
                order.setTableNumber(orderDoc.getInteger("tableNumber"));
                order.setWaiterId(orderDoc.getString("waiterId"));
                order.setWaiterName(orderDoc.getString("waiterName"));
                order.setCustomerName(orderDoc.getString("customerName"));
                order.setStatus(orderDoc.getString("status"));
                order.setNotes(orderDoc.getString("notes"));

                // Загружаем позиции заказа
                List<Document> itemsDocs = orderDoc.getList("items", Document.class);
                if (itemsDocs != null) {
                    List<OrderItem> items = new ArrayList<>();
                    for (Document itemDoc : itemsDocs) {
                        OrderItem item = new OrderItem(
                                itemDoc.getString("menuItemId"),
                                itemDoc.getString("menuItemName"),
                                itemDoc.getDouble("price")
                        );
                        item.setQuantity(itemDoc.getInteger("quantity", 1));
                        items.add(item);
                    }
                    order.setItems(items);
                    System.out.println("Items loaded: " + items.size());
                }

                return order;
            }

            System.out.println("Order not found in DB");
            return null;

        } catch (Exception e) {
            System.err.println("Error getting order by ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    public Map<String, Double> getRevenueByHour(LocalDate date) {
        Map<String, Double> result = new LinkedHashMap<>();

        try {
            Date startOfDay = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date endOfDay = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            // Агрегация для группировки по часам и подсчета суммы
            List<Bson> pipeline = Arrays.asList(
                    Aggregates.match(Filters.and(
                            Filters.eq("status", "closed"),
                            Filters.gte("createdAt", startOfDay),
                            Filters.lt("createdAt", endOfDay)
                    )),
                    Aggregates.project(Projections.fields(
                            Projections.computed("hour",
                                    new Document("$hour", "$createdAt")),
                            Projections.computed("itemsTotal",
                                    new Document("$sum", "$items.price"))
                    )),
                    Aggregates.group("$hour",
                            Accumulators.sum("revenue", "$itemsTotal")),
                    Aggregates.sort(Sorts.ascending("_id"))
            );

            AggregateIterable<Document> results = ordersCollection.aggregate(pipeline);

            // Заполняем все часы (10-22) начальными значениями 0
            for (int hour = 10; hour <= 22; hour++) {
                result.put(String.format("%02d:00", hour), 0.0);
            }

            // Обновляем значения там, где есть данные
            for (Document doc : results) {
                int hour = doc.getInteger("_id");
                Double revenue = doc.getDouble("revenue");
                if (revenue != null) {
                    result.put(String.format("%02d:00", hour), revenue);
                }
            }

            System.out.println("✅ Данные по выручке по часам получены");

        } catch (Exception e) {
            System.err.println("❌ Ошибка получения выручки по часам: " + e.getMessage());
        }

        return result;
    }

    public List<Order> getOrdersByWaiterAndDate(String waiterId, LocalDate date) {
        List<Order> orders = new ArrayList<>();

        try {
            Date startOfDay = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date endOfDay = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            Bson filter = Filters.and(
                    Filters.eq("waiterId", waiterId),
                    Filters.gte("createdAt", startOfDay),
                    Filters.lt("createdAt", endOfDay)
            );

            ordersCollection.find(filter)
                    .forEach(doc -> {
                        Order order = documentToOrder(doc);
                        if (order != null) {
                            orders.add(order);
                        }
                    });

            System.out.println("✅ Заказов официанта " + waiterId + " за " + date + ": " + orders.size());

        } catch (Exception e) {
            System.err.println("❌ Ошибка получения заказов официанта: " + e.getMessage());
        }

        return orders;
    }

    public List<Order> getCompletedOrdersToday() {
        List<Order> orders = new ArrayList<>();
        LocalDate today = LocalDate.now();

        try {
            Date startOfDay = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date endOfDay = Date.from(today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            Bson filter = Filters.and(
                    Filters.eq("status", "closed"),
                    Filters.gte("createdAt", startOfDay),
                    Filters.lt("createdAt", endOfDay)
            );

            ordersCollection.find(filter)
                    .forEach(doc -> {
                        Order order = documentToOrder(doc);
                        if (order != null) {
                            orders.add(order);
                        }
                    });

            System.out.println("✅ Завершенных заказов сегодня: " + orders.size());

        } catch (Exception e) {
            System.err.println("❌ Ошибка получения завершенных заказов: " + e.getMessage());
        }

        return orders;
    }

    // ПОЛУЧЕНИЕ АКТИВНОГО ЗАКАЗА ДЛЯ СТОЛА (НОВОЕ)
    public Order getActiveOrderForTable(int tableNumber) {
        try {
            Document doc = ordersCollection.find(
                    Filters.and(
                            Filters.eq("tableNumber", tableNumber),
                            Filters.eq("status", "active")
                    )
            ).first();

            return doc != null ? documentToOrder(doc) : null;

        } catch (Exception e) {
            System.err.println("❌ Ошибка получения заказа стола: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ ВСЕХ АКТИВНЫХ ЗАКАЗОВ (работает)
    public List<Order> getActiveOrders() {
        List<Order> orders = new ArrayList<>();
        try {
            ordersCollection.find(Filters.eq("status", "active"))
                    .forEach(doc -> {
                        Order order = documentToOrder(doc);
                        if (order != null) {
                            orders.add(order);
                        }
                    });
            System.out.println("✅ Загружено активных заказов: " + orders.size());
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения активных заказов: " + e.getMessage());
        }
        return orders;
    }

    // ПОЛУЧЕНИЕ ВСЕХ ЗАКАЗОВ ОФИЦИАНТА (НОВОЕ)
    public List<Order> getOrdersByWaiter(String waiterId) {
        List<Order> orders = new ArrayList<>();
        try {
            ordersCollection.find(Filters.eq("waiterId", waiterId))
                    .forEach(doc -> orders.add(documentToOrder(doc)));
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения заказов официанта: " + e.getMessage());
        }
        return orders;
    }

    // ЗАКРЫТИЕ ЗАКАЗА (работает)
    public boolean closeOrder(String orderId) {
        try {
            ordersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(orderId)),
                    Updates.combine(
                            Updates.set("status", "closed"),
                            Updates.set("updatedAt", new Date())
                    )
            );
            System.out.println("✅ Заказ закрыт: " + orderId);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка закрытия заказа: " + e.getMessage());
            return false;
        }
    }
    public boolean updateOrder(Order order) {
        try {
            // Подготавливаем обновления
            List<Bson> updates = new ArrayList<>();
            updates.add(Updates.set("customerName", order.getCustomerName()));
            updates.add(Updates.set("totalAmount", order.getTotalAmount()));
            updates.add(Updates.set("status", order.getStatus()));
            updates.add(Updates.set("notes", order.getNotes()));
            updates.add(Updates.set("updatedAt", new Date()));

            // Добавляем позиции заказа
            if (order.getItems() != null) {
                List<Document> itemsDocuments = new ArrayList<>();
                for (OrderItem item : order.getItems()) {
                    Document itemDoc = new Document()
                            .append("menuItemId", item.getMenuItemId())
                            .append("menuItemName", item.getMenuItemName())
                            .append("quantity", item.getQuantity())
                            .append("price", item.getPrice());
                    itemsDocuments.add(itemDoc);
                }
                updates.add(Updates.set("items", itemsDocuments));
            }

            // Выполняем обновление
            ordersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(order.getId())),
                    Updates.combine(updates)
            );
            return true;

        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления заказа: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    // ОБНОВЛЕНИЕ СТАТУСА ЗАКАЗА (НОВОЕ)
    public boolean updateOrderStatus(String orderId, String status) {
        try {
            ordersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(orderId)),
                    Updates.combine(
                            Updates.set("status", status),
                            Updates.set("updatedAt", new Date())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления статуса заказа: " + e.getMessage());
            return false;
        }
    }

    // ДОБАВЛЕНИЕ ПОЗИЦИИ В ЗАКАЗ (НОВОЕ)
    public boolean addItemToOrder(String orderId, OrderItem item) {
        try {
            Document itemDoc = new Document()
                    .append("_id", new ObjectId())
                    .append("menuItemId", item.getMenuItemId())
                    .append("menuItemName", item.getMenuItemName())
                    .append("quantity", item.getQuantity())
                    .append("price", item.getPrice())
                    .append("notes", item.getNotes());

            ordersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(orderId)),
                    Updates.push("items", itemDoc)
            );
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка добавления позиции: " + e.getMessage());
            return false;
        }
    }

    // УДАЛЕНИЕ ПОЗИЦИИ ИЗ ЗАКАЗА (НОВОЕ)
    public boolean removeItemFromOrder(String orderId, String itemId) {
        try {
            ordersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(orderId)),
                    Updates.pull("items", Filters.eq("_id", new ObjectId(itemId)))
            );
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка удаления позиции: " + e.getMessage());
            return false;
        }
    }

    // РАСЧЕТ ВЫРУЧКИ ЗА СЕГОДНЯ (НОВОЕ)
    public double getTodayRevenue() {
        try {
            // Дата начала сегодняшнего дня
            Date startOfDay = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000);

            List<Document> pipeline = new ArrayList<>();
            pipeline.add(new Document("$match",
                    new Document("status", "closed")
                            .append("updatedAt", new Document("$gte", startOfDay))));
            pipeline.add(new Document("$unwind", "$items"));
            pipeline.add(new Document("$group",
                    new Document("_id", null)
                            .append("total", new Document("$sum",
                                    new Document("$multiply", List.of("$items.price", "$items.quantity"))))));

            Document result = ordersCollection.aggregate(pipeline).first();
            return result != null ? result.getDouble("total") : 0.0;

        } catch (Exception e) {
            System.err.println("❌ Ошибка расчета выручки: " + e.getMessage());
            return 0.0;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Document → Order
    private Order documentToOrder(Document doc) {
        try {
            Order order = new Order();
            order.setId(doc.getObjectId("_id").toString());
            order.setTableId(doc.getString("tableId"));
            order.setTableNumber(doc.getInteger("tableNumber"));
            order.setWaiterId(doc.getString("waiterId"));
            order.setWaiterName(doc.getString("waiterName"));
            order.setCustomerName(doc.getString("customerName"));
            order.setStatus(doc.getString("status"));
            order.setCreatedAt(doc.getDate("createdAt"));
            order.setUpdatedAt(doc.getDate("updatedAt"));
            order.setNotes(doc.getString("notes"));

            // Позиции заказа
            List<Document> itemsDocs = doc.getList("items", Document.class, new ArrayList<>());
            List<OrderItem> items = new ArrayList<>();

            for (Document itemDoc : itemsDocs) {
                OrderItem item = new OrderItem();
                item.setId(itemDoc.getObjectId("_id").toString());
                item.setMenuItemId(itemDoc.getString("menuItemId"));
                item.setMenuItemName(itemDoc.getString("menuItemName"));
                item.setQuantity(itemDoc.getInteger("quantity"));
                item.setPrice(itemDoc.getDouble("price"));
                item.setNotes(itemDoc.getString("notes"));
                items.add(item);
            }

            order.setItems(items);
            return order;

        } catch (Exception e) {
            System.err.println("❌ Ошибка преобразования документа в Order: " + e.getMessage());
            System.err.println("Документ: " + doc.toJson());
            return null;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Order → Document
    private Document orderToDocument(Order order) {
        try {
            // Позиции заказа
            List<Document> itemsDocs = new ArrayList<>();
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    itemsDocs.add(new Document()
                            .append("_id", item.getId() != null ? new ObjectId(item.getId()) : new ObjectId())
                            .append("menuItemId", item.getMenuItemId())
                            .append("menuItemName", item.getMenuItemName())
                            .append("quantity", item.getQuantity())
                            .append("price", item.getPrice())
                            .append("notes", item.getNotes()));
                }
            }

            return new Document()
                    .append("tableId", order.getTableId())
                    .append("tableNumber", order.getTableNumber())
                    .append("waiterId", order.getWaiterId())
                    .append("waiterName", order.getWaiterName())
                    .append("customerName", order.getCustomerName())
                    .append("status", order.getStatus())
                    .append("createdAt", order.getCreatedAt() != null ? order.getCreatedAt() : new Date())
                    .append("updatedAt", order.getUpdatedAt() != null ? order.getUpdatedAt() : new Date())
                    .append("notes", order.getNotes())
                    .append("items", itemsDocs);

        } catch (Exception e) {
            System.err.println("❌ Ошибка преобразования Order в документ: " + e.getMessage());
            throw e;
        }
    }
}
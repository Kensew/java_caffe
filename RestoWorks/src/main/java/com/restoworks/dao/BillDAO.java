package com.restoworks.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.restoworks.model.Bill;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.Date;

public class BillDAO {
    private final MongoCollection<Document> billsCollection;

    public BillDAO() {
        this.billsCollection = DatabaseConnection.getDatabase().getCollection("bills");
    }

    // СОЗДАНИЕ СЧЕТА ДЛЯ ЗАКАЗА
    public String createBill(Bill bill) {
        try {
            // Проверяем, нет ли уже счета для этого заказа
            Document existing = billsCollection.find(Filters.eq("orderId", bill.getOrderId())).first();
            if (existing != null) {
                System.out.println("⚠️ Счет для заказа " + bill.getOrderId() + " уже существует");
                return existing.getObjectId("_id").toString();
            }

            Document doc = billToDocument(bill);
            billsCollection.insertOne(doc);

            String billId = doc.getObjectId("_id").toString();
            System.out.println("✅ Счет создан: " + billId + " для заказа " + bill.getOrderId());
            return billId;

        } catch (Exception e) {
            System.err.println("❌ Ошибка создания счета: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // ПОЛУЧЕНИЕ СЧЕТА ПО ID
    public Bill getBillById(String id) {
        try {
            Document doc = billsCollection.find(Filters.eq("_id", new ObjectId(id))).first();
            return doc != null ? documentToBill(doc) : null;
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения счета: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ СЧЕТА ПО ID ЗАКАЗА
    public Bill getBillByOrderId(String orderId) {
        try {
            Document doc = billsCollection.find(Filters.eq("orderId", orderId)).first();
            return doc != null ? documentToBill(doc) : null;
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения счета по заказу: " + e.getMessage());
            return null;
        }
    }

    // ОБНОВЛЕНИЕ СТАТУСА ОПЛАТЫ
    public boolean updatePaymentStatus(String billId, String status, String paymentMethod) {
        try {
            Document update = new Document("paymentStatus", status)
                    .append("paymentMethod", paymentMethod)
                    .append("updatedAt", new Date());

            if ("paid".equals(status)) {
                update.append("paidAt", new Date());
            }

            billsCollection.updateOne(
                    Filters.eq("_id", new ObjectId(billId)),
                    new Document("$set", update)
            );

            System.out.println("✅ Статус оплаты обновлен: " + billId + " -> " + status);
            return true;

        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления статуса оплаты: " + e.getMessage());
            return false;
        }
    }

    // ДОБАВЛЕНИЕ СКИДКИ
    public boolean applyDiscount(String billId, double discount) {
        try {
            Bill bill = getBillById(billId);
            if (bill == null) {
                System.err.println("❌ Счет не найден: " + billId);
                return false;
            }

            double finalAmount = bill.getTotalAmount() - discount;
            if (finalAmount < 0) {
                System.err.println("❌ Скидка превышает сумму заказа");
                return false;
            }

            billsCollection.updateOne(
                    Filters.eq("_id", new ObjectId(billId)),
                    Updates.combine(
                            Updates.set("discount", discount),
                            Updates.set("finalAmount", finalAmount),
                            Updates.set("updatedAt", new Date())
                    )
            );

            System.out.println("✅ Скидка применена: " + billId + " - " + discount + " руб.");
            return true;

        } catch (Exception e) {
            System.err.println("❌ Ошибка применения скидки: " + e.getMessage());
            return false;
        }
    }

    // ПОЛУЧЕНИЕ ВЫРУЧКИ ЗА ПЕРИОД
    public double getRevenueForPeriod(Date startDate, Date endDate) {
        try {
            Document match = new Document("$match",
                    new Document("paymentStatus", "paid")
                            .append("paidAt", new Document("$gte", startDate).append("$lte", endDate)));

            Document group = new Document("$group",
                    new Document("_id", null)
                            .append("total", new Document("$sum", "$finalAmount")));

            Document result = billsCollection.aggregate(java.util.Arrays.asList(match, group)).first();
            return result != null ? result.getDouble("total") : 0.0;

        } catch (Exception e) {
            System.err.println("❌ Ошибка расчета выручки: " + e.getMessage());
            return 0.0;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Document → Bill
    private Bill documentToBill(Document doc) {
        try {
            Bill bill = new Bill();
            bill.setId(doc.getObjectId("_id").toString());
            bill.setOrderId(doc.getString("orderId"));
            bill.setTotalAmount(doc.getDouble("totalAmount"));
            bill.setDiscount(doc.getDouble("discount"));
            bill.setFinalAmount(doc.getDouble("finalAmount"));
            bill.setPaymentMethod(doc.getString("paymentMethod"));
            bill.setPaymentStatus(doc.getString("paymentStatus"));
            bill.setPaidAt(doc.getDate("paidAt"));
            bill.setWaiterId(doc.getString("waiterId"));
            bill.setNotes(doc.getString("notes"));
            bill.setCreatedAt(doc.getDate("createdAt"));
            bill.setUpdatedAt(doc.getDate("updatedAt"));
            return bill;
        } catch (Exception e) {
            System.err.println("❌ Ошибка преобразования документа в Bill: " + e.getMessage());
            System.err.println("Документ: " + doc.toJson());
            return null;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Bill → Document
    private Document billToDocument(Bill bill) {
        return new Document()
                .append("orderId", bill.getOrderId())
                .append("totalAmount", bill.getTotalAmount())
                .append("discount", bill.getDiscount())
                .append("finalAmount", bill.getFinalAmount())
                .append("paymentMethod", bill.getPaymentMethod())
                .append("paymentStatus", bill.getPaymentStatus())
                .append("paidAt", bill.getPaidAt())
                .append("waiterId", bill.getWaiterId())
                .append("notes", bill.getNotes())
                .append("createdAt", bill.getCreatedAt() != null ? bill.getCreatedAt() : new Date())
                .append("updatedAt", bill.getUpdatedAt() != null ? bill.getUpdatedAt() : new Date());
    }
}
package com.restoworks.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.restoworks.model.Table;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;

public class TableDAO {
    private final MongoCollection<Document> tablesCollection;

    public TableDAO() {
        this.tablesCollection = DatabaseConnection.getDatabase().getCollection("tables");
    }

    // ПОЛУЧЕНИЕ ВСЕХ СТОЛОВ
    public List<Table> getAllTables() {
        List<Table> tables = new ArrayList<>();
        try {
            tablesCollection.find().forEach(doc -> {
                Table table = documentToTable(doc);
                if (table != null) {
                    tables.add(table);
                }
            });
            System.out.println("✅ Загружено столов: " + tables.size());
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения столов: " + e.getMessage());
        }
        return tables;
    }

    // ПОЛУЧЕНИЕ СТОЛА ПО ID
    public Table getTableById(String id) {
        try {
            Document doc = tablesCollection.find(Filters.eq("_id", new ObjectId(id))).first();
            return doc != null ? documentToTable(doc) : null;
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения стола: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ СТОЛА ПО НОМЕРУ
    public Table getTableByNumber(int number) {
        try {
            Document doc = tablesCollection.find(Filters.eq("number", number)).first();
            return doc != null ? documentToTable(doc) : null;
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения стола: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ СВОБОДНЫХ СТОЛОВ
    public List<Table> getFreeTables() {
        List<Table> freeTables = new ArrayList<>();
        try {
            tablesCollection.find(Filters.eq("status", "free"))
                    .forEach(doc -> {
                        Table table = documentToTable(doc);
                        if (table != null) {
                            freeTables.add(table);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения свободных столов: " + e.getMessage());
        }
        return freeTables;
    }

    // ПОЛУЧЕНИЕ ЗАНЯТЫХ СТОЛОВ
    public List<Table> getOccupiedTables() {
        List<Table> occupiedTables = new ArrayList<>();
        try {
            tablesCollection.find(Filters.eq("status", "occupied"))
                    .forEach(doc -> {
                        Table table = documentToTable(doc);
                        if (table != null) {
                            occupiedTables.add(table);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения занятых столов: " + e.getMessage());
        }
        return occupiedTables;
    }

    // ОБНОВЛЕНИЕ СТАТУСА СТОЛА
    public boolean updateTableStatus(String tableId, String status) {
        try {
            tablesCollection.updateOne(
                    Filters.eq("_id", new ObjectId(tableId)),
                    Updates.set("status", status)
            );
            System.out.println("✅ Статус стола обновлен: " + tableId + " -> " + status);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления статуса стола: " + e.getMessage());
            return false;
        }
    }

    // СОЗДАНИЕ НОВОГО СТОЛА
    public boolean createTable(Table table) {
        try {
            // Проверяем, нет ли стола с таким номером
            Document existing = tablesCollection.find(Filters.eq("number", table.getNumber())).first();
            if (existing != null) {
                System.err.println("❌ Стол с номером " + table.getNumber() + " уже существует");
                return false;
            }

            tablesCollection.insertOne(tableToDocument(table));
            System.out.println("✅ Стол создан: №" + table.getNumber());
            return true;

        } catch (Exception e) {
            System.err.println("❌ Ошибка создания стола: " + e.getMessage());
            return false;
        }
    }

    // ОБНОВЛЕНИЕ КООРДИНАТ СТОЛА
    public boolean updateTablePosition(String tableId, int x, int y) {
        try {
            tablesCollection.updateOne(
                    Filters.eq("_id", new ObjectId(tableId)),
                    Updates.combine(
                            Updates.set("x", x),
                            Updates.set("y", y)
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления позиции стола: " + e.getMessage());
            return false;
        }
    }

    // УДАЛЕНИЕ СТОЛА
    public boolean deleteTable(String tableId) {
        try {
            tablesCollection.deleteOne(Filters.eq("_id", new ObjectId(tableId)));
            System.out.println("✅ Стол удален: " + tableId);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка удаления стола: " + e.getMessage());
            return false;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Document → Table
    private Table documentToTable(Document doc) {
        try {
            Table table = new Table();
            table.setId(doc.getObjectId("_id").toString());
            table.setNumber(doc.getInteger("number"));
            table.setCapacity(doc.getInteger("capacity"));
            table.setStatus(doc.getString("status"));
            table.setX(doc.getInteger("x", 0));
            table.setY(doc.getInteger("y", 0));
            return table;
        } catch (Exception e) {
            System.err.println("❌ Ошибка преобразования документа в Table: " + e.getMessage());
            System.err.println("Документ: " + doc.toJson());
            return null;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Table → Document
    private Document tableToDocument(Table table) {
        return new Document()
                .append("number", table.getNumber())
                .append("capacity", table.getCapacity())
                .append("status", table.getStatus())
                .append("x", table.getX())
                .append("y", table.getY());
    }
}
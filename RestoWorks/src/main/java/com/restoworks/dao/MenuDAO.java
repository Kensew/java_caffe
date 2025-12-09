package com.restoworks.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.restoworks.model.MenuItem;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MenuDAO {
    private final MongoCollection<Document> menuCollection;

    public MenuDAO() {
        this.menuCollection = DatabaseConnection.getDatabase().getCollection("menu_items");
    }

    // ПОЛУЧЕНИЕ ВСЕХ БЛЮД
    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        try {
            menuCollection.find().forEach(doc -> {
                MenuItem item = documentToMenuItem(doc);
                if (item != null) {
                    items.add(item);
                }
            });
            System.out.println("✅ Загружено блюд: " + items.size());
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения меню: " + e.getMessage());
        }
        return items;
    }

    // ПОЛУЧЕНИЕ БЛЮДА ПО ID
    public MenuItem getMenuItemById(String id) {
        try {
            Document doc = menuCollection.find(Filters.eq("_id", new ObjectId(id))).first();
            return doc != null ? documentToMenuItem(doc) : null;
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения блюда: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ БЛЮД ПО КАТЕГОРИИ
    public List<MenuItem> getMenuItemsByCategory(String category) {
        List<MenuItem> items = new ArrayList<>();
        try {
            menuCollection.find(Filters.eq("category", category))
                    .forEach(doc -> {
                        MenuItem item = documentToMenuItem(doc);
                        if (item != null) {
                            items.add(item);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения блюд по категории: " + e.getMessage());
        }
        return items;
    }

    // ПОЛУЧЕНИЕ ДОСТУПНЫХ БЛЮД
    public List<MenuItem> getAvailableMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        try {
            menuCollection.find(Filters.eq("available", true))
                    .forEach(doc -> {
                        MenuItem item = documentToMenuItem(doc);
                        if (item != null) {
                            items.add(item);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения доступных блюд: " + e.getMessage());
        }
        return items;
    }

    // ПОЛУЧЕНИЕ ВСЕХ КАТЕГОРИЙ
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        try {
            menuCollection.distinct("category", String.class).forEach(categories::add);
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения категорий: " + e.getMessage());
        }
        return categories;
    }

    // ПОИСК БЛЮД ПО НАЗВАНИЮ
    public List<MenuItem> searchMenuItems(String query) {
        List<MenuItem> items = new ArrayList<>();
        try {
            // Регистронезависимый поиск
            Pattern regex = Pattern.compile(query, Pattern.CASE_INSENSITIVE);
            menuCollection.find(Filters.regex("name", regex))
                    .forEach(doc -> {
                        MenuItem item = documentToMenuItem(doc);
                        if (item != null) {
                            items.add(item);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка поиска блюд: " + e.getMessage());
        }
        return items;
    }

    // СОЗДАНИЕ НОВОГО БЛЮДА
    public boolean createMenuItem(MenuItem item) {
        try {
            Document doc = menuItemToDocument(item);
            menuCollection.insertOne(doc);

            String itemId = doc.getObjectId("_id").toString();
            item.setId(itemId);

            System.out.println("✅ Блюдо создано: " + item.getName() + " (ID: " + itemId + ")");
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка создания блюда: " + e.getMessage());
            return false;
        }
    }

    // ОБНОВЛЕНИЕ ДОСТУПНОСТИ БЛЮДА
    public boolean updateMenuItemAvailability(String itemId, boolean available) {
        try {
            menuCollection.updateOne(
                    Filters.eq("_id", new ObjectId(itemId)),
                    Updates.set("available", available)
            );
            System.out.println("✅ Обновлена доступность блюда: " + itemId + " -> " + available);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления доступности блюда: " + e.getMessage());
            return false;
        }
    }

    // ОБНОВЛЕНИЕ ЦЕНЫ БЛЮДА
    public boolean updateMenuItemPrice(String itemId, double newPrice) {
        try {
            menuCollection.updateOne(
                    Filters.eq("_id", new ObjectId(itemId)),
                    Updates.set("price", newPrice)
            );
            System.out.println("✅ Обновлена цена блюда: " + itemId + " -> " + newPrice);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления цены: " + e.getMessage());
            return false;
        }
    }

    // ОБНОВЛЕНИЕ ВСЕЙ ИНФОРМАЦИИ О БЛЮДЕ
    public boolean updateMenuItem(MenuItem item) {
        try {
            Document update = new Document("$set",
                    new Document("name", item.getName())
                            .append("category", item.getCategory())
                            .append("price", item.getPrice())
                            .append("available", item.isAvailable()));

            menuCollection.updateOne(
                    Filters.eq("_id", new ObjectId(item.getId())),
                    update
            );
            System.out.println("✅ Блюдо обновлено: " + item.getName());
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления блюда: " + e.getMessage());
            return false;
        }
    }

    // УДАЛЕНИЕ БЛЮДА
    public boolean deleteMenuItem(String itemId) {
        try {
            menuCollection.deleteOne(Filters.eq("_id", new ObjectId(itemId)));
            System.out.println("✅ Блюдо удалено: " + itemId);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка удаления блюда: " + e.getMessage());
            return false;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Document → MenuItem
    private MenuItem documentToMenuItem(Document doc) {
        try {
            MenuItem item = new MenuItem();
            item.setId(doc.getObjectId("_id").toString());
            item.setName(doc.getString("name"));
            item.setCategory(doc.getString("category"));

            // Обработка цены (может быть Integer или Double)
            Object priceObj = doc.get("price");
            if (priceObj instanceof Integer) {
                item.setPrice(((Integer) priceObj).doubleValue());
            } else if (priceObj instanceof Double) {
                item.setPrice((Double) priceObj);
            } else {
                item.setPrice(0.0);
            }

            // Обработка available
            Object availableObj = doc.get("available");
            if (availableObj instanceof Boolean) {
                item.setAvailable((Boolean) availableObj);
            } else {
                item.setAvailable(true);
            }

            return item;
        } catch (Exception e) {
            System.err.println("❌ Ошибка преобразования документа в MenuItem: " + e.getMessage());
            System.err.println("Документ: " + doc.toJson());
            return null;
        }
    }

    // ПРЕОБРАЗОВАНИЕ MenuItem → Document
    private Document menuItemToDocument(MenuItem item) {
        return new Document()
                .append("name", item.getName())
                .append("category", item.getCategory())
                .append("price", item.getPrice())
                .append("available", item.isAvailable());
    }
}
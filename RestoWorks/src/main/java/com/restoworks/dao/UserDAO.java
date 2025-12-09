package com.restoworks.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.restoworks.model.User;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private final MongoCollection<Document> usersCollection;

    public UserDAO() {
        this.usersCollection = DatabaseConnection.getDatabase().getCollection("users");
    }

    // АУТЕНТИФИКАЦИЯ ПОЛЬЗОВАТЕЛЯ
    public User authenticate(String username, String password) {
        try {
            Document doc = usersCollection.find(
                    Filters.and(
                            Filters.eq("username", username),
                            Filters.eq("password", password)
                    )
            ).first();

            if (doc != null) {
                User user = documentToUser(doc);
                System.out.println("✅ Аутентификация успешна: " + user.getFullName());
                return user;
            }
            System.out.println("❌ Неверный логин или пароль: " + username);
            return null;

        } catch (Exception e) {
            System.err.println("❌ Ошибка аутентификации: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ ПОЛЬЗОВАТЕЛЯ ПО ID
    public User getUserById(String id) {
        try {
            Document doc = usersCollection.find(Filters.eq("_id", new ObjectId(id))).first();
            return doc != null ? documentToUser(doc) : null;
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения пользователя: " + e.getMessage());
            return null;
        }
    }

    // ПОЛУЧЕНИЕ ВСЕХ ПОЛЬЗОВАТЕЛЕЙ
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try {
            usersCollection.find().forEach(doc -> {
                User user = documentToUser(doc);
                if (user != null) {
                    users.add(user);
                }
            });
            System.out.println("✅ Загружено пользователей: " + users.size());
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения пользователей: " + e.getMessage());
        }
        return users;
    }

    // ПОЛУЧЕНИЕ ВСЕХ ОФИЦИАНТОВ
    public List<User> getAllWaiters() {
        List<User> waiters = new ArrayList<>();
        try {
            usersCollection.find(Filters.eq("role", "waiter"))
                    .forEach(doc -> {
                        User user = documentToUser(doc);
                        if (user != null) {
                            waiters.add(user);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения официантов: " + e.getMessage());
        }
        return waiters;
    }

    // ПОЛУЧЕНИЕ ВСЕХ АДМИНИСТРАТОРОВ
    public List<User> getAllAdmins() {
        List<User> admins = new ArrayList<>();
        try {
            usersCollection.find(Filters.eq("role", "admin"))
                    .forEach(doc -> {
                        User user = documentToUser(doc);
                        if (user != null) {
                            admins.add(user);
                        }
                    });
        } catch (Exception e) {
            System.err.println("❌ Ошибка получения администраторов: " + e.getMessage());
        }
        return admins;
    }

    // СОЗДАНИЕ НОВОГО ПОЛЬЗОВАТЕЛЯ
    public boolean createUser(User user) {
        try {
            // Проверяем, нет ли пользователя с таким логином
            Document existing = usersCollection.find(Filters.eq("username", user.getUsername())).first();
            if (existing != null) {
                System.err.println("❌ Пользователь с логином " + user.getUsername() + " уже существует");
                return false;
            }

            Document newUser = userToDocument(user);
            usersCollection.insertOne(newUser);

            String userId = newUser.getObjectId("_id").toString();
            user.setId(userId);

            System.out.println("✅ Пользователь создан: " + user.getUsername() + " (ID: " + userId + ")");
            return true;

        } catch (Exception e) {
            System.err.println("❌ Ошибка создания пользователя: " + e.getMessage());
            return false;
        }
    }

    // ОБНОВЛЕНИЕ ПОЛЬЗОВАТЕЛЯ
    public boolean updateUser(User user) {
        try {
            Document update = new Document("$set",
                    new Document("username", user.getUsername())
                            .append("fullName", user.getFullName())
                            .append("role", user.getRole())
                            .append("updatedAt", new java.util.Date()));

            // Если пароль не пустой, обновляем его
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                update.append("password", user.getPassword());
            }

            usersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(user.getId())),
                    update
            );

            System.out.println("✅ Пользователь обновлен: " + user.getUsername());
            return true;

        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления пользователя: " + e.getMessage());
            return false;
        }
    }

    // УДАЛЕНИЕ ПОЛЬЗОВАТЕЛЯ
    public boolean deleteUser(String userId) {
        try {
            // Нельзя удалить самого себя (проверка должна быть на уровне UI)
            usersCollection.deleteOne(Filters.eq("_id", new ObjectId(userId)));
            System.out.println("✅ Пользователь удален: " + userId);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка удаления пользователя: " + e.getMessage());
            return false;
        }
    }

    // ОБНОВЛЕНИЕ ПАРОЛЯ
    public boolean updatePassword(String userId, String newPassword) {
        try {
            usersCollection.updateOne(
                    Filters.eq("_id", new ObjectId(userId)),
                    Updates.combine(
                            Updates.set("password", newPassword),
                            Updates.set("updatedAt", new java.util.Date())
                    )
            );
            return true;
        } catch (Exception e) {
            System.err.println("❌ Ошибка обновления пароля: " + e.getMessage());
            return false;
        }
    }

    // ПРЕОБРАЗОВАНИЕ Document → User
    private User documentToUser(Document doc) {
        try {
            User user = new User();
            user.setId(doc.getObjectId("_id").toString());
            user.setUsername(doc.getString("username"));
            user.setPassword(doc.getString("password"));
            user.setFullName(doc.getString("fullName"));
            user.setRole(doc.getString("role"));
            return user;
        } catch (Exception e) {
            System.err.println("❌ Ошибка преобразования документа в User: " + e.getMessage());
            System.err.println("Документ: " + doc.toJson());
            return null;
        }
    }

    // ПРЕОБРАЗОВАНИЕ User → Document
    private Document userToDocument(User user) {
        return new Document()
                .append("username", user.getUsername())
                .append("password", user.getPassword())
                .append("fullName", user.getFullName())
                .append("role", user.getRole())
                .append("createdAt", new java.util.Date())
                .append("updatedAt", new java.util.Date());
    }
}
package com.restoworks.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class DatabaseConnection {
    private static MongoClient mongoClient = null;
    private static MongoDatabase database = null;

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "restoworks_db";

    private DatabaseConnection() {
        // приватный конструктор для синглтона
    }

    public static MongoDatabase getDatabase() {
        if (database == null) {
            try {
                mongoClient = MongoClients.create(CONNECTION_STRING);
                database = mongoClient.getDatabase(DATABASE_NAME);

                // Проверяем подключение
                Document pingResult = database.runCommand(new Document("ping", 1));
                System.out.println("✅ Подключение к MongoDB успешно установлено");

            } catch (Exception e) {
                System.err.println("❌ Ошибка подключения к MongoDB: " + e.getMessage());
                System.err.println("Убедитесь, что MongoDB запущен: mongod --dbpath \"C:\\data\\db\"");
                throw new RuntimeException("Не удалось подключиться к базе данных", e);
            }
        }
        return database;
    }

    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            database = null;
            System.out.println("Соединение с MongoDB закрыто");
        }
    }

    // Метод для быстрой проверки подключения
    public static boolean isConnected() {
        try {
            getDatabase();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

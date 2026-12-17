package com.example.dockerapi.service;

import com.example.dockerapi.mapper.DatabaseMapper;
import org.springframework.stereotype.Service;

@Service
public class DatabaseService {

    private final DatabaseMapper databaseMapper;

    public DatabaseService(DatabaseMapper databaseMapper) {
        this.databaseMapper = databaseMapper;
    }

    public void createNewDatabase(String dbName) {
        if (dbName == null || !dbName.matches("^[a-zA-Z0-9_]+$")) {
            throw new IllegalArgumentException("不正なデータベース名です: " + dbName);
        }

        databaseMapper.checkConnection();

        if (!databaseMapper.existsDatabase(dbName)) {
            databaseMapper.createDatabase(dbName);
        }
    }
}

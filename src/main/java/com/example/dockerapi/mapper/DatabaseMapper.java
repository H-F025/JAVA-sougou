package com.example.dockerapi.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface DatabaseMapper {

    @Select("SELECT 1")
    int checkConnection();

    // データベースの存在確認
    @Select("SELECT EXISTS(SELECT 1 FROM pg_database WHERE datname = #{dbName})")
    boolean existsDatabase(@Param("dbName") String dbName);

    // データベース作成（DDLなので ${} を使用）
    @Update("CREATE DATABASE ${dbName}")
    void createDatabase(@Param("dbName") String dbName);
}


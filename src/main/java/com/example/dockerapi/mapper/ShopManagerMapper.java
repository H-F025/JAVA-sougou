package com.example.dockerapi.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ShopManagerMapper {

    boolean existsByEmail(String email);

    /** 代表の担当者を登録する */
    void insertPrimary(
            @Param("shopId") Long shopId,
            @Param("name") String name,
            @Param("email") String email,
            @Param("passwordHash") String passwordHash);
}

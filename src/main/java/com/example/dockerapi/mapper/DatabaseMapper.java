package com.example.dockerapi.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DatabaseMapper {

    @Select("SELECT 1")
    int checkConnection();
}

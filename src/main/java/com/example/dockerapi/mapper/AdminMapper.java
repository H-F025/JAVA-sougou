package com.example.dockerapi.mapper;

import com.example.dockerapi.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminMapper {

    /** メールアドレスで探す。いなければ null */
    Admin findByEmail(String email);

    /** IDで探す。いなければ null */
    Admin findById(long id);
}
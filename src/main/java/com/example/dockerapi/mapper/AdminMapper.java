package com.example.dockerapi.mapper;

import com.example.dockerapi.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface AdminMapper {

    /** メールアドレスで探す。いなければ null */
    Admin findByEmail(String email);

    /** IDで探す。いなければ null */
    Admin findById(long id);

    /** 全員のメールアドレス（審査依頼メールの宛先） */
    List<String> findAllEmails();
}
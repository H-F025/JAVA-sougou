package com.example.dockerapi.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.dockerapi.entity.ShopManagerLogin;

@Mapper
public interface ShopManagerMapper {
        boolean existsByEmail(String email);

        /** 代表の担当者を登録する */
        void insertPrimary(
                @Param("shopId") Long shopId,
                @Param("name") String name,
                @Param("email") String email,
                @Param("passwordHash") String passwordHash);

        /** この店舗の代表者以外が、同じメールアドレスを使っているか */
        boolean existsByEmailExceptPrimary(@Param("email") String email, @Param("shopId") Long shopId);

        /** 代表者の名前・メールアドレスを更新する（null の項目は変えない） */
        void updatePrimary(
                @Param("shopId") Long shopId, @Param("name") String name, @Param("email") String email);

        /** ログインに使う情報をメールアドレスで探す。いなければ null */
        ShopManagerLogin findLoginByEmail(String email);

        /** 担当者の店舗ID。いなければ null */
        Long findShopId(Long managerId);
}

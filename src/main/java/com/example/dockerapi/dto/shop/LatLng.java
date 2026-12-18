package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/** 緯度・経度 */
public record LatLng(
        @NotNull(message = "緯度を入力してください")
        @DecimalMin(value = "-90", message = "緯度は-90〜90で入力してください")
        @DecimalMax(value = "90", message = "緯度は-90〜90で入力してください")
        Double lat,

        @NotNull(message = "経度を入力してください")
        @DecimalMin(value = "-180", message = "経度は-180〜180で入力してください")
        @DecimalMax(value = "180", message = "経度は-180〜180で入力してください")
        Double lng
) {}
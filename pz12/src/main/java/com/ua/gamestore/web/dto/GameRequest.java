package com.ua.gamestore.web.dto;

import java.math.BigDecimal;

/** Вхідний DTO для створення/оновлення гри — без id (його призначає сервер). */
public record GameRequest(
        String title, String developer, BigDecimal price, Integer releaseYear,
        String platform, Integer ageRating, String coverUrl, String description
) {
}

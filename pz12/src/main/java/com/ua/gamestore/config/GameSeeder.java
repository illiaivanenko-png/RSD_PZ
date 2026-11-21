package com.ua.gamestore.config;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.GameRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class GameSeeder implements ApplicationRunner {

    private final GameRepository repository;

    public GameSeeder(GameRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        repository.save(new Game(null, "S.T.A.L.K.E.R. 2: Heart of Chornobyl", "GSC Game World",
                new BigDecimal("1499.00"), 2024, "PC", 18, "/covers/stalker2.jpg",
                "Шутер з елементами виживання у відкритому світі Зони відчуження."));
        repository.save(new Game(null, "The Legend of Zelda: Tears of the Kingdom", "Nintendo",
                new BigDecimal("2199.00"), 2023, "Switch", 12, "/covers/zelda-totk.jpg",
                "Пригодницька гра у величезному світі Гайрула та небесних островів."));
        repository.save(new Game(null, "Horizon Forbidden West", "Guerrilla Games",
                new BigDecimal("1799.00"), 2022, "PlayStation", 16, "/covers/horizon-fw.jpg",
                "Мисливиця Елой вирушає на Заборонений Захід, сповнений механічних істот."));
        repository.save(new Game(null, "Stardew Valley", "ConcernedApe",
                new BigDecimal("229.00"), 2016, "PC", 7, "/covers/stardew.jpg",
                "Затишний фермерський симулятор із риболовлею, крафтом і дружбою з сусідами."));
        repository.save(new Game(null, "Forza Horizon 5", "Playground Games",
                new BigDecimal("1599.00"), 2021, "Xbox", 3, "/covers/forza5.jpg",
                "Автомобільні перегони відкритого світу на дорогах Мексики."));
    }
}

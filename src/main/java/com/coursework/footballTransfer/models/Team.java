package com.coursework.footballTransfer.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * <h1>Сущность, представляющая команду в системе трансферов.</h1>
 *
 * <p>Класс соответствует таблице "Team" в базе данных и содержит основную информацию о команде.</p>
 *
 * <h2>Основные поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор команды (автогенерация)</li>
 *   <li><b>name</b> - название команды (обязательное поле)</li>
 *   <li><b>country</b> - страна происхождения команды (обязательное поле)</li>
 *   <li><b>city</b> - город происхождения команды</li>
 *   <li><b>stadium</b> - стадион команды</li>
 *   <li><b>foundedDate</b> - дата создания команды</li>
 *   <li><b>budget</b> - бюджет команды (обязательное поле)</li>
 *   <li><b>status</b> - статус команды (по умолчанию "Активная")</li>
 * </ul>
 *
 * @see jakarta.persistence.Entity
 * @see jakarta.persistence.Table
 */
@Entity
@Table(name = "Team")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private String name;

    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private String country;

    @Column(columnDefinition = "VARCHAR(50)")
    private String city;

    @Column(columnDefinition = "VARCHAR(50)")
    private String stadium;

    private LocalDate foundedDate;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal budget;

    @Column(nullable = false, columnDefinition = "VARCHAR(20)")
    @Builder.Default
    private String status = "Активная";
}

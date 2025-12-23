package com.coursework.footballTransfer.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * <h1>Сущность, представляющая футболиста в системе трансферов.</h1>
 *
 * <p>Класс соответствует таблице "Player" в базе данных и содержит основную информацию о футболисте.</p>
 *
 * <h2>Основные поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор игрока (автогенерация)</li>
 *   <li><b>firstName</b> - имя игрока (обязательное поле)</li>
 *   <li><b>lastName</b> - фамилия игрока (обязательное поле)</li>
 *   <li><b>birthDate</b> - дата рождения</li>
 *   <li><b>nationality</b> - национальность</li>
 *   <li><b>position</b> - позиция на поле</li>
 *   <li><b>status</b> - статус игрока (по умолчанию "Свободный агент")</li>
 * </ul>
 *
 * @see jakarta.persistence.Entity
 * @see jakarta.persistence.Table
 * @see lombok.Builder
 * @see lombok.AllArgsConstructor
 * @see lombok.NoArgsConstructor
 */
@Entity
@Table(name = "Player")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private String firstName;

    @Column(nullable = false, columnDefinition = "VARCHAR(50)")
    private String lastName;

    private LocalDate birthDate;

    @Column(columnDefinition = "VARCHAR(100)")
    private String nationality;

    @Column(columnDefinition = "VARCHAR(30)")
    private String position;

    @Column(nullable = false, columnDefinition = "VARCHAR(20)")
    @Builder.Default
    private String status = "Свободный агент";
}

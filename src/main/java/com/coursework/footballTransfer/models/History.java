package com.coursework.footballTransfer.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * <h1>Сущность, представляющая историю трансферов в системе.</h1>
 *
 * <p>Класс соответствует таблице "History" в базе данных и хранит информацию обо всех операциях с игроками.</p>
 *
 * <h2>Основные поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор записи истории (автогенерация)</li>
 *   <li><b>player</b> - ссылка на сущность игрока (обязательное поле)</li>
 *   <li><b>team</b> - ссылка на сущность команды (обязательное поле)</li>
 *   <li><b>operationType</b> - тип операции (например: "Куплен", "Ушел", "Завершил карьеру")</li>
 *   <li><b>date</b> - дата совершения операции (устанавливается автоматически)</li>
 * </ul>
 *
 * @see jakarta.persistence.Entity
 * @see jakarta.persistence.Table
 */
@Entity
@Table(name = "History")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class History {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(nullable = false, columnDefinition = "VARCHAR(30)")
    private String operationType;

    @Column(nullable = false)
    @Builder.Default
    private LocalDate date = LocalDate.now();
}

package com.coursework.footballTransfer.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * <h1>Сущность, представляющая контракт между игроком и командой.</h1>
 *
 * <p>Класс соответствует таблице "Contract" в базе данных и определяет условия сотрудничества.</p>
 *
 * <h2>Основные поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор контракта (автогенерация)</li>
 *   <li><b>player</b> - игрок, подписавший контракт (обязательное поле)</li>
 *   <li><b>team</b> - команда, подписавшая контракт (обязательное поле)</li>
 *   <li><b>startDate</b> - дата начала действия контракта (обязательное поле)</li>
 *   <li><b>endDate</b> - дата окончания действия контракта (обязательное поле)</li>
 *   <li><b>salary</b> - зарплата игрока по контракту (обязательное поле)</li>
 *   <li><b>buyoutPrice</b> - выкупная цена контракта (обязательное поле)</li>
 *   <li><b>numberJersey</b> - номер игрока на футболке (обязательное поле)</li>
 * </ul>
 *
 * @see jakarta.persistence.Entity
 * @see jakarta.persistence.Table
 */
@Entity
@Table(name = "Contract")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal salary;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal buyoutPrice;

    @Column(nullable = false)
    private int numberJersey;
}

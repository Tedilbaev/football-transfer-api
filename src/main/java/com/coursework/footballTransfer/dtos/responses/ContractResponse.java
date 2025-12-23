package com.coursework.footballTransfer.dtos.responses;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных о контракте между игроком и командой в ответах API.
 * Содержит все поля, необходимые для отображения информации о контракте между игроком и командой.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор контракта</li>
 *   <li><b>player</b> - игрок, подписавший контракт</li>
 *   <li><b>team</b> - команда, подписавшая контракт</li>
 *   <li><b>startDate</b> - дата начала действия контракта</li>
 *   <li><b>endDate</b> - дата окончания действия контракта</li>
 *   <li><b>salary</b> - зарплата игрока по контракту</li>
 *   <li><b>buyoutPrice</b> - выкупная цена контракта</li>
 *   <li><b>numberJersey</b> - номер игрока на футболке</li>
 * </ul>
 */
@Data
public class ContractResponse {
    private Long id;
    private PlayerResponseShort player;
    private TeamResponseShort team;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal salary;
    private BigDecimal buyoutPrice;
    private Integer numberJersey;
}

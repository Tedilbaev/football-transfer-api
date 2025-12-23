package com.coursework.footballTransfer.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных при создании/обновлении контракта.
 * Используется как тело запроса в контроллерах.
 * Не содержит поля id, так как оно генерируется автоматически.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>startDate</b> - дата начала действия контракта</li>
 *   <li><b>endDate</b> - дата окончания действия контракта</li>
 *   <li><b>salary</b> - зарплата игрока по контракту</li>
 *   <li><b>buyoutPrice</b> - выкупная цена контракта</li>
 *   <li><b>numberJersey</b> - номер игрока на футболке</li>
 * </ul>
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal salary;
    private BigDecimal buyoutPrice;
    private Integer numberJersey;
}

package com.coursework.footballTransfer.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) для передачи краткой информации об игроках в ответах {@link HistoryResponse} и {@link ContractResponse}.
 * Содержит некоторые поля, необходимые для отображения краткой информации об игроках.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор игрока</li>
 *   <li><b>firstName</b> - имя игрока</li>
 *   <li><b>lastName</b> - фамилия игрока</li>
 *   <li><b>position</b> - позиция на поле</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerResponseShort {
    private Long id;
    private String firstName;
    private String lastName;
    private String position;
}

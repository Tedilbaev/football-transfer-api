package com.coursework.footballTransfer.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) для передачи краткой информации о команде в ответах {@link HistoryResponse} и {@link ContractResponse}.
 * Содержит некоторые поля, необходимые для отображения краткой информации о команде.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор команды</li>
 *   <li><b>name</b> - название команды</li>
 *   <li><b>country</b> - страна происхождения команды</li>
 *   <li><b>city</b> - город происхождения команды</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamResponseShort {
    private Long id;
    private String name;
    private String country;
    private String city;
}

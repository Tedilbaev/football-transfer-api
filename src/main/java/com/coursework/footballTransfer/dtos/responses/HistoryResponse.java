package com.coursework.footballTransfer.dtos.responses;

import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных обо всех операциях с игроками в ответах API.
 * Содержит все поля, необходимые для отображения информации обо всех операциях с игроками.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор записи истории</li>
 *   <li><b>player</b> - ссылка на сущность игрока</li>
 *   <li><b>team</b> - ссылка на сущность команды</li>
 *   <li><b>operationType</b> - тип операции</li>
 *   <li><b>date</b> - дата совершения операции</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryResponse {
    private Long id;
    private PlayerResponseShort player;
    private TeamResponseShort team;
    private String operationType;
    private LocalDate date;
}

package com.coursework.footballTransfer.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных об игроке в ответах API.
 * Содержит все поля, необходимые для отображения информации об игроке.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор игрока</li>
 *   <li><b>firstName</b> - имя игрока</li>
 *   <li><b>lastName</b> - фамилия игрока</li>
 *   <li><b>birthDate</b> - дата рождения</li>
 *   <li><b>nationality</b> - национальность</li>
 *   <li><b>position</b> - позиция на поле</li>
 *   <li><b>status</b> - статус игрока</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String nationality;
    private String position;
    private String status;
}

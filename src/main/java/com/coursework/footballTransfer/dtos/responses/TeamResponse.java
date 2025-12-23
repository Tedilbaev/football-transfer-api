package com.coursework.footballTransfer.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных о команде в ответах API.
 * Содержит все поля, необходимые для отображения информации о команде.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>id</b> - уникальный идентификатор команды</li>
 *   <li><b>name</b> - название команды</li>
 *   <li><b>country</b> - страна происхождения команды</li>
 *   <li><b>city</b> - город происхождения команды</li>
 *   <li><b>stadium</b> - стадион команды</li>
 *   <li><b>foundedDate</b> - дата создания команды</li>
 *   <li><b>budget</b> - бюджет команды</li>
 *   <li><b>status</b> - статус команды</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamResponse {
    private Long id;
    private String name;
    private String country;
    private String city;
    private String stadium;
    private LocalDate foundedDate;
    private BigDecimal budget;
    private String status;
}

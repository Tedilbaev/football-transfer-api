package com.coursework.footballTransfer.dtos.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных при создании/обновлении команды.
 * Используется как тело запроса в контроллерах.
 * Не содержит поля id, так как оно генерируется автоматически.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>name</b> - название команды</li>
 *   <li><b>country</b> - страна происхождения команды</li>
 *   <li><b>city</b> - город происхождения команды</li>
 *   <li><b>stadium</b> - стадион команды</li>
 *   <li><b>foundedDate</b> - дата создания команды</li>
 *   <li><b>budget</b> - бюджет команды</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamRequest {
    @Schema(example = "ПСЖ", description = "Название команды")
    private String name;
    @Schema(example = "Франция", description = "Страна происхождения команды")
    private String country;
    @Schema(example = "Париж", description = "Город происхождения команды")
    private String city;
    @Schema(example = "Парк де Пренс", description = "Стадион команды")
    private String stadium;
    @Schema(description = "Дата создания команды")
    private LocalDate foundedDate;
    @Schema(example = "99999999.00", description = "Бюджет команды")
    private BigDecimal budget;
}

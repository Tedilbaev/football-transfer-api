package com.coursework.footballTransfer.dtos.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO (Data Transfer Object) для передачи данных при создании/обновлении игрока.
 * Используется как тело запроса в контроллерах.
 * Не содержит поля id, так как оно генерируется автоматически.
 *
 * <h2>Поля:</h2>
 * <ul>
 *   <li><b>firstName</b> - имя игрока</li>
 *   <li><b>lastName</b> - фамилия игрока</li>
 *   <li><b>birthDate</b> - дата рождения</li>
 *   <li><b>nationality</b> - национальность</li>
 *   <li><b>position</b> - позиция на поле</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRequest {
    @Schema(example = "Лионель", description = "Имя игрока")
    private String firstName;

    @Schema(example = "Месси", description = "Фамилия игрока")
    private String lastName;

    @Schema(description = "Дата рождения")
    private LocalDate birthDate;

    @Schema(example = "Аргентина", description = "Национальность")
    private String nationality;

    @Schema(example = "Нападающий", description = "Позиция",
            allowableValues = {"Вратарь", "Защитник", "Полузащитник", "Нападающий"})
    private String position;
}

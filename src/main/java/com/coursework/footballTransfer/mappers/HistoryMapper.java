package com.coursework.footballTransfer.mappers;

import com.coursework.footballTransfer.dtos.responses.HistoryResponse;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * <h1>Маппер для преобразования между сущностью {@link History} и DTO {@link HistoryResponse}.</h1>
 *
 * <p>Используется MapStruct для автоматической генерации реализации.</p>
 *
 * <h2>Основные методы:</h2>
 * <ul>
 *   <li><b>toEntity</b> - создает сущность истории из связанных сущностей</li>
 *   <li><b>toResponse</b> - преобразует сущность истории в DTO ответа</li>
 * </ul>
 *
 * @see org.mapstruct.Mapper
 */
@Mapper(componentModel = "spring")
public interface HistoryMapper {

    /**
     * Преобразует сущность {@link History} в {@link HistoryResponse}.
     * Поля player и team формируются из соответствующих сущностей.
     *
     * @param history сущность истории
     * @return DTO ответа истории
     */
    HistoryResponse toResponse(History history);

    /**
     * Создает сущность {@link History} из связанных сущностей {@link Team} и {@link Player}.
     * Поле id игнорируется, так как генерируется базой данных.
     *
     * @param team сущность команды для истории
     * @param player сущность игрока для истории
     * @param operationType тип операции (например: "Куплен", "Ушел")
     * @return сущность {@link History}
     */
    @Mapping(target = "id", ignore = true)
    History toEntity(Team team, Player player, String operationType);
}

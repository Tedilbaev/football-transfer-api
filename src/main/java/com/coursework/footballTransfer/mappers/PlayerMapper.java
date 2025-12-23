package com.coursework.footballTransfer.mappers;

import com.coursework.footballTransfer.dtos.requests.PlayerRequest;
import com.coursework.footballTransfer.dtos.responses.PlayerResponse;
import com.coursework.footballTransfer.models.Player;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * <h1>Маппер для преобразования между сущностью {@link Player} и DTO {@link PlayerRequest}/{@link PlayerResponse}.</h1>
 *
 * <p>Используется MapStruct для автоматической генерации реализации.</p>
 *
 * <h2>Основные методы:</h2>
 * <ul>
 *   <li><b>toEntity</b> - создает сущность игрока из DTO запроса</li>
 *   <li><b>toResponse</b> - преобразует сущность игрока в DTO ответа</li>
 * </ul>
 *
 * @see org.mapstruct.Mapper
 */
@Mapper(componentModel = "spring")
public interface PlayerMapper {

    /**
     * Преобразует {@link PlayerRequest} в сущность {@link Player}.
     * Поле id игнорируется, так как генерируется базой данных.
     *
     * @param request DTO запроса игрока
     * @return сущность {@link Player}
     */
    @Mapping(target = "id", ignore = true)
    Player toEntity(PlayerRequest request);

    /**
     * Преобразует сущность {@link Player} в {@link PlayerResponse}.
     *
     * @param player сущность игрока
     * @return DTO ответа игрока
     */
    PlayerResponse toResponse(Player player);

}

package com.coursework.footballTransfer.mappers;

import com.coursework.footballTransfer.dtos.requests.TeamRequest;
import com.coursework.footballTransfer.dtos.responses.TeamResponse;
import com.coursework.footballTransfer.models.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * <h1>Маппер для преобразования между сущностью {@link Team} и DTO {@link TeamRequest}/{@link TeamResponse}.</h1>
 *
 * <p>Используется MapStruct для автоматической генерации реализации.</p>
 *
 * <h2>Основные методы:</h2>
 * <ul>
 *   <li><b>toEntity</b> - создает сущность команды из DTO запроса</li>
 *   <li><b>toResponse</b> - преобразует сущность команды в DTO ответа</li>
 * </ul>
 *
 * @see org.mapstruct.Mapper
 */
@Mapper(componentModel = "spring")
public interface TeamMapper {

    /**
     * Преобразует {@link TeamRequest} в сущность {@link Team}.
     * Поле id игнорируется, так как генерируется базой данных
     *
     * @param request DTO запроса команды
     * @return сущность {@link Team}
     */
    @Mapping(target = "id", ignore = true)
    Team toEntity(TeamRequest request);

    /**
     * Преобразует сущность {@link Team} в {@link TeamResponse}.
     * Все поля маппятся напрямую, включая статус команды.
     *
     * @param team сущность команды
     * @return DTO ответа команды
     */
    TeamResponse toResponse(Team team);
}

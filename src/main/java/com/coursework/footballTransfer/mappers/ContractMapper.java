package com.coursework.footballTransfer.mappers;

import com.coursework.footballTransfer.dtos.requests.ContractRequest;
import com.coursework.footballTransfer.dtos.responses.ContractResponse;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * <h1>Маппер для преобразования между сущностью {@link Contract} и DTO {@link ContractRequest}/{@link ContractResponse}.</h1>
 *
 * <p>Используется MapStruct для автоматической генерации реализации.</p>
 *
 * <h2>Основные методы:</h2>
 * <ul>
 *   <li><b>toEntity</b> - создает сущность контракта из DTO запроса</li>
 *   <li><b>toResponse</b> - преобразует сущность контракта в DTO ответа</li>
 *   <li><b>updateEntityFromRequest</b> - обновляет существующую сущность данными из запроса</li>
 * </ul>
 *
 * @see org.mapstruct.Mapper
 */
@Mapper(componentModel = "spring")
public interface ContractMapper {
    /**
     * Преобразует {@link ContractRequest}, {@link Team}, {@link Player} в сущность {@link Contract}.
     * Поле id игнорируется, так как генерируется базой данных.
     *
     * @param request DTO запроса контракта
     * @return сущность {@link Contract}
     */
    @Mapping(target = "id", ignore = true)
    Contract toEntity(ContractRequest request, Team team, Player player);

    /**
     * Преобразует сущность {@link Contract} в {@link ContractResponse}.
     * Поля player и team формируются из соответствующих сущностей.
     *
     * @param contract сущность контракта
     * @return DTO ответа контракта
     */
    ContractResponse toResponse(Contract contract);

    /**
     * Обновляет существующую сущность {@link Contract} данными из {@link ContractRequest}.
     * Поле id игнорируется для предотвращения изменения идентификатора.
     * Поле player игнорируется, так как игрок не может быть изменен в существующем контракте.
     *
     * @param request DTO запроса с обновленными данными
     * @param team новая команда (если происходит перевод)
     * @param contract существующая сущность контракта для обновления
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "player", ignore = true)
    @Mapping(target = "team", source = "team")
    void updateEntityFromRequest(ContractRequest request, Team team, @MappingTarget Contract contract);
}

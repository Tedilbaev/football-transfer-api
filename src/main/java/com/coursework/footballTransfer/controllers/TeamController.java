package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.requests.TeamRequest;
import com.coursework.footballTransfer.dtos.responses.TeamResponse;
import com.coursework.footballTransfer.services.JsonSchemaValidationService;
import com.coursework.footballTransfer.services.TeamService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>Контроллер REST API для операций с командами.</h1>
 * <ul>
 *  <li>Обрабатывает HTTP-запросы, связанные с управлением командами.</li>
 *  <li>Включает валидацию JSON схемы для входящих данных.</li>
 *  <li>Входящие данные после валидации, десериализуются в {@link TeamRequest}.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Команды", description = "Операции с командами")
public class TeamController {

    private final TeamService teamService;
    private final JsonSchemaValidationService jsonSchemaValidationService;
    private final ObjectMapper objectMapper;

    /**
     * Возвращает список всех команд.
     *
     * @return {@link ResponseEntity} со списком {@link TeamResponse}
     */
    @GetMapping("/teams")
    @Operation(summary = "Получить все команды", description = "Возвращает список всех команд")
    public ResponseEntity<List<TeamResponse>> getTeams() {
        return ResponseEntity.ok(teamService.findAllTeams());
    }

    /**
     * Возвращает команду по указанному идентификатору.
     *
     * @param id идентификатор команды
     * @return {@link ResponseEntity} с {@link TeamResponse}
     */
    @GetMapping("/teams/{id}")
    @Operation(summary = "Получить команду по ID", description = "Возвращает команду по указанному идентификатору")
    public ResponseEntity<TeamResponse> getTeam(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.findTeam(id));
    }

    /**
     * Создает новую команду.
     *
     * @param rawData сырые JSON данные запроса
     * @return {@link ResponseEntity} с созданным {@link TeamResponse}
     * @throws JsonProcessingException при ошибке парсинга JSON
     */
    @PostMapping("/teams")
    @Operation(summary = "Создать новую команду",
            description = "Создает новую команду. Перед созданием происходит валидация при помощи JSON-схемы")
    public ResponseEntity<TeamResponse> addTeam(@RequestBody String rawData) throws JsonProcessingException {
        jsonSchemaValidationService.validateTeamCreate(rawData);
        TeamRequest request = objectMapper.readValue(rawData, TeamRequest.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.createNewTeam(request));
    }

    /**
     * Обновляет существующую команду.
     *
     * @param id идентификатор обновляемой команды
     * @param rawData сырые JSON данные запроса
     * @return {@link ResponseEntity} с обновленным {@link TeamResponse}
     * @throws JsonProcessingException при ошибке парсинга JSON
     */
    @PutMapping("/teams/{id}")
    @Operation(summary = "Обновить команду",
            description = "Обновляет существующую команду. Перед обновлением происходит валидация при помощи JSON-схемы")
    public ResponseEntity<TeamResponse> updateTeam(@PathVariable Long id, @RequestBody String rawData) throws JsonProcessingException {
        jsonSchemaValidationService.validateTeamUpdate(rawData);
        TeamRequest request = objectMapper.readValue(rawData, TeamRequest.class);
        return ResponseEntity.ok(teamService.updateExistingTeam(id, request));
    }

    /**
     * Переводит команду в статус неактивной.
     *
     * @param id идентификатор команды
     * @return {@link ResponseEntity} с {@link TeamResponse} со статусом "Неактивная"
     */
    @PutMapping("/teams/inactive/{id}")
    @Operation(summary = "Перевести команду в статус неактивной",
            description = "Обновляет статус команды на 'Неактивная'")
    public ResponseEntity<TeamResponse> inactiveTeam(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.toInactiveTeam(id));
    }

    /**
     * Переводит несколько команд в статус неактивных.
     *
     * @param ids список идентификаторов команд
     * @return {@link ResponseEntity} со списком {@link TeamResponse} со статусом "Неактивная"
     */
    @PutMapping("/teams/inactive")
    @Operation(summary = "Перевести команды в статус неактивных",
            description = "Обновляет статус команд на 'Неактивная'")
    public ResponseEntity<List<TeamResponse>> inactiveTeams(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(teamService.toInactiveTeams(ids));
    }

}

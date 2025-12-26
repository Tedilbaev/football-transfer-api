package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.requests.TeamRequest;
import com.coursework.footballTransfer.dtos.responses.TeamResponse;
import com.coursework.footballTransfer.services.JsonSchemaValidationService;
import com.coursework.footballTransfer.services.TeamService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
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
    public ResponseEntity<List<TeamResponse>> getTeams(HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /teams - Запрос списка всех команд с IP: {}", clientIp);
        List<TeamResponse> teams = teamService.findAllTeams();
        log.info("[CONTROLLER] GET /teams - Успешно возвращено {} команд", teams.size());
        return ResponseEntity.ok(teams);
    }

    /**
     * Возвращает команду по указанному идентификатору.
     *
     * @param id идентификатор команды
     * @return {@link ResponseEntity} с {@link TeamResponse}
     */
    @GetMapping("/teams/{id}")
    @Operation(summary = "Получить команду по ID", description = "Возвращает команду по указанному идентификатору")
    public ResponseEntity<TeamResponse> getTeam(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /teams/{} - Запрос команды по ID с IP: {}", id, clientIp);
        TeamResponse team = teamService.findTeam(id);
        log.info("[CONTROLLER] GET /teams/{} - Команда найдена: {} ({})",
                id, team.getName(), team.getCountry());
        return ResponseEntity.ok(team);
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
    public ResponseEntity<TeamResponse> addTeam(@RequestBody String rawData, HttpServletRequest httpRequest)
            throws JsonProcessingException {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] POST /teams - Запрос на создание команды с IP: {}", clientIp);
        log.debug("[CONTROLLER] POST /teams - Полученные данные: {}", rawData);

        try {
            jsonSchemaValidationService.validateTeamCreate(rawData);
            log.info("[CONTROLLER] POST /teams - JSON схема валидна");

            TeamRequest request = objectMapper.readValue(rawData, TeamRequest.class);
            TeamResponse createdTeam = teamService.createNewTeam(request);

            log.info("[CONTROLLER] POST /teams - Команда успешно создана: ID={}, {} ({})",
                    createdTeam.getId(), createdTeam.getName(), createdTeam.getCountry());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTeam);

        } catch (JsonProcessingException e) {
            log.error("[CONTROLLER] POST /teams - Ошибка парсинга JSON: {}", e.getMessage());
            throw e;
        }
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
    public ResponseEntity<TeamResponse> updateTeam(@PathVariable Long id,
                                                   @RequestBody String rawData,
                                                   HttpServletRequest httpRequest)
            throws JsonProcessingException {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /teams/{} - Запрос на обновление команды с IP: {}", id, clientIp);
        log.debug("[CONTROLLER] PUT /teams/{} - Полученные данные: {}", id, rawData);

        try {
            jsonSchemaValidationService.validateTeamUpdate(rawData);
            log.info("[CONTROLLER] PUT /teams/{} - JSON схема валидна", id);

            TeamRequest request = objectMapper.readValue(rawData, TeamRequest.class);
            TeamResponse updatedTeam = teamService.updateExistingTeam(id, request);

            log.info("[CONTROLLER] PUT /teams/{} - Команда успешно обновлена: {} ({})",
                    id, updatedTeam.getName(), updatedTeam.getCountry());
            return ResponseEntity.ok(updatedTeam);

        } catch (JsonProcessingException e) {
            log.error("[CONTROLLER] PUT /teams/{} - Ошибка парсинга JSON: {}", id, e.getMessage());
            throw e;
        }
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
    public ResponseEntity<TeamResponse> inactiveTeam(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /teams/inactive/{} - Запрос на перевод команды в неактивный статус с IP: {}",
                id, clientIp);

        TeamResponse inactivatedTeam = teamService.toInactiveTeam(id);

        log.info("[CONTROLLER] PUT /teams/inactive/{} - Команда переведена в неактивный статус: {} (Новый статус: {})",
                id, inactivatedTeam.getName(), inactivatedTeam.getStatus());
        return ResponseEntity.ok(inactivatedTeam);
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
    public ResponseEntity<List<TeamResponse>> inactiveTeams(@RequestBody List<Long> ids,
                                                            HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /teams/inactive - Массовый перевод {} команд в неактивный статус с IP: {}",
                ids.size(), clientIp);
        log.debug("[CONTROLLER] PUT /teams/inactive - Список ID команд: {}", ids);

        List<TeamResponse> inactivatedTeams = teamService.toInactiveTeams(ids);

        log.info("[CONTROLLER] PUT /teams/inactive - {} команд переведены в неактивный статус",
                inactivatedTeams.size());
        return ResponseEntity.ok(inactivatedTeams);
    }
}
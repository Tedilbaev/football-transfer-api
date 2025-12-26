package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.requests.PlayerRequest;
import com.coursework.footballTransfer.dtos.responses.PlayerResponse;
import com.coursework.footballTransfer.services.JsonSchemaValidationService;
import com.coursework.footballTransfer.services.PlayerService;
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
 * <h1>Контроллер REST API для операций с игроками.</h1>
 * <ul>
 *  <li>Обрабатывает HTTP-запросы, связанные с управлением игроками.</li>
 *  <li>Включает валидацию JSON схемы для входящих данных.</li>
 *  <li>Входящие данные после валидации, десериализуются в {@link PlayerRequest}.</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Игроки", description = "Операции с игроками")
public class PlayerController {

    private final PlayerService playerService;
    private final JsonSchemaValidationService jsonSchemaValidationService;
    private final ObjectMapper objectMapper;

    /**
     * Возвращает список всех игроков.
     *
     * @return {@link ResponseEntity} со списком {@link PlayerResponse}
     */
    @GetMapping("/players")
    @Operation(summary = "Получить всех игроков", description = "Возвращает список всех игроков")
    public ResponseEntity<List<PlayerResponse>> getPlayers(HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /players - Запрос списка всех игроков с IP: {}", clientIp);
        List<PlayerResponse> players = playerService.findAllPlayers();
        log.info("[CONTROLLER] GET /players - Успешно возвращено {} игроков", players.size());
        return ResponseEntity.ok(players);
    }

    /**
     * Возвращает игрока по указанному идентификатору.
     *
     * @param id идентификатор игрока
     * @return {@link ResponseEntity} с {@link PlayerResponse}
     */
    @GetMapping("/players/{id}")
    @Operation(summary = "Получить игрока по ID", description = "Возвращает игрока по указанному идентификатору")
    public ResponseEntity<PlayerResponse> getPlayer(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /players/{} - Запрос игрока по ID с IP: {}", id, clientIp);
        PlayerResponse player = playerService.findPlayer(id);
        log.info("[CONTROLLER] GET /players/{} - Игрок найден: {} {}", id, player.getFirstName(), player.getLastName());
        return ResponseEntity.ok(player);
    }

    /**
     * Создает нового игрока.
     *
     * @param rawData сырые JSON данные запроса
     * @return {@link ResponseEntity} с созданным {@link PlayerResponse}
     * @throws JsonProcessingException при ошибке парсинга JSON
     */
    @PostMapping("/players")
    @Operation(summary = "Создать нового игрока",
            description = "Создает нового игрока. Перед созданием происходит валидация при помощи JSON-схемы")
    public ResponseEntity<PlayerResponse> addPlayer(@RequestBody String rawData, HttpServletRequest httpRequest) throws JsonProcessingException {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] POST /players - Запрос на создание игрока с IP: {}", clientIp);
        log.debug("[CONTROLLER] POST /players - Полученные данные: {}", rawData);
        try {
            jsonSchemaValidationService.validatePlayerCreate(rawData);
            log.info("[CONTROLLER] POST /players - JSON схема валидна");
            PlayerRequest request = objectMapper.readValue(rawData, PlayerRequest.class);
            PlayerResponse createdPlayer = playerService.createNewPlayer(request);
            log.info("[CONTROLLER] POST /players - Игрок успешно создан: ID={}, {} {}",
                    createdPlayer.getId(), createdPlayer.getFirstName(), createdPlayer.getLastName());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPlayer);
        } catch (JsonProcessingException e) {
            log.error("[CONTROLLER] POST /players - Ошибка парсинга JSON: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Обновляет существующего игрока.
     *
     * @param id идентификатор обновляемого игрока
     * @param rawData сырые JSON данные запроса
     * @return {@link ResponseEntity} с обновленным {@link PlayerResponse}
     * @throws JsonProcessingException при ошибке парсинга JSON
     */
    @PutMapping("/players/{id}")
    @Operation(summary = "Обновить игрока",
            description = "Обновляет существующего игрока. Перед обновлением происходит валидация при помощи JSON-схемы")
    public ResponseEntity<PlayerResponse> updatePlayer(@PathVariable Long id, @RequestBody String rawData, HttpServletRequest httpRequest) throws JsonProcessingException {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /players/{} - Запрос на обновление игрока с IP: {}", id, clientIp);
        log.debug("[CONTROLLER] PUT /players/{} - Полученные данные: {}", id, rawData);
        try {
            jsonSchemaValidationService.validatePlayerUpdate(rawData);
            log.info("[CONTROLLER] PUT /players/{} - JSON схема валидна", id);
            PlayerRequest request = objectMapper.readValue(rawData, PlayerRequest.class);
            PlayerResponse updatedPlayer = playerService.updateExistingPlayer(id, request);
            log.info("[CONTROLLER] PUT /players/{} - Игрок успешно обновлен: {} {}",
                    id, updatedPlayer.getFirstName(), updatedPlayer.getLastName());
            return ResponseEntity.ok(updatedPlayer);
        } catch (JsonProcessingException e) {
            log.error("[CONTROLLER] PUT /players/{} - Ошибка парсинга JSON: {}", id, e.getMessage());
            throw e;
        }
    }

    /**
     * Завершает карьеру игрока.
     *
     * @param id идентификатор игрока
     * @return {@link ResponseEntity} с {@link PlayerResponse} после завершения карьеры
     */
    @PutMapping("/players/retire/{id}")
    @Operation(summary = "Завершить карьеру игрока",
            description = "Обновляет статус игрока на 'Завершил карьеру'")
    public ResponseEntity<PlayerResponse> retirePlayer(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /players/retire/{} - Запрос на завершение карьеры с IP: {}", id, clientIp);
        PlayerResponse retiredPlayer = playerService.toRetirePlayer(id);
        log.info("[CONTROLLER] PUT /players/retire/{} - Карьера игрока завершена: {} {}",
                id, retiredPlayer.getFirstName(), retiredPlayer.getLastName());
        return ResponseEntity.ok(retiredPlayer);
    }

    /**
     * Завершает карьеру нескольких игроков.
     *
     * @param ids список идентификаторов игроков
     * @return {@link ResponseEntity} со списком {@link PlayerResponse} после завершения карьеры
     */
    @PutMapping("/players/retire")
    @Operation(summary = "Завершить карьеры игроков",
            description = "Обновляет статус игроков на 'Завершил карьеру'")
    public ResponseEntity<List<PlayerResponse>> retirePlayers(@RequestBody List<Long> ids, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /players/retire - Массовое завершение карьеры {} игроков с IP: {}", ids.size(), clientIp);
        log.debug("[CONTROLLER] PUT /players/retire - Список ID: {}", ids);
        List<PlayerResponse> retiredPlayers = playerService.toRetirePlayers(ids);
        log.info("[CONTROLLER] PUT /players/retire - Карьера завершена для {} игроков", retiredPlayers.size());
        return ResponseEntity.ok(retiredPlayers);
    }
}
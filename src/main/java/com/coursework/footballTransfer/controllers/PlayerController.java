package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.requests.PlayerRequest;
import com.coursework.footballTransfer.dtos.responses.PlayerResponse;
import com.coursework.footballTransfer.services.JsonSchemaValidationService;
import com.coursework.footballTransfer.services.PlayerService;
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
 * <h1>Контроллер REST API для операций с игроками.</h1>
 * <ul>
 *  <li>Обрабатывает HTTP-запросы, связанные с управлением игроками.</li>
 *  <li>Включает валидацию JSON схемы для входящих данных.</li>
 *  <li>Входящие данные после валидации, десериализуются в {@link PlayerRequest}.</li>
 * </ul>
 */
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
    public ResponseEntity<List<PlayerResponse>> getPlayers() {
        return ResponseEntity.ok(playerService.findAllPlayers());
    }

    /**
     * Возвращает игрока по указанному идентификатору.
     *
     * @param id идентификатор игрока
     * @return {@link ResponseEntity} с {@link PlayerResponse}
     */
    @GetMapping("/players/{id}")
    @Operation(summary = "Получить игрока по ID", description = "Возвращает игрока по указанному идентификатору")
    public ResponseEntity<PlayerResponse> getPlayer(@PathVariable Long id) {
        return ResponseEntity.ok(playerService.findPlayer(id));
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
    public ResponseEntity<PlayerResponse> addPlayer(@RequestBody String rawData) throws JsonProcessingException {
        jsonSchemaValidationService.validatePlayerCreate(rawData);
        PlayerRequest request = objectMapper.readValue(rawData, PlayerRequest.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(playerService.createNewPlayer(request));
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
    public ResponseEntity<PlayerResponse> updatePlayer(@PathVariable Long id, @RequestBody String rawData) throws JsonProcessingException {
        jsonSchemaValidationService.validatePlayerUpdate(rawData);
        PlayerRequest request = objectMapper.readValue(rawData, PlayerRequest.class);
        return ResponseEntity.ok(playerService.updateExistingPlayer(id, request));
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
    public ResponseEntity<PlayerResponse> retirePlayer(@PathVariable Long id) {
        return ResponseEntity.ok(playerService.toRetirePlayer(id));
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
    public ResponseEntity<List<PlayerResponse>> retirePlayers(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(playerService.toRetirePlayers(ids));
    }


}

package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.responses.HistoryResponse;
import com.coursework.footballTransfer.services.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>Контроллер REST API для операций с историями переходов.</h1>
 * Обрабатывает HTTP-запросы, связанные с получением записей из истории.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "История", description = "Операции с записями переходов")
public class HistoryController {

    private final HistoryService historyService;

    /**
     * Возвращает список всех записей истории.
     *
     * @return {@link ResponseEntity} со списком {@link HistoryResponse}
     */
    @GetMapping("/histories")
    @Operation(summary = "Получить все записи истории",
            description = "Возвращает список всех записей истории.")
    public ResponseEntity<List<HistoryResponse>> getHistories(HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /histories - Запрос всех записей истории с IP: {}", clientIp);
        List<HistoryResponse> histories = historyService.findAllHistories();
        log.info("[CONTROLLER] GET /histories - Успешно возвращено {} записей истории", histories.size());
        return ResponseEntity.ok(histories);
    }

    /**
     * Возвращает запись истории по указанному идентификатору.
     *
     * @param id идентификатор записи
     * @return {@link ResponseEntity} с {@link HistoryResponse}
     */
    @GetMapping("/histories/{id}")
    @Operation(summary = "Получить запись по ID",
            description = "Возвращает запись истории по указанному идентификатору")
    public ResponseEntity<HistoryResponse> getHistory(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /histories/{} - Запрос записи истории по ID с IP: {}", id, clientIp);
        HistoryResponse history = historyService.findHistory(id);

        String playerName = history.getPlayer() != null ?
                history.getPlayer().getFirstName() + " " + history.getPlayer().getLastName() : "Неизвестный игрок";
        String teamName = history.getTeam() != null ?
                history.getTeam().getName() : "Неизвестная команда";

        log.info("[CONTROLLER] GET /histories/{} - Запись истории найдена: Игрок={}, Команда={}, Тип операции={}",
                id, playerName, teamName, history.getOperationType());
        return ResponseEntity.ok(history);
    }

    /**
     * Возвращает несколько записей истории по указанным идентификаторам.
     *
     * @param ids идентификатор записей
     * @return {@link ResponseEntity} со списком {@link HistoryResponse}
     */
    @GetMapping("/histories/batch")
    @Operation(summary = "Получить записи по IDs",
            description = "Возвращает несколько записей истории по указанным идентификаторам")
    public ResponseEntity<List<HistoryResponse>> getHistoriesBatch(
            @RequestBody List<Long> ids,
            HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /histories/batch - Запрос {} записей истории по IDs с IP: {}",
                ids.size(), clientIp);
        log.debug("[CONTROLLER] GET /histories/batch - Список IDs: {}", ids);

        List<HistoryResponse> histories = historyService.findHistoriesByIds(ids);

        log.info("[CONTROLLER] GET /histories/batch - Успешно возвращено {} записей истории", histories.size());
        return ResponseEntity.ok(histories);
    }

    /**
     * Возвращает записи истории по указанному идентификатору КОМАНДЫ.
     *
     * @param id идентификатор команды
     * @return {@link ResponseEntity} с списком {@link HistoryResponse}
     */
    @GetMapping("/histories/teams/{id}")
    @Operation(summary = "Получить записи по ID команды",
            description = "Возвращает записи истории по указанному идентификатору КОМАНДЫ")
    public ResponseEntity<List<HistoryResponse>> getHistoriesByTeam(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /histories/teams/{} - Запрос записей истории по команде с IP: {}",
                id, clientIp);

        List<HistoryResponse> histories = historyService.findHistoriesByTeam(id);

        log.info("[CONTROLLER] GET /histories/teams/{} - Найдено {} записей истории для команды",
                id, histories.size());
        return ResponseEntity.ok(histories);
    }

    /**
     * Возвращает записи истории по указанному идентификатору ИГРОКА.
     *
     * @param id идентификатор игрока
     * @return {@link ResponseEntity} с списком {@link HistoryResponse}
     */
    @GetMapping("/histories/players/{id}")
    @Operation(summary = "Получить записи по ID игрока",
            description = "Возвращает записи истории по указанному идентификатору ИГРОКА")
    public ResponseEntity<List<HistoryResponse>> getHistoriesByPlayer(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /histories/players/{} - Запрос записей истории по игроку с IP: {}",
                id, clientIp);

        List<HistoryResponse> histories = historyService.findHistoriesByPlayer(id);

        log.info("[CONTROLLER] GET /histories/players/{} - Найдено {} записей истории для игрока",
                id, histories.size());
        return ResponseEntity.ok(histories);
    }
}
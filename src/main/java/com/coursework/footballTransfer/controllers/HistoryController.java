package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.responses.HistoryResponse;
import com.coursework.footballTransfer.services.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <h1>Контроллер REST API для операций с историями переходов.</h1>
 * Обрабатывает HTTP-запросы, связанные с получением записей из истории.
 */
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
    public ResponseEntity<List<HistoryResponse>> getHistories() {
        return ResponseEntity.ok(historyService.findAllHistories());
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
    public ResponseEntity<HistoryResponse> getHistory(@PathVariable Long id) {
        return ResponseEntity.ok(historyService.findHistory(id));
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
            @RequestBody List<Long> ids) {
        return ResponseEntity.ok(historyService.findHistoriesByIds(ids));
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
    public ResponseEntity<List<HistoryResponse>> getHistoriesByTeam(@PathVariable Long id) {
        return ResponseEntity.ok(historyService.findHistoriesByTeam(id));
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
    public ResponseEntity<List<HistoryResponse>> getHistoriesByPlayer(@PathVariable Long id) {
        return ResponseEntity.ok(historyService.findHistoriesByPlayer(id));
    }

}

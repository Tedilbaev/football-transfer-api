package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.requests.ContractRequest;
import com.coursework.footballTransfer.dtos.responses.ContractResponse;
import com.coursework.footballTransfer.services.ContractService;
import com.coursework.footballTransfer.services.JsonSchemaValidationService;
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
 * <h1>Контроллер REST API для операций с контрактами между игроком и командой.</h1>
 * <ul>
 *  <li>Обрабатывает HTTP-запросы, связанные с управлением контрактами.</li>
 *  <li>Включает валидацию JSON схемы для входящих данных.</li>
 *  <li>Входящие данные после валидации, десериализуются в {@link ContractRequest}.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Контракты", description = "Операции с контрактами")
public class ContractController {

    private final ContractService contractService;
    private final JsonSchemaValidationService jsonSchemaValidationService;
    private final ObjectMapper objectMapper;

    /**
     * Возвращает список всех контрактов.
     *
     * @return {@link ResponseEntity} со списком {@link ContractResponse}
     */
    @GetMapping("/contracts")
    @Operation(summary = "Получить все контракты", description = "Возвращает список всех контрактов")
    public ResponseEntity<List<ContractResponse>> getContracts() {
        return ResponseEntity.ok(contractService.findAllContracts());
    }

    /**
     * Возвращает контракт по указанному идентификатору.
     *
     * @param id идентификатор контракта
     * @return {@link ResponseEntity} с {@link ContractResponse}
     */
    @GetMapping("/contracts/{id}")
    @Operation(summary = "Получить контракт по ID", description = "Возвращает контракт по указанному идентификатору")
    public ResponseEntity<ContractResponse> getContract(@PathVariable Long id) {
        return ResponseEntity.ok(contractService.findContract(id));
    }

    /**
     * Создает новый контракт.
     *
     * @param player_id идентификатор игрока
     * @param team_id идентификатор команды
     * @param rawData сырые JSON данные запроса
     * @return {@link ResponseEntity} с созданным {@link ContractResponse}
     * @throws JsonProcessingException при ошибке парсинга JSON
     */
    @PostMapping("/contracts/players/{player_id}/teams/{team_id}")
    @Operation(summary = "Создать новый контракт",
            description = "Создает новый контракт. Перед созданием происходит валидация при помощи JSON-схемы")
    public ResponseEntity<ContractResponse> addContract(
            @PathVariable Long player_id,
            @PathVariable Long team_id,
            @RequestBody String rawData)
            throws JsonProcessingException {
        jsonSchemaValidationService.validateContractCreate(rawData);
        ContractRequest request = objectMapper.readValue(rawData, ContractRequest.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(contractService.createNewContract(player_id, team_id, request));
    }

    /**
     * Обновляет существующий контракт.
     *
     * @param id идентификатор обновляемого контракта
     * @param rawData сырые JSON данные запроса
     * @return {@link ResponseEntity} с обновленным {@link ContractResponse}
     * @throws JsonProcessingException при ошибке парсинга JSON
     */
    @PutMapping("/contracts/{id}")
    @Operation(summary = "Обновить контракт",
            description = "Обновляет существующий контракт. Перед обновлением происходит валидация при помощи JSON-схемы")
    public ResponseEntity<ContractResponse> updateContract(
            @PathVariable Long id,
            @RequestBody String rawData)
            throws JsonProcessingException {
        jsonSchemaValidationService.validateContractUpdate(rawData);
        ContractRequest request = objectMapper.readValue(rawData, ContractRequest.class);
        return ResponseEntity.ok(contractService.updateExistingContract(id, request));
    }

    /**
     * Удаляет существующий контракт.
     *
     * @param id идентификатор контракта
     * @return {@link ResponseEntity} с {@link Long} идентификатор удаленного контракта
     */
    @DeleteMapping("/contracts/{id}")
    @Operation(summary = "Удалить контракт",
            description = "Удаляет существующий контракт")
    public ResponseEntity<Long> deleteContract(@PathVariable Long id) {
        return ResponseEntity.ok(contractService.deleteExistingContract(id));
    }

    /**
     * Удаляет существующие контракты.
     *
     * @param ids список идентификаторов контрактов
     * @return {@link ResponseEntity} со списком {@link Long} идентификаторы удаленных контрактов
     */
    @DeleteMapping("/contracts")
    @Operation(summary = "Удалить контракты",
            description = "Удаляет существующие контракты")
    public ResponseEntity<List<Long>> deleteContract(@RequestBody List<Long> ids) {
        return ResponseEntity.ok(contractService.deleteExistingContracts(ids));
    }
}

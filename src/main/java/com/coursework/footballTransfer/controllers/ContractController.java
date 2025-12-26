package com.coursework.footballTransfer.controllers;

import com.coursework.footballTransfer.dtos.requests.ContractRequest;
import com.coursework.footballTransfer.dtos.responses.ContractResponse;
import com.coursework.footballTransfer.services.ContractService;
import com.coursework.footballTransfer.services.JsonSchemaValidationService;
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
 * <h1>Контроллер REST API для операций с контрактами между игроком и командой.</h1>
 * <ul>
 *  <li>Обрабатывает HTTP-запросы, связанные с управлением контрактами.</li>
 *  <li>Включает валидацию JSON схемы для входящих данных.</li>
 *  <li>Входящие данные после валидации, десериализуются в {@link ContractRequest}.</li>
 * </ul>
 */
@Slf4j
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
    public ResponseEntity<List<ContractResponse>> getContracts(HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /contracts - Запрос списка всех контрактов с IP: {}", clientIp);
        List<ContractResponse> contracts = contractService.findAllContracts();
        log.info("[CONTROLLER] GET /contracts - Успешно возвращено {} контрактов", contracts.size());
        return ResponseEntity.ok(contracts);
    }

    /**
     * Возвращает контракт по указанному идентификатору.
     *
     * @param id идентификатор контракта
     * @return {@link ResponseEntity} с {@link ContractResponse}
     */
    @GetMapping("/contracts/{id}")
    @Operation(summary = "Получить контракт по ID", description = "Возвращает контракт по указанному идентификатору")
    public ResponseEntity<ContractResponse> getContract(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] GET /contracts/{} - Запрос контракта по ID с IP: {}", id, clientIp);
        ContractResponse contract = contractService.findContract(id);

        String playerName = contract.getPlayer() != null ?
                contract.getPlayer().getFirstName() + " " + contract.getPlayer().getLastName() : "Неизвестный игрок";
        String teamName = contract.getTeam() != null ?
                contract.getTeam().getName() : "Неизвестная команда";

        log.info("[CONTROLLER] GET /contracts/{} - Контракт найден: Игрок={}, Команда={}",
                id, playerName, teamName);
        return ResponseEntity.ok(contract);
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
            @RequestBody String rawData,
            HttpServletRequest httpRequest)
            throws JsonProcessingException {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] POST /contracts/players/{}/teams/{} - Запрос на создание контракта с IP: {}",
                player_id, team_id, clientIp);
        log.debug("[CONTROLLER] POST /contracts/players/{}/teams/{} - Полученные данные: {}",
                player_id, team_id, rawData);

        try {
            jsonSchemaValidationService.validateContractCreate(rawData);
            log.info("[CONTROLLER] POST /contracts/players/{}/teams/{} - JSON схема валидна",
                    player_id, team_id);

            ContractRequest request = objectMapper.readValue(rawData, ContractRequest.class);
            ContractResponse createdContract = contractService.createNewContract(player_id, team_id, request);

            String contractDetails = String.format("ID=%d, Зарплата=%s, Выкупная цена=%s, Срок=%s до %s",
                    createdContract.getId(),
                    createdContract.getSalary(),
                    createdContract.getBuyoutPrice(),
                    createdContract.getStartDate(),
                    createdContract.getEndDate());

            log.info("[CONTROLLER] POST /contracts/players/{}/teams/{} - Контракт успешно создан: {}",
                    player_id, team_id, contractDetails);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdContract);

        } catch (JsonProcessingException e) {
            log.error("[CONTROLLER] POST /contracts/players/{}/teams/{} - Ошибка парсинга JSON: {}",
                    player_id, team_id, e.getMessage());
            throw e;
        }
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
            @RequestBody String rawData,
            HttpServletRequest httpRequest)
            throws JsonProcessingException {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] PUT /contracts/{} - Запрос на обновление контракта с IP: {}", id, clientIp);
        log.debug("[CONTROLLER] PUT /contracts/{} - Полученные данные: {}", id, rawData);

        try {
            jsonSchemaValidationService.validateContractUpdate(rawData);
            log.info("[CONTROLLER] PUT /contracts/{} - JSON схема валидна", id);

            ContractRequest request = objectMapper.readValue(rawData, ContractRequest.class);
            ContractResponse updatedContract = contractService.updateExistingContract(id, request);

            // Исправленный код
            String playerName = updatedContract.getPlayer() != null ?
                    updatedContract.getPlayer().getFirstName() + " " + updatedContract.getPlayer().getLastName() : "Неизвестный игрок";
            String teamName = updatedContract.getTeam() != null ?
                    updatedContract.getTeam().getName() : "Неизвестная команда";

            log.info("[CONTROLLER] PUT /contracts/{} - Контракт успешно обновлен: Игрок={}, Команда={}",
                    id, playerName, teamName);
            return ResponseEntity.ok(updatedContract);

        } catch (JsonProcessingException e) {
            log.error("[CONTROLLER] PUT /contracts/{} - Ошибка парсинга JSON: {}", id, e.getMessage());
            throw e;
        }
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
    public ResponseEntity<Long> deleteContract(@PathVariable Long id, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] DELETE /contracts/{} - Запрос на удаление контракта с IP: {}", id, clientIp);

        Long deletedContractId = contractService.deleteExistingContract(id);

        log.info("[CONTROLLER] DELETE /contracts/{} - Контракт успешно удален, ID: {}", id, deletedContractId);
        return ResponseEntity.ok(deletedContractId);
    }

    /**
     * Уделяет существующие контракты.
     *
     * @param ids список идентификаторов контрактов
     * @return {@link ResponseEntity} со списком {@link Long} идентификаторы удаленных контрактов
     */
    @DeleteMapping("/contracts")
    @Operation(summary = "Удалить контракты",
            description = "Удаляет существующие контракты")
    public ResponseEntity<List<Long>> deleteContracts(@RequestBody List<Long> ids, HttpServletRequest httpRequest) {
        String clientIp = httpRequest.getRemoteAddr();
        log.info("[CONTROLLER] DELETE /contracts - Запрос на удаление {} контрактов с IP: {}",
                ids.size(), clientIp);
        log.debug("[CONTROLLER] DELETE /contracts - Список ID для удаления: {}", ids);

        List<Long> deletedContractIds = contractService.deleteExistingContracts(ids);

        log.info("[CONTROLLER] DELETE /contracts - Успешно удалено {} контрактов", deletedContractIds.size());
        return ResponseEntity.ok(deletedContractIds);
    }
}
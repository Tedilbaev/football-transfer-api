package com.coursework.footballTransfer.services;

import com.coursework.footballTransfer.dtos.requests.ContractRequest;
import com.coursework.footballTransfer.dtos.responses.ContractResponse;
import com.coursework.footballTransfer.exceptions.*;
import com.coursework.footballTransfer.mappers.ContractMapper;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import com.coursework.footballTransfer.repositories.ContractRepository;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.repositories.TeamRepository;
import com.coursework.footballTransfer.validators.DateValidator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <h1>Сервис для управления контрактами между игроками и командами.</h1>
 *
 * <p>Обеспечивает операции по созданию, обновлению, удалению контрактов,
 * а также сложную бизнес-логику перевода игроков между командами.</p>
 *
 * <h2>Основные возможности:</h2>
 * <ul>
 *   <li>Создание новых контрактов (подписание свободных агентов или покупка игроков)</li>
 *   <li>Обновление условий существующих контрактов</li>
 *   <li>Удаление контрактов (расторжение) с соответствующими изменениями статусов</li>
 *   <li>Валидация бизнес-правил (бюджет команды, уникальность номеров, лимиты игроков)</li>
 *   <li>Автоматическое ведение истории всех операций с контрактами</li>
 * </ul>
 *
 * <h2>Бизнес-правила:</h2>
 * <ul>
 *   <li>Максимум 22 игрока в команде</li>
 *   <li>Номера футболок должны быть уникальными в рамках команды</li>
 *   <li>Игрок не может быть куплен неактивной командой</li>
 *   <li>Игрок, завершивший карьеру, не может быть куплен</li>
 *   <li>Команда не может купить своего же игрока</li>
 *   <li>Для покупки игрока у команды должен быть достаточный бюджет</li>
 * </ul>
 *
 * <p>Все методы, изменяющие данные, защищены транзакциями.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractRepository contractRepository;
    private final ContractMapper contractMapper;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final HistoryRepository historyRepository;
    private final HistoryMapper historyMapper;
    private final DateValidator dateValidator;

    /**
     * Возвращает список всех контрактов, отсортированных по дате начала в порядке убывания.
     *
     * @return список {@link ContractResponse} всех контрактов
     */
    public List<ContractResponse> findAllContracts() {
        log.info("Метод findAllContracts() вызван - получение списка всех контрактов");
        long startTime = System.currentTimeMillis();
        try {
            List<ContractResponse> contracts = contractRepository.findAllByOrderByStartDateDesc()
                    .stream()
                    .map(contractMapper::toResponse)
                    .toList();
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Метод findAllContracts() завершен успешно. Найдено {} контрактов. Время выполнения: {} мс", contracts.size(), executionTime);
            log.debug("Список контрактов: {}", contracts);
            return contracts;
        } catch (Exception e) {
            log.error("Ошибка в методе findAllContracts(): {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит контракт по указанному идентификатору.
     *
     * @param id уникальный идентификатор контракта
     * @return {@link ContractResponse} найденного контракта
     * @throws ContractNotFoundException если контракт с указанным ID не найден
     */
    public ContractResponse findContract(Long id) {
        log.info("Метод findContract() вызван - поиск контракта с ID: {}", id);
        if (id == null) {
            log.error("ID контракта не может быть null");
            throw new IllegalArgumentException("ID контракта не может быть null");
        }
        try {
            Contract contract = contractRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Контракт с ID {} не найден", id);
                        return new ContractNotFoundException(id);
                    });
            log.info("Контракт найден: ID={}, Игрок={} {}, Команда={}",
                    contract.getId(), contract.getPlayer().getFirstName(), contract.getPlayer().getLastName(), contract.getTeam().getName());
            log.debug("Полные данные контракта: {}", contract);
            return contractMapper.toResponse(contract);
        } catch (ContractNotFoundException e) {
            log.error("Контракт с ID {} не найден", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске контракта с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Обновляет существующий контракт по указанному идентификатору.
     * Обновляются только поля, переданные в запросе (не null).
     * Выполняется валидация дат и уникальности номера футболки в команде.
     *
     * @param id уникальный идентификатор обновляемого контракта
     * @param request DTO с данными для обновления
     * @return {@link ContractResponse} обновленного контракта
     * @throws ContractNotFoundException если контракт с указанным ID не найден
     * @throws ContractDateValidationException если даты контракта некорректны
     * @throws JerseyNumberAlreadyTakenException если номер футболки уже занят в команде
     */
    @Transactional
    public ContractResponse updateExistingContract(Long id, ContractRequest request) {
        log.info("Метод updateExistingContract() вызван - обновление контракта с ID: {}", id);
        if (id == null) {
            log.error("ID контракта не может быть null");
            throw new IllegalArgumentException("ID контракта не может быть null");
        }
        if (request == null) {
            log.error("ContractRequest не может быть null");
            throw new IllegalArgumentException("ContractRequest не может быть null");
        }
        try {
            Contract existingContract = contractRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Контракт с ID {} не найден для обновления", id);
                        return new ContractNotFoundException(id);
                    });
            log.info("Найден контракт для обновления: Игрок={} {}, Команда={} (ID: {})",
                    existingContract.getPlayer().getFirstName(), existingContract.getPlayer().getLastName(),
                    existingContract.getTeam().getName(), existingContract.getId());
            LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : existingContract.getStartDate();
            LocalDate endDate = request.getEndDate() != null ? request.getEndDate() : existingContract.getEndDate();
            log.debug("Валидация дат контракта: startDate={}, endDate={}", startDate, endDate);
            dateValidator.validateContractDates(startDate, endDate);
            log.debug("Валидация дат прошла успешно");
            if (request.getNumberJersey() != null && !request.getNumberJersey().equals(existingContract.getNumberJersey())) {
                log.debug("Проверка уникальности номера футболки: номер={}, команда={}", request.getNumberJersey(), existingContract.getTeam().getName());
                if (contractRepository.existsByTeamIdAndNumberJerseyAndIdNot(existingContract.getTeam().getId(), request.getNumberJersey(), id)) {
                    log.error("Номер футболки {} уже занят в команде '{}'", request.getNumberJersey(), existingContract.getTeam().getName());
                    throw new JerseyNumberAlreadyTakenException(request.getNumberJersey(), existingContract.getTeam().getName());
                }
                log.debug("Номер футболки доступен");
            }
            boolean hasChanges = false;
            if (request.getStartDate() != null && !request.getStartDate().equals(existingContract.getStartDate())) {
                log.debug("Изменение даты начала: '{}' -> '{}'", existingContract.getStartDate(), request.getStartDate());
                existingContract.setStartDate(request.getStartDate());
                hasChanges = true;
            }
            if (request.getEndDate() != null && !request.getEndDate().equals(existingContract.getEndDate())) {
                log.debug("Изменение даты окончания: '{}' -> '{}'", existingContract.getEndDate(), request.getEndDate());
                existingContract.setEndDate(request.getEndDate());
                hasChanges = true;
            }
            if (request.getSalary() != null && !request.getSalary().equals(existingContract.getSalary())) {
                log.debug("Изменение зарплаты: '{}' -> '{}'", existingContract.getSalary(), request.getSalary());
                existingContract.setSalary(request.getSalary());
                hasChanges = true;
            }
            if (request.getBuyoutPrice() != null && !request.getBuyoutPrice().equals(existingContract.getBuyoutPrice())) {
                log.debug("Изменение отступных: '{}' -> '{}'", existingContract.getBuyoutPrice(), request.getBuyoutPrice());
                existingContract.setBuyoutPrice(request.getBuyoutPrice());
                hasChanges = true;
            }
            if (request.getNumberJersey() != null && !request.getNumberJersey().equals(existingContract.getNumberJersey())) {
                log.debug("Изменение номера футболки: '{}' -> '{}'", existingContract.getNumberJersey(), request.getNumberJersey());
                existingContract.setNumberJersey(request.getNumberJersey());
                hasChanges = true;
            }
            if (!hasChanges) {
                log.info("Нет изменений для обновления контракта с ID: {}", id);
            } else {
                log.info("Сохранение обновленного контракта с ID: {}", id);
                Contract updatedContract = contractRepository.save(existingContract);
                log.info("Контракт успешно обновлен: ID={}", updatedContract.getId());
                return contractMapper.toResponse(updatedContract);
            }
            return contractMapper.toResponse(existingContract);
        } catch (ContractNotFoundException | JerseyNumberAlreadyTakenException | ContractDateValidationException e) {
            log.error("Ошибка при обновлении контракта с ID {}: {}", id, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при обновлении контракта с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Удаляет существующий контракт по указанному идентификатору.
     * Игроку присваивается статус "Свободный агент".
     * Создается запись в истории с типом операции "Ушел".
     *
     * @param id уникальный идентификатор удаляемого контракта
     * @return ID удаленного контракта
     * @throws ContractNotFoundException если контракт с указанным ID не найден
     */
    @Transactional
    public Long deleteExistingContract(Long id) {
        log.info("Метод deleteExistingContract() вызван - удаление контракта с ID: {}", id);
        if (id == null) {
            log.error("ID контракта не может быть null");
            throw new IllegalArgumentException("ID контракта не может быть null");
        }
        try {
            Contract existingContract = contractRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Контракт с ID {} не найден для удаления", id);
                        return new ContractNotFoundException(id);
                    });
            log.info("Найден контракт для удаления: Игрок={} {}, Команда={}",
                    existingContract.getPlayer().getFirstName(), existingContract.getPlayer().getLastName(),
                    existingContract.getTeam().getName());
            Player player = existingContract.getPlayer();
            log.debug("Обновление статуса игрока на 'Свободный агент'");
            player.setStatus("Свободный агент");
            playerRepository.save(player);
            log.debug("Создание записи в истории об уходе игрока");
            History leaveHistory = historyMapper.toEntity(existingContract.getTeam(), player,  "Ушел");
            historyRepository.save(leaveHistory);
            contractRepository.delete(existingContract);
            log.info("Контракт успешно удален: ID={}", existingContract.getId());
            return existingContract.getId();
        } catch (ContractNotFoundException e) {
            log.error("Контракт с ID {} не найден для удаления", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при удалении контракта с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Уделяет несколько контрактов по списку идентификаторов.
     * Игрокам присваивается статус "Свободный агент".
     * Создаются записи в истории с типом операции "Ушел" для каждого контракта.
     *
     * @param ids список идентификаторов удаляемых контрактов
     * @return список ID удаленных контрактов
     * @throws ContractNotFoundException если какой-либо из контрактов не найден
     */
    @Transactional
    public List<Long> deleteExistingContracts(List<Long> ids) {
        log.info("Метод deleteExistingContracts() вызван - массовое удаление {} контрактов", ids.size());
        if (ids.isEmpty()) {
            log.error("Список ID контрактов не может быть пустым");
            throw new IllegalArgumentException("Список ID контрактов не может быть пустым");
        }
        log.debug("Список ID для удаления: {}", ids);
        try {
            List<Contract> existingContracts = contractRepository.findByIdIn(ids);
            if (existingContracts.size() != ids.size()) {
                List<Long> existingIds = existingContracts.stream()
                        .map(Contract::getId)
                        .toList();
                List<Long> missingIds = new ArrayList<>(ids);
                missingIds.removeAll(existingIds);
                log.error("Не найдены контракты с ID: {}", missingIds);
                log.warn("Найдено {} из {} запрошенных контрактов", existingContracts.size(), ids.size());
                throw new ContractNotFoundException(missingIds);
            }
            log.info("Все {} контрактов найдены для удаления", existingContracts.size());
            existingContracts.forEach(contract -> log.debug("Контракт для удаления: Игрок={} {}, Команда={} (ID: {})",
                    contract.getPlayer().getFirstName(), contract.getPlayer().getLastName(),
                    contract.getTeam().getName(), contract.getId()));
            List<Long> playerIds = existingContracts.stream()
                    .map(contract -> contract.getPlayer().getId())
                    .distinct()
                    .toList();
            log.info("Обновление статуса для {} игроков на 'Свободный агент'", playerIds.size());
            playerRepository.updateStatusForPlayers("Свободный агент", playerIds);
            for (Contract contract : existingContracts) {
                History leaveHistory = historyMapper.toEntity(contract.getTeam(), contract.getPlayer(), "Ушел");
                historyRepository.save(leaveHistory);
                log.debug("Создана запись в истории для игрока {}: {}", contract.getPlayer().getId(), leaveHistory);
            }
            log.info("Удаление всех контрактов");
            contractRepository.deleteAll(existingContracts);
            log.info("{} контрактов успешно удалены", existingContracts.size());
            return existingContracts.stream()
                    .map(Contract::getId)
                    .toList();
        } catch (ContractNotFoundException e) {
            log.error("Ошибка при массовом удалении контрактов: не найдены некоторые контракты");
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при массовом удалении контрактов: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Создает новый контракт между игроком и командой.
     * Поддерживает два сценария:
     * 1. Подписание свободного агента (создание нового контракта)
     * 2. Покупка игрока из другой команды (обновление существующего контракта)
     *
     * @param playerId идентификатор игрока
     * @param teamId идентификатор команды
     * @param request DTO с данными контракта
     * @return {@link ContractResponse} созданного или обновленного контракта
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     * @throws TeamNotFoundException если команда с указанным ID не найден
     * @throws LimitPlayersInTeamException если в команде уже 22 игрока
     * @throws TeamNotActiveException если команда неактивна
     * @throws PlayerRetiredException если игрок завершил карьеру
     * @throws JerseyNumberAlreadyTakenException если номер футболки уже занят
     * @throws TransferNotAllowedException если команда пытается купить своего же игрока
     * @throws InsufficientBudgetException если у команды недостаточно средств для покупки
     * @throws IllegalArgumentException если {@link ContractRequest} пришло null
     */
    @Transactional
    public ContractResponse createNewContract(Long playerId, Long teamId, ContractRequest request) {
        log.info("Метод createNewContract() вызван - создание контракта: playerId={}, teamId={}", playerId, teamId);
        if (request == null) {
            log.error("ContractRequest не может быть null");
            throw new IllegalArgumentException("ContractRequest не может быть null");
        }
        log.debug("Данные запроса: startDate={}, endDate={}, salary={}, buyoutPrice={}, numberJersey={}",
                request.getStartDate(), request.getEndDate(), request.getSalary(), request.getBuyoutPrice(), request.getNumberJersey());
        try {
            Player player = playerRepository.findById(playerId)
                    .orElseThrow(() -> {
                        log.error("Игрок с ID {} не найден", playerId);
                        return new PlayerNotFoundException(playerId);
                    });
            log.debug("Игрок найден: {} {} (Статус: {})", player.getFirstName(), player.getLastName(), player.getStatus());
            Team nextTeam = teamRepository.findById(teamId)
                    .orElseThrow(() -> {
                        log.error("Команда с ID {} не найдена", teamId);
                        return new TeamNotFoundException(teamId);
                    });
            log.debug("Команда найдена: {} (Статус: {}, Бюджет: {})", nextTeam.getName(), nextTeam.getStatus(), nextTeam.getBudget());
            log.debug("Проверка предварительных условий...");
            validatePreConditions(player, nextTeam, request.getNumberJersey());
            log.debug("Предварительные условия выполнены");
            Optional<Contract> existingContractOpt = contractRepository.findByPlayerId(player.getId());
            if (existingContractOpt.isPresent()) {
                Contract existingContract = existingContractOpt.get();
                log.info("Трансфер игрока: {} {} из '{}' в '{}'",
                        player.getFirstName(), player.getLastName(), existingContract.getTeam().getName(), nextTeam.getName());
                log.debug("Проверка условий трансфера...");
                validateContractCreation(nextTeam, existingContract);
                log.debug("Условия трансфера выполнены");
                log.info("Финансовая операция: {} → {} за {}", existingContract.getTeam().getName(), nextTeam.getName(), existingContract.getBuyoutPrice());
                processFinancialOperations(nextTeam, existingContract);
                log.debug("Финансовая операция выполнена");
                History leaveHistory = historyMapper.toEntity(existingContract.getTeam(), player, "Ушел");
                historyRepository.save(leaveHistory);
                log.debug("Запись в истории об уходе создана: {}", leaveHistory);
                contractMapper.updateEntityFromRequest(request, nextTeam, existingContract);
                log.debug("Контракт обновлен данными из запроса");
                joinTeam(player, nextTeam, existingContract);
                log.debug("Игрок присоединен к новой команде");
                Contract savedContract = contractRepository.save(existingContract);
                log.info("Трансфер успешно завершен: ID контракта={}, Игрок={} {}, Новая команда={}",
                        savedContract.getId(), savedContract.getPlayer().getFirstName(), savedContract.getPlayer().getLastName(), savedContract.getTeam().getName());
                return contractMapper.toResponse(savedContract);
            } else {
                log.info("Подписание свободного агента: {} {} в команду '{}'",
                        player.getFirstName(), player.getLastName(), nextTeam.getName());
                joinTeam(player, nextTeam, null);
                log.debug("Игрок присоединен к команде как свободный агент");
                Contract newContract = contractMapper.toEntity(request, nextTeam, player);
                log.debug("Новый контракт создан: {}", newContract);
                Contract savedContract = contractRepository.save(newContract);
                log.info("Контракт успешно создан: ID={}, Игрок={} {}, Команда={}",
                        savedContract.getId(), savedContract.getPlayer().getFirstName(), savedContract.getPlayer().getLastName(), savedContract.getTeam().getName());
                return contractMapper.toResponse(savedContract);
            }
        } catch (PlayerNotFoundException | TeamNotFoundException | LimitPlayersInTeamException |
                 TeamNotActiveException | PlayerRetiredException | JerseyNumberAlreadyTakenException |
                 TransferNotAllowedException | InsufficientBudgetException e) {
            log.error("Ошибка при создании контракта: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при создании контракта: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Проверяет предварительные условия для создания контракта.
     *
     * @param player игрок для контракта
     * @param nextTeam команда для контракта
     * @param jerseyNumber номер футболки
     * @throws LimitPlayersInTeamException если в команде уже 22 игрока
     * @throws TeamNotActiveException если команда неактивна
     * @throws PlayerRetiredException если игрок завершил карьеру
     * @throws JerseyNumberAlreadyTakenException если номер футболки уже занят
     */
    private void validatePreConditions(Player player, Team nextTeam, Integer jerseyNumber) {
        long playerCount = contractRepository.countByTeamId(nextTeam.getId());
        log.debug("Количество игроков в команде '{}': {}", nextTeam.getName(), playerCount);
        if (playerCount >= 22L) {
            log.error("Превышен лимит игроков (22) в команде '{}'", nextTeam.getName());
            throw new LimitPlayersInTeamException("В команде максимальное количество игроков: 22");
        }
        if ("Неактивная".equals(nextTeam.getStatus())) {
            log.error("Попытка подписать контракт с неактивной командой '{}'", nextTeam.getName());
            throw new TeamNotActiveException("Команда неактивна!");
        }
        if ("Завершил карьеру".equals(player.getStatus())) {
            log.error("Игрок {} {} завершил карьеру", player.getFirstName(), player.getLastName());
            throw new PlayerRetiredException("Игрок завершил карьеру!");
        }
        if (contractRepository.existsByTeamIdAndNumberJersey(nextTeam.getId(), jerseyNumber)) {
            log.error("Номер футболки {} уже занят в команде '{}'", jerseyNumber, nextTeam.getName());
            throw new JerseyNumberAlreadyTakenException(jerseyNumber, nextTeam.getName());
        }
        log.debug("Все предварительные условия выполнены");
    }

    /**
     * Проверяет условия для покупки игрока из другой команды.
     *
     * @param nextTeam команда, покупающая игрока
     * @param existingContract существующий контракт игрока
     * @throws TransferNotAllowedException если команда пытается купить своего же игрока
     * @throws InsufficientBudgetException если у команды недостаточно средств
     */
    private void validateContractCreation(Team nextTeam, Contract existingContract) {
        log.debug("Проверка возможности трансфера из '{}' в '{}'", existingContract.getTeam().getName(), nextTeam.getName());
        if (existingContract.getTeam().equals(nextTeam)) {
            log.error("Команда '{}' пытается купить своего же игрока", nextTeam.getName());
            throw new TransferNotAllowedException("Команда не может купить своего же игрока");
        }
        BigDecimal requiredBudget = existingContract.getBuyoutPrice();
        BigDecimal availableBudget = nextTeam.getBudget();
        log.debug("Проверка бюджета: требуется={}, доступно={}", requiredBudget, availableBudget);
        if (availableBudget.compareTo(requiredBudget) < 0) {
            log.error("Недостаточно средств для покупки игрока. Требуется: {}, доступно: {}", requiredBudget, availableBudget);
            throw new InsufficientBudgetException(
                    String.format("Недостаточно средств для покупки игрока. Нужно: %s, доступно: %s",
                            requiredBudget, availableBudget)
            );
        }
        log.debug("Условия трансфера выполнены");
    }

    /**
     * Присоединяет игрока к команде и создает запись в истории.
     *
     * @param player игрок
     * @param nextTeam команда
     * @param existingContract существующий контракт (null если это свободный агент)
     */
    private void joinTeam(Player player, Team nextTeam, Contract existingContract) {
        log.debug("Присоединение игрока {} {} к команде '{}'", player.getFirstName(), player.getLastName(), nextTeam.getName());
        player.setStatus("В команде");
        playerRepository.save(player);
        String operationType = existingContract == null ? "Подписан" : "Куплен";
        History joinHistory = historyMapper.toEntity(nextTeam, player, operationType);
        historyRepository.save(joinHistory);
        log.debug("Запись в истории создана: {}", joinHistory);
    }

    /**
     * Обрабатывает финансовые операции при покупке игрока.
     * Списание средств у покупающей команды и зачисление средств команде-продавцу.
     *
     * @param nextTeam команда-покупатель
     * @param existingContract существующий контракт игрока
     */
    private void processFinancialOperations(Team nextTeam, Contract existingContract) {
        BigDecimal buyoutPrice = existingContract.getBuyoutPrice();
        Team currentTeam = existingContract.getTeam();
        log.debug("Финансовая операция: {} платит {} команде {}", nextTeam.getName(), buyoutPrice, currentTeam.getName());
        nextTeam.setBudget(nextTeam.getBudget().subtract(buyoutPrice));
        currentTeam.setBudget(currentTeam.getBudget().add(buyoutPrice));
        log.debug("Новые бюджеты: {}={}, {}={}", nextTeam.getName(), nextTeam.getBudget(), currentTeam.getName(), currentTeam.getBudget());
        teamRepository.save(currentTeam);
        teamRepository.save(nextTeam);
        log.debug("Бюджеты обновлены в базе данных");
    }
}
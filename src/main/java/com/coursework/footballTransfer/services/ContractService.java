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
        return contractRepository.findAllByOrderByStartDateDesc()
                .stream()
                .map(contractMapper::toResponse)
                .toList();
    }

    /**
     * Находит контракт по указанному идентификатору.
     *
     * @param id уникальный идентификатор контракта
     * @return {@link ContractResponse} найденного контракта
     * @throws ContractNotFoundException если контракт с указанным ID не найден
     */
    public ContractResponse findContract(Long id) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ContractNotFoundException(id));
        return contractMapper.toResponse(contract);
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
    public ContractResponse updateExistingContract(Long id, ContractRequest request) {
        Contract existingContract = contractRepository.findById(id)
                .orElseThrow(() -> new ContractNotFoundException(id));
        LocalDate startDate = request.getStartDate() != null
                ? request.getStartDate()
                : existingContract.getStartDate();
        LocalDate endDate = request.getEndDate() != null
                ? request.getEndDate()
                : existingContract.getEndDate();
        dateValidator.validateContractDates(startDate, endDate);
        if (request.getNumberJersey() != null &&
                !request.getNumberJersey().equals(existingContract.getNumberJersey())) {
            if (contractRepository.existsByTeamIdAndNumberJerseyAndIdNot(existingContract.getTeam().getId(), request.getNumberJersey(), id)) {
                throw new JerseyNumberAlreadyTakenException(request.getNumberJersey(), existingContract.getTeam().getName());
            }
        }
        if (request.getStartDate() != null) existingContract.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) existingContract.setEndDate(request.getEndDate());
        if (request.getSalary() != null) existingContract.setSalary(request.getSalary());
        if (request.getBuyoutPrice() != null) existingContract.setBuyoutPrice(request.getBuyoutPrice());
        if (request.getNumberJersey() != null) existingContract.setNumberJersey(request.getNumberJersey());
        return contractMapper.toResponse(contractRepository.save(existingContract));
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
        Contract existingContract = contractRepository.findById(id)
                .orElseThrow(() -> new ContractNotFoundException(id));
        Player player = existingContract.getPlayer();
        player.setStatus("Свободный агент");
        playerRepository.save(player);
        History leaveHistory = historyMapper.toEntity(existingContract.getTeam(), player,  "Ушел");
        historyRepository.save(leaveHistory);
        contractRepository.delete(existingContract);
        return existingContract.getId();
    }

    /**
     * Удаляет несколько контрактов по списку идентификаторов.
     * Игрокам присваивается статус "Свободный агент".
     * Создаются записи в истории с типом операции "Ушел" для каждого контракта.
     *
     * @param ids список идентификаторов удаляемых контрактов
     * @return список ID удаленных контрактов
     * @throws ContractNotFoundException если какой-либо из контрактов не найден
     */
    @Transactional
    public List<Long> deleteExistingContracts(List<Long> ids) {
        List<Contract> existingContracts = contractRepository.findByIdIn(ids);
        if (existingContracts.size() != ids.size()) {
            List<Long> existingIds = existingContracts.stream()
                    .map(Contract::getId)
                    .toList();
            List<Long> missingIds = new ArrayList<>(ids);
            missingIds.removeAll(existingIds);
            throw new ContractNotFoundException(missingIds);
        }
        List<Long> playerIds = existingContracts.stream()
                .map(contract -> contract.getPlayer().getId())
                .distinct()
                .toList();
        playerRepository.updateStatusForPlayers("Свободный агент", playerIds);
        for (Contract contract : existingContracts) {
            History leaveHistory = historyMapper.toEntity(contract.getTeam(), contract.getPlayer(), "Ушел");
            historyRepository.save(leaveHistory);
        }
        contractRepository.deleteAll(existingContracts);
        return existingContracts.stream()
                .map(Contract::getId)
                .toList();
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
        if (request == null) throw new IllegalArgumentException("ContractRequest не может быть null");
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
        Team nextTeam = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));

        validatePreConditions(player, nextTeam, request.getNumberJersey());

        Optional<Contract> existingContractOpt = contractRepository.findByPlayerId(player.getId());

        if (existingContractOpt.isPresent()) {
            Contract existingContract = existingContractOpt.get();
            validateContractCreation(nextTeam, existingContract);
            processFinancialOperations(nextTeam, existingContract);
            History leaveHistory = historyMapper.toEntity(existingContract.getTeam(), player, "Ушел");
            historyRepository.save(leaveHistory);
            contractMapper.updateEntityFromRequest(request, nextTeam, existingContract);
            joinTeam(player, nextTeam, existingContract);
            Contract savedContract = contractRepository.save(existingContract);
            return contractMapper.toResponse(savedContract);
        }
        else {
            joinTeam(player, nextTeam, null);
            Contract newContract = contractMapper.toEntity(request, nextTeam, player);
            Contract savedContract = contractRepository.save(newContract);
            return contractMapper.toResponse(savedContract);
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
        if (contractRepository.countByTeamId(nextTeam.getId()) == 22L)
            throw new LimitPlayersInTeamException("В команде максимальное количество игроков: 22");
        if ("Неактивная".equals(nextTeam.getStatus()))
            throw new TeamNotActiveException("Команда неактивна!");
        if ("Завершил карьеру".equals(player.getStatus()))
            throw new PlayerRetiredException("Игрок завершил карьеру!");
        if (contractRepository.existsByTeamIdAndNumberJersey(nextTeam.getId(), jerseyNumber)) {
            throw new JerseyNumberAlreadyTakenException(jerseyNumber, nextTeam.getName());
        }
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
        if (existingContract.getTeam().equals(nextTeam))
            throw new TransferNotAllowedException("Команда не может купить своего же игрока");
        if (nextTeam.getBudget().compareTo(existingContract.getBuyoutPrice()) < 0) {
            throw new InsufficientBudgetException(
                    String.format("Недостаточно средств для покупки игрока. Нужно: %s, доступно: %s",
                            existingContract.getBuyoutPrice(), nextTeam.getBudget())
            );
        }
    }

    /**
     * Присоединяет игрока к команде и создает запись в истории.
     *
     * @param player игрок
     * @param nextTeam команда
     * @param existingContract существующий контракт (null если это свободный агент)
     */
    private void joinTeam(Player player, Team nextTeam, Contract existingContract) {
        player.setStatus("В команде");
        playerRepository.save(player);
        History joinHistory = historyMapper.toEntity(nextTeam, player, existingContract == null ? "Подписан" : "Куплен");
        historyRepository.save(joinHistory);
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
        nextTeam.setBudget(nextTeam.getBudget().subtract(buyoutPrice));
        currentTeam.setBudget(currentTeam.getBudget().add(buyoutPrice));
        teamRepository.save(currentTeam);
        teamRepository.save(nextTeam);
    }
}
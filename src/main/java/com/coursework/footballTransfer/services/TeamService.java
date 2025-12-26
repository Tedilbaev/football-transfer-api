package com.coursework.footballTransfer.services;

import com.coursework.footballTransfer.dtos.requests.TeamRequest;
import com.coursework.footballTransfer.dtos.responses.TeamResponse;
import com.coursework.footballTransfer.exceptions.TeamNotFoundException;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.mappers.TeamMapper;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Team;
import com.coursework.footballTransfer.repositories.ContractRepository;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.repositories.TeamRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <h1>Сервис для управления футбольными командами.</h1>
 * <li>Обеспечивает CRUD-операции.</li>
 * <li>Перевод команды в статус "Неактивная" вместо удаления, так как имеется таблица с "Историей" переходов игроков между командами.</li>
 * <li>Все методы отдают в контроллеры, преобразованные при помощи МАППЕРОВ DTO Response.</li>
 * <li>Все методы, изменяющие данные, защищены транзакциями.</li>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final ContractRepository contractRepository;
    private final HistoryRepository historyRepository;
    private final PlayerRepository playerRepository;
    private final HistoryMapper historyMapper;
    private final TeamMapper teamMapper;

    /**
     * Возвращает список всех команд, отсортированных по идентификатору.
     *
     * @return список {@link TeamResponse} всех команд
     */
    public List<TeamResponse> findAllTeams() {
        log.info("Метод findAllTeams() вызван - получение списка всех команд");
        long startTime = System.currentTimeMillis();
        try {
            List<TeamResponse> teams = teamRepository.findAllByOrderById()
                    .stream()
                    .map(teamMapper::toResponse)
                    .toList();
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Метод findAllTeams() завершен успешно. Найдено {} команд. Время выполнения: {} мс", teams.size(), executionTime);
            log.debug("Список команд: {}", teams);
            return teams;
        } catch (Exception e) {
            log.error("Ошибка в методе findAllTeams(): {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит команду по указанному идентификатору.
     *
     * @param id уникальный идентификатор команды
     * @return {@link TeamResponse} найденной команды
     * @throws TeamNotFoundException если команда с указанным ID не найдена
     */
    public TeamResponse findTeam(Long id) {
        log.info("Метод findTeam() вызван - поиск команды с ID: {}", id);
        if (id == null) {
            log.error("ID команды не может быть null");
            throw new IllegalArgumentException("ID команды не может быть null");
        }
        try {
            Team team = teamRepository.findById(id).orElseThrow(() -> {
                log.warn("Команда с ID {} не найдена", id);
                return new TeamNotFoundException(id);
            });
            log.info("Команда найдена: ID={}, Название={}, Страна={}, Статус={}", team.getId(), team.getName(), team.getCountry(), team.getStatus());
            log.debug("Полные данные команды: {}", team);
            return teamMapper.toResponse(team);
        } catch (TeamNotFoundException e) {
            log.error("Команда с ID {} не найдена", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске команды с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Создает новую команду на основе данных из запроса.
     *
     * @param request DTO с данными для создания команды
     * @return {@link TeamResponse} созданной команды
     * @throws IllegalArgumentException если {@link TeamRequest} пришло null
     */
    public TeamResponse createNewTeam(TeamRequest request) {
        log.info("Метод createNewTeam() вызван - создание новой команды");
        if (request == null) {
            log.error("TeamRequest не может быть null");
            throw new IllegalArgumentException("TeamRequest не может быть null");
        }
        log.debug("Данные запроса: name={}, country={}, city={}, stadium={}, budget={}", request.getName(), request.getCountry(), request.getCity(), request.getStadium(), request.getBudget());
        try {
            Team team = teamMapper.toEntity(request);
            log.debug("Сущность Team создана: {}", team);
            Team savedTeam = teamRepository.save(team);
            log.info("Команда успешно создана: ID={}, Название={}, Бюджет={}", savedTeam.getId(), savedTeam.getName(), savedTeam.getBudget());
            log.debug("Сохраненная сущность: {}", savedTeam);
            return teamMapper.toResponse(savedTeam);
        } catch (Exception e) {
            log.error("Ошибка при создании команды: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Обновляет существующую команду по указанному идентификатору.
     * Обновляются только поля, переданные в запросе (не null).
     *
     * @param id уникальный идентификатор обновляемой команды
     * @param request DTO с данными для обновления
     * @return {@link TeamResponse} обновленной команды
     * @throws TeamNotFoundException если команда с указанным ID не найдена
     */
    @Transactional
    public TeamResponse updateExistingTeam(Long id, TeamRequest request) {
        log.info("Метод updateExistingTeam() вызван - обновление команды с ID: {}", id);
        if (id == null) {
            log.error("ID команды не может быть null");
            throw new IllegalArgumentException("ID команды не может быть null");
        }
        if (request == null) {
            log.error("TeamRequest не может быть null");
            throw new IllegalArgumentException("TeamRequest не может быть null");
        }
        try {
            Team existingTeam = teamRepository.findById(id).orElseThrow(() -> {
                log.warn("Команда с ID {} не найдена для обновления", id);
                return new TeamNotFoundException(id);
            });
            log.info("Найдена команда для обновления: {} (ID: {})", existingTeam.getName(), existingTeam.getId());
            boolean hasChanges = false;
            if (request.getName() != null && !request.getName().equals(existingTeam.getName())) {
                log.debug("Изменение названия: '{}' -> '{}'", existingTeam.getName(), request.getName());
                existingTeam.setName(request.getName());
                hasChanges = true;
            }
            if (request.getCountry() != null && !request.getCountry().equals(existingTeam.getCountry())) {
                log.debug("Изменение страны: '{}' -> '{}'", existingTeam.getCountry(), request.getCountry());
                existingTeam.setCountry(request.getCountry());
                hasChanges = true;
            }
            if (request.getCity() != null && !request.getCity().equals(existingTeam.getCity())) {
                log.debug("Изменение города: '{}' -> '{}'", existingTeam.getCity(), request.getCity());
                existingTeam.setCity(request.getCity());
                hasChanges = true;
            }
            if (request.getStadium() != null && !request.getStadium().equals(existingTeam.getStadium())) {
                log.debug("Изменение стадиона: '{}' -> '{}'", existingTeam.getStadium(), request.getStadium());
                existingTeam.setStadium(request.getStadium());
                hasChanges = true;
            }
            if (request.getFoundedDate() != null && !request.getFoundedDate().equals(existingTeam.getFoundedDate())) {
                log.debug("Изменение даты основания: '{}' -> '{}'", existingTeam.getFoundedDate(), request.getFoundedDate());
                existingTeam.setFoundedDate(request.getFoundedDate());
                hasChanges = true;
            }
            if (request.getBudget() != null && !request.getBudget().equals(existingTeam.getBudget())) {
                log.debug("Изменение бюджета: '{}' -> '{}'", existingTeam.getBudget(), request.getBudget());
                existingTeam.setBudget(request.getBudget());
                hasChanges = true;
            }
            if (!hasChanges) {
                log.info("Нет изменений для обновления команды с ID: {}", id);
            } else {
                log.info("Сохранение обновленной команды с ID: {}", id);
                Team updatedTeam = teamRepository.save(existingTeam);
                log.info("Команда успешно обновлена: ID={}, Название={}", updatedTeam.getId(), updatedTeam.getName());
                return teamMapper.toResponse(updatedTeam);
            }
            return teamMapper.toResponse(existingTeam);
        } catch (TeamNotFoundException e) {
            log.error("Команда с ID {} не найдена для обновления", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при обновлении команды с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Переводит команду в статус "Неактивная".
     * При переводе все контракты с игроками данной команды удаляются.
     * Игрокам присваиваются статус "Свободный агент".
     * Создаются записи в таблице {@link History}, там указывается тип операции над игроками "Команда расформирована"
     *
     * @param id уникальный идентификатор команды
     * @return {@link TeamResponse} команда после присвоения статуса "Неактивная"
     * @throws TeamNotFoundException если команда с указанным ID не найдена
     */
    @Transactional
    public TeamResponse toInactiveTeam(Long id) {
        log.info("Метод toInactiveTeam() вызван - перевод команды с ID: {} в статус 'Неактивная'", id);
        if (id == null) {
            log.error("ID команды не может быть null");
            throw new IllegalArgumentException("ID команды не может быть null");
        }
        try {
            Team existingTeam = teamRepository.findById(id).orElseThrow(() -> {
                log.warn("Команда с ID {} не найдена для перевода в неактивные", id);
                return new TeamNotFoundException(id);
            });
            log.info("Найдена команда для перевода в неактивные: {} (Текущий статус: {})", existingTeam.getName(), existingTeam.getStatus());
            if ("Неактивная".equals(existingTeam.getStatus())) {
                log.warn("Команда {} уже имеет статус 'Неактивная'", existingTeam.getName());
                return teamMapper.toResponse(existingTeam);
            }
            List<Contract> teamContracts = contractRepository.findByTeamId(id);
            log.info("Найдено {} контрактов команды", teamContracts.size());
            if (!teamContracts.isEmpty()) {
                List<Long> playerIds = teamContracts.stream()
                        .map(contract -> contract.getPlayer().getId())
                        .distinct()
                        .toList();
                log.info("Обновление статуса для {} игроков на 'Свободный агент'", playerIds.size());
                playerRepository.updateStatusForPlayers("Свободный агент", playerIds);
                for (Contract contract : teamContracts) {
                    History history = historyMapper.toEntity(
                            contract.getTeam(),
                            contract.getPlayer(),
                            "Команда расформирована"
                    );
                    historyRepository.save(history);
                    log.debug("Создана запись в истории для игрока {}: {}", contract.getPlayer().getId(), history);
                }
                log.info("Удаление всех контрактов команды");
                contractRepository.deleteAll(teamContracts);
                log.info("{} контрактов успешно удалены", teamContracts.size());
            }
            existingTeam.setStatus("Неактивная");
            Team savedTeam = teamRepository.save(existingTeam);
            log.info("Команда '{}' успешно переведена в статус 'Неактивная' (ID: {})", savedTeam.getName(), savedTeam.getId());
            return teamMapper.toResponse(savedTeam);
        } catch (TeamNotFoundException e) {
            log.error("Команда с ID {} не найдена для перевода в неактивные", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при переводе команды с ID {} в неактивные: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Переводит несколько команд в статус "Неактивная".
     * При переводе все контракты с игроками данных команд удаляются.
     * Игрокам присваиваются статус "Свободный агент".
     * Создаются записи в таблице {@link History}, там указывается тип операции над игроками "Команда расформирована"
     *
     * @param ids список идентификаторов команд
     * @return {@link TeamResponse} список команд после присвоения статуса "Неактивная"
     * @throws TeamNotFoundException если какая-либо из команд с указанным ID не найдена
     */
    @Transactional
    public List<TeamResponse> toInactiveTeams(List<Long> ids) {
        log.info("Метод toInactiveTeams() вызван - массовый перевод {} команд в статус 'Неактивная'", ids.size());
        if (ids.isEmpty()) {
            log.error("Список ID команд не может быть пустым");
            throw new IllegalArgumentException("Список ID команд не может быть пустым");
        }
        log.debug("Список ID для перевода в неактивные: {}", ids);
        try {
            List<Team> existingTeams = teamRepository.findByIdIn(ids);
            if (existingTeams.size() != ids.size()) {
                List<Long> existingIds = existingTeams.stream()
                        .map(Team::getId)
                        .toList();
                List<Long> missingIds = new ArrayList<>(ids);
                missingIds.removeAll(existingIds);
                log.error("Не найдены команды с ID: {}", missingIds);
                log.warn("Найдено {} из {} запрошенных команд", existingTeams.size(), ids.size());
                throw new TeamNotFoundException(missingIds);
            }
            log.info("Все {} команд найдены для перевода в неактивные", existingTeams.size());
            existingTeams.forEach(team -> log.debug("Команда для перевода: {} (ID: {}, Статус: {})", team.getName(), team.getId(), team.getStatus()));
            List<Long> teamIds = existingTeams.stream()
                    .map(Team::getId)
                    .toList();
            List<Contract> allTeamContracts = contractRepository.findByTeamIdIn(teamIds);
            log.info("Найдено {} контрактов для удаления", allTeamContracts.size());
            if (!allTeamContracts.isEmpty()) {
                List<Long> playerIds = allTeamContracts.stream()
                        .map(contract -> contract.getPlayer().getId())
                        .distinct()
                        .toList();
                log.info("Обновление статуса для {} игроков на 'Свободный агент'", playerIds.size());
                playerRepository.updateStatusForPlayers("Свободный агент", playerIds);
                for (Contract contract : allTeamContracts) {
                    History history = historyMapper.toEntity(
                            contract.getTeam(),
                            contract.getPlayer(),
                            "Команда расформирована"
                    );
                    historyRepository.save(history);
                    log.debug("Создана запись в истории для игрока {}: {}", contract.getPlayer().getId(), history);
                }
                log.info("Удаление всех контрактов команд");
                contractRepository.deleteAll(allTeamContracts);
                log.info("{} контрактов успешно удалены", allTeamContracts.size());
            }
            teamRepository.updateStatusForTeams("Неактивная", ids);
            log.info("Статус обновлен для {} команд", ids.size());
            existingTeams.forEach(team -> {
                team.setStatus("Неактивная");
                log.debug("Локальный статус обновлен для команды {}", team.getName());
            });
            List<TeamResponse> responses = existingTeams.stream()
                    .map(teamMapper::toResponse)
                    .toList();
            log.info("Массовый перевод команд в статус 'Неактивная' успешно завершен для {} команд", responses.size());
            return responses;
        } catch (TeamNotFoundException e) {
            log.error("Ошибка при массовом переводе команд в неактивные: не найдены некоторые команды");
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при массовом переводе команд в неактивные: {}", e.getMessage(), e);
            throw e;
        }
    }
}
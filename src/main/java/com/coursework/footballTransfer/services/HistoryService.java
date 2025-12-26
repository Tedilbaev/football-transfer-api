package com.coursework.footballTransfer.services;

import com.coursework.footballTransfer.dtos.responses.HistoryResponse;
import com.coursework.footballTransfer.exceptions.HistoryNotFoundException;
import com.coursework.footballTransfer.exceptions.PlayerNotFoundException;
import com.coursework.footballTransfer.exceptions.TeamNotFoundException;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.repositories.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <h1>Сервис для управления историями переходов.</h1>
 * <li>Обеспечивает CRUD-операции.</li>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HistoryService {

    private final HistoryRepository historyRepository;
    private final HistoryMapper historyMapper;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;

    /**
     * Возвращает список всех записей истории, отсортированных по дате в порядке убывания.
     *
     * @return список {@link HistoryResponse} всех записей
     */
    public List<HistoryResponse> findAllHistories() {
        log.info("Метод findAllHistories() вызван - получение списка всех записей истории");
        long startTime = System.currentTimeMillis();
        try {
            List<HistoryResponse> histories = historyRepository.findAllByOrderByDateDesc()
                    .stream()
                    .map(historyMapper::toResponse)
                    .toList();
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Метод findAllHistories() завершен успешно. Найдено {} записей. Время выполнения: {} мс", histories.size(), executionTime);
            log.debug("Список записей истории: {}", histories);
            return histories;
        } catch (Exception e) {
            log.error("Ошибка в методе findAllHistories(): {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит запись истории по указанному идентификатору.
     *
     * @param id уникальный идентификатор записи
     * @return {@link HistoryResponse} найденной записи
     * @throws HistoryNotFoundException если запись с указанным ID не найдена
     */
    public HistoryResponse findHistory(Long id) {
        log.info("Метод findHistory() вызван - поиск записи истории с ID: {}", id);
        if (id == null) {
            log.error("ID записи истории не может быть null");
            throw new IllegalArgumentException("ID записи истории не может быть null");
        }
        try {
            return historyRepository.findById(id)
                    .map(history -> {
                        log.info("Запись истории найдена: ID={}, Игрок={} {}, Команда={}, Операция={}, Дата={}",
                                history.getId(),
                                history.getPlayer().getFirstName(),
                                history.getPlayer().getLastName(),
                                history.getTeam().getName(),
                                history.getOperationType(),
                                history.getDate());
                        log.debug("Полные данные записи истории: {}", history);
                        return historyMapper.toResponse(history);
                    })
                    .orElseThrow(() -> {
                        log.warn("Запись истории с ID {} не найдена", id);
                        return new HistoryNotFoundException(id);
                    });
        } catch (HistoryNotFoundException e) {
            log.error("Запись истории с ID {} не найдена", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске записи истории с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит несколько записей историй по указанным идентификаторам.
     *
     * @param ids список идентификаторов записей
     * @return {@link HistoryResponse} список найденных записей
     * @throws HistoryNotFoundException если какая-либо из записей с указанным ID не найдена
     */
    public List<HistoryResponse> findHistoriesByIds(List<Long> ids) {
        log.info("Метод findHistoriesByIds() вызван - поиск записей истории по {} ID", ids.size());
        if (ids.isEmpty()) {
            log.error("Список ID записей истории не может быть пустым");
            throw new IllegalArgumentException("Список ID записей истории не может быть пустым");
        }
        log.debug("Список ID для поиска: {}", ids);
        try {
            List<History> histories = historyRepository.findByIdIn(ids);
            log.info("Найдено {} записей истории из запрошенных {}", histories.size(), ids.size());
            if (histories.size() != ids.size()) {
                List<Long> existingIds = histories.stream()
                        .map(History::getId)
                        .toList();
                List<Long> missingIds = new ArrayList<>(ids);
                missingIds.removeAll(existingIds);
                log.error("Не найдены записи истории с ID: {}", missingIds);
                log.warn("Найдено {} из {} запрошенных записей истории", histories.size(), ids.size());
                throw new HistoryNotFoundException(missingIds);
            }
            histories.forEach(history -> log.debug("Найдена запись: ID={}, Игрок={} {}, Команда={}, Операция={}",
                    history.getId(),
                    history.getPlayer().getFirstName(),
                    history.getPlayer().getLastName(),
                    history.getTeam().getName(),
                    history.getOperationType()));
            List<HistoryResponse> responses = histories.stream()
                    .map(historyMapper::toResponse)
                    .toList();
            log.info("Поиск записей истории по ID успешно завершен");
            return responses;
        } catch (HistoryNotFoundException e) {
            log.error("Ошибка при поиске записей истории по ID: не найдены некоторые записи");
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске записей истории по ID: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит все записи историй, связанных с определенной командой.
     *
     * @param teamId идентификатор команды
     * @return {@link HistoryResponse} список найденных записей, отсортированных по дате в порядке убывания
     * @throws TeamNotFoundException если команда с указанным ID не найдена
     */
    public List<HistoryResponse> findHistoriesByTeam(Long teamId) {
        log.info("Метод findHistoriesByTeam() вызван - поиск записей истории для команды с ID: {}", teamId);
        if (teamId == null) {
            log.error("ID команды не может быть null");
            throw new IllegalArgumentException("ID команды не может быть null");
        }
        long startTime = System.currentTimeMillis();
        try {
            log.debug("Проверка существования команды с ID: {}", teamId);
            teamRepository.findById(teamId)
                    .orElseThrow(() -> {
                        log.warn("Команда с ID {} не найдена", teamId);
                        return new TeamNotFoundException(teamId);
                    });
            log.debug("Команда существует, получение записей истории");
            List<HistoryResponse> histories = historyRepository.findByTeamIdOrderByDateDesc(teamId)
                    .stream()
                    .map(historyMapper::toResponse)
                    .toList();
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Метод findHistoriesByTeam() завершен успешно. Найдено {} записей для команды ID: {}. Время выполнения: {} мс",
                    histories.size(), teamId, executionTime);
            histories.forEach(history -> {
                String playerFirstName = history.getPlayer() != null ? history.getPlayer().getFirstName() : "N/A";
                String playerLastName = history.getPlayer() != null ? history.getPlayer().getLastName() : "N/A";
                log.debug("Запись для команды: ID={}, Игрок={} {}, Операция={}, Дата={}",
                        history.getId(),
                        playerFirstName,
                        playerLastName,
                        history.getOperationType(),
                        history.getDate());
            });
            return histories;
        } catch (TeamNotFoundException e) {
            log.error("Команда с ID {} не найдена при поиске записей истории", teamId);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске записей истории для команды с ID {}: {}", teamId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит все записи историй, связанных с определенным игроком.
     *
     * @param playerId идентификатор игрока
     * @return {@link HistoryResponse} список найденных записей, отсортированных по дате в порядке убывания
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    public List<HistoryResponse> findHistoriesByPlayer(Long playerId) {
        log.info("Метод findHistoriesByPlayer() вызван - поиск записей истории для игрока с ID: {}", playerId);
        if (playerId == null) {
            log.error("ID игрока не может быть null");
            throw new IllegalArgumentException("ID игрока не может быть null");
        }
        long startTime = System.currentTimeMillis();
        try {
            log.debug("Проверка существования игрока с ID: {}", playerId);
            playerRepository.findById(playerId)
                    .orElseThrow(() -> {
                        log.warn("Игрок с ID {} не найден", playerId);
                        return new PlayerNotFoundException(playerId);
                    });
            log.debug("Игрок существует, получение записей истории");
            List<HistoryResponse> histories = historyRepository.findByPlayerIdOrderByDateDesc(playerId)
                    .stream()
                    .map(historyMapper::toResponse)
                    .toList();
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Метод findHistoriesByPlayer() завершен успешно. Найдено {} записей для игрока ID: {}. Время выполнения: {} мс",
                    histories.size(), playerId, executionTime);
            histories.forEach(history -> {
                String teamName = history.getTeam() != null ? history.getTeam().getName() : "N/A";
                log.debug("Запись для игрока: ID={}, Команда={}, Операция={}, Дата={}",
                        history.getId(),
                        teamName,
                        history.getOperationType(),
                        history.getDate());
            });
            return histories;
        } catch (PlayerNotFoundException e) {
            log.error("Игрок с ID {} не найден при поиске записей истории", playerId);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске записей истории для игрока с ID {}: {}", playerId, e.getMessage(), e);
            throw e;
        }
    }
}
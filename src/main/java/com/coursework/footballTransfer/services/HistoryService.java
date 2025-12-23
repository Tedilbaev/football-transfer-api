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
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <h1>Сервис для управления историями переходов.</h1>
 * <li>Обеспечивает CRUD-операции.</li>
 */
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
        return historyRepository.findAllByOrderByDateDesc()
                .stream()
                .map(historyMapper::toResponse)
                .toList();
    }

    /**
     * Находит запись истории по указанному идентификатору.
     *
     * @param id уникальный идентификатор записи
     * @return {@link HistoryResponse} найденной записи
     * @throws HistoryNotFoundException если запись с указанным ID не найдена
     */
    public HistoryResponse findHistory(Long id) {
        return historyRepository.findById(id)
                .map(historyMapper::toResponse)
                .orElseThrow(() -> new HistoryNotFoundException(id));
    }

    /**
     * Находит несколько записей историй по указанным идентификаторам.
     *
     * @param ids список идентификаторов записей
     * @return {@link HistoryResponse} список найденных записей
     * @throws HistoryNotFoundException если какая-либо из записей с указанным ID не найдена
     */
    public List<HistoryResponse> findHistoriesByIds(List<Long> ids) {
        List<History> histories = historyRepository.findByIdIn(ids);
        if (histories.size() != ids.size()) {
            List<Long> existingIds = histories.stream()
                    .map(History::getId)
                    .toList();
            List<Long> missingIds = new ArrayList<>(ids);
            missingIds.removeAll(existingIds);
            throw new HistoryNotFoundException(missingIds);
        }
        return histories.stream()
                .map(historyMapper::toResponse)
                .toList();
    }

    /**
     * Находит все записи историй, связанных с определенной командой.
     *
     * @param teamId идентификатор команды
     * @return {@link HistoryResponse} список найденных записей, отсортированных по дате в порядке убывания
     * @throws TeamNotFoundException если команда с указанным ID не найдена
     */
    public List<HistoryResponse> findHistoriesByTeam(Long teamId) {
        teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        return historyRepository.findByTeamIdOrderByDateDesc(teamId)
                .stream()
                .map(historyMapper::toResponse)
                .toList();
    }

    /**
     * Находит все записи историй, связанных с определенным игроком.
     *
     * @param playerId идентификатор игрока
     * @return {@link HistoryResponse} список найденных записей, отсортированных по дате в порядке убывания
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    public List<HistoryResponse> findHistoriesByPlayer(Long playerId) {
        playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
        return historyRepository.findByPlayerIdOrderByDateDesc(playerId)
                .stream()
                .map(historyMapper::toResponse)
                .toList();
    }
}

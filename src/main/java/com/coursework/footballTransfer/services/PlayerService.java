package com.coursework.footballTransfer.services;

import com.coursework.footballTransfer.dtos.requests.PlayerRequest;
import com.coursework.footballTransfer.dtos.responses.PlayerResponse;
import com.coursework.footballTransfer.exceptions.PlayerNotFoundException;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.mappers.PlayerMapper;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.repositories.ContractRepository;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <h1>Сервис для управления футбольными игроками.</h1>
 * <li>Обеспечивает CRUD-операции.</li>
 * <li>Завершение карьеры вместо удаления, так как имеется таблица с "Историей" переходов игрока.</li>
 * <li>Все методы отдают в контроллеры, преобразованные при помощи МАППЕРОВ DTO Response.</li>
 * <li>Все методы, изменяющие данные, защищены транзакциями.</li>
 */
@Service/**/
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final ContractRepository contractRepository;
    private final HistoryRepository historyRepository;
    private final HistoryMapper historyMapper;
    private final PlayerMapper playerMapper;

    /**
     * Возвращает список всех игроков, отсортированный по идентификатору.
     *
     * @return список {@link PlayerResponse} всех игроков
     */
    public List<PlayerResponse> findAllPlayers() {
        return playerRepository.findAllByOrderById()
                .stream()
                .map(playerMapper::toResponse)
                .toList();
    }

    /**
     * Находит игрока по указанному идентификатору.
     *
     * @param id уникальный идентификатор игрока
     * @return {@link PlayerResponse} найденного игрока
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    public PlayerResponse findPlayer(Long id) {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new PlayerNotFoundException(id));
        return playerMapper.toResponse(player);
    }

    /**
     * Создает нового игрока на основе данных из запроса.
     *
     * @param request DTO с данными для создания игрока
     * @return {@link PlayerResponse} созданного игрока
     * @throws IllegalArgumentException если {@link PlayerRequest} пришло null
     */
    public PlayerResponse createNewPlayer(PlayerRequest request) {
        if (request == null) throw new IllegalArgumentException("PlayerRequest не может быть null");
        Player player = playerMapper.toEntity(request);
        return playerMapper.toResponse(playerRepository.save(player));
    }

    /**
     * Обновляет существующего игрока по указанному идентификатору.
     * Обновляются только поля, переданные в запросе (не null).
     *
     * @param id уникальный идентификатор обновляемого игрока
     * @param request DTO с данными для обновления
     * @return {@link PlayerResponse} обновленного игрока
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    public PlayerResponse updateExistingPlayer(Long id, PlayerRequest request) {
        Player existingPlayer = playerRepository.findById(id).orElseThrow(() -> new PlayerNotFoundException(id));
        if (request.getFirstName() != null) existingPlayer.setFirstName(request.getFirstName());
        if (request.getLastName() != null) existingPlayer.setLastName(request.getLastName());
        if (request.getBirthDate() != null) existingPlayer.setBirthDate(request.getBirthDate());
        if (request.getNationality() != null) existingPlayer.setNationality(request.getNationality());
        if (request.getPosition() != null) existingPlayer.setPosition(request.getPosition());
        return playerMapper.toResponse(playerRepository.save(existingPlayer));
    }

    /**
     * Переводит игрока в статус "Завершил карьеру".
     * При завершении карьеры удаляется связанный контракт и создается запись в истории.
     *
     * @param id уникальный идентификатор игрока
     * @return {@link PlayerResponse} игрока после завершения карьеры
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    public PlayerResponse toRetirePlayer(Long id) {
        Player existingPlayer = playerRepository.findById(id).orElseThrow(() -> new PlayerNotFoundException(id));
        existingPlayer.setStatus("Завершил карьеру");
        Player retiredPlayer = playerRepository.save(existingPlayer);
        contractRepository.findByPlayerId(existingPlayer.getId())
            .ifPresent(contract -> {
                History history = historyMapper.toEntity(contract.getTeam(), existingPlayer, "Завершил карьеру");
                historyRepository.save(history);
                contractRepository.delete(contract);
            });
        return playerMapper.toResponse(retiredPlayer);

    }

    /**
     * Переводит нескольких игроков в статус "Завершил карьеру" в рамках одной транзакции.
     * При завершении карьер удаляется связанные с игроками контракты и создаются записи в истории.
     *
     * @param ids список идентификаторов игроков
     * @return список {@link PlayerResponse} игроков после завершения карьеры
     * @throws PlayerNotFoundException если какой-либо из игроков не найден
     */
    @Transactional
    public List<PlayerResponse> toRetirePlayers(List<Long> ids) {
        List<Player> existingPlayers = playerRepository.findByIdIn(ids);
        if (existingPlayers.size() != ids.size()) {
            List<Long> existingIds = existingPlayers.stream()
                    .map(Player::getId)
                    .toList();
            List<Long> missingIds = new ArrayList<>(ids);
            missingIds.removeAll(existingIds);
            throw new PlayerNotFoundException(missingIds);
        }
        playerRepository.updateStatusForPlayers("Завершил карьеру", ids);
        List<Contract> contracts = contractRepository.findByPlayerIdIn(ids);
        for (Contract contract : contracts) {
            History history = historyMapper.toEntity(contract.getTeam(), contract.getPlayer(), "Завершил карьеру");
            historyRepository.save(history);
        }
        contractRepository.deleteAll(contracts);
        existingPlayers.forEach(player -> player.setStatus("Завершил карьеру"));
        return existingPlayers.stream()
                .map(playerMapper::toResponse)
                .toList();
    }
}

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
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Service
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
        log.info("Метод findAllPlayers() вызван - получение списка всех игроков");
        long startTime = System.currentTimeMillis();
        try {
            List<PlayerResponse> players = playerRepository.findAllByOrderById()
                    .stream()
                    .map(playerMapper::toResponse)
                    .toList();
            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Метод findAllPlayers() завершен успешно. Найдено {} игроков. Время выполнения: {} мс",
                    players.size(), executionTime);
            log.debug("Список игроков: {}", players);
            return players;
        } catch (Exception e) {
            log.error("Ошибка в методе findAllPlayers(): {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Находит игрока по указанному идентификатору.
     *
     * @param id уникальный идентификатор игрока
     * @return {@link PlayerResponse} найденного игрока
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    public PlayerResponse findPlayer(Long id) {
        log.info("Метод findPlayer() вызван - поиск игрока с ID: {}", id);
        if (id == null) {
            log.error("ID игрока не может быть null");
            throw new IllegalArgumentException("ID игрока не может быть null");
        }
        try {
            Player player = playerRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Игрок с ID {} не найден", id);
                        return new PlayerNotFoundException(id);
                    });
            log.info("Игрок найден: ID={}, Имя={} {}, Статус={}",
                    player.getId(), player.getFirstName(), player.getLastName(), player.getStatus());
            log.debug("Полные данные игрока: {}", player);
            return playerMapper.toResponse(player);
        } catch (PlayerNotFoundException e) {
            log.error("Игрок с ID {} не найден", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при поиске игрока с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Создает нового игрока на основе данных из запроса.
     *
     * @param request DTO с данными для создания игрока
     * @return {@link PlayerResponse} созданного игрока
     * @throws IllegalArgumentException если {@link PlayerRequest} пришло null
     */
    public PlayerResponse createNewPlayer(PlayerRequest request) {
        log.info("Метод createNewPlayer() вызван - создание нового игрока");
        if (request == null) {
            log.error("PlayerRequest не может быть null");
            throw new IllegalArgumentException("PlayerRequest не может быть null");
        }
        log.debug("Данные запроса: firstName={}, lastName={}, position={}, nationality={}, birthDate={}",
                request.getFirstName(), request.getLastName(), request.getPosition(),
                request.getNationality(), request.getBirthDate());
        try {
            Player player = playerMapper.toEntity(request);
            log.debug("Сущность Player создана: {}", player);
            Player savedPlayer = playerRepository.save(player);
            log.info("Игрок успешно создан: ID={}, Имя={} {}",
                    savedPlayer.getId(), savedPlayer.getFirstName(), savedPlayer.getLastName());
            log.debug("Сохраненная сущность: {}", savedPlayer);
            return playerMapper.toResponse(savedPlayer);
        } catch (Exception e) {
            log.error("Ошибка при создании игрока: {}", e.getMessage(), e);
            throw e;
        }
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
    @Transactional
    public PlayerResponse updateExistingPlayer(Long id, PlayerRequest request) {
        log.info("Метод updateExistingPlayer() вызван - обновление игрока с ID: {}", id);
        if (id == null) {
            log.error("ID игрока не может быть null");
            throw new IllegalArgumentException("ID игрока не может быть null");
        }
        if (request == null) {
            log.error("PlayerRequest не может быть null");
            throw new IllegalArgumentException("PlayerRequest не может быть null");
        }
        try {
            Player existingPlayer = playerRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Игрок с ID {} не найден для обновления", id);
                        return new PlayerNotFoundException(id);
                    });
            log.info("Найден игрок для обновления: {} {} (ID: {})",
                    existingPlayer.getFirstName(), existingPlayer.getLastName(), existingPlayer.getId());
            boolean hasChanges = false;
            if (request.getFirstName() != null && !request.getFirstName().equals(existingPlayer.getFirstName())) {
                log.debug("Изменение имени: '{}' -> '{}'", existingPlayer.getFirstName(), request.getFirstName());
                existingPlayer.setFirstName(request.getFirstName());
                hasChanges = true;
            }
            if (request.getLastName() != null && !request.getLastName().equals(existingPlayer.getLastName())) {
                log.debug("Изменение фамилии: '{}' -> '{}'", existingPlayer.getLastName(), request.getLastName());
                existingPlayer.setLastName(request.getLastName());
                hasChanges = true;
            }
            if (request.getBirthDate() != null && !request.getBirthDate().equals(existingPlayer.getBirthDate())) {
                log.debug("Изменение даты рождения: '{}' -> '{}'",
                        existingPlayer.getBirthDate(), request.getBirthDate());
                existingPlayer.setBirthDate(request.getBirthDate());
                hasChanges = true;
            }
            if (request.getNationality() != null && !request.getNationality().equals(existingPlayer.getNationality())) {
                log.debug("Изменение национальности: '{}' -> '{}'",
                        existingPlayer.getNationality(), request.getNationality());
                existingPlayer.setNationality(request.getNationality());
                hasChanges = true;
            }
            if (request.getPosition() != null && !request.getPosition().equals(existingPlayer.getPosition())) {
                log.debug("Изменение позиции: '{}' -> '{}'",
                        existingPlayer.getPosition(), request.getPosition());
                existingPlayer.setPosition(request.getPosition());
                hasChanges = true;
            }
            if (!hasChanges) {
                log.info("Нет изменений для обновления игрока с ID: {}", id);
            } else {
                log.info("Сохранение обновленного игрока с ID: {}", id);
                Player updatedPlayer = playerRepository.save(existingPlayer);
                log.info("Игрок успешно обновлен: ID={}, Имя={} {}",
                        updatedPlayer.getId(), updatedPlayer.getFirstName(), updatedPlayer.getLastName());
                return playerMapper.toResponse(updatedPlayer);
            }
            return playerMapper.toResponse(existingPlayer);
        } catch (PlayerNotFoundException e) {
            log.error("Игрок с ID {} не найден для обновления", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при обновлении игрока с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Переводит игрока в статус "Завершил карьеру".
     * При завершении карьеры удаляется связанный контракт и создается запись в истории.
     *
     * @param id уникальный идентификатор игрока
     * @return {@link PlayerResponse} игрока после завершения карьеры
     * @throws PlayerNotFoundException если игрок с указанным ID не найден
     */
    @Transactional
    public PlayerResponse toRetirePlayer(Long id) {
        log.info("Метод toRetirePlayer() вызван - завершение карьеры игрока с ID: {}", id);
        if (id == null) {
            log.error("ID игрока не может быть null");
            throw new IllegalArgumentException("ID игрока не может быть null");
        }
        try {
            Player existingPlayer = playerRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Игрок с ID {} не найден для завершения карьеры", id);
                        return new PlayerNotFoundException(id);
                    });
            log.info("Найден игрок для завершения карьеры: {} {} (Текущий статус: {})",
                    existingPlayer.getFirstName(), existingPlayer.getLastName(), existingPlayer.getStatus());
            if ("Завершил карьеру".equals(existingPlayer.getStatus())) {
                log.warn("Игрок {} {} уже завершил карьеру",
                        existingPlayer.getFirstName(), existingPlayer.getLastName());
                return playerMapper.toResponse(existingPlayer);
            }
            existingPlayer.setStatus("Завершил карьеру");
            Player retiredPlayer = playerRepository.save(existingPlayer);
            log.info("Статус игрока изменен на 'Завершил карьеру'");
            contractRepository.findByPlayerId(existingPlayer.getId())
                    .ifPresentOrElse(
                            contract -> {
                                log.info("Найден контракт игрока с командой '{}'. Удаление контракта...",
                                        contract.getTeam().getName());
                                History history = historyMapper.toEntity(contract.getTeam(), existingPlayer, "Завершил карьеру");
                                historyRepository.save(history);
                                log.debug("Запись в истории создана: {}", history);
                                contractRepository.delete(contract);
                                log.info("Контракт успешно удален");
                            },
                            () -> log.info("У игрока нет активного контракта")
                    );
            log.info("Карьера игрока {} {} успешно завершена (ID: {})",
                    retiredPlayer.getFirstName(), retiredPlayer.getLastName(), retiredPlayer.getId());
            return playerMapper.toResponse(retiredPlayer);
        } catch (PlayerNotFoundException e) {
            log.error("Игрок с ID {} не найден для завершения карьеры", id);
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при завершении карьеры игрока с ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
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
        log.info("Метод toRetirePlayers() вызван - массовое завершение карьеры {} игроков", ids.size());
        if (ids.isEmpty()) {
            log.error("Список ID игроков не может быть пустым");
            throw new IllegalArgumentException("Список ID игроков не может быть пустым");
        }
        log.debug("Список ID для завершения карьеры: {}", ids);
        try {
            List<Player> existingPlayers = playerRepository.findByIdIn(ids);
            if (existingPlayers.size() != ids.size()) {
                List<Long> existingIds = existingPlayers.stream()
                        .map(Player::getId)
                        .toList();
                List<Long> missingIds = new ArrayList<>(ids);
                missingIds.removeAll(existingIds);
                log.error("Не найдены игроки с ID: {}", missingIds);
                log.warn("Найдено {} из {} запрошенных игроков", existingPlayers.size(), ids.size());
                throw new PlayerNotFoundException(missingIds);
            }
            log.info("Все {} игроков найдены для завершения карьеры", existingPlayers.size());
            existingPlayers.forEach(player ->
                    log.debug("Игрок для завершения карьеры: {} {} (ID: {}, Статус: {})",
                            player.getFirstName(), player.getLastName(), player.getId(), player.getStatus())
            );
            playerRepository.updateStatusForPlayers("Завершил карьеру", ids);
            log.info("Статус обновлен для {} игроков", ids.size());
            List<Contract> contracts = contractRepository.findByPlayerIdIn(ids);
            log.info("Найдено {} контрактов для удаления", contracts.size());
            for (Contract contract : contracts) {
                History history = historyMapper.toEntity(contract.getTeam(), contract.getPlayer(), "Завершил карьеру");
                historyRepository.save(history);
                log.debug("Создана запись в истории для игрока {}: {}",
                        contract.getPlayer().getId(), history);
            }
            contractRepository.deleteAll(contracts);
            log.info("{} контрактов успешно удалены", contracts.size());
            existingPlayers.forEach(player -> {
                player.setStatus("Завершил карьеру");
                log.debug("Локальный статус обновлен для игрока {} {}",
                        player.getFirstName(), player.getLastName());
            });
            List<PlayerResponse> responses = existingPlayers.stream()
                    .map(playerMapper::toResponse)
                    .toList();
            log.info("Массовое завершение карьеры успешно завершено для {} игроков", responses.size());
            return responses;
        } catch (PlayerNotFoundException e) {
            log.error("Ошибка при массовом завершении карьеры: не найдены некоторые игроки");
            throw e;
        } catch (Exception e) {
            log.error("Ошибка при массовом завершении карьеры: {}", e.getMessage(), e);
            throw e;
        }
    }
}
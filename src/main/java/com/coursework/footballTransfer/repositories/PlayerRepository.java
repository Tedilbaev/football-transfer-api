package com.coursework.footballTransfer.repositories;

import com.coursework.footballTransfer.models.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * <h1>Репозиторий для доступа к данным сущности {@link Player}.</h1>
 *
 * <p>Расширяет {@link JpaRepository} для стандартных операций CRUD и предоставляет
 * дополнительные методы для работы с игроками.</p>
 *
 * <h2>Основные операции:</h2>
 * <ul>
 *   <li><b>findAllByOrderById</b> - получение всех игроков, отсортированных по ID</li>
 *   <li><b>updateStatusForPlayers</b> - массовое обновление статуса нескольких игроков</li>
 *   <li><b>findByIdIn</b> - поиск игроков по списку ID</li>
 * </ul>
 *
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
public interface PlayerRepository extends JpaRepository<Player, Long> {

    /**
     * Находит всех игроков, отсортированных по идентификатору.
     *
     * @return список всех игроков, отсортированный по ID
     */
    List<Player> findAllByOrderById();

    /**
     * Обновляет статус нескольких игроков одним запросом.
     * Метод помечен как {@link Modifying}, так как выполняет операцию UPDATE.
     *
     * @param status новый статус игроков
     * @param ids список идентификаторов игроков для обновления
     */
    @Modifying
    @Query("UPDATE Player p SET p.status = :status WHERE p.id IN :ids")
    void updateStatusForPlayers(@Param("status") String status, @Param("ids") List<Long> ids);

    /**
     * Находит игроков по списку идентификаторов.
     *
     * @param ids список идентификаторов игроков
     * @return список найденных игроков
     */
    List<Player> findByIdIn(List<Long> ids);
}
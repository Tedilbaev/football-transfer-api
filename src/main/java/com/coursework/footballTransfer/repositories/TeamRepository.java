package com.coursework.footballTransfer.repositories;

import com.coursework.footballTransfer.models.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * <h1>Репозиторий для доступа к данным сущности {@link Team}.</h1>
 *
 * <p>Расширяет {@link JpaRepository} для стандартных операций CRUD и предоставляет
 * дополнительные методы для работы с командами.</p>
 *
 * <h2>Основные операции:</h2>
 * <ul>
 *   <li><b>findAllByOrderById</b> - получение всех команд, отсортированных по ID</li>
 *   <li><b>updateStatusForTeams</b> - массовое обновление статуса нескольких команд</li>
 *   <li><b>findByIdIn</b> - поиск команд по списку ID</li>
 * </ul>
 *
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
public interface TeamRepository extends JpaRepository<Team, Long> {

    /**
     * Находит все команды, отсортированные по идентификатору.
     *
     * @return список всех команд, отсортированный по ID
     */
    List<Team> findAllByOrderById();

    /**
     * Обновляет статус нескольких команд одним запросом.
     * Метод помечен как {@link Modifying}, так как выполняет операцию UPDATE.
     *
     * @param status новый статус команд
     * @param ids список идентификаторов команд для обновления
     */
    @Modifying
    @Query("UPDATE Team t SET t.status = :status WHERE t.id IN :ids")
    void updateStatusForTeams(@Param("status") String status, @Param("ids") List<Long> ids);

    /**
     * Находит команды по списку идентификаторов.
     *
     * @param ids список идентификаторов команд
     * @return список найденных команд
     */
    List<Team> findByIdIn(List<Long> ids);
}
package com.coursework.footballTransfer.repositories;

import com.coursework.footballTransfer.models.History;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * <h1>Репозиторий для доступа к данным сущности {@link History}.</h1>
 *
 * <p>Расширяет {@link JpaRepository} для стандартных операций CRUD и предоставляет
 * дополнительные методы для работы с историей трансферов.</p>
 *
 * <h2>Основные операции:</h2>
 * <ul>
 *   <li><b>findAllByOrderByDateDesc</b> - получение всей истории, отсортированной по дате</li>
 *   <li><b>findByTeamIdOrderByDateDesc</b> - поиск истории по команде</li>
 *   <li><b>findByPlayerIdOrderByDateDesc</b> - поиск истории по игроку</li>
 * </ul>
 *
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
public interface HistoryRepository extends JpaRepository<History, Long> {

    /**
     * Находит все записи истории, отсортированные по дате в порядке убывания.
     *
     * @return список всей истории, отсортированный по date DESC
     */
    List<History> findAllByOrderByDateDesc();

    /**
     * Находит записи истории команды, отсортированные по дате в порядке убывания.
     *
     * @param teamId идентификатор команды
     * @return список истории команды, отсортированный по date DESC
     */
    List<History> findByTeamIdOrderByDateDesc(Long teamId);

    /**
     * Находит записи истории игрока, отсортированные по дате в порядке убывания.
     *
     * @param playerId идентификатор игрока
     * @return список истории игрока, отсортированный по date DESC
     */
    List<History> findByPlayerIdOrderByDateDesc(Long playerId);

    /**
     * Находит записи истории по списку идентификаторов.
     *
     * @param ids список идентификаторов записей истории
     * @return список найденных записей истории
     */
    List<History> findByIdIn(List<Long> ids);
}
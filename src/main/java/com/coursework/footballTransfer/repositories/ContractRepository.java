package com.coursework.footballTransfer.repositories;

import com.coursework.footballTransfer.models.Contract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * <h1>Репозиторий для доступа к данным сущности {@link Contract}.</h1>
 *
 * <p>Расширяет {@link JpaRepository} для стандартных операций CRUD и предоставляет
 * дополнительные методы для работы с контрактами.</p>
 *
 * <h2>Основные операции:</h2>
 * <ul>
 *   <li><b>findAllByOrderByStartDateDesc</b> - получение всех контрактов, отсортированных по дате начала</li>
 *   <li><b>findByPlayerId</b> - поиск контракта по ID игрока</li>
 *   <li><b>findByTeamId</b> - поиск контрактов по ID команды</li>
 *   <li><b>existsByTeamIdAndNumberJersey</b> - проверка уникальности номера футболки в команде</li>
 * </ul>
 *
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
public interface ContractRepository extends JpaRepository<Contract, Long> {

    /**
     * Находит все контракты, отсортированные по дате начала в порядке убывания (от новых к старым).
     *
     * @return список всех контрактов, отсортированный по startDate DESC
     */
    List<Contract> findAllByOrderByStartDateDesc();

    /**
     * Находит контракт по идентификатору игрока.
     * Использует Optional, так как у игрока может не быть активного контракта.
     *
     * @param playerId идентификатор игрока
     * @return Optional содержащий контракт, если он существует
     */
    Optional<Contract> findByPlayerId(Long playerId);

    /**
     * Находит контракты по списку идентификаторов.
     *
     * @param ids список идентификаторов контрактов
     * @return список найденных контрактов
     */
    List<Contract> findByIdIn(List<Long> ids);

    /**
     * Находит контракты по списку идентификаторов игроков.
     *
     * @param playerIds список идентификаторов игроков
     * @return список контрактов указанных игроков
     */
    List<Contract> findByPlayerIdIn(List<Long> playerIds);

    /**
     * Находит все контракты команды по её идентификатору.
     *
     * @param teamId идентификатор команды
     * @return список контрактов команды
     */
    List<Contract> findByTeamId(Long teamId);

    /**
     * Находит контракты по списку идентификаторов команд.
     *
     * @param teamIds список идентификаторов команд
     * @return список контрактов указанных команд
     */
    List<Contract> findByTeamIdIn(List<Long> teamIds);

    /**
     * Подсчитывает количество контрактов у команды.
     *
     * @param teamId идентификатор команды
     * @return количество контрактов команды
     */
    Long countByTeamId(Long teamId);

    /**
     * Проверяет, существует ли контракт с указанным номером футболки в команде.
     * Используется для валидации уникальности номера в рамках команды.
     *
     * @param teamId идентификатор команды
     * @param numberJersey номер футболки
     * @return true если номер уже занят в команде, false в противном случае
     */
    boolean existsByTeamIdAndNumberJersey(Long teamId, Integer numberJersey);

    /**
     * Проверяет, существует ли другой контракт с указанным номером футболки в команде.
     * Исключает из проверки контракт с указанным ID.
     *
     * @param teamId идентификатор команды
     * @param numberJersey номер футболки
     * @param excludeContractId идентификатор контракта, который исключается из проверки
     * @return true если номер занят другим контрактом, false в противном случае
     */
    boolean existsByTeamIdAndNumberJerseyAndIdNot(Long teamId, Integer numberJersey, Long excludeContractId);
}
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
        return teamRepository.findAllByOrderById()
                .stream()
                .map(teamMapper::toResponse)
                .toList();
    }

    /**
     * Находит команду по указанному идентификатору.
     *
     * @param id уникальный идентификатор команды
     * @return {@link TeamResponse} найденной команды
     * @throws TeamNotFoundException если команда с указанным ID не найдена
     */
    public TeamResponse findTeam(Long id) {
        Team team = teamRepository.findById(id).orElseThrow(() -> new TeamNotFoundException(id));
        return teamMapper.toResponse(team);
    }

    /**
     * Создает новую команду на основе данных из запроса.
     *
     * @param request DTO с данными для создания команды
     * @return {@link TeamResponse} созданной команды
     * @throws IllegalArgumentException если {@link TeamRequest} пришло null
     */
    public TeamResponse createNewTeam(TeamRequest request) {
        if (request == null) throw new IllegalArgumentException("TeamRequest не может быть null");
        Team team = teamMapper.toEntity(request);
        return teamMapper.toResponse(teamRepository.save(team));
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
    public TeamResponse updateExistingTeam(Long id, TeamRequest request) {
        Team existingTeam = teamRepository.findById(id).orElseThrow(() -> new TeamNotFoundException(id));
        if (request.getName() != null) existingTeam.setName(request.getName());
        if (request.getCountry() != null) existingTeam.setCountry(request.getCountry());
        if (request.getCity() != null) existingTeam.setCity(request.getCity());
        if (request.getStadium() != null) existingTeam.setStadium(request.getStadium());
        if (request.getFoundedDate() != null) existingTeam.setFoundedDate(request.getFoundedDate());
        if (request.getBudget() != null) existingTeam.setBudget(request.getBudget());
        Team updatedTeam = teamRepository.save(existingTeam);
        return teamMapper.toResponse(updatedTeam);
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
        Team existingTeam = teamRepository.findById(id).orElseThrow(() -> new TeamNotFoundException(id));
        List<Contract> teamContracts = contractRepository.findByTeamId(id);
        if (!teamContracts.isEmpty()) {
            List<Long> playerIds = teamContracts.stream()
                    .map(contract -> contract.getPlayer().getId())
                    .distinct()
                    .toList();
            playerRepository.updateStatusForPlayers("Свободный агент", playerIds);
            for (Contract contract : teamContracts) {
                History history = historyMapper.toEntity(
                        contract.getTeam(),
                        contract.getPlayer(),
                        "Команда расформирована"
                );
                historyRepository.save(history);
            }
            contractRepository.deleteAll(teamContracts);
        }
        existingTeam.setStatus("Неактивная");
        return teamMapper.toResponse(teamRepository.save(existingTeam));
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
        List<Team> existingTeams = teamRepository.findByIdIn(ids);
        if (existingTeams.size() != ids.size()) {
            List<Long> existingIds = existingTeams.stream()
                    .map(Team::getId)
                    .toList();
            List<Long> missingIds = new ArrayList<>(ids);
            missingIds.removeAll(existingIds);
            throw new TeamNotFoundException(missingIds);
        }
        List<Long> teamIds = existingTeams.stream()
                .map(Team::getId)
                .toList();
        List<Contract> allTeamContracts = contractRepository.findByTeamIdIn(teamIds);
        if (!allTeamContracts.isEmpty()) {
            List<Long> playerIds = allTeamContracts.stream()
                    .map(contract -> contract.getPlayer().getId())
                    .distinct()
                    .toList();
            playerRepository.updateStatusForPlayers("Свободный агент", playerIds);
            for (Contract contract : allTeamContracts) {
                History history = historyMapper.toEntity(
                        contract.getTeam(),
                        contract.getPlayer(),
                        "Команда расформирована"
                );
                historyRepository.save(history);
            }
            contractRepository.deleteAll(allTeamContracts);
        }
        teamRepository.updateStatusForTeams("Неактивная", ids);
        existingTeams.forEach(team -> team.setStatus("Неактивная"));
        return existingTeams.stream()
                .map(teamMapper::toResponse)
                .toList();
    }
}

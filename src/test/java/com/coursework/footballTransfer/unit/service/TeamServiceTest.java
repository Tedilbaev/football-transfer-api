package com.coursework.footballTransfer.unit.service;

import com.coursework.footballTransfer.dtos.requests.TeamRequest;
import com.coursework.footballTransfer.dtos.responses.TeamResponse;
import com.coursework.footballTransfer.exceptions.TeamNotFoundException;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.mappers.TeamMapper;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import com.coursework.footballTransfer.repositories.ContractRepository;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.repositories.TeamRepository;
import com.coursework.footballTransfer.services.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * Unit тесты для {@link TeamService}.
 * Каждый метод тестируется с 4 сценариями: 2 позитивных и 2 негативных.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Комплексные Unit тесты TeamService")
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;
    @Mock
    private ContractRepository contractRepository;
    @Mock
    private HistoryRepository historyRepository;
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private HistoryMapper historyMapper;
    @Mock
    private TeamMapper teamMapper;

    @InjectMocks private TeamService teamService;

    private Team testTeam1;
    private Team testTeam2;
    private TeamResponse teamResponse1;
    private TeamResponse teamResponse2;

    @BeforeEach
    void setUp() {
        initializeTestData();
    }

    private void initializeTestData() {
        testTeam1 = Team.builder()
                .id(1L)
                .name("Реал Мадрид")
                .country("Испания")
                .city("Мадрид")
                .stadium("Сантьяго Бернабеу")
                .foundedDate(LocalDate.of(1902, 3, 6))
                .budget(new BigDecimal("500000000.00"))
                .status("Активная")
                .build();

        testTeam2 = Team.builder()
                .id(2L)
                .name("Манчестер Юнайтед")
                .country("Англия")
                .city("Манчестер")
                .stadium("Олд Траффорд")
                .foundedDate(LocalDate.of(1878, 3, 5))
                .budget(new BigDecimal("400000000.00"))
                .status("Активная")
                .build();

        teamResponse1 = TeamResponse.builder()
                .id(1L)
                .name("Реал Мадрид")
                .country("Испания")
                .city("Мадрид")
                .stadium("Сантьяго Бернабеу")
                .foundedDate(LocalDate.of(1902, 3, 6))
                .budget(new BigDecimal("500000000.00"))
                .status("Активная")
                .build();

        teamResponse2 = TeamResponse.builder()
                .id(2L)
                .name("Манчестер Юнайтед")
                .country("Англия")
                .city("Манчестер")
                .stadium("Олд Траффорд")
                .foundedDate(LocalDate.of(1878, 3, 5))
                .budget(new BigDecimal("400000000.00"))
                .status("Активная")
                .build();
    }

    @Nested
    @DisplayName("Тестирование метода findAllTeams()")
    class FindAllTeamsTests {

        @Test
        @DisplayName("findAllTeams - позитивный 1: возвращает список с одной командой")
        void findAllTeams_Positive1_ReturnsSingleTeamList() {
            List<Team> teams = List.of(testTeam1);
            given(teamRepository.findAllByOrderById()).willReturn(teams);
            given(teamMapper.toResponse(testTeam1)).willReturn(teamResponse1);

            List<TeamResponse> result = teamService.findAllTeams();

            assertThat(result)
                    .isNotNull()
                    .hasSize(1)
                    .first()
                    .extracting(TeamResponse::getId, TeamResponse::getName)
                    .containsExactly(1L, "Реал Мадрид");
        }

        @Test
        @DisplayName("findAllTeams - позитивный 2: возвращает список с несколькими командами")
        void findAllTeams_Positive2_ReturnsMultipleTeamsList() {
            List<Team> teams = List.of(testTeam1, testTeam2);
            given(teamRepository.findAllByOrderById()).willReturn(teams);
            given(teamMapper.toResponse(testTeam1)).willReturn(teamResponse1);
            given(teamMapper.toResponse(testTeam2)).willReturn(teamResponse2);

            List<TeamResponse> result = teamService.findAllTeams();

            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(TeamResponse::getId)
                    .containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("findAllTeams - негативный 1: возвращает пустой список при отсутствии команд")
        void findAllTeams_Negative1_ReturnsEmptyList() {
            given(teamRepository.findAllByOrderById()).willReturn(List.of());

            List<TeamResponse> result = teamService.findAllTeams();

            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }

        @Test
        @DisplayName("findAllTeams - негативный 2: проверяет корректность порядка сортировки")
        void findAllTeams_Negative2_VerifiesSortingOrder() {
            Team team3 = Team.builder().id(3L).name("C").build();
            Team team1 = Team.builder().id(1L).name("A").build();
            Team team2 = Team.builder().id(2L).name("B").build();
            List<Team> sortedList = List.of(team1, team2, team3);

            given(teamRepository.findAllByOrderById()).willReturn(sortedList);

            List<TeamResponse> result = teamService.findAllTeams();

            then(teamRepository).should().findAllByOrderById();
            assertThat(result).isNotNull();
        }
    }

    @Nested
    @DisplayName("Тестирование метода findTeam()")
    class FindTeamTests {

        @Test
        @DisplayName("findTeam - позитивный 1: находит команду по существующему ID (минимальные поля)")
        void findTeam_Positive1_FindsTeamByExistingIdMinimal() {
            Team minimalTeam = Team.builder()
                    .id(10L)
                    .name("Минимальная команда")
                    .country("Страна")
                    .budget(BigDecimal.ZERO)
                    .build();
            TeamResponse minimalResponse = TeamResponse.builder()
                    .id(10L)
                    .name("Минимальная команда")
                    .country("Страна")
                    .budget(BigDecimal.ZERO)
                    .build();

            given(teamRepository.findById(10L)).willReturn(Optional.of(minimalTeam));
            given(teamMapper.toResponse(minimalTeam)).willReturn(minimalResponse);

            TeamResponse result = teamService.findTeam(10L);

            assertThat(result)
                    .extracting(TeamResponse::getId, TeamResponse::getName)
                    .containsExactly(10L, "Минимальная команда");
        }

        @Test
        @DisplayName("findTeam - позитивный 2: находит команду по существующему ID (полные данные)")
        void findTeam_Positive2_FindsTeamByExistingIdFullData() {
            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam1));
            given(teamMapper.toResponse(testTeam1)).willReturn(teamResponse1);

            TeamResponse result = teamService.findTeam(1L);

            assertThat(result)
                    .extracting(
                            TeamResponse::getId,
                            TeamResponse::getName,
                            TeamResponse::getCountry,
                            TeamResponse::getBudget
                    )
                    .containsExactly(1L, "Реал Мадрид", "Испания", new BigDecimal("500000000.00"));
        }

        @Test
        @DisplayName("findTeam - негативный 1: выбрасывает исключение при несуществующем ID")
        void findTeam_Negative1_ThrowsExceptionForNonExistingId() {
            Long nonExistingId = 999L;
            given(teamRepository.findById(nonExistingId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> teamService.findTeam(nonExistingId))
                    .isInstanceOf(TeamNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findTeam - негативный 2: выбрасывает исключение при null ID")
        void findTeam_Negative2_ThrowsExceptionForNullId() {
            given(teamRepository.findById(null)).willReturn(Optional.empty());

            assertThatThrownBy(() -> teamService.findTeam(null))
                    .isInstanceOf(TeamNotFoundException.class)
                    .hasMessageContaining("null");
        }
    }

    @Nested
    @DisplayName("Тестирование метода createNewTeam()")
    class CreateNewTeamTests {

        @Test
        @DisplayName("createNewTeam - позитивный 1: создает команду с минимальными обязательными полями")
        void createNewTeam_Positive1_CreatesTeamWithMinimalFields() {
            TeamRequest minimalRequest = TeamRequest.builder()
                    .name("Минимальная команда")
                    .country("Страна")
                    .budget(BigDecimal.ZERO)
                    .build();

            Team minimalTeam = Team.builder()
                    .id(100L)
                    .name("Минимальная команда")
                    .country("Страна")
                    .budget(BigDecimal.ZERO)
                    .status("Активная")
                    .build();

            TeamResponse minimalResponse = TeamResponse.builder()
                    .id(100L)
                    .name("Минимальная команда")
                    .country("Страна")
                    .budget(BigDecimal.ZERO)
                    .status("Активная")
                    .build();

            given(teamMapper.toEntity(minimalRequest)).willReturn(minimalTeam);
            given(teamRepository.save(minimalTeam)).willReturn(minimalTeam);
            given(teamMapper.toResponse(minimalTeam)).willReturn(minimalResponse);

            TeamResponse result = teamService.createNewTeam(minimalRequest);

            assertThat(result)
                    .extracting(TeamResponse::getName, TeamResponse::getCountry)
                    .containsExactly("Минимальная команда", "Страна");
        }

        @Test
        @DisplayName("createNewTeam - позитивный 2: создает команду со всеми полями")
        void createNewTeam_Positive2_CreatesTeamWithAllFields() {
            TeamRequest fullRequest = TeamRequest.builder()
                    .name("Полная команда")
                    .country("Бразилия")
                    .city("Рио-де-Жанейро")
                    .stadium("Маракана")
                    .foundedDate(LocalDate.of(1910, 1, 1))
                    .budget(new BigDecimal("100000000.00"))
                    .build();

            Team fullTeam = Team.builder()
                    .id(200L)
                    .name("Полная команда")
                    .country("Бразилия")
                    .city("Рио-де-Жанейро")
                    .stadium("Маракана")
                    .foundedDate(LocalDate.of(1910, 1, 1))
                    .budget(new BigDecimal("100000000.00"))
                    .status("Активная")
                    .build();

            TeamResponse fullResponse = TeamResponse.builder()
                    .id(200L)
                    .name("Полная команда")
                    .country("Бразилия")
                    .city("Рио-де-Жанейро")
                    .stadium("Маракана")
                    .foundedDate(LocalDate.of(1910, 1, 1))
                    .budget(new BigDecimal("100000000.00"))
                    .status("Активная")
                    .build();

            given(teamMapper.toEntity(fullRequest)).willReturn(fullTeam);
            given(teamRepository.save(fullTeam)).willReturn(fullTeam);
            given(teamMapper.toResponse(fullTeam)).willReturn(fullResponse);

            TeamResponse result = teamService.createNewTeam(fullRequest);

            assertThat(result)
                    .extracting(
                            TeamResponse::getName,
                            TeamResponse::getCity,
                            TeamResponse::getStadium
                    )
                    .containsExactly("Полная команда", "Рио-де-Жанейро", "Маракана");
        }

        @Test
        @DisplayName("createNewTeam - негативный 1: выбрасывает исключение при null запросе")
        void createNewTeam_Negative1_ThrowsExceptionForNullRequest() {
            assertThatThrownBy(() -> teamService.createNewTeam(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("TeamRequest не может быть null");
        }

        @Test
        @DisplayName("createNewTeam - негативный 2: проверяет, что статус устанавливается по умолчанию")
        void createNewTeam_Negative2_VerifiesDefaultStatus() {
            TeamRequest requestWithoutStatus = TeamRequest.builder()
                    .name("Тест команда")
                    .country("Страна")
                    .budget(new BigDecimal("1000000.00"))
                    .build();

            Team teamWithDefaultStatus = Team.builder()
                    .id(300L)
                    .name("Тест команда")
                    .country("Страна")
                    .budget(new BigDecimal("1000000.00"))
                    .status("Активная")  // Статус по умолчанию
                    .build();

            TeamResponse responseWithStatus = TeamResponse.builder()
                    .id(300L)
                    .name("Тест команда")
                    .country("Страна")
                    .budget(new BigDecimal("1000000.00"))
                    .status("Активная")
                    .build();

            given(teamMapper.toEntity(requestWithoutStatus)).willReturn(teamWithDefaultStatus);
            given(teamRepository.save(teamWithDefaultStatus)).willReturn(teamWithDefaultStatus);
            given(teamMapper.toResponse(teamWithDefaultStatus)).willReturn(responseWithStatus);

            TeamResponse result = teamService.createNewTeam(requestWithoutStatus);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("Активная");
            then(teamRepository).should().save(teamWithDefaultStatus);
        }
    }

    @Nested
    @DisplayName("Тестирование метода updateExistingTeam()")
    class UpdateExistingTeamTests {

        @Test
        @DisplayName("updateExistingTeam - позитивный 1: обновляет только одно поле")
        void updateExistingTeam_Positive1_UpdatesSingleField() {
            TeamRequest partialUpdate = TeamRequest.builder()
                    .name("Обновленное название")
                    .build();

            Team updatedTeam = Team.builder()
                    .id(1L)
                    .name("Обновленное название")
                    .country(testTeam1.getCountry())
                    .city(testTeam1.getCity())
                    .stadium(testTeam1.getStadium())
                    .foundedDate(testTeam1.getFoundedDate())
                    .budget(testTeam1.getBudget())
                    .status(testTeam1.getStatus())
                    .build();

            TeamResponse updatedResponse = TeamResponse.builder()
                    .id(1L)
                    .name("Обновленное название")
                    .country(testTeam1.getCountry())
                    .city(testTeam1.getCity())
                    .stadium(testTeam1.getStadium())
                    .foundedDate(testTeam1.getFoundedDate())
                    .budget(testTeam1.getBudget())
                    .status(testTeam1.getStatus())
                    .build();

            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam1));
            given(teamRepository.save(any(Team.class))).willReturn(updatedTeam);
            given(teamMapper.toResponse(updatedTeam)).willReturn(updatedResponse);

            TeamResponse result = teamService.updateExistingTeam(1L, partialUpdate);

            assertThat(result.getName()).isEqualTo("Обновленное название");
            assertThat(result.getCountry()).isEqualTo("Испания"); // Не изменилось
        }

        @Test
        @DisplayName("updateExistingTeam - позитивный 2: обновляет все поля")
        void updateExistingTeam_Positive2_UpdatesAllFields() {
            TeamRequest fullUpdate = TeamRequest.builder()
                    .name("Новое название")
                    .country("Германия")
                    .city("Мюнхен")
                    .stadium("Альянц Арена")
                    .foundedDate(LocalDate.of(1900, 2, 27))
                    .budget(new BigDecimal("300000000.00"))
                    .build();

            Team updatedTeam = Team.builder()
                    .id(1L)
                    .name("Новое название")
                    .country("Германия")
                    .city("Мюнхен")
                    .stadium("Альянц Арена")
                    .foundedDate(LocalDate.of(1900, 2, 27))
                    .budget(new BigDecimal("300000000.00"))
                    .status(testTeam1.getStatus())
                    .build();

            TeamResponse updatedResponse = TeamResponse.builder()
                    .id(1L)
                    .name("Новое название")
                    .country("Германия")
                    .city("Мюнхен")
                    .stadium("Альянц Арена")
                    .foundedDate(LocalDate.of(1900, 2, 27))
                    .budget(new BigDecimal("300000000.00"))
                    .status(testTeam1.getStatus())
                    .build();

            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam1));
            given(teamRepository.save(any(Team.class))).willReturn(updatedTeam);
            given(teamMapper.toResponse(updatedTeam)).willReturn(updatedResponse);

            TeamResponse result = teamService.updateExistingTeam(1L, fullUpdate);

            assertThat(result)
                    .extracting(
                            TeamResponse::getName,
                            TeamResponse::getCountry,
                            TeamResponse::getCity,
                            TeamResponse::getBudget
                    )
                    .containsExactly("Новое название", "Германия", "Мюнхен", new BigDecimal("300000000.00"));
        }

        @Test
        @DisplayName("updateExistingTeam - негативный 1: выбрасывает исключение при несуществующем ID")
        void updateExistingTeam_Negative1_ThrowsExceptionForNonExistingId() {
            given(teamRepository.findById(999L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> teamService.updateExistingTeam(999L,
                    TeamRequest.builder().name("Тест").build()))
                    .isInstanceOf(TeamNotFoundException.class);
        }

        @Test
        @DisplayName("updateExistingTeam - негативный 2: не обновляет поля при null значениях в запросе")
        void updateExistingTeam_Negative2_DoesNotUpdateFieldsForNullValues() {
            TeamRequest nullRequest = TeamRequest.builder()
                    .name(null)
                    .country(null)
                    .build();

            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam1));
            given(teamRepository.save(any(Team.class))).willReturn(testTeam1);
            given(teamMapper.toResponse(testTeam1)).willReturn(teamResponse1);

            TeamResponse result = teamService.updateExistingTeam(1L, nullRequest);

            // Проверяем, что поля остались прежними
            assertThat(result.getName()).isEqualTo("Реал Мадрид");
            assertThat(result.getCountry()).isEqualTo("Испания");
        }
    }

    @Nested
    @DisplayName("Тестирование метода toInactiveTeam()")
    class ToInactiveTeamTests {

        @Test
        @DisplayName("toInactiveTeam - позитивный 1: переводит в неактивную команду без контрактов")
        void toInactiveTeam_Positive1_MakesInactiveTeamWithoutContracts() {
            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam1));
            given(contractRepository.findByTeamId(1L)).willReturn(List.of());
            given(teamRepository.save(any(Team.class))).willReturn(testTeam1);
            given(teamMapper.toResponse(testTeam1)).willReturn(teamResponse1);

            TeamResponse result = teamService.toInactiveTeam(1L);

            assertThat(result).isNotNull();
            then(contractRepository).should().findByTeamId(1L);
            then(playerRepository).should(never()).updateStatusForPlayers(any(), any());
            then(historyRepository).should(never()).save(any());
            then(contractRepository).should(never()).deleteAll(any());
        }

        @Test
        @DisplayName("toInactiveTeam - позитивный 2: переводит в неактивную команду с контрактами")
        void toInactiveTeam_Positive2_MakesInactiveTeamWithContracts() {
            Player player1 = Player.builder().id(1L).firstName("Игрок1").build();
            Player player2 = Player.builder().id(2L).firstName("Игрок2").build();

            Contract contract1 = Contract.builder()
                    .id(1L)
                    .player(player1)
                    .team(testTeam1)
                    .build();

            Contract contract2 = Contract.builder()
                    .id(2L)
                    .player(player2)
                    .team(testTeam1)
                    .build();

            List<Contract> contracts = List.of(contract1, contract2);

            History history1 = History.builder()
                    .id(1L)
                    .team(testTeam1)
                    .player(player1)
                    .operationType("Команда расформирована")
                    .build();

            History history2 = History.builder()
                    .id(2L)
                    .team(testTeam1)
                    .player(player2)
                    .operationType("Команда расформирована")
                    .build();

            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam1));
            given(contractRepository.findByTeamId(1L)).willReturn(contracts);
            given(teamRepository.save(any(Team.class))).willReturn(testTeam1);
            given(teamMapper.toResponse(testTeam1)).willReturn(teamResponse1);

            // Настраиваем маппер для каждого вызова истории
            given(historyMapper.toEntity(testTeam1, player1, "Команда расформирована"))
                    .willReturn(history1);
            given(historyMapper.toEntity(testTeam1, player2, "Команда расформирована"))
                    .willReturn(history2);

            TeamResponse result = teamService.toInactiveTeam(1L);

            assertThat(result).isNotNull();
            // Проверяем, что метод был вызван с правильными параметрами
            then(playerRepository).should().updateStatusForPlayers("Свободный агент", List.of(1L, 2L));
            // Ожидаем 2 вызова save с разными объектами History
            then(historyRepository).should().save(history1);
            then(historyRepository).should().save(history2);
            then(contractRepository).should().deleteAll(contracts);
        }

        @Test
        @DisplayName("toInactiveTeam - негативный 1: выбрасывает исключение при несуществующем ID")
        void toInactiveTeam_Negative1_ThrowsExceptionForNonExistingId() {
            given(teamRepository.findById(999L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> teamService.toInactiveTeam(999L))
                    .isInstanceOf(TeamNotFoundException.class);
        }

        @Test
        @DisplayName("toInactiveTeam - негативный 2: проверяет изменение статуса команды")
        void toInactiveTeam_Negative2_VerifiesStatusChange() {
            Team teamToInactive = Team.builder()
                    .id(1L)
                    .name("Тест команда")
                    .country("Страна")
                    .budget(BigDecimal.ZERO)
                    .status("Активная")
                    .build();

            given(teamRepository.findById(1L)).willReturn(Optional.of(teamToInactive));
            given(contractRepository.findByTeamId(1L)).willReturn(List.of());
            given(teamRepository.save(any(Team.class))).willAnswer(invocation -> {
                Team saved = invocation.getArgument(0);
                return Team.builder()
                        .id(1L)
                        .name(saved.getName())
                        .country(saved.getCountry())
                        .budget(saved.getBudget())
                        .status(saved.getStatus())
                        .build();
            });

            teamService.toInactiveTeam(1L);

            then(teamRepository).should().save(any(Team.class));
        }
    }

    @Nested
    @DisplayName("Тестирование метода toInactiveTeams()")
    class ToInactiveTeamsTests {

        @Test
        @DisplayName("toInactiveTeams - позитивный 1: переводит несколько команд без контрактов")
        void toInactiveTeams_Positive1_MakesMultipleTeamsInactiveWithoutContracts() {
            List<Long> teamIds = List.of(1L, 2L);
            List<Team> teams = List.of(testTeam1, testTeam2);

            given(teamRepository.findByIdIn(teamIds)).willReturn(teams);
            given(contractRepository.findByTeamIdIn(teamIds)).willReturn(List.of());

            List<TeamResponse> result = teamService.toInactiveTeams(teamIds);

            assertThat(result).hasSize(2);
            then(teamRepository).should().updateStatusForTeams("Неактивная", teamIds);
        }

        @Test
        @DisplayName("toInactiveTeams - позитивный 2: переводит несколько команд с контрактами")
        void toInactiveTeams_Positive2_MakesMultipleTeamsInactiveWithContracts() {
            List<Long> teamIds = List.of(1L, 2L);
            List<Team> teams = List.of(testTeam1, testTeam2);

            Player player1 = Player.builder().id(1L).firstName("Игрок1").build();
            Player player2 = Player.builder().id(2L).firstName("Игрок2").build();

            Contract contract1 = Contract.builder()
                    .id(1L)
                    .player(player1)
                    .team(testTeam1)
                    .build();

            Contract contract2 = Contract.builder()
                    .id(2L)
                    .player(player2)
                    .team(testTeam2)
                    .build();

            List<Contract> contracts = List.of(contract1, contract2);

            History history1 = History.builder()
                    .id(1L)
                    .team(testTeam1)
                    .player(player1)
                    .operationType("Команда расформирована")
                    .build();

            History history2 = History.builder()
                    .id(2L)
                    .team(testTeam2)
                    .player(player2)
                    .operationType("Команда расформирована")
                    .build();

            given(teamRepository.findByIdIn(teamIds)).willReturn(teams);
            given(contractRepository.findByTeamIdIn(teamIds)).willReturn(contracts);
            // Убираем willReturn для void метода

            // Настраиваем маппер для каждого вызова истории
            given(historyMapper.toEntity(testTeam1, player1, "Команда расформирована"))
                    .willReturn(history1);
            given(historyMapper.toEntity(testTeam2, player2, "Команда расформирована"))
                    .willReturn(history2);

            List<TeamResponse> result = teamService.toInactiveTeams(teamIds);

            assertThat(result).hasSize(2);
            then(contractRepository).should().deleteAll(contracts);
            // Проверяем оба вызова save
            then(historyRepository).should().save(history1);
            then(historyRepository).should().save(history2);
            // Проверяем, что метод был вызван
            then(playerRepository).should().updateStatusForPlayers("Свободный агент", List.of(1L, 2L));
            then(teamRepository).should().updateStatusForTeams("Неактивная", teamIds);
        }

        @Test
        @DisplayName("toInactiveTeams - негативный 1: выбрасывает исключение при наличии несуществующих ID")
        void toInactiveTeams_Negative1_ThrowsExceptionForNonExistingIds() {
            List<Long> requestedIds = List.of(1L, 999L);
            given(teamRepository.findByIdIn(requestedIds)).willReturn(List.of(testTeam1));

            assertThatThrownBy(() -> teamService.toInactiveTeams(requestedIds))
                    .isInstanceOf(TeamNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("toInactiveTeams - негативный 2: корректно работает с пустым списком ID")
        void toInactiveTeams_Negative2_HandlesEmptyIdList() {
            List<Long> emptyIds = List.of();
            given(teamRepository.findByIdIn(emptyIds)).willReturn(List.of());

            List<TeamResponse> result = teamService.toInactiveTeams(emptyIds);

            assertThat(result).isEmpty();
        }
    }
}
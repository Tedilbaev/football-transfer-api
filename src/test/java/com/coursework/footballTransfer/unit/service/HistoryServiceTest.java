package com.coursework.footballTransfer.unit.service;

import com.coursework.footballTransfer.dtos.responses.HistoryResponse;
import com.coursework.footballTransfer.dtos.responses.PlayerResponseShort;
import com.coursework.footballTransfer.dtos.responses.TeamResponseShort;
import com.coursework.footballTransfer.exceptions.HistoryNotFoundException;
import com.coursework.footballTransfer.exceptions.PlayerNotFoundException;
import com.coursework.footballTransfer.exceptions.TeamNotFoundException;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.repositories.TeamRepository;
import com.coursework.footballTransfer.services.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Unit тесты для {@link HistoryService}.
 * Каждый метод тестируется с 4 сценариями: 2 позитивных и 2 негативных.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Комплексные Unit тесты HistoryService")
class HistoryServiceTest {

    @Mock
    private HistoryRepository historyRepository;

    @Mock
    private HistoryMapper historyMapper;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private HistoryService historyService;

    private History testHistory1;
    private History testHistory2;
    private HistoryResponse historyResponse1;
    private HistoryResponse historyResponse2;
    private Team testTeam;
    private Player testPlayer;
    private PlayerResponseShort playerShort;
    private TeamResponseShort teamShort;

    @BeforeEach
    void setUp() {
        initializeTestData();
    }

    private void initializeTestData() {
        testTeam = Team.builder()
                .id(1L)
                .name("Реал Мадрид")
                .country("Испания")
                .city("Мадрид")
                .build();

        testPlayer = Player.builder()
                .id(1L)
                .firstName("Лев")
                .lastName("Яшин")
                .nationality("Россия")
                .position("Вратарь")
                .build();

        testHistory1 = History.builder()
                .id(1L)
                .player(testPlayer)
                .team(testTeam)
                .operationType("Куплен")
                .date(LocalDate.of(2024, 1, 15))
                .build();

        testHistory2 = History.builder()
                .id(2L)
                .player(testPlayer)
                .team(testTeam)
                .operationType("Ушел")
                .date(LocalDate.of(2024, 2, 20))
                .build();

        playerShort = PlayerResponseShort.builder()
                .id(1L)
                .firstName("Лев")
                .lastName("Яшин")
                .position("Вратарь")
                .build();

        teamShort = TeamResponseShort.builder()
                .id(1L)
                .name("Реал Мадрид")
                .country("Испания")
                .city("Мадрид")
                .build();

        historyResponse1 = HistoryResponse.builder()
                .id(1L)
                .player(playerShort)
                .team(teamShort)
                .operationType("Куплен")
                .date(LocalDate.of(2024, 1, 15))
                .build();

        historyResponse2 = HistoryResponse.builder()
                .id(2L)
                .player(playerShort)
                .team(teamShort)
                .operationType("Ушел")
                .date(LocalDate.of(2024, 2, 20))
                .build();
    }

    @Nested
    @DisplayName("Тестирование метода findAllHistories()")
    class FindAllHistoriesTests {

        @Test
        @DisplayName("findAllHistories - позитивный 1: возвращает список с одной записью")
        void findAllHistories_Positive1_ReturnsSingleHistoryList() {
            List<History> histories = List.of(testHistory1);
            given(historyRepository.findAllByOrderByDateDesc()).willReturn(histories);
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);

            List<HistoryResponse> result = historyService.findAllHistories();

            assertThat(result)
                    .isNotNull()
                    .hasSize(1)
                    .first()
                    .extracting(
                            HistoryResponse::getId,
                            HistoryResponse::getOperationType,
                            h -> h.getPlayer().getId(),
                            h -> h.getTeam().getId()
                    )
                    .containsExactly(1L, "Куплен", 1L, 1L);
        }

        @Test
        @DisplayName("findAllHistories - позитивный 2: возвращает список с несколькими записями, отсортированный по дате")
        void findAllHistories_Positive2_ReturnsMultipleHistoriesSortedByDate() {
            History history1 = History.builder()
                    .id(1L)
                    .player(testPlayer)
                    .team(testTeam)
                    .operationType("Старшая запись")
                    .date(LocalDate.of(2023, 12, 1))
                    .build();

            History history2 = History.builder()
                    .id(2L)
                    .player(testPlayer)
                    .team(testTeam)
                    .operationType("Младшая запись")
                    .date(LocalDate.of(2024, 1, 1))
                    .build();

            HistoryResponse response1 = HistoryResponse.builder()
                    .id(1L)
                    .player(playerShort)
                    .team(teamShort)
                    .operationType("Старшая запись")
                    .date(LocalDate.of(2023, 12, 1))
                    .build();

            HistoryResponse response2 = HistoryResponse.builder()
                    .id(2L)
                    .player(playerShort)
                    .team(teamShort)
                    .operationType("Младшая запись")
                    .date(LocalDate.of(2024, 1, 1))
                    .build();

            List<History> histories = List.of(history2, history1);
            given(historyRepository.findAllByOrderByDateDesc()).willReturn(histories);
            given(historyMapper.toResponse(history2)).willReturn(response2);
            given(historyMapper.toResponse(history1)).willReturn(response1);

            List<HistoryResponse> result = historyService.findAllHistories();

            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(HistoryResponse::getDate)
                    .containsExactly(
                            LocalDate.of(2024, 1, 1),
                            LocalDate.of(2023, 12, 1)
                    );
        }

        @Test
        @DisplayName("findAllHistories - негативный 1: возвращает пустой список при отсутствии записей")
        void findAllHistories_Negative1_ReturnsEmptyList() {
            given(historyRepository.findAllByOrderByDateDesc()).willReturn(List.of());

            List<HistoryResponse> result = historyService.findAllHistories();

            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }

        @Test
        @DisplayName("findAllHistories - негативный 2: проверяет корректность порядка сортировки по дате")
        void findAllHistories_Negative2_VerifiesDateSortingOrder() {
            History history1 = History.builder().id(1L).date(LocalDate.of(2023, 1, 1)).build();
            History history2 = History.builder().id(2L).date(LocalDate.of(2024, 1, 1)).build();
            History history3 = History.builder().id(3L).date(LocalDate.of(2023, 6, 1)).build();

            List<History> sortedList = List.of(history2, history3, history1);
            given(historyRepository.findAllByOrderByDateDesc()).willReturn(sortedList);
            given(historyMapper.toResponse(history2)).willReturn(HistoryResponse.builder().id(2L).build());
            given(historyMapper.toResponse(history3)).willReturn(HistoryResponse.builder().id(3L).build());
            given(historyMapper.toResponse(history1)).willReturn(HistoryResponse.builder().id(1L).build());

            List<HistoryResponse> result = historyService.findAllHistories();

            then(historyRepository).should().findAllByOrderByDateDesc();
            assertThat(result)
                    .hasSize(3)
                    .extracting(HistoryResponse::getId)
                    .containsExactly(2L, 3L, 1L);
        }
    }

    @Nested
    @DisplayName("Тестирование метода findHistory()")
    class FindHistoryTests {

        @Test
        @DisplayName("findHistory - позитивный 1: находит запись по существующему ID (минимальные поля)")
        void findHistory_Positive1_FindsHistoryByExistingIdMinimal() {
            History minimalHistory = History.builder()
                    .id(10L)
                    .operationType("Трансфер")
                    .date(LocalDate.now())
                    .build();

            HistoryResponse minimalResponse = HistoryResponse.builder()
                    .id(10L)
                    .operationType("Трансфер")
                    .date(LocalDate.now())
                    .build();

            given(historyRepository.findById(10L)).willReturn(Optional.of(minimalHistory));
            given(historyMapper.toResponse(minimalHistory)).willReturn(minimalResponse);

            HistoryResponse result = historyService.findHistory(10L);

            assertThat(result)
                    .extracting(HistoryResponse::getId, HistoryResponse::getOperationType)
                    .containsExactly(10L, "Трансфер");
        }

        @Test
        @DisplayName("findHistory - позитивный 2: находит запись по существующему ID (полные данные)")
        void findHistory_Positive2_FindsHistoryByExistingIdFullData() {
            given(historyRepository.findById(1L)).willReturn(Optional.of(testHistory1));
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);

            HistoryResponse result = historyService.findHistory(1L);

            assertThat(result)
                    .extracting(
                            HistoryResponse::getId,
                            HistoryResponse::getOperationType,
                            HistoryResponse::getDate,
                            h -> h.getPlayer().getFirstName(),
                            h -> h.getTeam().getName()
                    )
                    .containsExactly(1L, "Куплен", LocalDate.of(2024, 1, 15), "Лев", "Реал Мадрид");
        }

        @Test
        @DisplayName("findHistory - негативный 1: выбрасывает исключение при несуществующем ID")
        void findHistory_Negative1_ThrowsExceptionForNonExistingId() {
            Long nonExistingId = 999L;
            given(historyRepository.findById(nonExistingId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> historyService.findHistory(nonExistingId))
                    .isInstanceOf(HistoryNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findHistory - негативный 2: выбрасывает исключение при null ID")
        void findHistory_Negative2_ThrowsExceptionForNullId() {
            given(historyRepository.findById(null)).willReturn(Optional.empty());

            assertThatThrownBy(() -> historyService.findHistory(null))
                    .isInstanceOf(HistoryNotFoundException.class)
                    .hasMessageContaining("null");
        }
    }

    @Nested
    @DisplayName("Тестирование метода findHistoriesByIds()")
    class FindHistoriesByIdsTests {

        @Test
        @DisplayName("findHistoriesByIds - позитивный 1: находит записи по одному ID")
        void findHistoriesByIds_Positive1_FindsHistoriesBySingleId() {
            List<Long> ids = List.of(1L);
            List<History> histories = List.of(testHistory1);

            given(historyRepository.findByIdIn(ids)).willReturn(histories);
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);

            List<HistoryResponse> result = historyService.findHistoriesByIds(ids);

            assertThat(result)
                    .isNotNull()
                    .hasSize(1)
                    .first()
                    .extracting(HistoryResponse::getId)
                    .isEqualTo(1L);
        }

        @Test
        @DisplayName("findHistoriesByIds - позитивный 2: находит несколько записей по нескольким ID")
        void findHistoriesByIds_Positive2_FindsMultipleHistoriesByMultipleIds() {
            List<Long> ids = List.of(1L, 2L);
            List<History> histories = List.of(testHistory1, testHistory2);

            given(historyRepository.findByIdIn(ids)).willReturn(histories);
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);
            given(historyMapper.toResponse(testHistory2)).willReturn(historyResponse2);

            List<HistoryResponse> result = historyService.findHistoriesByIds(ids);

            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(HistoryResponse::getId)
                    .containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("findHistoriesByIds - негативный 1: выбрасывает исключение при наличии несуществующих ID")
        void findHistoriesByIds_Negative1_ThrowsExceptionForNonExistingIds() {
            List<Long> requestedIds = List.of(1L, 999L);
            given(historyRepository.findByIdIn(requestedIds)).willReturn(List.of(testHistory1));

            assertThatThrownBy(() -> historyService.findHistoriesByIds(requestedIds))
                    .isInstanceOf(HistoryNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findHistoriesByIds - негативный 2: корректно работает с пустым списком ID")
        void findHistoriesByIds_Negative2_HandlesEmptyIdList() {
            List<Long> emptyIds = List.of();
            given(historyRepository.findByIdIn(emptyIds)).willReturn(List.of());

            List<HistoryResponse> result = historyService.findHistoriesByIds(emptyIds);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Тестирование метода findHistoriesByTeam()")
    class FindHistoriesByTeamTests {

        @Test
        @DisplayName("findHistoriesByTeam - позитивный 1: находит записи по существующему ID команды")
        void findHistoriesByTeam_Positive1_FindsHistoriesByExistingTeamId() {
            Long teamId = 1L;
            List<History> histories = List.of(testHistory1);

            given(teamRepository.findById(teamId)).willReturn(Optional.of(testTeam));
            given(historyRepository.findByTeamIdOrderByDateDesc(teamId)).willReturn(histories);
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);

            List<HistoryResponse> result = historyService.findHistoriesByTeam(teamId);

            assertThat(result)
                    .isNotNull()
                    .hasSize(1)
                    .first()
                    .extracting(h -> h.getTeam().getId())
                    .isEqualTo(teamId);
        }

        @Test
        @DisplayName("findHistoriesByTeam - позитивный 2: возвращает отсортированный список по дате")
        void findHistoriesByTeam_Positive2_ReturnsSortedListByDate() {
            Long teamId = 1L;

            History history1 = History.builder()
                    .id(1L)
                    .team(testTeam)
                    .player(testPlayer)
                    .operationType("Операция 1")
                    .date(LocalDate.of(2023, 1, 1))
                    .build();

            History history2 = History.builder()
                    .id(2L)
                    .team(testTeam)
                    .player(testPlayer)
                    .operationType("Операция 2")
                    .date(LocalDate.of(2024, 1, 1))
                    .build();

            HistoryResponse response1 = HistoryResponse.builder()
                    .id(1L)
                    .player(playerShort)
                    .team(teamShort)
                    .operationType("Операция 1")
                    .date(LocalDate.of(2023, 1, 1))
                    .build();

            HistoryResponse response2 = HistoryResponse.builder()
                    .id(2L)
                    .player(playerShort)
                    .team(teamShort)
                    .operationType("Операция 2")
                    .date(LocalDate.of(2024, 1, 1))
                    .build();

            List<History> histories = List.of(history2, history1);

            given(teamRepository.findById(teamId)).willReturn(Optional.of(testTeam));
            given(historyRepository.findByTeamIdOrderByDateDesc(teamId)).willReturn(histories);
            given(historyMapper.toResponse(history2)).willReturn(response2);
            given(historyMapper.toResponse(history1)).willReturn(response1);

            List<HistoryResponse> result = historyService.findHistoriesByTeam(teamId);

            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(HistoryResponse::getDate)
                    .containsExactly(
                            LocalDate.of(2024, 1, 1),
                            LocalDate.of(2023, 1, 1)
                    );
        }

        @Test
        @DisplayName("findHistoriesByTeam - негативный 1: выбрасывает исключение при несуществующем ID команды")
        void findHistoriesByTeam_Negative1_ThrowsExceptionForNonExistingTeamId() {
            Long nonExistingTeamId = 999L;
            given(teamRepository.findById(nonExistingTeamId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> historyService.findHistoriesByTeam(nonExistingTeamId))
                    .isInstanceOf(TeamNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findHistoriesByTeam - негативный 2: возвращает пустой список при отсутствии записей для команды")
        void findHistoriesByTeam_Negative2_ReturnsEmptyListForTeamWithoutHistories() {
            Long teamId = 1L;
            given(teamRepository.findById(teamId)).willReturn(Optional.of(testTeam));
            given(historyRepository.findByTeamIdOrderByDateDesc(teamId)).willReturn(List.of());

            List<HistoryResponse> result = historyService.findHistoriesByTeam(teamId);

            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }
    }

    @Nested
    @DisplayName("Тестирование метода findHistoriesByPlayer()")
    class FindHistoriesByPlayerTests {

        @Test
        @DisplayName("findHistoriesByPlayer - позитивный 1: находит записи по существующему ID игрока")
        void findHistoriesByPlayer_Positive1_FindsHistoriesByExistingPlayerId() {
            Long playerId = 1L;
            List<History> histories = List.of(testHistory1);

            given(playerRepository.findById(playerId)).willReturn(Optional.of(testPlayer));
            given(historyRepository.findByPlayerIdOrderByDateDesc(playerId)).willReturn(histories);
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);

            List<HistoryResponse> result = historyService.findHistoriesByPlayer(playerId);

            assertThat(result)
                    .isNotNull()
                    .hasSize(1)
                    .first()
                    .extracting(h -> h.getPlayer().getId())
                    .isEqualTo(playerId);
        }

        @Test
        @DisplayName("findHistoriesByPlayer - позитивный 2: возвращает несколько записей для игрока")
        void findHistoriesByPlayer_Positive2_ReturnsMultipleHistoriesForPlayer() {
            Long playerId = 1L;
            List<History> histories = List.of(testHistory1, testHistory2);

            given(playerRepository.findById(playerId)).willReturn(Optional.of(testPlayer));
            given(historyRepository.findByPlayerIdOrderByDateDesc(playerId)).willReturn(histories);
            given(historyMapper.toResponse(testHistory1)).willReturn(historyResponse1);
            given(historyMapper.toResponse(testHistory2)).willReturn(historyResponse2);

            List<HistoryResponse> result = historyService.findHistoriesByPlayer(playerId);

            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(h -> h.getPlayer().getId())
                    .containsOnly(playerId);
        }

        @Test
        @DisplayName("findHistoriesByPlayer - негативный 1: выбрасывает исключение при несуществующем ID игрока")
        void findHistoriesByPlayer_Negative1_ThrowsExceptionForNonExistingPlayerId() {
            Long nonExistingPlayerId = 999L;
            given(playerRepository.findById(nonExistingPlayerId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> historyService.findHistoriesByPlayer(nonExistingPlayerId))
                    .isInstanceOf(PlayerNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findHistoriesByPlayer - негативный 2: возвращает пустой список при отсутствии записей для игрока")
        void findHistoriesByPlayer_Negative2_ReturnsEmptyListForPlayerWithoutHistories() {
            Long playerId = 1L;
            given(playerRepository.findById(playerId)).willReturn(Optional.of(testPlayer));
            given(historyRepository.findByPlayerIdOrderByDateDesc(playerId)).willReturn(List.of());

            List<HistoryResponse> result = historyService.findHistoriesByPlayer(playerId);

            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }
    }
}
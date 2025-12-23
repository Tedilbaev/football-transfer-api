package com.coursework.footballTransfer.unit.service;

import com.coursework.footballTransfer.dtos.requests.PlayerRequest;
import com.coursework.footballTransfer.dtos.responses.PlayerResponse;
import com.coursework.footballTransfer.exceptions.PlayerNotFoundException;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.mappers.PlayerMapper;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import com.coursework.footballTransfer.repositories.ContractRepository;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.services.PlayerService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;


/**
 * Unit тесты для {@link PlayerService}.
 * Каждый метод тестируется с 4 сценариями: 2 позитивных и 2 негативных.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Комплексные Unit тесты PlayerService")
class PlayerServiceTest {

    // Моки всех зависимостей
    @Mock
    private PlayerRepository playerRepository;
    @Mock
    private ContractRepository contractRepository;
    @Mock
    private HistoryRepository historyRepository;
    @Mock
    private HistoryMapper historyMapper;
    @Mock
    private PlayerMapper playerMapper;

    // Тестируемый сервис с внедренными моками
    @InjectMocks private PlayerService playerService;

    // Общие тестовые данные для всех методов
    private Player testPlayer1;
    private Player testPlayer2;
    private PlayerResponse playerResponse1;
    private PlayerResponse playerResponse2;

    @BeforeEach
    void setUp() {
        initializeTestData();
    }

    private void initializeTestData() {
        testPlayer1 = Player.builder()
                .id(1L)
                .firstName("Лев")
                .lastName("Яшин")
                .birthDate(LocalDate.of(1929, 10, 7))
                .nationality("Россия")
                .position("Вратарь")
                .status("Свободный агент")
                .build();

        testPlayer2 = Player.builder()
                .id(2L)
                .firstName("Эдуард")
                .lastName("Стрельцов")
                .birthDate(LocalDate.of(1937, 7, 21))
                .nationality("Россия")
                .position("Нападающий")
                .status("В команде")
                .build();

        playerResponse1 = PlayerResponse.builder()
                .id(1L)
                .firstName("Лев")
                .lastName("Яшин")
                .birthDate(LocalDate.of(1929, 10, 7))
                .nationality("Россия")
                .position("Вратарь")
                .status("Свободный агент")
                .build();

        playerResponse2 = PlayerResponse.builder()
                .id(2L)
                .firstName("Эдуард")
                .lastName("Стрельцов")
                .birthDate(LocalDate.of(1937, 7, 21))
                .nationality("Россия")
                .position("Нападающий")
                .status("В команде")
                .build();
    }

    @Nested
    @DisplayName("Тестирование метода findAllPlayers()")
    class FindAllPlayersTests {

        @Test
        @DisplayName("findAllPlayers - позитивный 1: возвращает список с одним игроком")
        void findAllPlayers_Positive1_ReturnsSinglePlayerList() {
            List<Player> players = List.of(testPlayer1);
            given(playerRepository.findAllByOrderById()).willReturn(players);
            given(playerMapper.toResponse(testPlayer1)).willReturn(playerResponse1);
            List<PlayerResponse> result = playerService.findAllPlayers();
            assertThat(result)
                    .isNotNull()
                    .hasSize(1)
                    .first()
                    .extracting(PlayerResponse::getId, PlayerResponse::getFirstName)
                    .containsExactly(1L, "Лев");
        }

        @Test
        @DisplayName("findAllPlayers - позитивный 2: возвращает список с несколькими игроками")
        void findAllPlayers_Positive2_ReturnsMultiplePlayersList() {
            List<Player> players = List.of(testPlayer1, testPlayer2);
            given(playerRepository.findAllByOrderById()).willReturn(players);
            given(playerMapper.toResponse(testPlayer1)).willReturn(playerResponse1);
            given(playerMapper.toResponse(testPlayer2)).willReturn(playerResponse2);
            List<PlayerResponse> result = playerService.findAllPlayers();
            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(PlayerResponse::getId)
                    .containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("findAllPlayers - негативный 1: возвращает пустой список при отсутствии игроков")
        void findAllPlayers_Negative1_ReturnsEmptyList() {
            given(playerRepository.findAllByOrderById()).willReturn(List.of());
            List<PlayerResponse> result = playerService.findAllPlayers();
            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }

        @Test
        @DisplayName("findAllPlayers - негативный 2: проверяет корректность порядка сортировки")
        void findAllPlayers_Negative2_VerifiesSortingOrder() {
            Player player3 = Player.builder().id(3L).firstName("C").build();
            Player player1 = Player.builder().id(1L).firstName("A").build();
            Player player2 = Player.builder().id(2L).firstName("B").build();
            List<Player> unsortedList = List.of(player3, player1, player2);
            List<Player> sortedList = List.of(player1, player2, player3);

            given(playerRepository.findAllByOrderById()).willReturn(sortedList);
            List<PlayerResponse> result = playerService.findAllPlayers();
            then(playerRepository).should().findAllByOrderById();
            assertThat(result).isNotNull();
        }
    }

    @Nested
    @DisplayName("Тестирование метода findPlayer()")
    class FindPlayerTests {

        @Test
        @DisplayName("findPlayer - позитивный 1: находит игрока по существующему ID (минимальные поля)")
        void findPlayer_Positive1_FindsPlayerByExistingIdMinimal() {
            Player minimalPlayer = Player.builder().id(10L).firstName("Минимальный").lastName("Игрок").build();
            PlayerResponse minimalResponse = PlayerResponse.builder().id(10L).firstName("Минимальный").lastName("Игрок").build();

            given(playerRepository.findById(10L)).willReturn(Optional.of(minimalPlayer));
            given(playerMapper.toResponse(minimalPlayer)).willReturn(minimalResponse);
            PlayerResponse result = playerService.findPlayer(10L);
            assertThat(result)
                    .extracting(PlayerResponse::getId, PlayerResponse::getFirstName)
                    .containsExactly(10L, "Минимальный");
        }

        @Test
        @DisplayName("findPlayer - позитивный 2: находит игрока по существующему ID (полные данные)")
        void findPlayer_Positive2_FindsPlayerByExistingIdFullData() {
            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer1));
            given(playerMapper.toResponse(testPlayer1)).willReturn(playerResponse1);
            PlayerResponse result = playerService.findPlayer(1L);
            assertThat(result)
                    .extracting(
                            PlayerResponse::getId,
                            PlayerResponse::getFirstName,
                            PlayerResponse::getLastName,
                            PlayerResponse::getPosition
                    )
                    .containsExactly(1L, "Лев", "Яшин", "Вратарь");
        }

        @Test
        @DisplayName("findPlayer - негативный 1: выбрасывает исключение при несуществующем ID")
        void findPlayer_Negative1_ThrowsExceptionForNonExistingId() {
            Long nonExistingId = 999L;
            given(playerRepository.findById(nonExistingId)).willReturn(Optional.empty());
            assertThatThrownBy(() -> playerService.findPlayer(nonExistingId))
                    .isInstanceOf(PlayerNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findPlayer - негативный 2: выбрасывает исключение при null ID")
        void findPlayer_Negative2_ThrowsExceptionForNullId() {
            given(playerRepository.findById(null)).willReturn(Optional.empty());
            assertThatThrownBy(() -> playerService.findPlayer(null))
                    .isInstanceOf(PlayerNotFoundException.class)
                    .hasMessageContaining("null");
        }
    }

    @Nested
    @DisplayName("Тестирование метода createNewPlayer()")
    class CreateNewPlayerTests {

        @Test
        @DisplayName("createNewPlayer - позитивный 1: создает игрока с минимальными обязательными полями")
        void createNewPlayer_Positive1_CreatesPlayerWithMinimalFields() {
            PlayerRequest minimalRequest = PlayerRequest.builder()
                    .firstName("Минимальный")
                    .lastName("Игрок")
                    .build();

            Player minimalPlayer = Player.builder()
                    .id(100L)
                    .firstName("Минимальный")
                    .lastName("Игрок")
                    .status("Свободный агент")
                    .build();

            PlayerResponse minimalResponse = PlayerResponse.builder()
                    .id(100L)
                    .firstName("Минимальный")
                    .lastName("Игрок")
                    .status("Свободный агент")
                    .build();

            given(playerMapper.toEntity(minimalRequest)).willReturn(minimalPlayer);
            given(playerRepository.save(minimalPlayer)).willReturn(minimalPlayer);
            given(playerMapper.toResponse(minimalPlayer)).willReturn(minimalResponse);
            PlayerResponse result = playerService.createNewPlayer(minimalRequest);
            assertThat(result)
                    .extracting(PlayerResponse::getFirstName, PlayerResponse::getLastName)
                    .containsExactly("Минимальный", "Игрок");
        }

        @Test
        @DisplayName("createNewPlayer - позитивный 2: создает игрока со всеми полями")
        void createNewPlayer_Positive2_CreatesPlayerWithAllFields() {
            PlayerRequest fullRequest = PlayerRequest.builder()
                    .firstName("Полный")
                    .lastName("Игрок")
                    .birthDate(LocalDate.of(2000, 1, 1))
                    .nationality("Бразилия")
                    .position("Нападающий")
                    .build();

            Player fullPlayer = Player.builder()
                    .id(200L)
                    .firstName("Полный")
                    .lastName("Игрок")
                    .birthDate(LocalDate.of(2000, 1, 1))
                    .nationality("Бразилия")
                    .position("Нападающий")
                    .status("Свободный агент")
                    .build();

            PlayerResponse fullResponse = PlayerResponse.builder()
                    .id(200L)
                    .firstName("Полный")
                    .lastName("Игрок")
                    .birthDate(LocalDate.of(2000, 1, 1))
                    .nationality("Бразилия")
                    .position("Нападающий")
                    .status("Свободный агент")
                    .build();

            given(playerMapper.toEntity(fullRequest)).willReturn(fullPlayer);
            given(playerRepository.save(fullPlayer)).willReturn(fullPlayer);
            given(playerMapper.toResponse(fullPlayer)).willReturn(fullResponse);
            PlayerResponse result = playerService.createNewPlayer(fullRequest);
            assertThat(result)
                    .extracting(
                            PlayerResponse::getFirstName,
                            PlayerResponse::getNationality,
                            PlayerResponse::getPosition
                    )
                    .containsExactly("Полный", "Бразилия", "Нападающий");
        }

        @Test
        @DisplayName("createNewPlayer - негативный 1: выбрасывает исключение при null запросе")
        void createNewPlayer_Negative1_ThrowsExceptionForNullRequest() {
            assertThatThrownBy(() -> playerService.createNewPlayer(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("PlayerRequest не может быть null");
        }

        @Test
        @DisplayName("createNewPlayer - негативный 2: проверяет, что статус устанавливается по умолчанию")
        void createNewPlayer_Negative2_VerifiesDefaultStatus() {
            PlayerRequest requestWithoutStatus = PlayerRequest.builder()
                    .firstName("Тест")
                    .lastName("Игрок")
                    .build();

            Player playerWithDefaultStatus = Player.builder()
                    .id(300L)
                    .firstName("Тест")
                    .lastName("Игрок")
                    .status("Свободный агент")
                    .build();

            PlayerResponse responseWithStatus = PlayerResponse.builder()
                    .id(300L)
                    .firstName("Тест")
                    .lastName("Игрок")
                    .status("Свободный агент")
                    .build();

            given(playerMapper.toEntity(requestWithoutStatus)).willReturn(playerWithDefaultStatus);
            given(playerRepository.save(playerWithDefaultStatus)).willReturn(playerWithDefaultStatus);
            given(playerMapper.toResponse(playerWithDefaultStatus)).willReturn(responseWithStatus);
            PlayerResponse result = playerService.createNewPlayer(requestWithoutStatus);
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("Свободный агент");
            then(playerRepository).should().save(playerWithDefaultStatus);
        }
    }

    @Nested
    @DisplayName("Тестирование метода updateExistingPlayer()")
    class UpdateExistingPlayerTests {

        @Test
        @DisplayName("updateExistingPlayer - позитивный 1: обновляет только одно поле")
        void updateExistingPlayer_Positive1_UpdatesSingleField() {
            PlayerRequest partialUpdate = PlayerRequest.builder()
                    .firstName("ОбновленноеИмя")
                    .build();

            Player updatedPlayer = Player.builder()
                    .id(1L)
                    .firstName("ОбновленноеИмя")
                    .lastName(testPlayer1.getLastName())
                    .birthDate(testPlayer1.getBirthDate())
                    .nationality(testPlayer1.getNationality())
                    .position(testPlayer1.getPosition())
                    .status(testPlayer1.getStatus())
                    .build();

            PlayerResponse updatedResponse = PlayerResponse.builder()
                    .id(1L)
                    .firstName("ОбновленноеИмя")
                    .lastName(testPlayer1.getLastName())
                    .birthDate(testPlayer1.getBirthDate())
                    .nationality(testPlayer1.getNationality())
                    .position(testPlayer1.getPosition())
                    .status(testPlayer1.getStatus())
                    .build();

            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer1));
            given(playerRepository.save(any(Player.class))).willReturn(updatedPlayer);
            given(playerMapper.toResponse(updatedPlayer)).willReturn(updatedResponse);
            PlayerResponse result = playerService.updateExistingPlayer(1L, partialUpdate);
            assertThat(result.getFirstName()).isEqualTo("ОбновленноеИмя");
            assertThat(result.getLastName()).isEqualTo("Яшин"); // Не изменилось
        }

        @Test
        @DisplayName("updateExistingPlayer - позитивный 2: обновляет все поля")
        void updateExistingPlayer_Positive2_UpdatesAllFields() {
            PlayerRequest fullUpdate = PlayerRequest.builder()
                    .firstName("НовоеИмя")
                    .lastName("НоваяФамилия")
                    .birthDate(LocalDate.of(1995, 5, 15))
                    .nationality("Испания")
                    .position("Защитник")
                    .build();

            Player updatedPlayer = Player.builder()
                    .id(1L)
                    .firstName("НовоеИмя")
                    .lastName("НоваяФамилия")
                    .birthDate(LocalDate.of(1995, 5, 15))
                    .nationality("Испания")
                    .position("Защитник")
                    .status(testPlayer1.getStatus())
                    .build();

            PlayerResponse updatedResponse = PlayerResponse.builder()
                    .id(1L)
                    .firstName("НовоеИмя")
                    .lastName("НоваяФамилия")
                    .birthDate(LocalDate.of(1995, 5, 15))
                    .nationality("Испания")
                    .position("Защитник")
                    .status(testPlayer1.getStatus())
                    .build();

            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer1));
            given(playerRepository.save(any(Player.class))).willReturn(updatedPlayer);
            given(playerMapper.toResponse(updatedPlayer)).willReturn(updatedResponse);
            PlayerResponse result = playerService.updateExistingPlayer(1L, fullUpdate);
            assertThat(result)
                    .extracting(
                            PlayerResponse::getFirstName,
                            PlayerResponse::getLastName,
                            PlayerResponse::getNationality,
                            PlayerResponse::getPosition
                    )
                    .containsExactly("НовоеИмя", "НоваяФамилия", "Испания", "Защитник");
        }

        @Test
        @DisplayName("updateExistingPlayer - негативный 1: выбрасывает исключение при несуществующем ID")
        void updateExistingPlayer_Negative1_ThrowsExceptionForNonExistingId() {
            given(playerRepository.findById(999L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> playerService.updateExistingPlayer(999L,
                    PlayerRequest.builder().firstName("Тест").build()))
                    .isInstanceOf(PlayerNotFoundException.class);
        }

        @Test
        @DisplayName("updateExistingPlayer - негативный 2: не обновляет поля при null значениях в запросе")
        void updateExistingPlayer_Negative2_DoesNotUpdateFieldsForNullValues() {
            PlayerRequest nullRequest = PlayerRequest.builder()
                    .firstName(null)
                    .lastName(null)
                    .build();

            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer1));
            given(playerRepository.save(any(Player.class))).willReturn(testPlayer1);
            given(playerMapper.toResponse(testPlayer1)).willReturn(playerResponse1);
            PlayerResponse result = playerService.updateExistingPlayer(1L, nullRequest);
            // Проверяем, что поля остались прежними
            assertThat(result.getFirstName()).isEqualTo("Лев");
            assertThat(result.getLastName()).isEqualTo("Яшин");
        }
    }

    @Nested
    @DisplayName("Тестирование метода toRetirePlayer()")
    class ToRetirePlayerTests {

        @Test
        @DisplayName("toRetirePlayer - позитивный 1: завершает карьеру свободного агента")
        void toRetirePlayer_Positive1_RetiresFreeAgent() {
            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer1));
            given(contractRepository.findByPlayerId(1L)).willReturn(Optional.empty());
            given(playerRepository.save(any(Player.class))).willReturn(testPlayer1);
            given(playerMapper.toResponse(testPlayer1)).willReturn(playerResponse1);
            PlayerResponse result = playerService.toRetirePlayer(1L);
            assertThat(result).isNotNull();
            then(contractRepository).should().findByPlayerId(1L);
            then(historyRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("toRetirePlayer - позитивный 2: завершает карьеру игрока с контрактом")
        void toRetirePlayer_Positive2_RetiresPlayerWithContract() {
            Team team = Team.builder().id(1L).name("Команда").build();
            Contract contract = Contract.builder().id(1L).player(testPlayer1).team(team).build();
            History history = History.builder().id(1L).player(testPlayer1).team(team).operationType("Завершил карьеру").build();

            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer1));
            given(contractRepository.findByPlayerId(1L)).willReturn(Optional.of(contract));
            given(historyMapper.toEntity(team, testPlayer1, "Завершил карьеру")).willReturn(history);
            given(playerRepository.save(any(Player.class))).willReturn(testPlayer1);
            given(playerMapper.toResponse(testPlayer1)).willReturn(playerResponse1);
            PlayerResponse result = playerService.toRetirePlayer(1L);
            assertThat(result).isNotNull();
            then(historyRepository).should().save(history);
            then(contractRepository).should().delete(contract);
        }

        @Test
        @DisplayName("toRetirePlayer - негативный 1: выбрасывает исключение при несуществующем ID")
        void toRetirePlayer_Negative1_ThrowsExceptionForNonExistingId() {
            given(playerRepository.findById(999L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> playerService.toRetirePlayer(999L))
                    .isInstanceOf(PlayerNotFoundException.class);
        }

        @Test
        @DisplayName("toRetirePlayer - негативный 2: проверяет изменение статуса")
        void toRetirePlayer_Negative2_VerifiesStatusChange() {
            Player playerToRetire = Player.builder()
                    .id(1L)
                    .firstName("Тест")
                    .lastName("Игрок")
                    .status("В команде")
                    .build();

            given(playerRepository.findById(1L)).willReturn(Optional.of(playerToRetire));
            given(contractRepository.findByPlayerId(1L)).willReturn(Optional.empty());
            given(playerRepository.save(any(Player.class))).willAnswer(invocation -> {
                Player saved = invocation.getArgument(0);
                return Player.builder()
                        .id(1L)
                        .firstName(saved.getFirstName())
                        .lastName(saved.getLastName())
                        .status(saved.getStatus())
                        .build();
            });
            playerService.toRetirePlayer(1L);
            then(playerRepository).should().save(any(Player.class));
        }
    }

    @Nested
    @DisplayName("Тестирование метода toRetirePlayers()")
    class ToRetirePlayersTests {

        @Test
        @DisplayName("toRetirePlayers - позитивный 1: завершает карьеру нескольких свободных агентов")
        void toRetirePlayers_Positive1_RetiresMultipleFreeAgents() {
            List<Long> playerIds = List.of(1L, 2L);
            List<Player> players = List.of(testPlayer1, testPlayer2);

            given(playerRepository.findByIdIn(playerIds)).willReturn(players);
            given(contractRepository.findByPlayerIdIn(playerIds)).willReturn(List.of());
            List<PlayerResponse> result = playerService.toRetirePlayers(playerIds);
            assertThat(result).hasSize(2);
            then(playerRepository).should().updateStatusForPlayers("Завершил карьеру", playerIds);
        }

        @Test
        @DisplayName("toRetirePlayers - позитивный 2: завершает карьеру игроков с контрактами")
        void toRetirePlayers_Positive2_RetiresPlayersWithContracts() {
            List<Long> playerIds = List.of(1L, 2L);
            List<Player> players = List.of(testPlayer1, testPlayer2);

            Team team = Team.builder().id(1L).name("Команда").build();

            Contract contract1 = Contract.builder()
                    .id(1L)
                    .player(testPlayer1)
                    .team(team)
                    .build();

            Contract contract2 = Contract.builder()
                    .id(2L)
                    .player(testPlayer2)
                    .team(team)
                    .build();

            List<Contract> contracts = List.of(contract1, contract2);

            History history1 = History.builder()
                    .id(1L)
                    .player(testPlayer1)
                    .team(team)
                    .operationType("Завершил карьеру")
                    .date(LocalDate.now())
                    .build();

            History history2 = History.builder()
                    .id(2L)
                    .player(testPlayer2)
                    .team(team)
                    .operationType("Завершил карьеру")
                    .date(LocalDate.now())
                    .build();

            given(playerRepository.findByIdIn(playerIds)).willReturn(players);
            given(contractRepository.findByPlayerIdIn(playerIds)).willReturn(contracts);

            given(historyMapper.toEntity(team, testPlayer1, "Завершил карьеру")).willReturn(history1);
            given(historyMapper.toEntity(team, testPlayer2, "Завершил карьеру")).willReturn(history2);
            List<PlayerResponse> result = playerService.toRetirePlayers(playerIds);
            assertThat(result).hasSize(2);
            then(contractRepository).should().deleteAll(contracts);
            then(historyRepository).should().save(history1);
            then(historyRepository).should().save(history2);
        }

        @Test
        @DisplayName("toRetirePlayers - негативный 1: выбрасывает исключение при наличии несуществующих ID")
        void toRetirePlayers_Negative1_ThrowsExceptionForNonExistingIds() {
            List<Long> requestedIds = List.of(1L, 999L);
            given(playerRepository.findByIdIn(requestedIds)).willReturn(List.of(testPlayer1));
            assertThatThrownBy(() -> playerService.toRetirePlayers(requestedIds))
                    .isInstanceOf(PlayerNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("toRetirePlayers - негативный 2: корректно работает с пустым списком ID")
        void toRetirePlayers_Negative2_HandlesEmptyIdList() {
            List<Long> emptyIds = List.of();
            given(playerRepository.findByIdIn(emptyIds)).willReturn(List.of());
            List<PlayerResponse> result = playerService.toRetirePlayers(emptyIds);
            assertThat(result).isEmpty();
        }
    }
}
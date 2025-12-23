package com.coursework.footballTransfer.unit.service;

import com.coursework.footballTransfer.dtos.requests.ContractRequest;
import com.coursework.footballTransfer.dtos.responses.ContractResponse;
import com.coursework.footballTransfer.dtos.responses.PlayerResponseShort;
import com.coursework.footballTransfer.dtos.responses.TeamResponseShort;
import com.coursework.footballTransfer.exceptions.*;
import com.coursework.footballTransfer.mappers.ContractMapper;
import com.coursework.footballTransfer.mappers.HistoryMapper;
import com.coursework.footballTransfer.models.Contract;
import com.coursework.footballTransfer.models.History;
import com.coursework.footballTransfer.models.Player;
import com.coursework.footballTransfer.models.Team;
import com.coursework.footballTransfer.repositories.ContractRepository;
import com.coursework.footballTransfer.repositories.HistoryRepository;
import com.coursework.footballTransfer.repositories.PlayerRepository;
import com.coursework.footballTransfer.repositories.TeamRepository;
import com.coursework.footballTransfer.services.ContractService;
import com.coursework.footballTransfer.services.TeamService;
import com.coursework.footballTransfer.validators.DateValidator;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * Unit тесты для {@link ContractService}.
 * Каждый метод тестируется с 4 сценариями: 2 позитивных и 2 негативных.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Комплексные Unit тесты ContractService")
class ContractServiceTest {

    @Mock
    private ContractRepository contractRepository;

    @Mock
    private ContractMapper contractMapper;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private HistoryRepository historyRepository;

    @Mock
    private HistoryMapper historyMapper;

    @Mock
    private DateValidator dateValidator;

    @InjectMocks
    private ContractService contractService;

    private Contract testContract1;
    private Contract testContract2;
    private ContractResponse contractResponse1;
    private ContractResponse contractResponse2;
    private Player testPlayer;
    private Team testTeam;
    private Team otherTeam;
    private PlayerResponseShort playerShort;
    private TeamResponseShort teamShort;

    @BeforeEach
    void setUp() {
        initializeTestData();
    }

    private void initializeTestData() {
        testPlayer = Player.builder()
                .id(1L)
                .firstName("Лев")
                .lastName("Яшин")
                .position("Вратарь")
                .status("В команде")
                .build();

        testTeam = Team.builder()
                .id(1L)
                .name("Реал Мадрид")
                .country("Испания")
                .city("Мадрид")
                .budget(new BigDecimal("1000000"))
                .status("Активная")
                .build();

        otherTeam = Team.builder()
                .id(2L)
                .name("Барселона")
                .country("Испания")
                .city("Барселона")
                .budget(new BigDecimal("1500000"))
                .status("Активная")
                .build();

        testContract1 = Contract.builder()
                .id(1L)
                .player(testPlayer)
                .team(testTeam)
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2025, 12, 31))
                .salary(new BigDecimal("100000"))
                .buyoutPrice(new BigDecimal("500000"))
                .numberJersey(1)
                .build();

        testContract2 = Contract.builder()
                .id(2L)
                .player(testPlayer)
                .team(testTeam)
                .startDate(LocalDate.of(2023, 1, 1))
                .endDate(LocalDate.of(2024, 12, 31))
                .salary(new BigDecimal("80000"))
                .buyoutPrice(new BigDecimal("400000"))
                .numberJersey(10)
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

        contractResponse1 = new ContractResponse();
        contractResponse1.setId(1L);
        contractResponse1.setPlayer(playerShort);
        contractResponse1.setTeam(teamShort);
        contractResponse1.setStartDate(LocalDate.of(2024, 1, 1));
        contractResponse1.setEndDate(LocalDate.of(2025, 12, 31));
        contractResponse1.setSalary(new BigDecimal("100000"));
        contractResponse1.setBuyoutPrice(new BigDecimal("500000"));
        contractResponse1.setNumberJersey(1);

        contractResponse2 = new ContractResponse();
        contractResponse2.setId(2L);
        contractResponse2.setPlayer(playerShort);
        contractResponse2.setTeam(teamShort);
        contractResponse2.setStartDate(LocalDate.of(2023, 1, 1));
        contractResponse2.setEndDate(LocalDate.of(2024, 12, 31));
        contractResponse2.setSalary(new BigDecimal("80000"));
        contractResponse2.setBuyoutPrice(new BigDecimal("400000"));
        contractResponse2.setNumberJersey(10);
    }

    @Nested
    @DisplayName("Тестирование метода findAllContracts()")
    class FindAllContractsTests {

        @Test
        @DisplayName("findAllContracts - позитивный 1: возвращает список контрактов")
        void findAllContracts_Positive1_ReturnsContractList() {
            List<Contract> contracts = List.of(testContract1, testContract2);
            given(contractRepository.findAllByOrderByStartDateDesc()).willReturn(contracts);
            given(contractMapper.toResponse(testContract1)).willReturn(contractResponse1);
            given(contractMapper.toResponse(testContract2)).willReturn(contractResponse2);

            List<ContractResponse> result = contractService.findAllContracts();

            assertThat(result)
                    .isNotNull()
                    .hasSize(2)
                    .extracting(ContractResponse::getId)
                    .containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("findAllContracts - позитивный 2: возвращает отсортированный список по дате начала")
        void findAllContracts_Positive2_ReturnsSortedList() {
            List<Contract> contracts = List.of(testContract1, testContract2);
            given(contractRepository.findAllByOrderByStartDateDesc()).willReturn(contracts);
            given(contractMapper.toResponse(testContract1)).willReturn(contractResponse1);
            given(contractMapper.toResponse(testContract2)).willReturn(contractResponse2);

            List<ContractResponse> result = contractService.findAllContracts();

            assertThat(result)
                    .extracting(ContractResponse::getStartDate)
                    .containsExactly(
                            LocalDate.of(2024, 1, 1),
                            LocalDate.of(2023, 1, 1)
                    );
        }

        @Test
        @DisplayName("findAllContracts - негативный 1: возвращает пустой список")
        void findAllContracts_Negative1_ReturnsEmptyList() {
            given(contractRepository.findAllByOrderByStartDateDesc()).willReturn(List.of());

            List<ContractResponse> result = contractService.findAllContracts();

            assertThat(result)
                    .isNotNull()
                    .isEmpty();
        }

        @Test
        @DisplayName("findAllContracts - негативный 2: проверяет вызов репозитория с правильным методом")
        void findAllContracts_Negative2_VerifiesRepositoryCall() {
            given(contractRepository.findAllByOrderByStartDateDesc()).willReturn(List.of(testContract1));
            given(contractMapper.toResponse(testContract1)).willReturn(contractResponse1);

            contractService.findAllContracts();

            verify(contractRepository).findAllByOrderByStartDateDesc();
        }
    }

    @Nested
    @DisplayName("Тестирование метода findContract()")
    class FindContractTests {

        @Test
        @DisplayName("findContract - позитивный 1: находит существующий контракт")
        void findContract_Positive1_FindsExistingContract() {
            given(contractRepository.findById(1L)).willReturn(Optional.of(testContract1));
            given(contractMapper.toResponse(testContract1)).willReturn(contractResponse1);

            ContractResponse result = contractService.findContract(1L);

            assertThat(result)
                    .extracting(
                            ContractResponse::getId,
                            ContractResponse::getNumberJersey
                    )
                    .containsExactly(1L, 1);
        }

        @Test
        @DisplayName("findContract - позитивный 2: возвращает контракт с вложенными объектами")
        void findContract_Positive2_ReturnsContractWithNestedObjects() {
            given(contractRepository.findById(1L)).willReturn(Optional.of(testContract1));
            given(contractMapper.toResponse(testContract1)).willReturn(contractResponse1);

            ContractResponse result = contractService.findContract(1L);

            assertThat(result.getPlayer())
                    .extracting(
                            PlayerResponseShort::getId,
                            PlayerResponseShort::getFirstName
                    )
                    .containsExactly(1L, "Лев");
        }

        @Test
        @DisplayName("findContract - негативный 1: выбрасывает исключение для несуществующего контракта")
        void findContract_Negative1_ThrowsExceptionForNonExistingContract() {
            given(contractRepository.findById(999L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> contractService.findContract(999L))
                    .isInstanceOf(ContractNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        @DisplayName("findContract - негативный 2: выбрасывает исключение для null ID")
        void findContract_Negative2_ThrowsExceptionForNullId() {
            given(contractRepository.findById(null)).willReturn(Optional.empty());

            assertThatThrownBy(() -> contractService.findContract(null))
                    .isInstanceOf(ContractNotFoundException.class)
                    .hasMessageContaining("null");
        }
    }

    @Nested
    @DisplayName("Тестирование метода updateExistingContract()")
    class UpdateExistingContractTests {

        private ContractRequest updateRequest;
        private Contract existingContract;

        @BeforeEach
        void setUpUpdateTests() {
            existingContract = Contract.builder()
                    .id(1L)
                    .player(testPlayer)
                    .team(testTeam)
                    .startDate(LocalDate.of(2024, 1, 1))
                    .endDate(LocalDate.of(2025, 12, 31))
                    .salary(new BigDecimal("100000"))
                    .buyoutPrice(new BigDecimal("500000"))
                    .numberJersey(10)
                    .build();

            updateRequest = ContractRequest.builder()
                    .salary(new BigDecimal("150000"))
                    .numberJersey(7)
                    .build();
        }

        @Test
        @DisplayName("updateExistingContract - позитивный 1: обновляет salary и номер футболки")
        void updateExistingContract_Positive1_UpdatesSalaryAndJersey() {
            given(contractRepository.findById(1L)).willReturn(Optional.of(existingContract));
            given(contractRepository.existsByTeamIdAndNumberJerseyAndIdNot(eq(1L), eq(7), eq(1L)))
                    .willReturn(false);
            given(contractRepository.save(existingContract)).willReturn(existingContract);
            given(contractMapper.toResponse(existingContract)).willReturn(contractResponse1);

            ContractResponse result = contractService.updateExistingContract(1L, updateRequest);

            assertThat(result).isNotNull();
            verify(dateValidator).validateContractDates(
                    existingContract.getStartDate(),
                    existingContract.getEndDate()
            );
        }

        @Test
        @DisplayName("updateExistingContract - позитивный 2: обновляет только salary без изменения номера")
        void updateExistingContract_Positive2_UpdatesOnlySalary() {
            ContractRequest partialRequest = ContractRequest.builder()
                    .salary(new BigDecimal("120000"))
                    .numberJersey(10) // Тот же номер
                    .build();

            given(contractRepository.findById(1L)).willReturn(Optional.of(existingContract));
            given(contractRepository.save(existingContract)).willReturn(existingContract);
            given(contractMapper.toResponse(existingContract)).willReturn(contractResponse1);

            ContractResponse result = contractService.updateExistingContract(1L, partialRequest);

            assertThat(result).isNotNull();
            // existsByTeamIdAndNumberJerseyAndIdNot не должен вызываться
        }

        @Test
        @DisplayName("updateExistingContract - негативный 1: выбрасывает исключение при занятом номере футболки")
        void updateExistingContract_Negative1_ThrowsExceptionForTakenJerseyNumber() {
            given(contractRepository.findById(1L)).willReturn(Optional.of(existingContract));
            given(contractRepository.existsByTeamIdAndNumberJerseyAndIdNot(eq(1L), eq(7), eq(1L)))
                    .willReturn(true);

            assertThatThrownBy(() -> contractService.updateExistingContract(1L, updateRequest))
                    .isInstanceOf(JerseyNumberAlreadyTakenException.class);
        }

        @Test
        @DisplayName("updateExistingContract - негативный 2: выбрасывает исключение при невалидных датах")
        void updateExistingContract_Negative2_ThrowsExceptionForInvalidDates() {
            ContractRequest dateRequest = ContractRequest.builder()
                    .startDate(LocalDate.of(2025, 1, 1))
                    .endDate(LocalDate.of(2024, 1, 1))
                    .build();

            given(contractRepository.findById(1L)).willReturn(Optional.of(existingContract));

            doThrow(new ContractDateValidationException("Invalid dates"))
                    .when(dateValidator).validateContractDates(any(), any());

            assertThatThrownBy(() -> contractService.updateExistingContract(1L, dateRequest))
                    .isInstanceOf(ContractDateValidationException.class);
        }
    }

    @Nested
    @DisplayName("Тестирование метода deleteExistingContract()")
    class DeleteExistingContractTests {

        @Test
        @DisplayName("deleteExistingContract - позитивный 1: успешно удаляет контракт")
        void deleteExistingContract_Positive1_SuccessfullyDeletesContract() {
            given(contractRepository.findById(1L)).willReturn(Optional.of(testContract1));
            given(historyMapper.toEntity(testTeam, testPlayer, "Ушел")).willReturn(new History());

            Long result = contractService.deleteExistingContract(1L);

            assertThat(result).isEqualTo(1L);
            assertThat(testPlayer.getStatus()).isEqualTo("Свободный агент");
            verify(playerRepository).save(testPlayer);
            verify(historyRepository).save(any(History.class));
            verify(contractRepository).delete(testContract1);
        }

        @Test
        @DisplayName("deleteExistingContract - позитивный 2: возвращает ID удаленного контракта")
        void deleteExistingContract_Positive2_ReturnsDeletedContractId() {
            given(contractRepository.findById(2L)).willReturn(Optional.of(testContract2));
            given(historyMapper.toEntity(any(), any(), any())).willReturn(new History());

            Long result = contractService.deleteExistingContract(2L);

            assertThat(result).isEqualTo(2L);
        }

        @Test
        @DisplayName("deleteExistingContract - негативный 1: выбрасывает исключение при несуществующем контракте")
        void deleteExistingContract_Negative1_ThrowsExceptionForNonExistingContract() {
            given(contractRepository.findById(999L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> contractService.deleteExistingContract(999L))
                    .isInstanceOf(ContractNotFoundException.class);
        }

        @Test
        @DisplayName("deleteExistingContract - негативный 2: проверяет создание записи в истории")
        void deleteExistingContract_Negative2_VerifiesHistoryCreation() {
            given(contractRepository.findById(1L)).willReturn(Optional.of(testContract1));
            given(historyMapper.toEntity(testTeam, testPlayer, "Ушел")).willReturn(new History());

            contractService.deleteExistingContract(1L);

            verify(historyRepository).save(any(History.class));
        }
    }

    @Nested
    @DisplayName("Тестирование метода deleteExistingContracts()")
    class DeleteExistingContractsTests {

        @Test
        @DisplayName("deleteExistingContracts - позитивный 1: удаляет несколько контрактов")
        void deleteExistingContracts_Positive1_DeletesMultipleContracts() {
            Contract contract2 = Contract.builder()
                    .id(2L)
                    .player(Player.builder().id(2L).build())
                    .team(testTeam)
                    .build();

            List<Long> ids = List.of(1L, 2L);
            List<Contract> contracts = List.of(testContract1, contract2);

            given(contractRepository.findByIdIn(ids)).willReturn(contracts);
            given(historyMapper.toEntity(any(), any(), any())).willReturn(new History());

            List<Long> result = contractService.deleteExistingContracts(ids);

            assertThat(result)
                    .hasSize(2)
                    .containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("deleteExistingContracts - позитивный 2: корректно обрабатывает один контракт")
        void deleteExistingContracts_Positive2_HandlesSingleContract() {
            List<Long> ids = List.of(1L);
            List<Contract> contracts = List.of(testContract1);

            given(contractRepository.findByIdIn(ids)).willReturn(contracts);
            given(historyMapper.toEntity(any(), any(), any())).willReturn(new History());

            List<Long> result = contractService.deleteExistingContracts(ids);

            assertThat(result)
                    .hasSize(1)
                    .containsExactly(1L);
        }

        @Test
        @DisplayName("deleteExistingContracts - негативный 1: выбрасывает исключение при несуществующих контрактах")
        void deleteExistingContracts_Negative1_ThrowsExceptionForNonExistingContracts() {
            List<Long> requestedIds = List.of(1L, 999L);

            given(contractRepository.findByIdIn(requestedIds)).willReturn(List.of(testContract1));

            assertThatThrownBy(() -> contractService.deleteExistingContracts(requestedIds))
                    .isInstanceOf(ContractNotFoundException.class);
        }

        @Test
        @DisplayName("deleteExistingContracts - негативный 2: корректно обрабатывает пустой список")
        void deleteExistingContracts_Negative2_HandlesEmptyList() {
            List<Long> emptyIds = List.of();
            given(contractRepository.findByIdIn(emptyIds)).willReturn(List.of());

            List<Long> result = contractService.deleteExistingContracts(emptyIds);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Тестирование метода createNewContract()")
    class CreateNewContractTests {

        private ContractRequest contractRequest;
        private Contract existingContract;

        @BeforeEach
        void setUpCreateTests() {
            contractRequest = ContractRequest.builder()
                    .startDate(LocalDate.of(2024, 6, 1))
                    .endDate(LocalDate.of(2026, 6, 1))
                    .salary(new BigDecimal("120000"))
                    .buyoutPrice(new BigDecimal("600000"))
                    .numberJersey(7)
                    .build();

            existingContract = Contract.builder()
                    .id(1L)
                    .player(testPlayer)
                    .team(testTeam)
                    .buyoutPrice(new BigDecimal("500000"))
                    .build();
        }

        @Test
        @DisplayName("createNewContract - позитивный 1: создает контракт для свободного агента")
        void createNewContract_Positive1_CreatesContractForFreeAgent() {
            testPlayer.setStatus("Свободный агент");

            Contract newContract = Contract.builder().id(3L).build();

            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer));
            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam));
            given(contractRepository.findByPlayerId(1L)).willReturn(Optional.empty());
            given(contractRepository.countByTeamId(1L)).willReturn(10L);
            given(contractRepository.existsByTeamIdAndNumberJersey(1L, 7)).willReturn(false);
            given(contractMapper.toEntity(contractRequest, testTeam, testPlayer)).willReturn(newContract);
            given(contractRepository.save(newContract)).willReturn(newContract);
            given(contractMapper.toResponse(newContract)).willReturn(new ContractResponse());
            given(historyMapper.toEntity(testTeam, testPlayer, "Подписан")).willReturn(new History());

            ContractResponse result = contractService.createNewContract(1L, 1L, contractRequest);

            assertThat(result).isNotNull();
            assertThat(testPlayer.getStatus()).isEqualTo("В команде");
        }

        @Test
        @DisplayName("createNewContract - позитивный 2: выполняет трансфер игрока между командами")
        void createNewContract_Positive2_TransfersPlayerBetweenTeams() {
            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer));
            given(teamRepository.findById(2L)).willReturn(Optional.of(otherTeam));
            given(contractRepository.findByPlayerId(1L)).willReturn(Optional.of(existingContract));
            given(contractRepository.countByTeamId(2L)).willReturn(10L);
            given(contractRepository.existsByTeamIdAndNumberJersey(2L, 7)).willReturn(false);
            given(historyMapper.toEntity(any(), any(), any())).willReturn(new History());
            given(contractRepository.save(existingContract)).willReturn(existingContract);
            given(contractMapper.toResponse(existingContract)).willReturn(new ContractResponse());

            ContractResponse result = contractService.createNewContract(1L, 2L, contractRequest);

            assertThat(result).isNotNull();
            assertThat(testPlayer.getStatus()).isEqualTo("В команде");
            verify(teamRepository, times(2)).save(any(Team.class));
        }

        @Test
        @DisplayName("createNewContract - негативный 1: выбрасывает исключение при null request")
        void createNewContract_Negative1_ThrowsExceptionForNullRequest() {
            assertThatThrownBy(() -> contractService.createNewContract(1L, 1L, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("ContractRequest не может быть null");
        }

        @Test
        @DisplayName("createNewContract - негативный 2: выбрасывает исключение при превышении лимита игроков")
        void createNewContract_Negative2_ThrowsExceptionForPlayerLimit() {
            testPlayer.setStatus("Свободный агент");

            given(playerRepository.findById(1L)).willReturn(Optional.of(testPlayer));
            given(teamRepository.findById(1L)).willReturn(Optional.of(testTeam));
            given(contractRepository.countByTeamId(1L)).willReturn(22L);

            assertThatThrownBy(() -> contractService.createNewContract(1L, 1L, contractRequest))
                    .isInstanceOf(LimitPlayersInTeamException.class);
        }
    }
}

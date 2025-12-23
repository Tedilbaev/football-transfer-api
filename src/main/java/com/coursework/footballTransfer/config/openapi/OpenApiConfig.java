package com.coursework.footballTransfer.config.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * <h1>Конфигурационный класс для настройки OpenAPI/Swagger документации.</h1>
 * Определяет метаинформацию API и группирует endpoint'ы по функциональным группам.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Создает основную конфигурацию OpenAPI с общей информацией об API.
     *
     * @return настроенный объект OpenAPI
     */
    @Bean
    public OpenAPI footballTransferOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Football Transfer API")
                        .description("REST API для системы управления футбольными трансферами")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Edilbaev Timur")
                                .email("tedilbaev192@gmail.com")));
    }

    /**
     * Кастомизатор операций для добавления примеров запросов к API.
     *
     * @return кастомизатор операций
     */
    @Bean
    public OperationCustomizer operationCustomizer() {
        return (operation, handlerMethod) -> {
            addExamplesToOperation(operation, handlerMethod);
            return operation;
        };
    }

    /**
     * Добавляет примеры запросов к операциям на основе контроллера и метода.
     *
     * @param operation операция API
     * @param handlerMethod метод обработчика
     */
    private void addExamplesToOperation(Operation operation, HandlerMethod handlerMethod) {
        String methodName = handlerMethod.getMethod().getName();
        String className = handlerMethod.getBeanType().getSimpleName();

        if (operation.getRequestBody() == null || operation.getRequestBody().getContent() == null) {
            return;
        }

        Content content = operation.getRequestBody().getContent();
        MediaType mediaType = content.get(APPLICATION_JSON_VALUE);

        if (mediaType == null) {
            return;
        }

        switch (className) {
            case "TeamController" -> {
                if ("addTeam".equals(methodName)) {
                    mediaType.addExamples("example1", new Example()
                            .summary("Базовая команда")
                            .description("Минимальные обязательные поля")
                            .value(createTeamExample1()));
                    mediaType.addExamples("example2", new Example()
                            .summary("Полные данные")
                            .description("Все доступные поля")
                            .value(createTeamExample2()));
                } else if ("updateTeam".equals(methodName)) {
                    mediaType.addExamples("example1", new Example()
                            .summary("Обновление бюджета")
                            .description("Только изменение бюджета")
                            .value(updateTeamExample1()));
                    mediaType.addExamples("example2", new Example()
                            .summary("Обновление нескольких полей")
                            .description("Изменение города и стадиона")
                            .value(updateTeamExample2()));
                }
            }
            case "PlayerController" -> {
                if ("addPlayer".equals(methodName)) {
                    mediaType.addExamples("example1", new Example()
                            .summary("Основной игрок")
                            .description("Создание опытного игрока")
                            .value(createPlayerExample1()));
                    mediaType.addExamples("example2", new Example()
                            .summary("Молодой игрок")
                            .description("Создание молодого таланта")
                            .value(createPlayerExample2()));
                } else if ("updatePlayer".equals(methodName)) {
                    mediaType.addExamples("example1", new Example()
                            .summary("Обновление позиции")
                            .description("Изменение позиции игрока")
                            .value(updatePlayerExample1()));
                    mediaType.addExamples("example2", new Example()
                            .summary("Обновление личных данных")
                            .description("Коррекция имени и национальности")
                            .value(updatePlayerExample2()));
                }
            }
            case "ContractController" -> {
                switch (methodName) {
                    case "addContract" -> {
                        mediaType.addExamples("example1", new Example()
                                .summary("Стандартный контракт")
                                .description("Контракт на 3 года")
                                .value(createContractExample1()));
                        mediaType.addExamples("example2", new Example()
                                .summary("Краткосрочный контракт")
                                .description("Контракт на 1 год с высоким выкупом")
                                .value(createContractExample2()));
                    }
                    case "updateContract" -> {
                        mediaType.addExamples("example1", new Example()
                                .summary("Увеличение зарплаты")
                                .description("Повышение зарплаты игрока")
                                .value(updateContractExample1()));
                        mediaType.addExamples("example2", new Example()
                                .summary("Изменение номера и выкупа")
                                .description("Смена номера и пересмотр выкупной цены")
                                .value(updateContractExample2()));
                    }
                    case "deleteContract" -> {
                        mediaType.addExamples("example1", new Example()
                                .summary("Удаление нескольких контрактов")
                                .description("Массив ID контрактов для удаления")
                                .value(deleteContractExample1()));
                        mediaType.addExamples("example2", new Example()
                                .summary("Удаление одного контракта")
                                .description("Массив с одним ID")
                                .value(deleteContractExample2()));
                    }
                }
            }
        }
    }

    /**
     * Создает пример минимальных данных для команды.
     *
     * @return Map с примером данных команды
     */
    private Map<String, Object> createTeamExample1() {
        Map<String, Object> example = new HashMap<>();
        example.put("name", "Реал Мадрид");
        example.put("country", "Испания");
        example.put("budget", 750000000.00);
        return example;
    }

    /**
     * Создает пример полных данных для команды.
     *
     * @return Map с примером полных данных команды
     */
    private Map<String, Object> createTeamExample2() {
        Map<String, Object> example = new HashMap<>();
        example.put("name", "Манчестер Юнайтед");
        example.put("country", "Англия");
        example.put("city", "Манчестер");
        example.put("stadium", "Олд Траффорд");
        example.put("foundedDate", "1878-03-05");
        example.put("budget", 1200000000.50);
        return example;
    }

    /**
     * Создает пример обновления бюджета команды.
     *
     * @return Map с примером обновления бюджета
     */
    private Map<String, Object> updateTeamExample1() {
        Map<String, Object> example = new HashMap<>();
        example.put("budget", 850000000.00);
        return example;
    }

    /**
     * Создает пример обновления нескольких полей команды.
     *
     * @return Map с примером обновления города и стадиона
     */
    private Map<String, Object> updateTeamExample2() {
        Map<String, Object> example = new HashMap<>();
        example.put("city", "Лондон");
        example.put("stadium", "Эмирейтс Стэдиум");
        return example;
    }

    /**
     * Создает пример данных опытного игрока.
     *
     * @return Map с примером данных игрока
     */
    private Map<String, Object> createPlayerExample1() {
        Map<String, Object> example = new HashMap<>();
        example.put("firstName", "Лионель");
        example.put("lastName", "Месси");
        example.put("birthDate", "1987-06-24");
        example.put("nationality", "Аргентина");
        example.put("position", "Нападающий");
        return example;
    }

    /**
     * Создает пример данных молодого игрока.
     *
     * @return Map с примером данных молодого игрока
     */
    private Map<String, Object> createPlayerExample2() {
        Map<String, Object> example = new HashMap<>();
        example.put("firstName", "Жуд");
        example.put("lastName", "Беллингем");
        example.put("birthDate", "2003-06-29");
        example.put("nationality", "Англия");
        example.put("position", "Полузащитник");
        return example;
    }

    /**
     * Создает пример обновления позиции игрока.
     *
     * @return Map с примером обновления позиции
     */
    private Map<String, Object> updatePlayerExample1() {
        Map<String, Object> example = new HashMap<>();
        example.put("position", "Нападающий");
        return example;
    }

    /**
     * Создает пример обновления личных данных игрока.
     *
     * @return Map с примером обновления имени и национальности
     */
    private Map<String, Object> updatePlayerExample2() {
        Map<String, Object> example = new HashMap<>();
        example.put("firstName", "Криштиану");
        example.put("nationality", "Португалия");
        return example;
    }

    /**
     * Создает пример стандартного контракта на 3 года.
     *
     * @return Map с примером данных контракта
     */
    private Map<String, Object> createContractExample1() {
        Map<String, Object> example = new HashMap<>();
        example.put("startDate", "2024-01-01");
        example.put("endDate", "2027-01-01");
        example.put("salary", 5000000.00);
        example.put("buyoutPrice", 100000000.00);
        example.put("numberJersey", 7);
        return example;
    }

    /**
     * Создает пример краткосрочного контракта.
     *
     * @return Map с примером краткосрочного контракта
     */
    private Map<String, Object> createContractExample2() {
        Map<String, Object> example = new HashMap<>();
        example.put("startDate", "2024-06-01");
        example.put("endDate", "2025-06-01");
        example.put("salary", 8000000.00);
        example.put("buyoutPrice", 250000000.00);
        example.put("numberJersey", 10);
        return example;
    }

    /**
     * Создает пример обновления зарплаты в контракте.
     *
     * @return Map с примером обновления зарплаты
     */
    private Map<String, Object> updateContractExample1() {
        Map<String, Object> example = new HashMap<>();
        example.put("salary", 12000000.00);
        return example;
    }

    /**
     * Создает пример обновления номера и выкупной цены в контракте.
     *
     * @return Map с примером обновления номера и выкупа
     */
    private Map<String, Object> updateContractExample2() {
        Map<String, Object> example = new HashMap<>();
        example.put("numberJersey", 9);
        example.put("buyoutPrice", 150000000.00);
        return example;
    }

    /**
     * Создает пример удаления нескольких контрактов.
     *
     * @return List с ID контрактов для удаления
     */
    private List<Integer> deleteContractExample1() {
        return List.of(1, 2, 3);
    }

    /**
     * Создает пример удаления одного контракта.
     *
     * @return List с ID одного контракта для удаления
     */
    private List<Integer> deleteContractExample2() {
        return List.of(5);
    }

    /**
     * Группа API для работы с игроками.
     * Включает все endpoint'ы, начинающиеся с /api/v1/players/
     *
     * @return сконфигурированная группа API игроков
     */
    @Bean
    public GroupedOpenApi playersGroup() {
        return GroupedOpenApi.builder()
                .group("players")
                .displayName("Игроки")
                .pathsToMatch("/api/v1/players/**")
                .addOperationCustomizer(operationCustomizer())
                .build();
    }

    /**
     * Группа API для работы с командами.
     * Включает все endpoint'ы, начинающиеся с /api/v1/teams/
     *
     * @return сконфигурированная группа API команд
     */
    @Bean
    public GroupedOpenApi teamsGroup() {
        return GroupedOpenApi.builder()
                .group("teams")
                .displayName("Команды")
                .pathsToMatch("/api/v1/teams/**")
                .addOperationCustomizer(operationCustomizer())
                .build();
    }

    /**
     * Группа API для работы с контрактами.
     * Включает все endpoint'ы, начинающиеся с /api/v1/contracts/
     *
     * @return сконфигурированная группа API контрактов
     */
    @Bean
    public GroupedOpenApi contractsGroup() {
        return GroupedOpenApi.builder()
                .group("contracts")
                .displayName("Контракты")
                .pathsToMatch("/api/v1/contracts/**")
                .addOperationCustomizer(operationCustomizer())
                .build();
    }

    /**
     * Группа API для работы с историей трансферов.
     * Включает все endpoint'ы, начинающиеся с /api/v1/histories/
     *
     * @return сконфигурированная группа API историй
     */
    @Bean
    public GroupedOpenApi historiesGroup() {
        return GroupedOpenApi.builder()
                .group("histories")
                .displayName("Истории")
                .pathsToMatch("/api/v1/histories/**")
                .build();
    }

    /**
     * Общая группа, включающая все API endpoint'ы.
     * Включает все endpoint'ы, начинающиеся с /api/v1/
     *
     * @return сконфигурированная общая группа API
     */
    @Bean
    public GroupedOpenApi allApisGroup() {
        return GroupedOpenApi.builder()
                .group("all")
                .displayName("Все API")
                .pathsToMatch("/api/v1/**")
                .addOperationCustomizer(operationCustomizer())
                .build();
    }
}
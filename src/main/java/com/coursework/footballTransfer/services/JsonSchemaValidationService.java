package com.coursework.footballTransfer.services;

import com.coursework.footballTransfer.exceptions.JsonSchemaValidationException;
import com.coursework.footballTransfer.validators.DateValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

/**
 * <h1>Сервис для валидации JSON данных с использованием JSON Schema.</h1>
 *
 * <p>Обеспечивает два уровня валидации входящих данных:</p>
 * <ol>
 *   <li>Валидация структуры JSON с использованием заранее определенных схем</li>
 *   <li>Дополнительная валидация бизнес-логики (даты, возраст)</li>
 * </ol>
 *
 * <h2>Поддерживаемые схемы валидации:</h2>
 * <ul>
 *   <li><b>Игроки:</b> создание и обновление с валидацией даты рождения</li>
 *   <li><b>Команды:</b> создание и обновление с валидацией даты создания</li>
 *   <li><b>Контракты:</b> создание с валидацией дат, обновление без валидации дат</li>
 * </ul>
 *
 * <p>Схемы хранятся в директории resources/schemas/</p>
 */
@Service
public class JsonSchemaValidationService {

    private final JsonSchemaFactory schemaFactory;
    private final ObjectMapper objectMapper;
    private final DateValidator dateValidator;

    /**
     * Конструктор сервиса валидации.
     *
     * @param ageValidator валидатор дат для проверки бизнес-логики
     */
    public JsonSchemaValidationService(DateValidator ageValidator) {
        this.dateValidator = ageValidator;
        this.schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Валидирует данные для создания нового игрока.
     * Выполняет две проверки: структура JSON и дата рождения.
     *
     * @param playerData сырые JSON данные игрока
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка парсинга JSON
     */
    public void validatePlayerCreate(String playerData){
        validateWithSchema(playerData, "schemas/player/player-create-schema.json");
        validatePlayerBirthDate(playerData);
    }

    /**
     * Валидирует данные для обновления существующего игрока.
     * Выполняет две проверки: структура JSON и дата рождения.
     *
     * @param playerData сырые JSON данные игрока
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка парсинга JSON
     */
    public void validatePlayerUpdate(String playerData){
        validateWithSchema(playerData, "schemas/player/player-update-schema.json");
        validatePlayerBirthDate(playerData);
    }

    /**
     * Валидирует данные для создания новой команды.
     * Выполняет две проверки: структура JSON и дата создания команды.
     *
     * @param teamData сырые JSON данные команды
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка парсинга JSON
     */
    public void validateTeamCreate(String teamData){
        validateWithSchema(teamData, "schemas/team/team-create-schema.json");
        validateTeamFoundedDate(teamData);
    }

    /**
     * Валидирует данные для обновления существующей команды.
     * Выполняет две проверки: структура JSON и дата создания команды.
     *
     * @param teamData сырые JSON данные команды
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка парсинга JSON
     */
    public void validateTeamUpdate(String teamData){
        validateWithSchema(teamData, "schemas/team/team-update-schema.json");
        validateTeamFoundedDate(teamData);
    }

    /**
     * Валидирует данные для создания нового контракта.
     * Выполняет две проверки: структура JSON и даты контракта.
     *
     * @param contractData сырые JSON данные контракта
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка парсинга JSON
     */
    public void validateContractCreate(String contractData){
        validateWithSchema(contractData, "schemas/contract/contract-create-schema.json");
        validateContractDates(contractData);
    }

    /**
     * Валидирует данные для обновления существующего контракта.
     * Выполняет только проверку структуры JSON (без валидации дат).
     *
     * @param contractData сырые JSON данные контракта
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка парсинга JSON
     */
    public void validateContractUpdate(String contractData){
        validateWithSchema(contractData, "schemas/contract/contract-update-schema.json");
    }

    /**
     * Основной метод валидации JSON данных по указанной схеме.
     *
     * @param data сырые JSON данные для валидации
     * @param schemaPath путь к файлу схемы в classpath
     * @throws JsonSchemaValidationException если данные не соответствуют схеме
     * @throws RuntimeException если произошла ошибка загрузки схемы или парсинга JSON
     */
    private void validateWithSchema(String data, String schemaPath) {
        try {
            JsonSchema schema = loadSchema(schemaPath);
            JsonNode jsonNode = objectMapper.readTree(data);
            Set<ValidationMessage> errors = schema.validate(jsonNode);
            if(!errors.isEmpty()) {
                throw new JsonSchemaValidationException("Ошибка валидации JSON Schema", errors);
            }
        } catch (Exception e) {
            if (e instanceof JsonSchemaValidationException) {
                throw (JsonSchemaValidationException) e;
            }
            throw new RuntimeException("Ошибка валидации: " + e.getMessage(), e);
        }
    }

    /**
     * Загружает JSON Schema из файла в classpath.
     *
     * @param schemaPath путь к файлу схемы
     * @return загруженная схема для валидации
     * @throws RuntimeException если не удалось загрузить схему
     */
    private JsonSchema loadSchema(String schemaPath) {
        try(InputStream inputStream = new ClassPathResource(schemaPath).getInputStream()) {
            return schemaFactory.getSchema(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить схему: " + schemaPath, e);
        }
    }

    /**
     * Валидирует дату рождения игрока из JSON данных.
     * Использует {@link DateValidator} для проверки бизнес-правил.
     *
     * @param playerData сырые JSON данные игрока
     * @throws RuntimeException если дата некорректна или произошла ошибка парсинга
     */
    private void validatePlayerBirthDate(String playerData) {
        try {
            JsonNode jsonNode = objectMapper.readTree(playerData);
            if (!jsonNode.has("birthDate") || jsonNode.get("birthDate").isNull()) {
                return;
            }
            String birthDateStr = jsonNode.get("birthDate").asText();
            LocalDate birthDate = LocalDate.parse(birthDateStr, DateTimeFormatter.ISO_DATE);
            dateValidator.validatePlayerAge(birthDate);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка валидации даты рождения: " + e.getMessage(), e);
        }
    }

    /**
     * Валидирует дату создания команды из JSON данных.
     * Использует {@link DateValidator} для проверки бизнес-правил.
     *
     * @param teamData сырые JSON данные команды
     * @throws RuntimeException если дата некорректна или произошла ошибка парсинга
     */
    private void validateTeamFoundedDate(String teamData) {
        try {
            JsonNode jsonNode = objectMapper.readTree(teamData);
            if (!jsonNode.has("foundedDate") || jsonNode.get("foundedDate").isNull()) {
                return;
            }
            String foundedDateStr = jsonNode.get("foundedDate").asText();
            LocalDate foundedDate = LocalDate.parse(foundedDateStr, DateTimeFormatter.ISO_DATE);
            dateValidator.validateTeamFoundedDate(foundedDate);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка валидации даты создания команды: " + e.getMessage(), e);
        }
    }

    /**
     * Валидирует даты контракта из JSON данных.
     * Использует {@link DateValidator} для проверки бизнес-правил.
     *
     * @param contractData сырые JSON данные контракта
     * @throws RuntimeException если даты некорретны или произошла ошибка парсинга
     */
    private void validateContractDates(String contractData) {
        try {
            JsonNode jsonNode = objectMapper.readTree(contractData);

            if (!jsonNode.has("startDate") || !jsonNode.has("endDate")) {
                return;
            }
            String startDateStr = jsonNode.get("startDate").asText();
            String endDateStr = jsonNode.get("endDate").asText();
            LocalDate startDate = LocalDate.parse(startDateStr, DateTimeFormatter.ISO_DATE);
            LocalDate endDate = LocalDate.parse(endDateStr, DateTimeFormatter.ISO_DATE);
            dateValidator.validateContractDates(startDate, endDate);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка валидации дат контракта: " + e.getMessage(), e);
        }
    }
}

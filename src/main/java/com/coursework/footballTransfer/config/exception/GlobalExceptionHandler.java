package com.coursework.footballTransfer.config.exception;

import com.coursework.footballTransfer.exceptions.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.Instant;

/**
 * <h1>Глобальный обработчик исключений для REST API системы трансферов.</h1>
 *
 * <p>Централизованно обрабатывает все исключения, возникающие в контроллерах,
 * и преобразует их в стандартизированные ответы в формате RFC 7807 (Problem Details).</p>
 *
 * <h2>Основные возможности:</h2>
 * <ul>
 *   <li>Преобразование исключений в стандартизированные HTTP-ответы</li>
 *   <li>Единый формат ошибок для всего API</li>
 *   <li>Добавление метаданных (временная метка, тип ошибки)</li>
 *   <li>Группировка похожих исключений по статус-кодам</li>
 * </ul>
 *
 * <h2>Формат ответа об ошибке:</h2>
 * <ul>
 *   <li><b>status</b> - HTTP статус код</li>
 *   <li><b>title</b> - краткое описание типа ошибки</li>
 *   <li><b>detail</b> - детальное сообщение об ошибке</li>
 *   <li><b>type</b> - URI идентифицирующий тип ошибки</li>
 *   <li><b>timestamp</b> - время возникновения ошибки</li>
 * </ul>
 *
 * <p>Использует аннотацию {@link RestControllerAdvice} для глобальной обработки исключений.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает исключение {@link PlayerNotFoundException}.
     * Возникает при попытке доступа к несуществующему игроку.
     *
     * @param ex исключение PlayerNotFoundException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(PlayerNotFoundException.class)
    public ProblemDetail handlePlayerNotFoundException(PlayerNotFoundException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setTitle("Ресурс не найден");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/not-found"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link TeamNotFoundException}.
     * Возникает при попытке доступа к несуществующей команде.
     *
     * @param ex исключение TeamNotFoundException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(TeamNotFoundException.class)
    public ProblemDetail handleTeamNotFoundException(TeamNotFoundException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setTitle("Ресурс не найден");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/not-found"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link ContractNotFoundException}.
     * Возникает при попытке доступа к несуществующему контракту.
     *
     * @param ex исключение ContractNotFoundException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(ContractNotFoundException.class)
    public ProblemDetail handleContractNotFoundException(ContractNotFoundException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setTitle("Ресурс не найден");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/not-found"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link HistoryNotFoundException}.
     * Возникает при попытке доступа к несуществующей записи истории.
     *
     * @param ex исключение HistoryNotFoundException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(HistoryNotFoundException.class)
    public ProblemDetail handleHistoryNotFoundException(HistoryNotFoundException ex) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problemDetail.setTitle("Ресурс не найден");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/not-found"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link JsonSchemaValidationException}.
     * Возникает при несоответствии JSON данных схеме валидации.
     *
     * @param ex исключение JsonSchemaValidationException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(JsonSchemaValidationException.class)
    public ProblemDetail handleJsonSchemaValidationException(JsonSchemaValidationException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Ошибка валидации");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/validation-exception"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link PlayerAgeValidationException}.
     * Возникает при некорректном возрасте игрока (младше 14 или старше 60 лет).
     *
     * @param ex исключение PlayerAgeValidationException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(PlayerAgeValidationException.class)
    public ProblemDetail handlePlayerAgeValidationException(PlayerAgeValidationException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Некорректный возраст игрока");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/invalid-player-age"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link TeamFoundedDateException}.
     * Возникает при некорректной дате создания команды.
     *
     * @param ex исключение TeamFoundedDateException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(TeamFoundedDateException.class)
    public ProblemDetail handleTeamFoundedDateException(TeamFoundedDateException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Некорректная дата создания команды");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/invalid-founded-date"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link ContractDateValidationException}.
     * Возникает при некорректных датах контракта (прошлая дата начала, короткий срок и т.д.).
     *
     * @param ex исключение ContractDateValidationException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(ContractDateValidationException.class)
    public ProblemDetail handleContractDateValidationException(ContractDateValidationException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Некорректные даты создания или окончания контракта");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/invalid-dates-contract"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link JsonProcessingException}.
     * Возникает при ошибке парсинга JSON данных.
     *
     * @param ex исключение JsonProcessingException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(JsonProcessingException.class)
    public ProblemDetail handleJsonProcessingException(JsonProcessingException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Неверный формат JSON: " + ex.getMessage()
        );
        problemDetail.setTitle("Ошибка парсинга JSON");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/json-parsing-error"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link InsufficientBudgetException}.
     * Возникает при недостаточном бюджете команды для покупки игрока.
     *
     * @param ex исключение InsufficientBudgetException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(InsufficientBudgetException.class)
    public ProblemDetail handleInsufficientBudgetException(InsufficientBudgetException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Недостаточно средств");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/insufficient-budget"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link TeamNotActiveException}.
     * Возникает при попытке взаимодействия с неактивной командой.
     *
     * @param ex исключение TeamNotActiveException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(TeamNotActiveException.class)
    public ProblemDetail handleTeamNotActiveException(TeamNotActiveException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Команда неактивна");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/team-not-active"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link PlayerRetiredException}.
     * Возникает при попытке взаимодействия с игроком, завершившим карьеру.
     *
     * @param ex исключение PlayerRetiredException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(PlayerRetiredException.class)
    public ProblemDetail handlePlayerRetiredException(PlayerRetiredException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Игрок завершил карьеру");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/player-retired"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link TransferNotAllowedException}.
     * Возникает при попытке команды купить своего же игрока.
     *
     * @param ex исключение TransferNotAllowedException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(TransferNotAllowedException.class)
    public ProblemDetail handleTransferNotAllowedException(TransferNotAllowedException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Трансфер невозможен");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/transfer-not-allowed"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link LimitPlayersInTeamException}.
     * Возникает при попытке добавить более 22 игроков в команду.
     *
     * @param ex исключение LimitPlayersInTeamException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(LimitPlayersInTeamException.class)
    public ProblemDetail handleLimitPlayersInTeamException(LimitPlayersInTeamException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Максимальное количество игроков");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/limit-players-in-team"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link JerseyNumberAlreadyTakenException}.
     * Возникает при попытке использовать уже занятый номер футболки в команде.
     *
     * @param ex исключение JerseyNumberAlreadyTakenException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(JerseyNumberAlreadyTakenException.class)
    public ProblemDetail handleJerseyNumberAlreadyTakenException(JerseyNumberAlreadyTakenException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
        problemDetail.setTitle("Номер футболки занят");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/jersey-number-already-taken"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link MethodArgumentTypeMismatchException}.
     * Возникает при несоответствии типа параметра в запросе (например, строка вместо числа).
     *
     * @param ex исключение MethodArgumentTypeMismatchException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        String errorMessage = String.format(
                "Параметр '%s' имеет неверный тип. Ожидается: %s, получено: '%s'",
                ex.getName(),
                ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "неизвестно",
                ex.getValue()
        );

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                errorMessage
        );
        problemDetail.setTitle("Неверный тип параметра");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/method-argument-type-mismatch"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link HttpMessageNotReadableException}.
     * Возникает при:
     * 1. Отсутствии тела запроса (null или пустое)
     * 2. Некорректном формате JSON
     * 3. Ошибках парсинга JSON
     *
     * @param ex исключение HttpMessageNotReadableException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                getReadableMessage(ex)
        );
        problemDetail.setTitle("Некорректный запрос");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/bad-request"));
        return problemDetail;
    }

    /**
     * Обрабатывает исключение {@link IllegalArgumentException}.
     * Возникает при передаче некорректных аргументов в методы.
     *
     * @param ex исключение IllegalArgumentException
     * @return стандартизированный ответ об ошибке в формате ProblemDetail
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Некорректные параметры запроса: " + ex.getMessage()
        );
        problemDetail.setTitle("Ошибка валидации параметров");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setType(URI.create("/errors/invalid-argument"));
        return problemDetail;
    }

    /**
     * Преобразует техническое сообщение об ошибке в понятное для пользователя.
     *
     * @param ex исключение HttpMessageNotReadableException
     * @return понятное сообщение об ошибке
     */
    private String getReadableMessage(HttpMessageNotReadableException ex) {
        String message = ex.getMessage();

        if (message == null) {
            return "Тело запроса отсутствует или имеет некорректный формат";
        }

        if (message.contains("Required request body is missing")) {
            return "Тело запроса обязательно. Пожалуйста, укажите данные в формате JSON.";
        }

        if (message.contains("JSON parse error")) {
            return "Некорректный формат JSON. Проверьте синтаксис запроса.";
        }

        if (message.contains("Cannot deserialize value")) {
            return "Некорректный формат данных. Проверьте типы полей в запросе.";
        }

        return "Ошибка чтения запроса. Пожалуйста, проверьте формат данных.";
    }
}
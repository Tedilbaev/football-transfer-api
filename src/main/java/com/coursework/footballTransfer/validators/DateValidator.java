package com.coursework.footballTransfer.validators;

import com.coursework.footballTransfer.exceptions.ContractDateValidationException;
import com.coursework.footballTransfer.exceptions.PlayerAgeValidationException;
import com.coursework.footballTransfer.exceptions.TeamFoundedDateException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;

/**
 * <h1>Класс для валидации дат в системе трансферов.</h1>
 * <p>Проверяет корректность дат согласно бизнес-правилам:</p>
 * <ul>
 *  <li>Игроки: возраст от 14 до 60 лет, не раньше 1960 года</li>
 *  <li>Команды: дата создания не раньше 1800 года</li>
 *  <li>Контракты: минимум 6 месяцев, максимум 5 лет, начало не в прошлом</li>
 * </ul>
 */
@Component
public class DateValidator {

    /**
     * Проверяет корректность даты рождения игрока.
     *
     * @param birthDate дата рождения для проверки
     * @throws PlayerAgeValidationException если дата некорректна
     */
    public void validatePlayerAge(LocalDate birthDate) {
        LocalDate today = LocalDate.now();
        if (birthDate.isAfter(today)) {
            throw new PlayerAgeValidationException("Дата рождения не может быть в будущем");
        }
        Period age = Period.between(birthDate, today);
        if (age.getYears() < 14) {
            throw new PlayerAgeValidationException(
                    String.format("Игрок должен быть старше 14 лет. Указанный возраст: %d лет", age.getYears())
            );
        }
        if (age.getYears() > 60) {
            throw new PlayerAgeValidationException(
                    String.format("Игрок не может быть старше 60 лет. Указанный возраст: %d лет", age.getYears())
            );
        }
        LocalDate minDate = LocalDate.of(1960, 1, 1);
        if (birthDate.isBefore(minDate)) {
            throw new PlayerAgeValidationException(
                    String.format("Дата рождения не может быть раньше %s", minDate)
            );
        }
    }

    /**
     * Проверяет корректность даты создания команды.
     *
     * @param foundedDate дата создания команды для проверки
     * @throws TeamFoundedDateException если дата некорректна
     */
    public void validateTeamFoundedDate(LocalDate foundedDate) {
        LocalDate today = LocalDate.now();
        if (foundedDate.isAfter(today)) {
            throw new TeamFoundedDateException("Дата создания команды не может быть в будущем");
        }
        LocalDate minDate = LocalDate.of(1800, 1, 1);
        if (foundedDate.isBefore(minDate)) {
            throw new TeamFoundedDateException(
                    String.format("Дата создания команды не может быть раньше %s", minDate)
            );
        }
    }

    /**
     * Проверяет корректность дат контракта.
     *
     * @param startDate дата начала контракта
     * @param endDate дата окончания контракта
     * @throws ContractDateValidationException если даты некорректны
     */
    public void validateContractDates(LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        if (startDate.isBefore(today)) {
            throw new ContractDateValidationException(
                    String.format(
                            "Дата начала контракта не может быть в прошлом. " +
                                    "Сегодня: %s, указано: %s",
                            today, startDate
                    )
            );
        }
        if (!endDate.isAfter(startDate)) {
            throw new ContractDateValidationException(
                    String.format(
                            "Дата окончания контракта должна быть позже даты начала. " +
                                    "Начало: %s, окончание: %s",
                            startDate, endDate
                    )
            );
        }
        if (ChronoUnit.MONTHS.between(startDate, endDate) < 6) {
            throw new ContractDateValidationException(
                    String.format(
                        "Контракт должен длиться минимум 6 месяцев" +
                                "Начало: %s, окончание: %s",
                        startDate, endDate
                    )
            );
        }
        if (ChronoUnit.YEARS.between(startDate, endDate) > 5) {
            throw new ContractDateValidationException(
                    String.format(
                        "Максимальная длительность контракта - 5 лет" +
                                "Начало: %s, окончание: %s",
                        startDate, endDate
                    )
            );
        }
    }
}
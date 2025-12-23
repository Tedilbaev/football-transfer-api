package com.coursework.footballTransfer.exceptions;

import java.util.List;

public class TeamNotFoundException extends RuntimeException {

    public TeamNotFoundException(Long teamId) {
        super(String.format("Команда с ID %d не найдена", teamId));
    }

    public TeamNotFoundException(List<Long> teamIds) {
        super(String.format("Команды с ID %s не найдены", teamIds));
    }
}

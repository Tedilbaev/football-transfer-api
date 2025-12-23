package com.coursework.footballTransfer.exceptions;

import java.util.List;

public class PlayerNotFoundException extends RuntimeException{

    public PlayerNotFoundException(Long playerId) {
        super(String.format("Игрок с ID %d не найден", playerId));
    }

    public PlayerNotFoundException(List<Long> playerIds) {
        super(String.format("Игроки с ID %s не найдены", playerIds));
    }
}

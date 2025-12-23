package com.coursework.footballTransfer.exceptions;

import java.util.List;

public class HistoryNotFoundException extends RuntimeException {
    public HistoryNotFoundException(String message) {
        super(message);
    }

    public HistoryNotFoundException(Long historyId) {
        super(String.format("Запись с ID %d не найден", historyId));
    }

    public HistoryNotFoundException(List<Long> historyIds) {
        super(String.format("Записи с ID %s не найдены", historyIds));
    }
}

package com.coursework.footballTransfer.exceptions;

import java.util.List;

public class ContractNotFoundException extends RuntimeException {

    public ContractNotFoundException(String message) {
        super(message);
    }

    public ContractNotFoundException(Long contractId) {
        super(String.format("Контракт с ID %d не найден", contractId));
    }

    public ContractNotFoundException(List<Long> contractIds) {
        super(String.format("Контракты с ID %s не найдены", contractIds));
    }
}

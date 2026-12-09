package service;

import java.util.List;

public class BatchValidationException extends RuntimeException {
    private final List<BatchError> errors;

    public BatchValidationException(List<BatchError> errors) {
        super("Ошибки в пакете: " + errors.size());
        this.errors = List.copyOf(errors);
    }

    public List<BatchError> getErrors() { return errors; }
}

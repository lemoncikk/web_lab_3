package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import model.PointOutcome;
import model.PointRequest;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class BatchService {

    public static final int MAX_POINTS = 500;

    @Inject
    private PointService points;
    @Inject
    private Validator validator;

    public List<PointOutcome> process(Long userId, List<PointRequest> requests) {
        if (requests.isEmpty()) {
            throw new BatchValidationException(List.of(new BatchError(-1, "points", "Пакет пуст")));
        }
        if (requests.size() > MAX_POINTS) {
            throw new BatchValidationException(List.of(
                    new BatchError(-1, "points", "В пакете не больше " + MAX_POINTS + " точек")));
        }

        List<BatchError> errors = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            for (var v : validator.validate(requests.get(i))) {
                errors.add(new BatchError(i, v.getPropertyPath().toString(), v.getMessage()));
            }
        }
        if (!errors.isEmpty()) {
            throw new BatchValidationException(errors);
        }

        return points.saveBatch(userId, requests);
    }

}
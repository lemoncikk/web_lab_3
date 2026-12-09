package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.IdempotencyKey;
import repository.IdempotencyRepository;

import java.util.function.Supplier;

@ApplicationScoped
public class IdempotencyService {

    public record Result(String body, boolean replayed) { }

    @Inject
    private IdempotencyRepository keys;

    @Transactional
    public Result execute(Long userId, String key, String hash, Supplier<String> action) {
        var existing = keys.find(userId, key);
        if (existing.isPresent()) {
            return check(existing.get(), hash);
        }
        String body = action.get();
        keys.add(new IdempotencyKey(userId, key, hash, body));
        return new Result(body, false);
    }

    @Transactional
    public Result replay(Long userId, String key, String hash) {
        var existing = keys.find(userId, key)
                .orElseThrow(() -> new IllegalStateException("Ключ идемпотентности не найден после конфликта"));
        return check(existing, hash);
    }

    private Result check(IdempotencyKey stored, String hash) {
        if (!stored.getPayloadHash().equals(hash)) {
            throw new IdempotencyConflictException();
        }
        return new Result(stored.getResponseBody(), true);
    }
}
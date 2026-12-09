package web.ws;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.websocket.Session;
import model.PointsChangedEvent;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class SocketRegistry {

    private static final String MESSAGE = "{\"type\":\"changed\"}";

    private final Map<Long, Set<Session>> sessions = new ConcurrentHashMap<>();

    public void add(Long userId, Session s) {
        sessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(s);
    }

    public void remove(Long userId, Session s) {
        sessions.computeIfPresent(userId, (k, set) -> {
            set.remove(s);
            return set.isEmpty() ? null : set;
        });
    }

    void onChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) PointsChangedEvent e) {
        Set<Session> set = sessions.get(e.userId());
        if (set == null) return;
        for (Session s : set) {
            try {
                synchronized (s) {
                    if (s.isOpen()) {
                        s.getBasicRemote().sendText(MESSAGE);
                    }
                }
            } catch (IOException | IllegalStateException ex) {
                remove(e.userId(), s);
            }
        }
    }
}
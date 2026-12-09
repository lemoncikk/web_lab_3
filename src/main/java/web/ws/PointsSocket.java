package web.ws;

import jakarta.inject.Inject;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.List;

@ServerEndpoint(value = "/ws", configurator = WsConfigurator.class)
public class PointsSocket {

    private static final String UID = "uid";

    @Inject
    private web.ws.SocketRegistry registry;

    @OnOpen
    public void onOpen(Session s) throws IOException {
        List<String> n = s.getRequestParameterMap().get("n");
        Long userId = (n == null || n.isEmpty()) ? null : WsConfigurator.PENDING.remove(n.get(0));
        if (userId == null) {
            s.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "unauthorized"));
            return;
        }
        s.getUserProperties().put(UID, userId);
        registry.add(userId, s);
    }

    @OnClose
    public void onClose(Session s) {
        unregister(s);
    }

    @OnError
    public void onError(Session s, Throwable t) {
        unregister(s);
    }

    private void unregister(Session s) {
        Object uid = s.getUserProperties().get(UID);
        if (uid instanceof Long id) {
            registry.remove(id, s);
        }
    }
}
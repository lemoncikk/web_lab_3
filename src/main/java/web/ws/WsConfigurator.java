package web.ws;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;
import model.AuthUser;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WsConfigurator extends ServerEndpointConfig.Configurator {

    static final Map<String, Long> PENDING = new ConcurrentHashMap<>();

    @Override
    public void modifyHandshake(ServerEndpointConfig cfg, HandshakeRequest req, HandshakeResponse resp) {
        List<String> nonces = req.getParameterMap().get("n");
        if (nonces == null || nonces.size() != 1 || nonces.get(0).length() < 16 || nonces.get(0).length() > 64) {
            return;
        }
        if (!originMatchesHost(req)) {
            return;
        }
        Object http = req.getHttpSession();
        if (!(http instanceof HttpSession session)) {
            return;
        }
        Object u = session.getAttribute(AuthUser.SESSION_KEY);
        if (u instanceof AuthUser user) {
            PENDING.put(nonces.get(0), user.getId());
        }
    }

    private static boolean originMatchesHost(HandshakeRequest req) {
        List<String> origin = req.getHeaders().get("Origin");
        List<String> host = req.getHeaders().get("Host");
        if (origin == null || origin.isEmpty() || host == null || host.isEmpty()) {
            return false;
        }
        try {
            URI o = URI.create(origin.get(0));
            String oh = o.getPort() == -1 ? o.getHost() : o.getHost() + ":" + o.getPort();
            return oh.equalsIgnoreCase(host.get(0));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
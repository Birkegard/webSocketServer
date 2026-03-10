package se.iths.christoffer.websocketserver;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/chat")
public class ChatEndpoint {
    private static final Set<Session> sessions = ConcurrentHashMap.newKeySet();

    @OnOpen
    public void onOpen(Session session) {
        session.setMaxIdleTimeout(300_000);
        sessions.add(session);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        for (Session s : sessions) {
            if (s.isOpen()) {
                try {
                    String formattedMessage = session.getId() + ": " + message;
                    s.getBasicRemote().sendText(formattedMessage);
                } catch (Exception e) {
                    //logga felet
                    sessions.remove(session);
                }
            }
        }

    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("Websocket-fel för sessionen " + session.getId() + ": " + throwable.getMessage());
        sessions.remove(session);
    }
}

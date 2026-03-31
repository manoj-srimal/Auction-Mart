package lk.jiat.assignment.web.servlet;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.io.Serializable;
import java.io.StringWriter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@ServerEndpoint("/auction")
public class AuctionWebSocket {

    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());

    // We can't inject an EJB into a class managed by WebSocket container in a standard way
    // without CDI integration. So we'll look it up or use a static reference pattern.
    // For this example, we will make the broadcast method static and call it from the EJB.

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("New WebSocket connection: " + session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        // We can handle incoming messages here if needed,
        // for example, to get the initial state of the auction.
        System.out.println("Message from client: " + message);
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("Connection closed: " + session.getId());
    }

    @OnError
    public void onError(Throwable error) {
        System.err.println("WebSocket Error: " + error.getMessage());
    }

    // Static method to allow broadcasting from anywhere in the application (like our EJB)
    public static void broadcast(Map<String, Serializable> data) {
        // Convert Map to JSON String
        JsonObjectBuilder builder = Json.createObjectBuilder();
        for (Map.Entry<String, Serializable> entry : data.entrySet()) {
            // This is a simplification. A real implementation needs a more robust JSON converter.
            if (entry.getValue() instanceof String) {
                builder.add(entry.getKey(), (String) entry.getValue());
            } else if (entry.getValue() instanceof Number) {
                builder.add(entry.getKey(), ((Number) entry.getValue()).doubleValue());
            } else if (entry.getValue() instanceof Boolean) {
                builder.add(entry.getKey(), (Boolean) entry.getValue());
            }
        }

        // A simple way to handle the history list
        if(data.containsKey("history")) {
            builder.add("history", Json.createArrayBuilder((java.util.List)data.get("history")));
        }

        JsonObject jsonObject = builder.build();
        StringWriter stringWriter = new StringWriter();
        try (jakarta.json.JsonWriter jsonWriter = Json.createWriter(stringWriter)) {
            jsonWriter.writeObject(jsonObject);
        }
        String message = stringWriter.toString();

        // Send to all connected clients
        synchronized (sessions) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        System.err.println("Error sending message to session " + session.getId());
                    }
                }
            }
        }
    }
}

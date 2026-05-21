package com.hafsa.applicationdevoyage.network;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import com.hafsa.applicationdevoyage.models.ChatMessage;

public class OllamaClient {

    // 10.0.2.2 est l'adresse IP pour accéder au localhost du PC depuis l'émulateur Android
    public static String BASE_URL = "http://10.0.2.2:11434";
    public static String MODEL    = "tinyllama:1.1b";

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public interface StreamCallback {
        void onToken(String token);
        void onDone();
        void onError(Exception e);
    }

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS) // Important pour les modèles lents
            .build();

    private Call currentCall;

    /**
     * Envoie une requête de chat à Ollama avec streaming.
     * Cette méthode est bloquante et doit être appelée dans un thread séparé.
     */
    public void chat(List<ChatMessage> history, StreamCallback callback) {
        try {
            // Création d'une copie pour éviter ConcurrentModificationException
            List<ChatMessage> historyCopy = new ArrayList<>(history);
            
            JSONArray messagesArray = new JSONArray();
            for (ChatMessage msg : historyCopy) {
                if (msg.isLoading()) continue;
                JSONObject obj = new JSONObject();
                obj.put("role",    msg.getRoleString());
                obj.put("content", msg.getContent());
                messagesArray.put(obj);
            }

            JSONObject body = new JSONObject();
            body.put("model",    MODEL);
            body.put("messages", messagesArray);
            body.put("stream",   true);

            RequestBody requestBody = RequestBody.create(body.toString(), JSON);
            Request request = new Request.Builder()
                    .url(BASE_URL + "/api/chat")
                    .post(requestBody)
                    .build();

            currentCall = client.newCall(request);
            
            try (Response response = currentCall.execute()) {
                if (!response.isSuccessful()) {
                    callback.onError(new IOException("Erreur serveur : " + response.code() + " " + response.message()));
                    return;
                }

                if (response.body() == null) {
                    callback.onError(new IOException("Corps de réponse vide"));
                    return;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(response.body().byteStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    
                    try {
                        JSONObject json = new JSONObject(line);
                        
                        if (json.has("message")) {
                            JSONObject msgObj = json.getJSONObject("message");
                            String token = msgObj.optString("content", "");
                            if (!token.isEmpty()) {
                                callback.onToken(token);
                            }
                        }
                        
                        if (json.optBoolean("done", false)) {
                            callback.onDone();
                            return;
                        }
                    } catch (JSONException e) {
                        Log.e("OllamaClient", "Erreur parsing JSON: " + line);
                    }
                }
            }

            callback.onDone();

        } catch (IOException e) {
            if (!"Canceled".equals(e.getMessage())) {
                callback.onError(e);
            }
        } catch (Exception e) {
            callback.onError(e);
        }
    }

    public void cancel() {
        if (currentCall != null) {
            currentCall.cancel();
        }
    }
}
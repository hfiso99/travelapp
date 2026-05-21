package com.hafsa.applicationdevoyage.activities;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.adapters.ChatAdapter;
import com.hafsa.applicationdevoyage.models.ChatMessage;
import com.hafsa.applicationdevoyage.network.OllamaClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatBotActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 100;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> messages = new ArrayList<>();
    private OllamaClient ollamaClient;
    private EditText etMessage;
    private RecyclerView recyclerView;
    private TextToSpeech tts;
    private boolean isTtsReady = false;
    private WebView webViewAvatar;
    private final String AVATAR_ID = "a0ef406e-21ed-40c6-99d0-18c63588d3ef";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        ollamaClient = new OllamaClient();
        initTts();

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_chatbot);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Configuration de l'Avatar
        webViewAvatar = findViewById(R.id.webview_avatar);
        setupAvatar();

        // Récupérer le nom de la destination si on vient du détail
        String destinationName = getIntent().getStringExtra("destination_name");

        // RecyclerView
        recyclerView = findViewById(R.id.recycler_messages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatAdapter = new ChatAdapter(messages);
        recyclerView.setAdapter(chatAdapter);

        etMessage = findViewById(R.id.et_message);
        FloatingActionButton btnSend = findViewById(R.id.btn_send);
        ImageButton btnVoice = findViewById(R.id.btn_voice);

        // Système prompt
        messages.add(new ChatMessage("Tu es un guide de voyage expert. Réponds en français de manière concise.", ChatMessage.Role.SYSTEM));

        // Message de bienvenue
        String bienvenue = destinationName != null
                ? "Bonjour ! Je suis votre guide. Que voulez-vous savoir sur " + destinationName + " ?"
                : "Bonjour ! Je suis votre guide de voyage. Quelle destination vous intéresse ?";

        messages.add(new ChatMessage(bienvenue, ChatMessage.Role.ASSISTANT));
        chatAdapter.notifyDataSetChanged();

        // Bouton envoyer
        btnSend.setOnClickListener(v -> {
            String texte = etMessage.getText().toString().trim();
            if (texte.isEmpty()) return;
            envoyerMessage(texte);
        });

        // Bouton voix
        btnVoice.setOnClickListener(v -> startVoiceRecognition());
    }

    private void setupAvatar() {
        WebSettings settings = webViewAvatar.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webViewAvatar.setWebViewClient(new WebViewClient());
        // URL pour l'avatar interactif (HeyGen Labs comme exemple avec votre ID)
        String url = "https://labs.heygen.com/interactive-avatar?avatar_id=" + AVATAR_ID;
        webViewAvatar.loadUrl(url);
    }

    private void makeAvatarSpeak(String text) {
        // Envoie le texte à l'avatar pour qu'il s'anime et parle
        runOnUiThread(() -> {
            String escapedText = text.replace("'", "\\'").replace("\n", " ");
            // Tente de communiquer avec la page de l'avatar via JS
            String script = "if(window.speak) { window.speak('" + escapedText + "'); } " +
                           "else if(window.postMessage) { window.postMessage({type: 'speak', text: '" + escapedText + "'}, '*'); }";
            webViewAvatar.evaluateJavascript(script, null);
        });
    }

    private void initTts() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.FRENCH);
                if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    isTtsReady = true;
                }
            }
        });
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt));
        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
        } catch (Exception e) {
            Toast.makeText(this, R.string.voice_input_desc, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                envoyerMessage(result.get(0));
            }
        }
    }

    private void envoyerMessage(String texte) {
        if (tts != null) tts.stop();

        messages.add(new ChatMessage(texte, ChatMessage.Role.USER));
        chatAdapter.notifyItemInserted(messages.size() - 1);
        recyclerView.scrollToPosition(messages.size() - 1);
        etMessage.setText("");

        ChatMessage loading = ChatMessage.loadingPlaceholder();
        messages.add(loading);
        chatAdapter.notifyItemInserted(messages.size() - 1);
        recyclerView.scrollToPosition(messages.size() - 1);

        new Thread(() -> {
            ollamaClient.chat(messages, new OllamaClient.StreamCallback() {
                final StringBuilder fullResponse = new StringBuilder();

                @Override
                public void onToken(String token) {
                    fullResponse.append(token);
                    runOnUiThread(() -> {
                        loading.setContent(fullResponse.toString());
                        loading.setLoading(false);
                        chatAdapter.notifyItemChanged(messages.indexOf(loading));
                        recyclerView.scrollToPosition(messages.size() - 1);
                    });
                }

                @Override
                public void onDone() {
                    runOnUiThread(() -> {
                        loading.setLoading(false);
                        chatAdapter.notifyDataSetChanged();
                        
                        // Action: Faire parler l'avatar avec la réponse de l'IA
                        makeAvatarSpeak(fullResponse.toString());
                        
                        if (isTtsReady) {
                            tts.speak(fullResponse.toString(), TextToSpeech.QUEUE_FLUSH, null, "msg_id");
                        }
                    });
                }

                @Override
                public void onError(Exception e) {
                    runOnUiThread(() -> {
                        messages.remove(loading);
                        chatAdapter.notifyDataSetChanged();
                        showErrorDialog(e);
                    });
                }
            });
        }).start();
    }

    private void showErrorDialog(Exception e) {
        String message = "Impossible de contacter l'IA.\n\n"
                + "Détails : " + e.getMessage() + "\n\n"
                + "Vérifiez :\n"
                + "1. Ollama est lancé sur votre PC.\n"
                + "2. Commande : $env:OLLAMA_HOST=\"0.0.0.0\"; ollama serve\n"
                + "3. Modèle 'codex' installé.";
        
        new AlertDialog.Builder(this)
                .setTitle("Erreur de connexion")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (webViewAvatar != null) {
            webViewAvatar.destroy();
        }
        ollamaClient.cancel();
        super.onDestroy();
    }
}

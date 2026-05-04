package job.agent.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Транскрибирует голосовые сообщения через OpenAI Whisper API.
 * Принадлежит ai/ — это AI-инфраструктура, не бизнес-логика.
 */
@Component
public class VoiceTranscriber {

    private static final String WHISPER_URL = "https://api.openai.com/v1/audio/transcriptions";
    private static final MediaType AUDIO_OGG = MediaType.parse("audio/ogg");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String apiKey;
    private final OkHttpClient httpClient;

    public VoiceTranscriber(@Value("${OPENAI_API_KEY}") String apiKey) {
        this(apiKey, new OkHttpClient());
    }

    VoiceTranscriber(String apiKey, OkHttpClient httpClient) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
    }

    public String transcribe(byte[] audioBytes) {
        RequestBody multipart = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("model", "whisper-1")
                .addFormDataPart("file", "voice.oga", RequestBody.create(audioBytes, AUDIO_OGG))
                .build();

        Request request = new Request.Builder()
                .url(WHISPER_URL)
                .header("Authorization", "Bearer " + apiKey)
                .post(multipart)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            ResponseBody body = response.body();
            if (body == null) {
                throw new IllegalStateException(
                        "Empty response from Whisper API (HTTP " + response.code() + ")");
            }
            return parseText(body.string());
        } catch (IllegalStateException e) {
            throw e;
        } catch (IOException e) {
            throw new IllegalStateException("Whisper transcription failed", e);
        }
    }

    private String parseText(String json) {
        try {
            JsonNode root = MAPPER.readTree(json);
            if (root.has("error")) {
                throw new IllegalStateException("Whisper error: " + root.path("error").toString());
            }
            JsonNode textNode = root.get("text");
            if (textNode == null) {
                throw new IllegalStateException("No 'text' in Whisper response: " + json);
            }
            return textNode.asText();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Whisper response: " + json, e);
        }
    }
}

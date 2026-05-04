package job.agent.ai;

import okhttp3.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VoiceTranscriberTest {

    private static final String DUMMY_URL = "https://api.openai.com/v1/audio/transcriptions";

    @Test
    void returnsTranscribedTextFromWhisperResponse() throws Exception {
        OkHttpClient mockClient = clientThatReturns("{\"text\": \"купить молоко\"}");

        VoiceTranscriber transcriber = new VoiceTranscriber("test-key", mockClient);
        String result = transcriber.transcribe(new byte[]{1, 2, 3});

        assertThat(result).isEqualTo("купить молоко");
    }

    @Test
    void throwsWhenWhisperReturnsError() throws Exception {
        OkHttpClient mockClient = clientThatReturns("{\"error\": {\"message\": \"invalid audio\"}}");

        VoiceTranscriber transcriber = new VoiceTranscriber("test-key", mockClient);

        assertThatThrownBy(() -> transcriber.transcribe(new byte[]{1, 2, 3}))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Whisper error");
    }

    private OkHttpClient clientThatReturns(String responseBody) throws Exception {
        Response response = new Response.Builder()
                .request(new Request.Builder().url(DUMMY_URL).build())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(ResponseBody.create(responseBody, MediaType.parse("application/json")))
                .build();

        Call mockCall = mock(Call.class);
        when(mockCall.execute()).thenReturn(response);

        OkHttpClient mockClient = mock(OkHttpClient.class);
        when(mockClient.newCall(any())).thenReturn(mockCall);

        return mockClient;
    }
}

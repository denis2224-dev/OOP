package agent;

public class LMResponse {
    private final String answer;
    private final int promptTokens;
    private final int completionTokens;
    private final double elapsedSeconds;

    public LMResponse(String answer, int promptTokens, int completionTokens, double elapsedSeconds) {
        this.answer = answer;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.elapsedSeconds = elapsedSeconds;
    }

    public String getAnswer() {
        return answer;
    }

    public int getPromptTokens() {
        return promptTokens;
    }

    public int getCompletionTokens() {
        return completionTokens;
    }

    public double getElapsedSeconds() {
        return elapsedSeconds;
    }
}
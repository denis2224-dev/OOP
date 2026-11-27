import java.util.List;

public class Main {
    public static void main(String[] args) {
        Logger.setLevel(LogLevel.TRACE);

        Formatter patternFormatter = new PatternFormatter("[%l] %n: %m | %r");
        Sink console = new ConsoleSink();
        Sink both = new MultiSink(List.of(console, new FileSink("app.log")));

        Logger standalone = new Logger("Standalone", patternFormatter, console);
        standalone.info("Console logger ready");

        Logger demoLogger = new Logger("Demo", patternFormatter, both);
        Logger validatorLogger = new Logger("Parentheses", patternFormatter, both);

        ParenthesesValidator validator = new ParenthesesValidator(validatorLogger);
        String[] inputs = {"()", ")((()))", "(", "(())((()())())"};

        demoLogger.info("Pair found at % and %", 3, 7);
        demoLogger.info("Processed % items (100%% complete)", 80);
        demoLogger.info("Missing: % and %", 3);
        demoLogger.info("Extra: %", 3, 7);
        demoLogger.info("Ratio is 100%n");

        demoLogger.info("Checking sample inputs");
        for (String input : inputs) {
            validator.isValid(input);
        }

        Logger jsonLogger = new Logger("JsonDemo", new JsonFormatter(), both);
        jsonLogger.info("Checked %: \"yes\"\nPath: C:\\temp", "input");
    }
}
package logging.format;

final class MessageArguments {
    private MessageArguments() {
    }

    static String format(String message, Object[] args) {
        if (args.length == 0) {
            return message;
        }

        StringBuilder result = new StringBuilder();
        int nextArgument = 0;

        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);

            if (current != '%') {
                result.append(current);
            } else if (i + 1 < message.length() && message.charAt(i + 1) == '%') {
                result.append('%');
                i++;
            } else if (nextArgument < args.length) {
                result.append(args[nextArgument]);
                nextArgument++;
            } else {
                result.append('%');
            }
        }

        return result.toString();
    }
}

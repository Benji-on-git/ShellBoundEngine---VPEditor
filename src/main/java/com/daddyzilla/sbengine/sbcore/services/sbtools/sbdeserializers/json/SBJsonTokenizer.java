package com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

public class SBJsonTokenizer {
    private final String input;
    private int pos = 0;

    enum TokenType {
        LEFT_BRACE, RIGHT_BRACE, LEFT_BRACKET, RIGHT_BRACKET,
        COMMA, COLON,
        STRING, NUMBER,
        TRUE, FALSE, NULL,
        EOF
    }

    static class Token {
        final TokenType type;
        final String value; // for STRING and NUMBER

        Token(TokenType type, String value) {
            this.type = type;
            this.value = value;
        }
    }

    public SBJsonTokenizer(String input) {
        this.input = input.trim();
    }

    List<Token> tokenize() throws IOException {
        List<Token> tokens = new ArrayList<>();
        Token token;
        do {
            token = nextToken();
            tokens.add(token);
        } while (token.type != TokenType.EOF);
        return tokens;
    }

    private Token nextToken() throws IOException {
        skipWhitespace();
        if (pos >= input.length()) {
            return new Token(TokenType.EOF, null);
        }
        char c = input.charAt(pos);
        switch (c) {
            case '{': pos++; return new Token(TokenType.LEFT_BRACE, "{");
            case '}': pos++; return new Token(TokenType.RIGHT_BRACE, "}");
            case '[': pos++; return new Token(TokenType.LEFT_BRACKET, "[");
            case ']': pos++; return new Token(TokenType.RIGHT_BRACKET, "]");
            case ',': pos++; return new Token(TokenType.COMMA, ",");
            case ':': pos++; return new Token(TokenType.COLON, ":");
            case '"': return stringToken();
            default:
                if (isDigit(c) || c == '-') {
                    return numberToken();
                } else if (input.startsWith("true", pos)) {
                    pos += 4;
                    return new Token(TokenType.TRUE, "true");
                } else if (input.startsWith("false", pos)) {
                    pos += 5;
                    return new Token(TokenType.FALSE, "false");
                } else if (input.startsWith("null", pos)) {
                    pos += 4;
                    return new Token(TokenType.NULL, "null");
                } else {
                    throw new IOException("Unexpected character at position " + pos + ": " + c);
                }
        }
    }

    private void skipWhitespace() {
        while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
            pos++;
        }
    }

    private Token stringToken() throws IOException {
        pos++; // skip opening quote
        StringBuilder sb = new StringBuilder();
        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (c == '\\') {
                pos++;
                if (pos >= input.length()) {
                    throw new IOException("Unexpected end of string escape");
                }
                char escaped = input.charAt(pos);
                switch (escaped) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (pos + 4 >= input.length()) {
                            throw new IOException("Invalid unicode escape");
                        }
                        String hex = input.substring(pos + 1, pos + 5);
                        sb.append((char) Integer.parseInt(hex, 16));
                        pos += 4;
                        break;
                    default:
                        throw new IOException("Invalid escape character: \\" + escaped);
                }
            } else if (c == '"') {
                pos++;
                return new Token(TokenType.STRING, sb.toString());
            } else {
                sb.append(c);
            }
            pos++;
        }
        throw new IOException("Unterminated string");
    }

    private Token numberToken() {
        int start = pos;
        if (input.charAt(pos) == '-') pos++;
        while (pos < input.length() && isDigit(input.charAt(pos))) pos++;
        if (pos < input.length() && input.charAt(pos) == '.') {
            pos++;
            while (pos < input.length() && isDigit(input.charAt(pos))) pos++;
        }
        if (pos < input.length() && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
            pos++;
            if (pos < input.length() && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) pos++;
            while (pos < input.length() && isDigit(input.charAt(pos))) pos++;
        }
        String number = input.substring(start, pos);
        return new Token(TokenType.NUMBER, number);
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
}

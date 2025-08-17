package com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json;

import java.io.IOException;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonArrayData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonTokenizer.Token;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonTokenizer.TokenType;

public class SBJsonParser {
    private int pos = 0;
    private final List<SBJsonTokenizer.Token> tokens;

    public SBJsonParser(SBJsonTokenizer tokenizer) throws IOException {
        this.tokens = tokenizer.tokenize();
    }

    public SBJsonElementData parse() throws IOException {
        return parseValue();
    }

    public static SBJsonElementData parse(String input) throws IOException {
        SBJsonTokenizer tokenizer = new SBJsonTokenizer(input);
        SBJsonParser parser = new SBJsonParser(tokenizer);
        return parser.parse();
    }

    private SBJsonElementData parseValue() throws IOException {
        Token token = peek();
        switch (token.type) {
            case LEFT_BRACE: return parseObject();
            case LEFT_BRACKET: return parseArray();
            case STRING: return parseString();
            case NUMBER: return parseNumber();
            case TRUE: consume(); return new SBJsonPrimitiveData(true);
            case FALSE: consume(); return new SBJsonPrimitiveData(false);
            case NULL: consume(); return new SBJsonPrimitiveData("null");
            default:
                throw new IOException("Unexpected token " + token.type + " at position " + pos);
        }
    }

    private SBJsonObjectData parseObject() throws IOException {
        consume(); // consume '{'
        SBJsonObjectData obj = new SBJsonObjectData();

        if (peek().type == TokenType.RIGHT_BRACE) {
            consume(); // empty object '{}'
            return obj;
        }

        while (true) {
            Token keyToken = consume();
            if (keyToken.type != TokenType.STRING) {
                throw new IOException("Expected string key at position " + pos);
            }
            expect(TokenType.COLON);
            SBJsonElementData value = parseValue();
            obj.getMembers().put(keyToken.value, value);

            if (peek().type == TokenType.RIGHT_BRACE) {
                consume();
                break;
            }
            expect(TokenType.COMMA);
        }
        return obj;
    }

    private SBJsonArrayData parseArray() throws IOException {
        consume(); // consume '['
        SBJsonArrayData array = new SBJsonArrayData();

        if (peek().type == TokenType.RIGHT_BRACKET) {
            consume(); // empty array '[]'
            return array;
        }

        while (true) {
            SBJsonElementData value = parseValue();
            array.getElements().add(value);

            if (peek().type == TokenType.RIGHT_BRACKET) {
                consume();
                break;
            }
            expect(TokenType.COMMA);
        }
        return array;
    }

    private SBJsonPrimitiveData parseString() throws IOException {
        Token token = consume();
        if (token.type != TokenType.STRING) {
            throw new IOException("Expected STRING token at position " + pos);
        }
        return new SBJsonPrimitiveData(token.value);
    }

    private SBJsonPrimitiveData parseNumber() throws IOException {
        Token token = consume();
        if (token.type != TokenType.NUMBER) {
            throw new IOException("Expected NUMBER token at position " + pos);
        }
        return new SBJsonPrimitiveData(token.value);
    }

    private void expect(TokenType expected) throws IOException {
        Token token = consume();
        if (token.type != expected) {
            throw new IOException("Expected token " + expected + " but got " + token.type + " at position " + pos);
        }
    }

    private Token consume() throws IOException {
        if (pos >= tokens.size()) {
            throw new IOException("Unexpected end of JSON input");
        }
        return tokens.get(pos++);
    }

    private Token peek() throws IOException {
        if (pos >= tokens.size()) {
            throw new IOException("Unexpected end of JSON input");
        }
        return tokens.get(pos);
    }
}

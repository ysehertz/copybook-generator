package com.fuchen.copybookgenerator.service.dictionary;

import com.fuchen.copybookgenerator.model.ParsedToken;
import com.fuchen.copybookgenerator.model.ParsedTokenType;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CompactEnglishWordTokenizer {

    public List<ParsedToken> tokenize(String text) {
        List<ParsedToken> tokens = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return tokens;
        }

        for (int offset = 0; offset < text.length();) {
            int start = offset;
            int codePoint = text.codePointAt(offset);
            offset += Character.charCount(codePoint);

            if (isLatinWordChar(codePoint)) {
                while (offset < text.length()) {
                    int next = text.codePointAt(offset);
                    if (isLatinWordChar(next)) {
                        offset += Character.charCount(next);
                        continue;
                    }
                    if (isWordConnector(next) && hasLatinWordNeighbors(text, offset)) {
                        offset += Character.charCount(next);
                        int following = text.codePointAt(offset);
                        offset += Character.charCount(following);
                        continue;
                    }
                    break;
                }
                tokens.add(token(ParsedTokenType.LATIN_WORD, text.substring(start, offset)));
                continue;
            }

            ParsedTokenType type = isPunctuation(codePoint) ? ParsedTokenType.PUNCTUATION : ParsedTokenType.CJK_CHAR;
            tokens.add(token(type, text.substring(start, offset)));
        }

        return tokens;
    }

    private ParsedToken token(ParsedTokenType type, String text) {
        ParsedToken token = new ParsedToken();
        token.setType(type);
        token.setText(text);
        return token;
    }

    private boolean isLatinWordChar(int codePoint) {
        return isAsciiLetter(codePoint) || Character.isDigit(codePoint);
    }

    private boolean isAsciiLetter(int codePoint) {
        return (codePoint >= 'a' && codePoint <= 'z') || (codePoint >= 'A' && codePoint <= 'Z');
    }

    private boolean isWordConnector(int codePoint) {
        return codePoint == '-' || codePoint == '\'' || codePoint == '’';
    }

    private boolean hasLatinWordNeighbors(String text, int connectorOffset) {
        int connector = text.codePointAt(connectorOffset);
        int leftOffset = connectorOffset - Character.charCount(Character.codePointBefore(text, connectorOffset));
        int rightOffset = connectorOffset + Character.charCount(connector);
        if (leftOffset < 0 || rightOffset >= text.length()) {
            return false;
        }
        return isLatinWordChar(text.codePointAt(leftOffset))
                && isLatinWordChar(text.codePointAt(rightOffset));
    }

    private boolean isPunctuation(int codePoint) {
        return switch (codePoint) {
            case ',', '.', '!', '?', ':', ';', '(', ')', '[', ']', '{', '}', '/', '\\', '"', '“', '”' -> true;
            default -> false;
        };
    }
}

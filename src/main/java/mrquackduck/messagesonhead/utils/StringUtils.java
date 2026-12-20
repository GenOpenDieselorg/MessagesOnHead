package mrquackduck.messagesonhead.utils;

import java.util.ArrayList;
import java.util.List;

public class StringUtils {
    /**
     * Linia tekstu jako zakres [start, end) w tekście źródłowym oraz informacja,
     * czy na jej końcu należy dopisać "..." (osiągnięty limit znaków).
     */
    public record LineRange(int start, int end, boolean ellipsis) {
        public String apply(String text) {
            return text.substring(start, end) + (ellipsis ? "..." : "");
        }
    }

    public static List<String> splitTextIntoLines(String text, int charsPerLine, int symbolsLimit) {
        List<String> lines = new ArrayList<>();
        for (LineRange range : splitTextIntoLineRanges(text, charsPerLine, symbolsLimit)) {
            lines.add(range.apply(text));
        }
        return lines;
    }

    public static List<LineRange> splitTextIntoLineRanges(String text, int charsPerLine, int symbolsLimit) {
        List<LineRange> lines = new ArrayList<>();
        if (charsPerLine <= 0) charsPerLine = Integer.MAX_VALUE;

        int start = 0;
        int end = text.length();
        int totalChars = 0;

        while (start < end) {
            int remainingLength = end - start;

            // Check if we'll exceed the symbols limit with the next line
            if (symbolsLimit != -1 && totalChars + Math.min(remainingLength, charsPerLine) > symbolsLimit) {
                // Calculate how many characters we can still add
                int remainingSpace = symbolsLimit - totalChars;
                if (remainingSpace >= 3) {
                    // Add the last line with "..."
                    lines.add(new LineRange(start, start + remainingSpace - 3, true));
                } else if (!lines.isEmpty()) {
                    // Replace last few characters of the last line with "..."
                    LineRange last = lines.get(lines.size() - 1);
                    int newEnd = Math.max(last.start(), last.end() - 3);
                    lines.set(lines.size() - 1, new LineRange(last.start(), newEnd, true));
                }
                break;
            }

            if (remainingLength <= charsPerLine) {
                lines.add(new LineRange(start, end, false));
                break;
            }

            int lastSpaceIndex = text.lastIndexOf(' ', start + charsPerLine - 1);
            if (lastSpaceIndex < start) lastSpaceIndex = -1;
            else lastSpaceIndex -= start;

            int next;
            if (lastSpaceIndex == -1) {
                // No spaces found, force split at CHARS_PER_LINE
                lines.add(new LineRange(start, start + charsPerLine, false));
                totalChars += charsPerLine;
                next = start + charsPerLine;
            } else {
                // Split at last space
                lines.add(new LineRange(start, start + lastSpaceIndex, false));
                totalChars += lastSpaceIndex;
                next = start + lastSpaceIndex + 1;
            }

            // Odpowiednik trim() na pozostałym tekście
            while (next < end && Character.isWhitespace(text.charAt(next))) next++;
            while (end > next && Character.isWhitespace(text.charAt(end - 1))) end--;
            start = next;
        }

        return lines;
    }
}

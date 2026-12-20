package mrquackduck.messagesonhead.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;

/**
 * Tekst wiadomości z legacy kodami kolorów ({@code &a}, {@code &l}, {@code &#RRGGBB},
 * {@code &x&R&R&G&G&B&B}) rozbity na widoczne znaki.
 * <p>
 * Dzięki temu dzielenie na linie i limit znaków liczone są wyłącznie po widocznym tekście,
 * a każda linia dostaje kody kolorów aktywne w miejscu, w którym się zaczyna - kolor nie
 * "gubi się" przy przejściu do kolejnej linii i kody nie są rozcinane w połowie.
 */
public class LegacyText {
    private static final char CODE_CHAR = '&';
    private static final String FORMAT_CODES = "klmnoKLMNO";
    private static final String COLOR_CODES = "0123456789abcdefABCDEF";

    /** Serializer obsługujący zarówno {@code &a}, jak i {@code &#RRGGBB} oraz {@code &x&R&R&G&G&B&B}. */
    public static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character(CODE_CHAR)
            .hexCharacter('#')
            .hexColors()
            .build();

    private final String raw;
    private final String plain;
    /** Indeks w surowym tekście dla każdego widocznego znaku. */
    private final int[] rawIndexes;
    /** Kody kolorów/formatowania aktywne tuż przed każdym widocznym znakiem. */
    private final String[] activeCodes;

    private LegacyText(String raw, String plain, int[] rawIndexes, String[] activeCodes) {
        this.raw = raw;
        this.plain = plain;
        this.rawIndexes = rawIndexes;
        this.activeCodes = activeCodes;
    }

    public static LegacyText parse(String raw) {
        StringBuilder plain = new StringBuilder(raw.length());
        List<Integer> indexes = new ArrayList<>(raw.length());
        List<String> codes = new ArrayList<>(raw.length());
        String active = "";

        int i = 0;
        while (i < raw.length()) {
            int codeLength = codeLengthAt(raw, i);
            if (codeLength > 0) {
                String code = raw.substring(i, i + codeLength);
                char type = Character.toLowerCase(raw.charAt(i + 1));
                if (type == 'r') active = "";
                else if (FORMAT_CODES.indexOf(type) >= 0) active += code;
                else active = code; // Kolor resetuje formatowanie (tak jak w legacy)
                i += codeLength;
                continue;
            }

            plain.append(raw.charAt(i));
            indexes.add(i);
            codes.add(active);
            i++;
        }

        int[] rawIndexes = new int[indexes.size()];
        for (int j = 0; j < rawIndexes.length; j++) rawIndexes[j] = indexes.get(j);
        return new LegacyText(raw, plain.toString(), rawIndexes, codes.toArray(new String[0]));
    }

    /**
     * Usuwa z tekstu wszystkie poprawne kody kolorów i formatowania.
     */
    public static String strip(String raw) {
        return parse(raw).plain();
    }

    /**
     * Widoczny tekst, bez kodów kolorów.
     */
    public String plain() {
        return plain;
    }

    /**
     * Fragment surowego tekstu odpowiadający widocznym znakom [start, end), poprzedzony
     * kodami aktywnymi na jego początku. Kody stojące za ostatnim znakiem fragmentu
     * są pomijane - trafią do początku następnego fragmentu.
     */
    public String rawSlice(int start, int end) {
        if (start >= end) return "";
        return activeCodes[start] + raw.substring(rawIndexes[start], rawIndexes[end - 1] + 1);
    }

    /**
     * Zamienia fragment [start, end) na komponent z zachowaniem kolorów.
     */
    public Component toComponent(int start, int end, String suffix) {
        return SERIALIZER.deserialize(rawSlice(start, end) + suffix);
    }

    private static int codeLengthAt(String s, int i) {
        if (s.charAt(i) != CODE_CHAR || i + 1 >= s.length()) return 0;
        char next = s.charAt(i + 1);

        // &#RRGGBB
        if (next == '#') {
            return i + 8 <= s.length() && isHex(s, i + 2, i + 8) ? 8 : 0;
        }

        // &x&R&R&G&G&B&B
        if (next == 'x' || next == 'X') {
            if (i + 14 > s.length()) return 0;
            for (int j = i + 2; j < i + 14; j += 2) {
                if (s.charAt(j) != CODE_CHAR || COLOR_CODES.indexOf(s.charAt(j + 1)) < 0) return 0;
            }
            return 14;
        }

        if (COLOR_CODES.indexOf(next) >= 0 || FORMAT_CODES.indexOf(next) >= 0 || next == 'r' || next == 'R') return 2;
        return 0;
    }

    private static boolean isHex(String s, int from, int to) {
        for (int j = from; j < to; j++) {
            if (COLOR_CODES.indexOf(s.charAt(j)) < 0) return false;
        }
        return true;
    }
}

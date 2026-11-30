package dev.ultreon.controllerx.api.input.keyboard.keyboard;

import java.util.Locale;

public class KeyboardLayouts {
    private static final String MODIFIERS = "\uFF1B\uFF1C\uFF1E \uFF1F\uFF21\uFF22";

    public static final KeyboardLayout QWERTY = new KeyboardLayout(
            new char[][]{
                    {'`', '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '-', '=', '\b'},
                    {'\t', 'q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p', '[', ']', '\\'},
                    {'\f', 'a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l', ';', '\'', '\n'},
                    {0xff1d, 'z', 'x', 'c', 'v', 'b', 'n', 'm', ',', '.', '/', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'~', '!', '@', '#', '$', '%', '^', '&', '*', '(', ')', '_', '+', '\b'},
                    {'\t', 'Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P', '{', '}', '|'},
                    {'\f', 'A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L', ':', '"', '\n'},
                    {0xff1d, 'Z', 'X', 'C', 'V', 'B', 'N', 'M', '<', '>', '?', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {0, '¡', '²', '³', '¤', '€', '¼', '½', '¾', '‘', '’', '¥', '×', '\b'},
                    {'\t', 'ä', 'å', 'é', '®', 'þ', 'ü', 'ú', 'í', 'ó', 'ö', '«', '»', '¬'},
                    {'\f', 'á', 'ß', 'ð', 0, 0, 0, 0, 0, 'ø', '¶', '´', '\n'},
                    {0xff1d, 'æ', 0, '©', 0, 0, 'ñ', 0, 'ç', 0, '¿', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'`', '¹', 0, 0, '£', 0, 0, 0, 0, 0, 0, 0, '÷', '\b'},
                    {'\t', 'Ä', 'Å', 'É', 0, 'Þ', 'Ü', 'Ú', 'Í', 'Ó', 'Ö', 0, 0, '¦'},
                    {'\f', 'Á', '§', 'Ð', 0, 0, 0, 0, 0, 'Ø', '°', '¨', '\n'},
                    {0xff1d, 'Æ', 0, '¢', 0, 0, 'Ñ', 0, 'Ç', 0, 0, 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            }
    );

    public static final KeyboardLayout QWERTZ = new KeyboardLayout(
            new char[][]{
                    {'^', '1', '2', '3', '4', '5', '6', '7', '8', '9', '0', 'ß', '´', '\b'},
                    {'\t', 'q', 'w', 'e', 'r', 't', 'z', 'u', 'i', 'o', 'p', 'ü', '+', '\\'},
                    {'\f', 'a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l', 'ö', 'ä', '\n'},
                    {0xff1d, 'y', 'x', 'c', 'v', 'b', 'n', 'm', ',', '.', '-', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'°', '!', '"', '§', '$', '%', '&', '/', '(', ')', '=', '?', '`', '\b'},
                    {'\t', 'Q', 'W', 'E', 'R', 'T', 'Z', 'U', 'I', 'O', 'P', 'Ü', '*', '|'},
                    {'\f', 'A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L', 'Ö', 'Ä', '\n'},
                    {0xff1d, 'Y', 'X', 'C', 'V', 'B', 'N', 'M', ';', ':', '_', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'`', '¹', '²', '³', '¼', '½', '¾', '{', '[', ']', '}', '\\', '~', '\b'},
                    {'\t', '@', 0, '€', 0, 0, 0, 0, 0, 0, 0, '[', ']', 0},
                    {'\f', 0, 0, 0, 0, 0, 0, 0, 0, 0, '{', '}', '\n'},
                    {0xff1d, 0, 0, 0, 0, 0, 0, 0, 0, 0, '–', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'~', '¹', '²', '³', '¼', '½', '¾', '{', '[', ']', '}', '\\', '~', '\b'},
                    {'\t', '@', 0, '€', 0, 0, 0, 0, 0, 0, 0, '{', '}', 0},
                    {'\f', 0, 0, 0, 0, 0, 0, 0, 0, 0, '[', ']', '\n'},
                    {0xff1d, 0, 0, 0, 0, 0, 0, 0, 0, 0, '—', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            }
    );

    public static final KeyboardLayout AZERTY = new KeyboardLayout(
            new char[][]{
                    {'²', '&', 'é', '"', '\'', '(', '-', 'è', '_', 'ç', 'à', ')', '=', '\b'},
                    {'\t', 'a', 'z', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p', '^', '$', '\\'},
                    {'\f', 'q', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l', 'm', 'ù', '\n'},
                    {0xff1d, 'w', 'x', 'c', 'v', 'b', 'n', ',', ';', ':', '!', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'1', '2', '3', '4', '5', '6', '7', '8', '9', '0', '°', '+', '~', '\b'},
                    {'\t', 'A', 'Z', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P', '¨', '£', '|'},
                    {'\f', 'Q', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'Ù', '\n'},
                    {0xff1d, 'W', 'X', 'C', 'V', 'B', 'N', '?', '.', '/', '§', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'`', '¹', '²', '³', '¼', '½', '¾', '{', '[', ']', '}', '\\', '´', '\b'},
                    {'\t', 0, 0, '€', 0, 0, 0, 0, 0, 0, 0, '[', ']', 0},
                    {'\f', 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, '`', '\n'},
                    {0xff1d, 0, 0, 0, 0, 0, 0, 0, 0, 0, '¡', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            },
            new char[][]{
                    {'~', '¹', '²', '³', '¼', '½', '¾', '{', '[', ']', '}', '\\', '¨', '\b'},
                    {'\t', 0, 0, '€', 0, 0, 0, 0, 0, 0, 0, '{', '}', 0},
                    {'\f', 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, '~', '\n'},
                    {0xff1d, 0, 0, 0, 0, 0, 0, 0, 0, 0, '¿', 0xff20},
                    {0xff1b, 0xff1c, 0xff1e, ' ', 0xff1f, 0xff21, 0xff22}
            }
    );

    /** British English QWERTY (ISO). */
    public static final KeyboardLayout QWERTY_UK = layout(
            rows(
                    "¬1234567890-=\b",
                    "\tqwertyuiop[]#",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"£$%^&*()_+\b",
                    "\tQWERTYUIOP{}~",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** US Dvorak, optimized for English typing. */
    public static final KeyboardLayout DVORAK = layout(
            rows(
                    "`1234567890[]\b",
                    "\t',.pyfgcrl/=\\",
                    "\faoeuidhtns-\n",
                    "\uFF1D;qjkxbmwvz\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~!@#$%^&*(){}\b",
                    "\t\"<>PYFGCRL?+|",
                    "\fAOEUIDHTNS_\n",
                    "\uFF1D:QJKXBMWVZ\uFF20",
                    MODIFIERS
            )
    );

    /** Modern Colemak, designed as a comfortable QWERTY alternative. */
    public static final KeyboardLayout COLEMAK = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwfpgjluy;[]\\",
                    "\farstdhneio'\n",
                    "\uFF1Dzxcvbkm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~!@#$%^&*()_+\b",
                    "\tQWFPGJLUY:{}|",
                    "\fARSTDHNEIO\"\n",
                    "\uFF1DZXCVBKM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Spanish QWERTY (ES). */
    public static final KeyboardLayout QWERTY_ES = layout(
            rows(
                    "º1234567890'¡\b",
                    "\tqwertyuiopñ+*",
                    "\fasdfghjklç'\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "ª!\"·$%&/()=?¿\b",
                    "\tQWERTYUIOPÑ*°",
                    "\fASDFGHJKLÇ?\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Portuguese QWERTY (PT). */
    public static final KeyboardLayout QWERTY_PT = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjklçã\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~!@#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKLÇÃ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Brazilian Portuguese QWERTY (ABNT). */
    public static final KeyboardLayout QWERTY_BR = layout(
            rows(
                    "´1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjklçã\n",
                    "\uFF1Dzxcvbnm,.;\uFF20",
                    MODIFIERS
            ),
            rows(
                    "`!@#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKLÇÃ\n",
                    "\uFF1DZXCVBNM;:!\uFF20",
                    MODIFIERS
            )
    );

    /** Italian QWERTY. */
    public static final KeyboardLayout QWERTY_IT = layout(
            rows(
                    "\\1234567890'ì\b",
                    "\tqwertyuiopè+*",
                    "\fasdfghjklòà\n",
                    "\uFF1Dzxcvbnm,.;\uFF20",
                    MODIFIERS
            ),
            rows(
                    "|!\"£$%&/()=?^\b",
                    "\tQWERTYUIOPÈ*°",
                    "\fASDFGHJKLÒÀ\n",
                    "\uFF1DZXCVBNM;:!\uFF20",
                    MODIFIERS
            )
    );

    /** Belgian AZERTY, distinct from the French variant. */
    public static final KeyboardLayout AZERTY_BE = layout(
            rows(
                    "²&é\"'(-è_çà)=\b",
                    "\tazertyuiop^$\\",
                    "\fqsdfghjklmù\n",
                    "\uFF1Dwxcvbn,;:!\uFF20",
                    MODIFIERS
            ),
            rows(
                    "1234567890°+~\b",
                    "\tAZERTYUIOP¨£|",
                    "\fQSDFGHJKLMÙ\n",
                    "\uFF1DWXCVBN?./§\uFF20",
                    MODIFIERS
            )
    );

    /** Swiss German QWERTZ. */
    public static final KeyboardLayout QWERTZ_CH = layout(
            rows(
                    "^1234567890ß'\b",
                    "\tqwertzuiopüè\\",
                    "\fasdfghjklöä\n",
                    "\uFF1Dyxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%&'()=?`\b",
                    "\tQWERTZUIOPÜÈ|",
                    "\fASDFGHJKLÖÄ\n",
                    "\uFF1DYXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Swedish QWERTY. */
    public static final KeyboardLayout QWERTY_SE = layout(
            rows(
                    "§1234567890+'\b",
                    "\tqwertyuiopå¨\\",
                    "\fasdfghjklöä\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%&'()=?*\b",
                    "\tQWERTYUIOPÅ¨|",
                    "\fASDFGHJKLÖÄ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Norwegian QWERTY. */
    public static final KeyboardLayout QWERTY_NO = layout(
            rows(
                    "§1234567890+´\b",
                    "\tqwertyuiopå¨\\",
                    "\fasdfghjkløæ\n",
                    "\uFF1Dzxcvbnm,.;\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%&'()=?*\b",
                    "\tQWERTYUIOPÅ¨|",
                    "\fASDFGHJKLØÆ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Danish QWERTY. */
    public static final KeyboardLayout QWERTY_DA = layout(
            rows(
                    "§1234567890+´\b",
                    "\tqwertyuiopå¨\\",
                    "\fasdfghjklæø\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%&'()=?*\b",
                    "\tQWERTYUIOPÅ¨|",
                    "\fASDFGHJKLÆØ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Turkish Q layout. */
    public static final KeyboardLayout QWERTY_TR = layout(
            rows(
                    "\"1234567890-=\b",
                    "\tqwertyuiopğü\\",
                    "\fasdfghjklşi\n",
                    "\uFF1Dzxcvbnmöç,\uFF20",
                    MODIFIERS
            ),
            rows(
                    "´!@#$%^&*()_+\b",
                    "\tQWERTYUIOPĞÜ|",
                    "\fASDFGHJKLŞİ\n",
                    "\uFF1DZXCVBNMÖÇ;\uFF20",
                    MODIFIERS
            )
    );

    /** Russian ЙЦУКЕН layout. */
    public static final KeyboardLayout QWERTY_RU = layout(
            rows(
                    "ё1234567890-=\b",
                    "\tйцукенгшщзхъ\\",
                    "\fфывапролджэ\n",
                    "\uFF1Dячсмитьбю.\uFF20",
                    MODIFIERS
            ),
            rows(
                    "Ё~!\"№%?&*()_+\b",
                    "\tЙЦУКЕНГШЩЗХЪ|",
                    "\fФЫВАПРОЛДЖЭ\n",
                    "\uFF1DЯЧСМИТЬБЮ,\uFF20",
                    MODIFIERS
            )
    );

    /** Ukrainian ЙЦУКЕН layout. */
    public static final KeyboardLayout QWERTY_UA = layout(
            rows(
                    "ї1234567890-=\b",
                    "\tйцукенгшщзхї\\",
                    "\fфывапролджэ\n",
                    "\uFF1Dячсмитьбю.\uFF20",
                    MODIFIERS
            ),
            rows(
                    "Ї~!\"№%?&*()_+\b",
                    "\tЙЦУКЕНГШЩЗХЇ|",
                    "\fФЫВАПРОЛДЖЭ\n",
                    "\uFF1DЯЧСМИТЬБЮ,\uFF20",
                    MODIFIERS
            )
    );

    /** Greek QWERTY layout. */
    public static final KeyboardLayout QWERTY_GR = layout(
            rows(
                    ";1234567890-=\b",
                    "\tςερτυθιοπ[]\\'",
                    "\fασδφγηξκλ;'\n",
                    "\uFF1Dζχψωβνμ,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    ":!\"#$%^&*()_+\b",
                    "\tΣΕΡΤΥΘΙΟΠ{}|\"",
                    "\fΑΣΔΦΓΗΞΚΛ?'\n",
                    "\uFF1DΖΧΨΩΒΝΜ<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Polish programmer layout; AltGr produces the Polish letters. */
    public static final KeyboardLayout QWERTY_PL = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~!@#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            ),
            rows(
                    "`¹²³¤€¼½¾'[]~\b",
                    "\tqwertyuiop[]\\",
                    "\fąśdfghjłl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~¹²³¤€¼½¾\"{}~\b",
                    "\tQWERTYUIOP{}|",
                    "\fĄŚDFGHJŁL:\"\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Hungarian QWERTZ layout. */
    public static final KeyboardLayout QWERTZ_HU = layout(
            rows(
                    "´1234567890-=\b",
                    "\tqwertzuiopéõ\\",
                    "\fasdfghjklóö\n",
                    "\uFF1Dyxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "`!\"#$%&'()=+_\b",
                    "\tQWERTZUIOPÉÕ|",
                    "\fASDFGHJKLÓÖ\n",
                    "\uFF1DYXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );


    private record Entry(String name, KeyboardLayout layout) {
    }

    private static final Entry[] ENTRIES = {
            new Entry("QWERTY", QWERTY),
            new Entry("QWERTZ", QWERTZ),
            new Entry("AZERTY", AZERTY),
            new Entry("QWERTY_UK", QWERTY_UK),
            new Entry("DVORAK", DVORAK),
            new Entry("COLEMAK", COLEMAK),
            new Entry("QWERTY_ES", QWERTY_ES),
            new Entry("QWERTY_PT", QWERTY_PT),
            new Entry("QWERTY_BR", QWERTY_BR),
            new Entry("QWERTY_IT", QWERTY_IT),
            new Entry("AZERTY_BE", AZERTY_BE),
            new Entry("QWERTZ_CH", QWERTZ_CH),
            new Entry("QWERTY_SE", QWERTY_SE),
            new Entry("QWERTY_NO", QWERTY_NO),
            new Entry("QWERTY_DA", QWERTY_DA),
            new Entry("QWERTY_TR", QWERTY_TR),
            new Entry("QWERTY_RU", QWERTY_RU),
            new Entry("QWERTY_UA", QWERTY_UA),
            new Entry("QWERTY_GR", QWERTY_GR),
            new Entry("QWERTY_PL", QWERTY_PL),
            new Entry("QWERTZ_HU", QWERTZ_HU)
    };

    private static KeyboardLayout layout(char[][] lower, char[][] upper) {
        return new KeyboardLayout(lower, upper);
    }

    private static KeyboardLayout layout(char[][] lower, char[][] upper,
                                         char[][] alt, char[][] altUpper) {
        return new KeyboardLayout(lower, upper, alt, altUpper);
    }

    private static char[][] rows(String... rows) {
        char[][] result = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            result[i] = rows[i].toCharArray();
        }
        return result;
    }

    public static String[] names() {
        String[] names = new String[ENTRIES.length];
        for (int i = 0; i < ENTRIES.length; i++) {
            names[i] = ENTRIES[i].name();
        }
        return names;
    }

    public static KeyboardLayout byName(String name) {
        if (name == null) return QWERTY;

        String key = name.toUpperCase(Locale.ROOT);
        for (Entry entry : ENTRIES) {
            if (entry.name().equals(key)) return entry.layout();
        }
        return QWERTY;
    }
}

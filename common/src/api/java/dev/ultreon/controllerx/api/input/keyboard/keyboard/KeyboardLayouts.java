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


    /** Dutch QWERTY. */
    public static final KeyboardLayout QWERTY_NL = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            ),
            rows(
                    "\u0000¡²³¤€¼½¾‘’¥×\b",
                    "\tqw€rtyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¡¹²³€¼½¾‘’¥×÷\b",
                    "\tQW€RTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Finnish QWERTY. */
    public static final KeyboardLayout QWERTY_FI = layout(
            rows(
                    "§1234567890+'\b",
                    "\tqwertyuiopå¨\\",
                    "\fasdfghjklöä\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%^&*()=?\b",
                    "\tQWERTYUIOPÅ¨|",
                    "\fASDFGHJKLÖÄ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Icelandic QWERTY. */
    public static final KeyboardLayout QWERTY_IS = layout(
            rows(
                    "°1234567890-'\b",
                    "\tqwertyuiopóð\\",
                    "\fasdfghjklæþ\n",
                    "\uFF1Dzxcvbnm,.;\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_?\b",
                    "\tQWERTYUIOPÓÐ|",
                    "\fASDFGHJKLÆÞ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Irish QWERTY. */
    public static final KeyboardLayout QWERTY_IE = layout(
            rows(
                    "¬1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "`!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Austrian QWERTZ. */
    public static final KeyboardLayout QWERTZ_AT = layout(
            rows(
                    "^1234567890ß´\b",
                    "\tqwertzuiopü+\\",
                    "\fasdfghjklöä\n",
                    "\uFF1Dyxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"§$%&/()=?`\b",
                    "\tQWERTZUIOPÜ*|",
                    "\fASDFGHJKLÖÄ\n",
                    "\uFF1DYXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Czech QWERTZ. */
    public static final KeyboardLayout QWERTZ_CZ = layout(
            rows(
                    "˝1234567890-=\b",
                    "\tqwertzuiopú+é",
                    "\fasdfghjklňš\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%^&*()_+\b",
                    "\tQWERTZUIOPÚ+É",
                    "\fASDFGHJKLŇŠ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Slovak QWERTZ. */
    public static final KeyboardLayout QWERTZ_SK = layout(
            rows(
                    "˝1234567890-=\b",
                    "\tqwertzuiopú+é",
                    "\fasdfghjklôš\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%^&*()_+\b",
                    "\tQWERTZUIOPÚ+É",
                    "\fASDFGHJKLÔŠ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Slovenian QWERTZ. */
    public static final KeyboardLayout QWERTZ_SI = layout(
            rows(
                    "˝1234567890-=\b",
                    "\tqwertzuiopšđ\\",
                    "\fasdfghjklčž\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "°!\"#$%^&*()_+\b",
                    "\tQWERTZUIOPŠĐ|",
                    "\fASDFGHJKLČŽ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Croatian QWERTZ. */
    public static final KeyboardLayout QWERTZ_HR = layout(
            rows(
                    "¬1234567890-=\b",
                    "\tqwertzuiopšđ\\",
                    "\fasdfghjklčć\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "`!\"#$%^&*()_+\b",
                    "\tQWERTZUIOPŠĐ|",
                    "\fASDFGHJKLČĆ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Romanian QWERTY. */
    public static final KeyboardLayout QWERTY_RO = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Bulgarian QWERTY. */
    public static final KeyboardLayout QWERTY_BG = layout(
            rows(
                    "ё1234567890-=\b",
                    "\tйцукенгшщзхъ\\",
                    "\fфывапролджэ\n",
                    "\uFF1Dячсмитьбю.\uFF20",
                    MODIFIERS
            ),
            rows(
                    "Ё!\"#$%^&*()_+\b",
                    "\tЙЦУКЕНГШЩЗХЪ|",
                    "\fФЫВАПРОЛДЖЭ\n",
                    "\uFF1DЯЧСМИТьБЮ,\uFF20",
                    MODIFIERS
            )
    );

    /** Macedonian QWERTY. */
    public static final KeyboardLayout QWERTY_MK = layout(
            rows(
                    "ё1234567890-=\b",
                    "\tйцукенгшщзхъ\\",
                    "\fфывапролджэ\n",
                    "\uFF1Dячсмитьбю.\uFF20",
                    MODIFIERS
            ),
            rows(
                    "Ё!\"#$%^&*()_+\b",
                    "\tЙЦУКЕНГШЩЗХЪ|",
                    "\fФЫВАПРОЛДЖК\n",
                    "\uFF1DЯЧСМИТьБЮ,\uFF20",
                    MODIFIERS
            )
    );

    /** Albanian QWERTY. */
    public static final KeyboardLayout QWERTY_AL = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Estonian QWERTY. */
    public static final KeyboardLayout QWERTY_ET = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjklöä\n",
                    "\uFF1Dzxcvbnm,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKLÖÄ\n",
                    "\uFF1DZXCVBNM;:_\uFF20",
                    MODIFIERS
            )
    );

    /** Latvian QWERTY. */
    public static final KeyboardLayout QWERTY_LV = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Lithuanian QWERTY. */
    public static final KeyboardLayout QWERTY_LT = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Hebrew QWERTY. */
    public static final KeyboardLayout QWERTY_IL = layout(
            rows(
                    ";1234567890-=\b",
                    "\tשדגכעיחלךף,ץ\\",
                    "\fזסבהנמצתוםן\n",
                    "\uFF1Dקרטאבגדהוז\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~!\"#$%^&*()_+\b",
                    "\tשדגכעיחלךף,ץ\\",
                    "\fזסבהנמצתוםן\n",
                    "\uFF1Dקרטאבגדהוז\uFF20",
                    MODIFIERS
            )
    );

    /** Arabic QWERTY. */
    public static final KeyboardLayout QWERTY_AR = layout(
            rows(
                    "؛1234567890-=\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمكط\n",
                    "\uFF1Dئءؤرىلةىةو\uFF20",
                    MODIFIERS
            ),
            rows(
                    "؟!\"#$%^&*()_+\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمكط\n",
                    "\uFF1Dئءؤرىلةىةو\uFF20",
                    MODIFIERS
            )
    );

    /** Persian QWERTY. */
    public static final KeyboardLayout QWERTY_FA = layout(
            rows(
                    "؛1234567890-=\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمكط\n",
                    "\uFF1Dپچژگلاىةور\uFF20",
                    MODIFIERS
            ),
            rows(
                    "؟!\"#$%^&*()_+\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمكط\n",
                    "\uFF1Dپچژگلاىةور\uFF20",
                    MODIFIERS
            )
    );

    /** Turkish F layout. */
    public static final KeyboardLayout QWERTY_TR_F = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiopğü\\",
                    "\fasdfghjklşİ\n",
                    "\uFF1Dzxcvbnm,.ı\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOPĞÜ|",
                    "\fASDFGHJKLŞİ\n",
                    "\uFF1DZXCVBNM;:I\uFF20",
                    MODIFIERS
            )
    );

    /** Belarusian QWERTY. */
    public static final KeyboardLayout QWERTY_BY = layout(
            rows(
                    "ё1234567890-=\b",
                    "\tйцукенгшщзхъ\\",
                    "\fфывапролджэ\n",
                    "\uFF1Dячсмитьбю.\uFF20",
                    MODIFIERS
            ),
            rows(
                    "Ё!\"#$%^&*()_+\b",
                    "\tЙЦУКЕНГШЩЗХЎ|",
                    "\fФЫВАПРОЛДЖЭ\n",
                    "\uFF1DЯЧСМІТьБЮ,\uFF20",
                    MODIFIERS
            )
    );

    /** Kazakh QWERTY. */
    public static final KeyboardLayout QWERTY_KZ = layout(
            rows(
                    "ё1234567890-=\b",
                    "\tйцукенгшщзхъ\\",
                    "\fфывапролджэ\n",
                    "\uFF1Dячсмитьбю.\uFF20",
                    MODIFIERS
            ),
            rows(
                    "Ё!\"#$%^&*()_+\b",
                    "\tЙЦУКЕНГШЩЗХЪ|",
                    "\fҐЫВАПРОЛДЖЭ\n",
                    "\uFF1DЯЧСМИТьБЮ,\uFF20",
                    MODIFIERS
            )
    );

    /** Uzbek QWERTY. */
    public static final KeyboardLayout QWERTY_UZ = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Armenian QWERTY. */
    public static final KeyboardLayout QWERTY_AM = layout(
            rows(
                    "`1234567890-=\b",
                    "\tքվեռտրցոգշճ\u0000\\",
                    "\fադֆգհջկլձ;'\n",
                    "\uFF1Dզխծթնմ,.;-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tքվեռտրցոգշճ\u0000\\",
                    "\fադֆգհջկլձ;'\n",
                    "\uFF1Dզխծթնմ,.;-\uFF20",
                    MODIFIERS
            )
    );

    /** Georgian QWERTY. */
    public static final KeyboardLayout QWERTY_KA = layout(
            rows(
                    "`1234567890-=\b",
                    "\tქწერტყუიოპძღ\\",
                    "\fასდფგჰჯკლ;:\n",
                    "\uFF1Dზხცვბნმ,.-\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tქწერტყუიოპძღ\\",
                    "\fასდფგჰჯკლ;:\n",
                    "\uFF1Dზხცვბნმ,.-\uFF20",
                    MODIFIERS
            )
    );

    /** Japanese JIS QWERTY. */
    public static final KeyboardLayout QWERTY_JP = layout(
            rows(
                    "1234567890-^¥\b",
                    "\tqwertyuiop@[\\",
                    "\fasdfghjkl;]\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "!\"#$%^&*()=+*\b",
                    "\tQWERTYUIOP@[\\",
                    "\fASDFGHJKL;]\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Japanese Kana (JIS). */
    public static final KeyboardLayout KANA_JP = layout(
            rows(
                    "\u0000ぬふあうえおやゆほへただ\b",
                    "\tたていすかんなにらせゐゑっ",
                    "\fちとしはきくまのりれゔ\n",
                    "\uFF1Dつさそひこみもねるめ\uFF20",
                    MODIFIERS
            ),
            rows(
                    "\u0000ヌフアウエオヤユホヘタダ\b",
                    "\tタテイスカンナニラセヰヱっ",
                    "\fチトシハキクマノリレゔ\n",
                    "\uFF1Dツサソヒコミモねルメ\uFF20",
                    MODIFIERS
            )
    );

    /** Korean Hangul (2-set). */
    public static final KeyboardLayout HANGUL_KR = layout(
            rows(
                    "`1234567890-=\b",
                    "\tㅂㅈㅇㄱㅅㅫㅗㅑㅏㅍ[]\\",
                    "\fㅍㄴㅇㅒㅎㅗㅓㅏㅣ;'\n",
                    "\uFF1Dㅋㅌㅊㅔㅿㅳㅩ,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tㅱㅲㆁㄲㅆㅫㅗㅑㅠㅡ{}|",
                    "\fㅍㄴㅇㅒㅎㅗㅓㅏㅣ:\"\n",
                    "\uFF1Dㅋㅌㅊㅔㅿㅳㅩ<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Korean QWERTY. */
    public static final KeyboardLayout QWERTY_KR = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬₩\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Chinese Zhuyin. */
    public static final KeyboardLayout QWERTY_TW = layout(
            rows(
                    "`1234567890-=\b",
                    "\tㄅㄉˇㄓʹㄢㄮㄦㄪˋ[]\\",
                    "\fㄆㄊㄋㄌㄽㄧㄭㄔㄕ;'\n",
                    "\uFF1Dㄖㄗㄘㄧㄨㄩㄛㄜㄝㄥ\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tㄅㄉˇㄓʹㄢㄮㄦㄪˋ[]\\",
                    "\fㄆㄊㄋㄌㄽㄧㄭㄔㄕ;'\n",
                    "\uFF1Dㄖㄗㄘㄧㄨㄩㄛㄜㄝㄥ\uFF20",
                    MODIFIERS
            )
    );

    /** Chinese Pinyin QWERTY. */
    public static final KeyboardLayout QWERTY_CN = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Thai QWERTY. */
    public static final KeyboardLayout QWERTY_TH = layout(
            rows(
                    "ๅ1234567890-=\b",
                    "\t้ไำพัะโใิี่๐\\",
                    "\fกขวคงจฉชซญฎ\n",
                    "\uFF1Dพมยรลวศษหฬ\uFF20",
                    MODIFIERS
            ),
            rows(
                    "ๅ!\"#$%^&*()_+\b",
                    "\t้ไำพัะโใิี่๐\\",
                    "\fกขวคงจฉชซญฎ\n",
                    "\uFF1Dพมยรลวศษหฬ\uFF20",
                    MODIFIERS
            )
    );

    /** Vietnamese QWERTY. */
    public static final KeyboardLayout QWERTY_VN = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM<>?\uFF20",
                    MODIFIERS
            )
    );

    /** Hindi Devanagari. */
    public static final KeyboardLayout QWERTY_IN = layout(
            rows(
                    "`1234567890-=\b",
                    "\tौैाीू।॥অ[]\u0000\u0000\\",
                    "\fकखगघङचछजझ;'\n",
                    "\uFF1Dटठडढणतदधन\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tौैाीू।॥অ[]\u0000\u0000\\",
                    "\fकखगघङचछजझ;'\n",
                    "\uFF1Dटठडढणतदधन\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Bengali QWERTY. */
    public static final KeyboardLayout QWERTY_BN = layout(
            rows(
                    "`1234567890-=\b",
                    "\tৌৈাীু।॥অ[]\u0000\u0000\\",
                    "\fকখগঘঙচছজঝ;'\n",
                    "\uFF1Dটঠডঢণতদধন\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tৌৈাীু।॥অ[]\u0000\u0000\\",
                    "\fকখগঘঙচছজঝ;'\n",
                    "\uFF1Dটঠডঢণতদধন\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Tamil QWERTY. */
    public static final KeyboardLayout QWERTY_TA = layout(
            rows(
                    "`1234567890-=\b",
                    "\tொைாீு்[]\u0000\u0000\u0000\u0000\\",
                    "\fகஙசஜஞடணதப;'\n",
                    "\uFF1Dமயரவழளறனர\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tொைாீு்[]\u0000\u0000\u0000\u0000\\",
                    "\fகஙசஜஞடணதப;'\n",
                    "\uFF1Dமயரவழளறனர\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Telugu QWERTY. */
    public static final KeyboardLayout QWERTY_TE = layout(
            rows(
                    "`1234567890-=\b",
                    "\tౌైాీు।॥[]\u0000\u0000\u0000\\",
                    "\fకఖగఘఙచఛజఝ;'\n",
                    "\uFF1Dటఠడఢణతదధన\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tౌైాీు।॥[]\u0000\u0000\u0000\\",
                    "\fకఖగఘఙచఛజఝ;'\n",
                    "\uFF1Dటఠడఢణతదధన\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Malayalam QWERTY. */
    public static final KeyboardLayout QWERTY_ML = layout(
            rows(
                    "`1234567890-=\b",
                    "\tൌൈാീു।॥[]\u0000\u0000\u0000\\",
                    "\fകഖഗഘങചഛജഝ;'\n",
                    "\uFF1Dടഠഡഢണതദധന\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tൌൈാീു।॥[]\u0000\u0000\u0000\\",
                    "\fകഖഗഘങചഛജഝ;'\n",
                    "\uFF1Dടഠഡഢണതദധന\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Sinhala QWERTY. */
    public static final KeyboardLayout QWERTY_LK = layout(
            rows(
                    "`1234567890-=\b",
                    "\t්පබවඳ।॥[]\u0000\u0000\u0000\\",
                    "\fකඛගඝඞඟචඡජ;'\n",
                    "\uFF1Dටඨඩඪණඬථදධ\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\t්පබවඳ।॥[]\u0000\u0000\u0000\\",
                    "\fකඛගඝඞඟචඡජ;'\n",
                    "\uFF1Dටඨඩඪණඬථදධ\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Nepali QWERTY. */
    public static final KeyboardLayout QWERTY_NP = layout(
            rows(
                    "`1234567890-=\b",
                    "\tौैाीू।॥অ[]\u0000\u0000\\",
                    "\fकखगघङचछजझ;'\n",
                    "\uFF1Dटठडढणतदधन\u0000\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tौैाीू।॥অ[]\u0000\u0000\\",
                    "\fकखगघङचछजझ;'\n",
                    "\uFF1Dटठडढणतदधन\u0000\uFF20",
                    MODIFIERS
            )
    );

    /** Urdu QWERTY. */
    public static final KeyboardLayout QWERTY_PK = layout(
            rows(
                    "؛1234567890-=\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمکط\n",
                    "\uFF1Dپچژگلاىةور\uFF20",
                    MODIFIERS
            ),
            rows(
                    "؟!\"#$%^&*()_+\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمکط\n",
                    "\uFF1Dپچژگلاىةور\uFF20",
                    MODIFIERS
            )
    );

    /** Pashto QWERTY. */
    public static final KeyboardLayout QWERTY_AF = layout(
            rows(
                    "؛1234567890-=\b",
                    "\tپچژگغعهخحجقف\\",
                    "\fشسيبلاتنمکط\n",
                    "\uFF1Dځڊږڞلاىةور\uFF20",
                    MODIFIERS
            ),
            rows(
                    "؟!\"#$%^&*()_+\b",
                    "\tپچژگغعهخحجقف\\",
                    "\fشسيبلاتنمکط\n",
                    "\uFF1Dځڊږڞلاىةور\uFF20",
                    MODIFIERS
            )
    );

    /** Kurdish QWERTY. */
    public static final KeyboardLayout QWERTY_KU = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Uyghur QWERTY. */
    public static final KeyboardLayout QWERTY_UG = layout(
            rows(
                    "؛1234567890-=\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمکط\n",
                    "\uFF1Dپچژگلاىةور\uFF20",
                    MODIFIERS
            ),
            rows(
                    "؟!\"#$%^&*()_+\b",
                    "\tضصثقفغعهخحجد\\",
                    "\fشسيبلاتنمکط\n",
                    "\uFF1Dپچژگلاىةور\uFF20",
                    MODIFIERS
            )
    );

    /** Canadian Multilingual. */
    public static final KeyboardLayout QWERTY_CA = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Canadian French QWERTY. */
    public static final KeyboardLayout QWERTY_CA_FR = layout(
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

    /** Latin American Spanish QWERTY. */
    public static final KeyboardLayout QWERTY_MX = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Argentine QWERTY. */
    public static final KeyboardLayout QWERTY_AR_ES = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqwertyuiop[]\\",
                    "\fasdfghjkl;'\n",
                    "\uFF1Dzxcvbnm,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "¬!\"#$%^&*()_+\b",
                    "\tQWERTYUIOP{}|",
                    "\fASDFGHJKL:\"\n",
                    "\uFF1DZXCVBNM;:?\uFF20",
                    MODIFIERS
            )
    );

    /** Workman. */
    public static final KeyboardLayout WORKMAN = layout(
            rows(
                    "`1234567890-=\b",
                    "\tqdrwbjfup;[]\\",
                    "\fashtgyneoi'\n",
                    "\uFF1Dzxmcvkl,./\uFF20",
                    MODIFIERS
            ),
            rows(
                    "~!@#$%^&*()_+\b",
                    "\tQDRWBJFUP:{}|",
                    "\fASHTGYNEOI\"\n",
                    "\uFF1DZXMCVKL<>?\uFF20",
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
            new Entry("QWERTZ_HU", QWERTZ_HU),
            new Entry("QWERTY_NL", QWERTY_NL),
            new Entry("QWERTY_FI", QWERTY_FI),
            new Entry("QWERTY_IS", QWERTY_IS),
            new Entry("QWERTY_IE", QWERTY_IE),
            new Entry("QWERTZ_AT", QWERTZ_AT),
            new Entry("QWERTZ_CZ", QWERTZ_CZ),
            new Entry("QWERTZ_SK", QWERTZ_SK),
            new Entry("QWERTZ_SI", QWERTZ_SI),
            new Entry("QWERTZ_HR", QWERTZ_HR),
            new Entry("QWERTY_RO", QWERTY_RO),
            new Entry("QWERTY_BG", QWERTY_BG),
            new Entry("QWERTY_MK", QWERTY_MK),
            new Entry("QWERTY_AL", QWERTY_AL),
            new Entry("QWERTY_ET", QWERTY_ET),
            new Entry("QWERTY_LV", QWERTY_LV),
            new Entry("QWERTY_LT", QWERTY_LT),
            new Entry("QWERTY_IL", QWERTY_IL),
            new Entry("QWERTY_AR", QWERTY_AR),
            new Entry("QWERTY_FA", QWERTY_FA),
            new Entry("QWERTY_TR_F", QWERTY_TR_F),
            new Entry("QWERTY_BY", QWERTY_BY),
            new Entry("QWERTY_KZ", QWERTY_KZ),
            new Entry("QWERTY_UZ", QWERTY_UZ),
            new Entry("QWERTY_AM", QWERTY_AM),
            new Entry("QWERTY_KA", QWERTY_KA),
            new Entry("QWERTY_JP", QWERTY_JP),
            new Entry("KANA_JP", KANA_JP),
            new Entry("HANGUL_KR", HANGUL_KR),
            new Entry("QWERTY_KR", QWERTY_KR),
            new Entry("QWERTY_TW", QWERTY_TW),
            new Entry("QWERTY_CN", QWERTY_CN),
            new Entry("QWERTY_TH", QWERTY_TH),
            new Entry("QWERTY_VN", QWERTY_VN),
            new Entry("QWERTY_IN", QWERTY_IN),
            new Entry("QWERTY_BN", QWERTY_BN),
            new Entry("QWERTY_TA", QWERTY_TA),
            new Entry("QWERTY_TE", QWERTY_TE),
            new Entry("QWERTY_ML", QWERTY_ML),
            new Entry("QWERTY_LK", QWERTY_LK),
            new Entry("QWERTY_NP", QWERTY_NP),
            new Entry("QWERTY_PK", QWERTY_PK),
            new Entry("QWERTY_AF", QWERTY_AF),
            new Entry("QWERTY_KU", QWERTY_KU),
            new Entry("QWERTY_UG", QWERTY_UG),
            new Entry("QWERTY_CA", QWERTY_CA),
            new Entry("QWERTY_CA_FR", QWERTY_CA_FR),
            new Entry("QWERTY_MX", QWERTY_MX),
            new Entry("QWERTY_AR_ES", QWERTY_AR_ES),
            new Entry("WORKMAN", WORKMAN)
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

/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.support;

import java.util.Objects;

// RFC 3492
public final class Punycode {
    private static final int BASE = 36;
    private static final int T_MIN = 1;
    private static final int T_MAX = 26;
    private static final int SKEW = 38;
    private static final int DAMP = 700;
    private static final int INITIAL_BIAS = 72;
    private static final int INITIAL_N = 0x80;
    private static final char DELIMITER = '-';

    private Punycode() {}

    /**
     * Encodes a Unicode string into a Punycode payload (without the "xn--" prefix).
     */
    public static String encode(String input) {
        Objects.requireNonNull(input, "input must not be null");

        int[] codePoints = input.codePoints().toArray();
        int inputLength = codePoints.length;

        int n = INITIAL_N;
        int delta = 0;
        int bias = INITIAL_BIAS;

        StringBuilder output = new StringBuilder();

        // copy basic code points
        int b = 0;
        for (int cp : codePoints) {
            if (isBasic(cp)) {
                output.append((char) cp);
                b++;
            }
        }

        int h = output.length();
        if (b > 0) {
            output.append(DELIMITER);
        }

        // encoding loop
        while (h < inputLength) {
            int m = Integer.MAX_VALUE;
            for (int cp : codePoints) {
                if (cp >= n && cp < m) {
                    m = cp;
                }
            }

            int hPlusOne = h + 1;
            int diff = m - n;
            if (diff > (Integer.MAX_VALUE - delta) / hPlusOne) {
                throw new IllegalArgumentException("Punycode overflow");
            }
            delta += diff * hPlusOne;
            n = m;

            for (int cp : codePoints) {
                if (cp < n) {
                    delta++;
                    if (delta < 0) {
                        throw new IllegalArgumentException("Punycode overflow");
                    }
                } else if (cp == n) {
                    int q = delta;
                    for (int k = BASE; ; k += BASE) {
                        int t = threshold(k, bias);
                        if (q < t) {
                            break;
                        }
                        int qMinusT = q - t;
                        int baseMinusT = BASE - t;
                        output.append(encodeDigit(t + (qMinusT % baseMinusT)));
                        q = qMinusT / baseMinusT;
                    }

                    output.append(encodeDigit(q));
                    bias = adapt(delta, hPlusOne, h == b);
                    delta = 0;
                    h++;
                }
            }

            delta++;
            n++;
        }

        return output.toString();
    }

    /**
     * Decodes a Punycode payload (without the "xn--" prefix) into a Unicode string.
     */
    public static String decode(String input) {
        Objects.requireNonNull(input, "input must not be null");

        int n = INITIAL_N;
        int i = 0;
        int bias = INITIAL_BIAS;

        int lastDelimiter = input.lastIndexOf(DELIMITER);
        StringBuilder output = new StringBuilder();

        // copy basic code points up to the last delimiter
        if (lastDelimiter >= 0) {
            for (int j = 0; j < lastDelimiter; j++) {
                char c = input.charAt(j);
                if (!isBasic(c)) {
                    throw new IllegalArgumentException("Non-basic character in basic section");
                }
                output.append(c);
            }
        }

        int in = (lastDelimiter >= 0) ? lastDelimiter + 1 : 0;
        int len = input.length();

        // main decoding loop
        while (in < len) {
            int oldi = i;
            int w = 1;

            for (int k = BASE; ; k += BASE) {
                if (in >= len) {
                    throw new IllegalArgumentException("Bad Punycode input: truncated digit");
                }
                int digit = decodeDigit(input.charAt(in++));
                if (digit > (Integer.MAX_VALUE - i) / w) {
                    throw new IllegalArgumentException("Punycode overflow");
                }
                i += digit * w;

                int t = threshold(k, bias);
                if (digit < t) {
                    break;
                }
                int baseMinusT = BASE - t;
                if (w > Integer.MAX_VALUE / baseMinusT) {
                    throw new IllegalArgumentException("Punycode overflow");
                }
                w *= baseMinusT;
            }

            int outCodePoints = output.codePointCount(0, output.length()) + 1;
            bias = adapt(i - oldi, outCodePoints, oldi == 0);

            int div = i / outCodePoints;
            if (div > Integer.MAX_VALUE - n) {
                throw new IllegalArgumentException("Punycode code point overflow");
            }
            n += div;
            i %= outCodePoints;

            if (!Character.isValidCodePoint(n)) {
                throw new IllegalArgumentException("Invalid Unicode code point: " + n);
            }

            int charIndex = offsetByCodePoints(output, i);
            output.insert(charIndex, Character.toChars(n));
            i++;
        }

        return output.toString();
    }

    private static int adapt(int delta, int numPoints, boolean firstTime) {
        delta = firstTime ? (delta / DAMP) : (delta / 2);
        delta += delta / numPoints;

        int k = 0;
        int limit = ((BASE - T_MIN) * T_MAX) / 2;
        while (delta > limit) {
            delta /= BASE - T_MIN;
            k += BASE;
        }
        return k + (((BASE - T_MIN + 1) * delta) / (delta + SKEW));
    }

    private static int threshold(int k, int bias) {
        if (k <= bias) return T_MIN;
        if (k >= bias + T_MAX) return T_MAX;
        return k - bias;
    }

    private static boolean isBasic(int codePoint) {
        return codePoint < 0x80;
    }

    private static int decodeDigit(char c) {
        if (c >= '0' && c <= '9') return c - '0' + 26;
        if (c >= 'A' && c <= 'Z') return c - 'A';
        if (c >= 'a' && c <= 'z') return c - 'a';
        throw new IllegalArgumentException("Invalid Punycode digit: " + c);
    }

    private static char encodeDigit(int d) {
        if (d < 26) return (char) ('a' + d);
        if (d < 36) return (char) ('0' + (d - 26));
        throw new IllegalArgumentException("Invalid Punycode digit value: " + d);
    }

    private static int offsetByCodePoints(CharSequence seq, int codePointOffset) {
        int idx = 0;
        for (int i = 0; i < codePointOffset; i++) {
            idx += Character.charCount(Character.codePointAt(seq, idx));
        }
        return idx;
    }
}


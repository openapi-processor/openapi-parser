/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.support;

public class HostnameValidatorSimple implements HostnameValidator {
    private static final String ACE_PREFIX = "xn--";

    @Override
    public boolean validate(String hostname) {
        String[] labels = hostname.split ("\\.", -1);
        if (labels.length == 0) {
            return false;
        }

        for (String label : labels) {
            if (label.isEmpty()) {
                return false;
            }

            if (!isValidLabel(label))
                return false;

            if (hasAcePrefix(label)) {

                if(true) {
                    // strip prefix
                    String payload = label.substring(4);

                    try {
                        Punycode.decode(payload);
                        return true;

                    } catch (IllegalArgumentException e) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private boolean isValidLabel(String value) {
        if (!value.codePoints().allMatch(this::isValidChar)) {
            return false;
        }

        if (value.startsWith("-") || value.endsWith("-")) {
            return false;
        }

        return value.length() <= 63;
    }

    private boolean hasAcePrefix(String value) {
        return value.regionMatches(true, 0, ACE_PREFIX, 0, 4);
    }

    private boolean isValidChar (int c) {
        return isNumber (c) || isLetter (c) || isDash (c);
    }

    private boolean isNumber (int c) {
        return c >= 48 && c <= 57;
    }

    private boolean isLetter (int c) {
        return (c >= 65 && c <= 90) || (c >= 97 && c <= 122);
    }

    private boolean isDash (int c) {
        return c == 45;
    }
}

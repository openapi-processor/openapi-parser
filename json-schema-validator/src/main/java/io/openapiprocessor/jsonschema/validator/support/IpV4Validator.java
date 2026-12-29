/*
 * Copyright 2022 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.support;

/**
 * Validate IPv4 address in "dotted-quad" notation.
 * Based on <a href="https://datatracker.ietf.org/doc/html/rfc2673">rfc2673</a>
 */
public class IpV4Validator {
    private final String ip;

    public IpV4Validator (String ipv4) {
        this.ip = ipv4;
    }

    public boolean validate () {
        // netmask
        if (ip.contains ("/")) {
            return false;
        }

        String[] bytes = ip.split ("\\.", -1);
        if (bytes.length != 4) {
            return false;
        }

        for (String value : bytes) {
            // only ascii characters
            if (!value.codePoints().allMatch(c -> c < 128)) {
                return false;
            }

            // no leading zeros
            if (value.length () > 1 && value.startsWith ("0")) {
                return false;
            }

            // no plus sign
            if (value.length () > 1 && value.startsWith ("+")) {
                return false;
            }

            ValidInt bInt = ValidInt.parse (value);
            if (!bInt.isInRange (0, 255)) {
                return false;
            }
        }

        return true;
    }
}

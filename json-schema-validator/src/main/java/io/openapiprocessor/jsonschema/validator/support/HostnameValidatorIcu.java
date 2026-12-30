/*
 * Copyright 2026 https://github.com/openapi-processor/openapi-parser
 * PDX-License-Identifier: Apache-2.0
 */

package io.openapiprocessor.jsonschema.validator.support;

import com.ibm.icu.text.IDNA;

public class HostnameValidatorIcu implements HostnameValidator {
    private static final int MAX_HOSTNAME_LENGTH = 253;

    private static IDNA idna;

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
        }

        var idna = IDNA.getUTS46Instance(
                IDNA.DEFAULT
                    | IDNA.USE_STD3_RULES
                    | IDNA.CHECK_BIDI
                    | IDNA.CHECK_CONTEXTJ
                    | IDNA.CHECK_CONTEXTO);

        var asciiInfo = new IDNA.Info();
        var asciiOut = new StringBuilder();
        idna.nameToASCII(hostname, asciiOut, asciiInfo);

        if (asciiInfo.hasErrors()) {
            return false;
        }

        return asciiOut.length() <= MAX_HOSTNAME_LENGTH;
    }
}

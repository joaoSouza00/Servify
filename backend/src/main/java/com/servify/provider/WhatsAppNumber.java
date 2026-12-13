package com.servify.provider;

import java.util.Optional;
import java.util.regex.Pattern;

/** RN04: celular brasileiro, guardado em E.164 (+5551999999999). */
final class WhatsAppNumber {

    private static final Pattern E164_BR_MOBILE = Pattern.compile("^\\+55[1-9]{2}9\\d{8}$");

    private WhatsAppNumber() {
    }

    /** Aceita formatos comuns, como "(51) 99999-9999" ou "+55 51 99999-9999". */
    static Optional<String> normalize(String input) {
        if (input == null) {
            return Optional.empty();
        }
        String digits = input.replaceAll("\\D", "");
        if (digits.length() == 11) {
            digits = "55" + digits;
        }
        String number = "+" + digits;
        return E164_BR_MOBILE.matcher(number).matches() ? Optional.of(number) : Optional.empty();
    }
}

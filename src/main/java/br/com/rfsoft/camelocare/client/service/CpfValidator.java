package br.com.rfsoft.camelocare.client.service;

import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;

final class CpfValidator {

    private CpfValidator() {
    }

    static String normalize(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new BusinessValidationException("CPF é obrigatório.");
        }
        String digits = cpf.strip().replace(".", "").replace("-", "");
        if (!digits.matches("[0-9]{11}") || digits.chars().distinct().count() == 1
                || checkDigit(digits, 9) != digits.charAt(9) - '0'
                || checkDigit(digits, 10) != digits.charAt(10) - '0') {
            throw new BusinessValidationException("CPF inválido.");
        }
        return digits;
    }

    private static int checkDigit(String digits, int length) {
        int sum = 0;
        for (int index = 0; index < length; index++) {
            sum += (digits.charAt(index) - '0') * (length + 1 - index);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}

package com.clinica.agenda_exames.util;

public class CpfValidator {

    public static String limpar(String cpf) {
        if (cpf == null) {
            return "";
        }
        return cpf.replaceAll("\\D", "");
    }

    public static boolean isValido(String cpfLimpo) {
        if (cpfLimpo == null || cpfLimpo.length() != 11) {
            return false;
        }

        String primeiroDigito = String.valueOf(cpfLimpo.charAt(0));
        if (cpfLimpo.equals(primeiroDigito.repeat(11))) {
            return false;
        }

        int primeiroVerificador = calcularDigito(cpfLimpo, 9, 10);
        int segundoVerificador = calcularDigito(cpfLimpo, 10, 11);

        int decimoDigito = Character.getNumericValue(cpfLimpo.charAt(9));
        int decimoPrimeiroDigito = Character.getNumericValue(cpfLimpo.charAt(10));

        return primeiroVerificador == decimoDigito && segundoVerificador == decimoPrimeiroDigito;
    }

    private static int calcularDigito(String cpf, int quantidadeDigitos, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < quantidadeDigitos; i++) {
            int digito = Character.getNumericValue(cpf.charAt(i));
            soma += digito * (pesoInicial - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
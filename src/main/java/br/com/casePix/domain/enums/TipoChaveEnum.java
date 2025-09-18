package br.com.casePix.domain.enums;

public enum TipoChaveEnum {
    CELULAR,
    EMAIL,
    CPF,
    CNPJ,
    ALEATORIA;

    public static boolean contains(String value) {
        try {
            TipoChaveEnum.valueOf(value);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}

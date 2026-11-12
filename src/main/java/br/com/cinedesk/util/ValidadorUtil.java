package br.com.cinedesk.util;

public final class ValidadorUtil {

    private ValidadorUtil(){

    }

    public static boolean vazio(String texto){
        if (texto == null || texto.isBlank()){
            return true;
        }else {
            return false;
        }
    }

    public static String somenteDigitos(String texto){
        if (texto == null){
            return "";
        }
        return texto.replaceAll("\\D", "");
    }

    // Recebe o CPF só com números e confere os dois dígitos verificadores
    public static boolean cpfValido(String cpf){
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1){
            return false;
        }
        for (int pos = 9; pos <= 10; pos++){
            int soma = 0;
            for (int i = 0; i < pos; i++){
                soma += (cpf.charAt(i) - '0') * (pos + 1 - i);
            }
            int digito = (soma * 10) % 11;
            if (digito == 10){
                digito = 0;
            }
            if (digito != cpf.charAt(pos) - '0'){
                return false;
            }
        }
        return true;
    }

    // Recebe o telefone só com números: DDD + 8 ou 9 dígitos
    public static boolean telefoneValido(String telefone){
        return telefone != null && telefone.matches("\\d{10,11}");
    }

    public static boolean emailValido(String email){
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }
}

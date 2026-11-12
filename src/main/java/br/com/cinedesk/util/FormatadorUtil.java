package br.com.cinedesk.util;

import java.math.BigDecimal;
import java.util.Locale;

public final class FormatadorUtil {
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");

    private FormatadorUtil(){

    }

    public static  String decimal(BigDecimal valor){
        return String.format(BRASIL, "%,.2f", valor);
    }

    public static String moeda(BigDecimal valor){
        return "R$ " + decimal(valor);
    }

    // 12345678909 -> 123.456.789-09
    public static String cpf(String cpf){
        if (cpf == null || cpf.length() != 11){
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    // 11987654321 -> (11) 98765-4321 | 1134567890 -> (11) 3456-7890
    public static String telefone(String telefone){
        if (telefone == null || (telefone.length() != 10 && telefone.length() != 11)){
            return telefone;
        }
        int meio = telefone.length() - 4;
        return "(" + telefone.substring(0, 2) + ") " + telefone.substring(2, meio) + "-" + telefone.substring(meio);
    }
}

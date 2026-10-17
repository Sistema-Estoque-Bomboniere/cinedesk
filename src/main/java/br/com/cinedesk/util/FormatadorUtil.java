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
}

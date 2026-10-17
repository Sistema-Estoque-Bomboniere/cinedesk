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
}

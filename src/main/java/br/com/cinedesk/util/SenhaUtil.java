package br.com.cinedesk.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

//o papel dessa classe eh de criptografar a senha do admin/funcionario!

//aqui vai ser usado o hash, que basicamente ele transforma a senha em um codigo embaralhado q eh usado para criptografar

public final class SenhaUtil {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";  // esse eh o nome do metodo de hash que o java vai usar
    private static final int ITERACOES = 210_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH = 256;

    private SenhaUtil(){

    }

    public static String gerarHash(char[] senha){
        byte[] salt = new byte[TAMANHO_SALT];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcular(senha, salt, ITERACOES);

        String saltTexto = Base64.getEncoder().encodeToString(salt);
        String hashTexto = Base64.getEncoder().encodeToString(hash);
        return ITERACOES + ":" + (saltTexto) + ":" + (hashTexto);
    }

    public static boolean verificar(char[] senha, String hashSalvo){
        String[] partes = hashSalvo.split(":");

        int iteracoes = Integer.parseInt(partes[0]);
        byte[] salt = Base64.getDecoder().decode(partes[1]);
        byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);

        byte[] hashCalculado = calcular(senha, salt, iteracoes);

        return MessageDigest.isEqual(hashCalculado, hashEsperado);
    }

    private static byte[] calcular(char[]senha, byte[]salt, int iteracoes){
        PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, TAMANHO_HASH);

        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        }catch (GeneralSecurityException e){
            throw new IllegalStateException("PBKDF2 indisponivel", e);
        }finally {
            spec.clearPassword();
        }
    }
}

package br.edu.ifsp.labreserva.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * S01: hash de senha com PBKDF2 (PBKDF2WithHmacSHA256) e salt aleatório de 16 bytes.
 * Formato armazenado em usuarios.senha_hash: salt:hash, ambos em Base64.
 */
public final class SenhaHasher {

    private static final int ITERACOES = 65_536;
    private static final int TAMANHO_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SenhaHasher() {}

    public static String gerar(String senha) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(senha.toCharArray(), salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /** Compara em tempo constante (MessageDigest.isEqual). Hash malformado conta como senha errada. */
    public static boolean confere(String senha, String armazenado) {
        if (senha == null || armazenado == null) return false;
        String[] partes = armazenado.split(":");
        if (partes.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            return MessageDigest.isEqual(esperado, pbkdf2(senha.toCharArray(), salt));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] senha, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao gerar hash de senha", e);
        }
    }

    /** Gera o hash de uma senha para colar no schema.sql: java SenhaHasher.java minhaSenha */
    public static void main(String[] args) {
        System.out.println(gerar(args.length > 0 ? args[0] : "senha123"));
    }
}

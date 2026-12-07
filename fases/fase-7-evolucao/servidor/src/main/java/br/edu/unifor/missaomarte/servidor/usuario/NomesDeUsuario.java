package br.edu.unifor.missaomarte.servidor.usuario;

import java.util.Locale;

/** Regras de nome compartilhadas pelo cadastro e pelo login. */
public final class NomesDeUsuario {

    /** 3 a 16 letras (com acento), números, "_" ou "-". Sem espaço. */
    public static final String PADRAO = "^[\\p{L}\\p{N}_-]{3,16}$";

    private NomesDeUsuario() {
    }

    /** Forma usada para comparar nomes: sem espaços nas pontas e em minúsculas. */
    public static String normalizar(String nome) {
        return nome == null ? "" : nome.strip().toLowerCase(Locale.ROOT);
    }
}

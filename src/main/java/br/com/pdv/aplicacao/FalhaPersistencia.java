package br.com.pdv.aplicacao;

public final class FalhaPersistencia extends RuntimeException {
    public FalhaPersistencia(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

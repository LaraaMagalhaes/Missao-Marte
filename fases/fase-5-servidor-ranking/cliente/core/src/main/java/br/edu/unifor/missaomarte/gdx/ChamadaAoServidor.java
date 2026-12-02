package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.application.servidor.RespostaServidor;
import java.util.Optional;

/**
 * Estado de uma chamada ao servidor vista por uma tela: ainda não feita, carregando, pronta ou
 * com falha. A tela desenha conforme o estado e nunca fica em branco esperando a rede.
 *
 * <p>Cada {@link #iniciar} abre uma tentativa nova; resposta de uma tentativa antiga (o jogador
 * apertou "Tentar de novo" antes de a primeira voltar) é ignorada. Java puro, testado sem janela.
 */
public final class ChamadaAoServidor<T> {

    public enum Estado { OCIOSA, CARREGANDO, PRONTA, FALHOU }

    private Estado estado = Estado.OCIOSA;
    private T valor;
    private FalhaServidor falha;
    private int tentativa;

    /** Nova tentativa. A resposta devolvida deve ser passada à porta do servidor. */
    public RespostaServidor<T> iniciar() {
        return iniciar(() -> { });
    }

    /** Como {@link #iniciar()}, executando {@code aoTerminar} depois de guardar o resultado. */
    public RespostaServidor<T> iniciar(Runnable aoTerminar) {
        int esta = ++tentativa;
        estado = Estado.CARREGANDO;
        valor = null;
        falha = null;
        return new RespostaServidor<>() {
            @Override
            public void sucesso(T recebido) {
                if (esta == tentativa && estado == Estado.CARREGANDO) {
                    valor = recebido;
                    estado = Estado.PRONTA;
                    aoTerminar.run();
                }
            }

            @Override
            public void falha(FalhaServidor recebida) {
                if (esta == tentativa && estado == Estado.CARREGANDO) {
                    falha = recebida;
                    estado = Estado.FALHOU;
                    aoTerminar.run();
                }
            }
        };
    }

    /** Volta a ociosa e descarta qualquer resposta ainda a caminho (o jogador mudou de ideia). */
    public void limpar() {
        tentativa++;
        estado = Estado.OCIOSA;
        valor = null;
        falha = null;
    }

    public Estado estado() {
        return estado;
    }

    public boolean ocupada() {
        return estado == Estado.CARREGANDO;
    }

    public boolean pronta() {
        return estado == Estado.PRONTA;
    }

    public boolean falhou() {
        return estado == Estado.FALHOU;
    }

    public Optional<T> valor() {
        return Optional.ofNullable(valor);
    }

    public Optional<FalhaServidor> falha() {
        return Optional.ofNullable(falha);
    }

    /** Falhou por conexão ou erro do servidor, e repetir a mesma chamada pode dar certo. */
    public boolean podeTentarDeNovo() {
        return falhou() && falha.podeTentarDeNovo();
    }
}

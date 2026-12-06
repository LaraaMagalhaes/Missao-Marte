package br.edu.unifor.missaomarte.application.servidor;

import java.util.Objects;

/**
 * Regra de trocar de servidor: o token só vale no servidor que o emitiu, então mudar o endereço
 * encerra a sessão. A sessão sai <b>antes</b> da troca, para o pedido de logout ir ao servidor
 * antigo. Salvar o mesmo endereço que já está em uso não desconecta ninguém.
 */
public final class TrocaDeServidor {

    private final ServidorEscolhido escolhido;
    private final ContaDoJogador conta;

    public TrocaDeServidor(ServidorEscolhido escolhido, ContaDoJogador conta) {
        this.escolhido = Objects.requireNonNull(escolhido, "escolhido");
        this.conta = Objects.requireNonNull(conta, "conta");
    }

    /** Salva o novo endereço. Devolve true se havia uma sessão e ela foi encerrada. */
    public boolean trocarPara(EnderecoServidor novo) {
        boolean saiu = sairSeMudar(novo);
        escolhido.salvar(novo);
        return saiu;
    }

    /** Volta ao padrão do lançador. Devolve true se havia uma sessão e ela foi encerrada. */
    public boolean restaurarPadrao() {
        boolean saiu = sairSeMudar(escolhido.padrao());
        escolhido.restaurarPadrao();
        return saiu;
    }

    private boolean sairSeMudar(EnderecoServidor destino) {
        if (destino.equals(escolhido.atual()) || !conta.conectado()) {
            return false;
        }
        conta.sair();
        return true;
    }
}

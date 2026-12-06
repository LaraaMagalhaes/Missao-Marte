package br.edu.unifor.missaomarte.android;

import android.os.Bundle;
import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import br.edu.unifor.missaomarte.application.servidor.ServidorEscolhido;
import br.edu.unifor.missaomarte.gdx.MissaoMarteJogo;
import br.edu.unifor.missaomarte.gdx.ModoDeEntrada;
import br.edu.unifor.missaomarte.gdx.plataforma.PreferenciasLibgdx;
import br.edu.unifor.missaomarte.gdx.rede.ServidorHttp;
import br.edu.unifor.missaomarte.infrastructure.ranking.RepositorioRankingJson;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Optional;
import java.util.Random;

/**
 * Ponto de entrada do Android (composition root), o equivalente ao {@code LancadorDesktop}.
 *
 * <p>Monta as mesmas peças do desktop, trocando só o que depende do aparelho: o ranking local
 * do convidado vai para a pasta privada do app ({@code getFilesDir()}), que outros apps não leem
 * e que é apagada quando o jogo é desinstalado.
 */
public class AndroidLauncher extends AndroidApplication {

    /** No emulador, 10.0.2.2 é o computador onde ele roda (onde está o servidor). */
    private static final String SERVIDOR_PADRAO = "http://10.0.2.2:8080";

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        Clock relogio = Clock.systemDefaultZone();
        Path arquivoRanking = getFilesDir().toPath().resolve("ranking.json");

        // O endereço salvo no jogo (tela "Servidor") vale mais que o padrão embutido no APK.
        ServidorEscolhido servidor = new ServidorEscolhido(PreferenciasLibgdx.doJogo(),
                Optional.of(EnderecoServidor.deUrl(SERVIDOR_PADRAO)));
        ServidorHttp http = new ServidorHttp(servidor::atual);

        MissaoMarteJogo jogo = new MissaoMarteJogo(
                new MissaoFactory(new Random()),
                new ServicoRanking(new RepositorioRankingJson(arquivoRanking), relogio),
                relogio,
                new ContaDoJogador(http),
                servidor,
                http,
                ModoDeEntrada.celular());

        AndroidApplicationConfiguration configuracao = new AndroidApplicationConfiguration();
        // Esconde as barras do sistema; um deslize na borda as mostra de volta.
        configuracao.useImmersiveMode = true;
        // O jogo não usa sensores: desligados, economizam bateria.
        configuracao.useAccelerometer = false;
        configuracao.useCompass = false;
        initialize(jogo, configuracao);
    }
}

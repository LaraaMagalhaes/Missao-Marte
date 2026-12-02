package br.edu.unifor.missaomarte.servidor.ranking;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Ranking global. Protegido pelo interceptor como todo {@code /api/**}. */
@RestController
@RequestMapping("/api/ranking")
@Tag(name = "Ranking")
public class RankingController {

    private final ServicoRanking servico;

    public RankingController(ServicoRanking servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Top 10: a melhor vitória de cada jogador")
    public List<LinhaRanking> top10() {
        return servico.top10();
    }
}

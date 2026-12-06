package br.edu.unifor.missaomarte.tools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Desenha o ícone do aplicativo Android só com formas (nada copiado de terceiros): céu escuro
 * com estrelas, Marte na parte de baixo e a nave subindo. Grava um PNG por densidade de tela.
 *
 * <p>Executar com {@code gradlew :tools:gerarIcone}. As estrelas usam semente fixa, então o
 * mesmo código gera sempre o mesmo arquivo.
 */
public final class GeradorDeIcone {

    /** Densidades do Android e o tamanho do ícone de lançador em cada uma, em pixels. */
    private static final Map<String, Integer> DENSIDADES = new LinkedHashMap<>();

    static {
        DENSIDADES.put("mipmap-mdpi", 48);
        DENSIDADES.put("mipmap-hdpi", 72);
        DENSIDADES.put("mipmap-xhdpi", 96);
        DENSIDADES.put("mipmap-xxhdpi", 144);
        DENSIDADES.put("mipmap-xxxhdpi", 192);
    }

    private GeradorDeIcone() {
    }

    public static void main(String[] args) throws IOException {
        Path res = Path.of(args.length > 0 ? args[0] : "android/src/main/res");
        for (Map.Entry<String, Integer> densidade : DENSIDADES.entrySet()) {
            Path pasta = Files.createDirectories(res.resolve(densidade.getKey()));
            Path arquivo = pasta.resolve("ic_launcher.png");
            ImageIO.write(desenhar(densidade.getValue()), "png", arquivo.toFile());
            System.out.println("ícone gravado: " + arquivo);
        }
    }

    /** Desenha em 192 x 192 e reduz para o tamanho pedido, o que suaviza as bordas. */
    static BufferedImage desenhar(int tamanho) {
        int base = 192;
        BufferedImage grande = new BufferedImage(base, base, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = grande.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fundo: quadrado de cantos arredondados com degradê do roxo-escuro ao azul-noite.
        RoundRectangle2D fundo = new RoundRectangle2D.Float(4, 4, base - 8, base - 8, 44, 44);
        g.setPaint(new GradientPaint(0, 0, new Color(0x1B, 0x10, 0x3A), 0, base, new Color(0x06, 0x0B, 0x24)));
        g.fill(fundo);
        g.setClip(fundo);

        Random estrelas = new Random(7);
        for (int i = 0; i < 28; i++) {
            float raio = 1f + estrelas.nextFloat() * 2.2f;
            g.setColor(new Color(1f, 1f, 1f, 0.45f + estrelas.nextFloat() * 0.55f));
            g.fill(new Ellipse2D.Float(estrelas.nextInt(base), estrelas.nextInt(base / 2 + 30), raio, raio));
        }

        // Marte: um círculo grande cortado pela borda de baixo, com duas crateras.
        g.setPaint(new GradientPaint(0, 120, new Color(0xF2, 0x8A, 0x3C), 0, base, new Color(0xA8, 0x3A, 0x1E)));
        g.fill(new Ellipse2D.Float(-40, 128, 272, 200));
        g.setColor(new Color(0x8C, 0x2E, 0x18, 200));
        g.fill(new Ellipse2D.Float(40, 150, 26, 12));
        g.fill(new Ellipse2D.Float(120, 162, 18, 9));

        // Nave: corpo branco apontando para cima, janela azul, aletas laranja e chama.
        Path2D chama = new Path2D.Float();
        chama.moveTo(84, 128);
        chama.lineTo(96, 162);
        chama.lineTo(108, 128);
        chama.closePath();
        g.setColor(new Color(0xFF, 0xC8, 0x3D));
        g.fill(chama);

        Path2D corpo = new Path2D.Float();
        corpo.moveTo(96, 30);
        corpo.curveTo(122, 58, 122, 100, 112, 128);
        corpo.lineTo(80, 128);
        corpo.curveTo(70, 100, 70, 58, 96, 30);
        corpo.closePath();
        g.setColor(new Color(0xF4, 0xF6, 0xFF));
        g.fill(corpo);

        g.setColor(new Color(0xE8, 0x6A, 0x24));
        Path2D aletaEsquerda = new Path2D.Float();
        aletaEsquerda.moveTo(80, 100);
        aletaEsquerda.lineTo(60, 132);
        aletaEsquerda.lineTo(82, 126);
        aletaEsquerda.closePath();
        g.fill(aletaEsquerda);
        Path2D aletaDireita = new Path2D.Float();
        aletaDireita.moveTo(112, 100);
        aletaDireita.lineTo(132, 132);
        aletaDireita.lineTo(110, 126);
        aletaDireita.closePath();
        g.fill(aletaDireita);

        g.setColor(new Color(0x3F, 0xC8, 0xFF));
        g.fill(new Ellipse2D.Float(86, 64, 20, 20));
        g.setColor(new Color(0x10, 0x30, 0x60));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Float(86, 64, 20, 20));
        g.dispose();

        BufferedImage icone = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D reduzir = icone.createGraphics();
        reduzir.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        reduzir.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        reduzir.drawImage(grande, 0, 0, tamanho, tamanho, null);
        reduzir.dispose();
        return icone;
    }
}

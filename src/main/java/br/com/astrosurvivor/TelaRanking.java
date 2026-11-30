
package br.com.astrosurvivor;

import java.util.List;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

public class TelaRanking {

    private final Node node = new Node("TelaRanking");

    private final RankingManager rankingManager;

    private Geometry botaoVoltar;
    private BitmapText textoVazio;

    private final BitmapText[] posicoes = new BitmapText[10];
    private final BitmapText[] nicks = new BitmapText[10];
    private final BitmapText[] niveis = new BitmapText[10];
    private final BitmapText[] scores = new BitmapText[10];

    private boolean visivel = false;

    private final ColorRGBA ciano =
            new ColorRGBA(0.10f, 0.82f, 1f, 1f);

    private final ColorRGBA branco =
            new ColorRGBA(0.84f, 0.94f, 1f, 1f);

    private final ColorRGBA dourado =
            new ColorRGBA(1f, 0.78f, 0.20f, 1f);

    private final ColorRGBA prata =
            new ColorRGBA(0.75f, 0.84f, 0.91f, 1f);

    private final ColorRGBA bronze =
            new ColorRGBA(0.85f, 0.52f, 0.28f, 1f);

    private final ColorRGBA fundoPainel =
            new ColorRGBA(0.015f, 0.045f, 0.075f, 0.98f);

    private final ColorRGBA fundoCard =
            new ColorRGBA(0.025f, 0.085f, 0.13f, 0.96f);

    private final float larguraPainel;
    private final float alturaPainel;
    private final float painelX;
    private final float painelY;

    public TelaRanking(
            AssetManager assets,
            BitmapFont fonte,
            RankingManager rankingManager,
            float larguraTela,
            float alturaTela) {

        this.rankingManager = rankingManager;

        larguraPainel = Math.min(940f, larguraTela * 0.84f);
        alturaPainel = Math.min(640f, alturaTela * 0.88f);

        painelX = (larguraTela - larguraPainel) / 2f;
        painelY = (alturaTela - alturaPainel) / 2f;

        criarFundo(assets, larguraTela, alturaTela);
        criarPainel(assets);
        criarCabecalho(fonte, assets);
        criarTabela(assets, fonte);
        criarBotaoVoltar(assets, fonte);

        node.setCullHint(Node.CullHint.Always);
    }

    // ======================================================
    // FUNDO
    // ======================================================

    private void criarFundo(
            AssetManager assets,
            float largura,
            float altura) {

        node.attachChild(criarRetangulo(
                assets,
                "FundoEscurecido",
                largura,
                altura,
                0,
                0,
                new ColorRGBA(0f, 0.008f, 0.025f, 0.78f),
                10
        ));
    }

    // ======================================================
    // PAINEL
    // ======================================================

    private void criarPainel(AssetManager assets) {

        node.attachChild(criarRetangulo(
                assets,
                "PainelPrincipal",
                larguraPainel,
                alturaPainel,
                painelX,
                painelY,
                fundoPainel,
                11
        ));

        ColorRGBA borda =
                new ColorRGBA(0.04f, 0.55f, 0.78f, 0.95f);

        float e = 3f;

        node.attachChild(criarRetangulo(
                assets, "BordaSuperior",
                larguraPainel, e,
                painelX, painelY + alturaPainel - e,
                borda, 12
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaInferior",
                larguraPainel, e,
                painelX, painelY,
                borda, 12
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaEsquerda",
                e, alturaPainel,
                painelX, painelY,
                borda, 12
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaDireita",
                e, alturaPainel,
                painelX + larguraPainel - e, painelY,
                borda, 12
        ));
    }

    // ======================================================
    // CABECALHO
    // ======================================================

    private void criarCabecalho(
            BitmapFont fonte,
            AssetManager assets) {

        adicionarTexto(
                fonte,
                "ASTRO SURVIVOR // DATABASE",
                17,
                ciano,
                painelX + 35f,
                painelY + alturaPainel - 35f,
                16
        );

        adicionarTexto(
                fonte,
                "RECORDS ONLINE",
                14,
                new ColorRGBA(0.25f, 1f, 0.65f, 1f),
                painelX + larguraPainel - 180f,
                painelY + alturaPainel - 35f,
                16
        );

        node.attachChild(criarRetangulo(
                assets,
                "LinhaCabecalho",
                larguraPainel - 70f,
                2f,
                painelX + 35f,
                painelY + alturaPainel - 65f,
                ciano,
                15
        ));

        BitmapText titulo = adicionarTexto(
                fonte,
                "RANKING GLOBAL",
                40,
                branco,
                0,
                0,
                16
        );

        centralizar(
                titulo,
                painelX + larguraPainel / 2f,
                painelY + alturaPainel - 80f
        );

        BitmapText subtitulo = adicionarTexto(
                fonte,
                "OS MELHORES PILOTOS DA GALAXIA",
                14,
                ciano,
                0,
                0,
                16
        );

        centralizar(
                subtitulo,
                painelX + larguraPainel / 2f,
                painelY + alturaPainel - 130f
        );
    }

    // ======================================================
    // TABELA
    // ======================================================

    private void criarTabela(
            AssetManager assets,
            BitmapFont fonte) {

        float x = painelX + 38f;
        float largura = larguraPainel - 76f;

        float topo = painelY + alturaPainel - 190f;

        // Fundo do cabecalho da tabela
        node.attachChild(criarRetangulo(
                assets,
                "FundoCabecalhoTabela",
                largura,
                38f,
                x,
                topo - 5f,
                fundoCard,
                14
        ));

        // CABECALHOS: subidos 10 unidades

        adicionarTexto(
                fonte, "POS.",
                14, ciano,
                x + 15f, topo + 17f, 17
        );

        adicionarTexto(
                fonte, "PILOTO",
                14, ciano,
                x + 100f, topo + 17f, 17
        );

        adicionarTexto(
                fonte, "NIVEL",
                14, ciano,
                x + largura - 230f, topo + 17f, 17
        );

        adicionarTexto(
                fonte, "SCORE",
                14, ciano,
                x + largura - 115f, topo + 17f, 17
        );

        // Linhas dos jogadores
        float alturaLinha = 29f;
        float inicioY = topo - 45f;

        for (int i = 0; i < 10; i++) {

            float y = inicioY - (i * alturaLinha);

            if (i % 2 == 0) {
                node.attachChild(criarRetangulo(
                        assets,
                        "FundoLinha" + i,
                        largura,
                        alturaLinha,
                        x,
                        y - 5f,
                        new ColorRGBA(0.025f, 0.075f, 0.11f, 0.65f),
                        13
                ));
            }

            // DADOS DOS JOGADORES: subidos 10 unidades

            posicoes[i] = adicionarTexto(
                    fonte, "",
                    16, branco,
                    x + 15f, y + 18f, 17
            );

            nicks[i] = adicionarTexto(
                    fonte, "",
                    16, branco,
                    x + 100f, y + 18f, 17
            );

            niveis[i] = adicionarTexto(
                    fonte, "",
                    16, branco,
                    x + largura - 230f, y + 18f, 17
            );

            scores[i] = adicionarTexto(
                    fonte, "",
                    16, branco,
                    x + largura - 115f, y + 18f, 17
            );
        }

        textoVazio = adicionarTexto(
                fonte,
                "NENHUM RECORD REGISTRADO",
                20,
                ciano,
                0,
                0,
                18
        );

        centralizar(
                textoVazio,
                painelX + larguraPainel / 2f,
                painelY + 250f
        );

        textoVazio.setCullHint(BitmapText.CullHint.Always);
    }

    // ======================================================
    // ATUALIZAR DADOS DO RANKING
    // ======================================================

    private void atualizarRanking() {

        List<RankingManager.Registro> ranking =
                rankingManager.obterRanking();

        if (ranking.isEmpty()) {

            textoVazio.setCullHint(BitmapText.CullHint.Never);

        } else {

            textoVazio.setCullHint(BitmapText.CullHint.Always);
        }

        for (int i = 0; i < 10; i++) {

            if (i >= ranking.size()) {

                posicoes[i].setText("");
                nicks[i].setText("");
                niveis[i].setText("");
                scores[i].setText("");

                continue;
            }

            RankingManager.Registro registro = ranking.get(i);

            posicoes[i].setText(String.format("%02d", i + 1));

            String nick = registro.nick;

            if (nick.length() > 18) {
                nick = nick.substring(0, 15) + "...";
            }

            nicks[i].setText(nick);
            niveis[i].setText(String.valueOf(registro.maiorNivel));
            scores[i].setText(String.valueOf(registro.maiorScore));

            ColorRGBA cor = branco;

            if (i == 0) {
                cor = dourado;
            } else if (i == 1) {
                cor = prata;
            } else if (i == 2) {
                cor = bronze;
            }

            posicoes[i].setColor(cor);
            nicks[i].setColor(cor);
            niveis[i].setColor(cor);
            scores[i].setColor(cor);
        }
    }

    // ======================================================
    // BOTAO VOLTAR
    // ======================================================

    private void criarBotaoVoltar(
            AssetManager assets,
            BitmapFont fonte) {

        float largura = 240f;
        float altura = 48f;

        float x = painelX + (larguraPainel - largura) / 2f;
        float y = painelY + 35f;

        botaoVoltar = criarRetangulo(
                assets,
                "BotaoVoltar",
                largura,
                altura,
                x,
                y,
                new ColorRGBA(0.025f, 0.16f, 0.23f, 1f),
                18
        );

        node.attachChild(botaoVoltar);

        ColorRGBA borda =
                new ColorRGBA(0.04f, 0.55f, 0.78f, 0.95f);

        node.attachChild(criarRetangulo(
                assets, "BordaBotaoSuperior",
                largura, 2f,
                x, y + altura - 2f,
                borda, 19
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaBotaoInferior",
                largura, 2f,
                x, y,
                borda, 19
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaBotaoEsquerda",
                2f, altura,
                x, y,
                borda, 19
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaBotaoDireita",
                2f, altura,
                x + largura - 2f, y,
                borda, 19
        ));

        BitmapText texto = adicionarTexto(
                fonte,
                "VOLTAR",
                21,
                branco,
                0,
                0,
                20
        );

        centralizar(
                texto,
                x + largura / 2f,
                y + altura / 2f + texto.getLineHeight() / 2f
        );
    }

    // ======================================================
    // ELEMENTOS VISUAIS
    // ======================================================

    private Geometry criarRetangulo(
            AssetManager assets,
            String nome,
            float largura,
            float altura,
            float x,
            float y,
            ColorRGBA cor,
            float z) {

        Geometry geometria = new Geometry(
                nome,
                new Quad(largura, altura)
        );

        Material material = new Material(
                assets,
                "Common/MatDefs/Misc/Unshaded.j3md"
        );

        material.setColor("Color", cor);

        if (cor.a < 1f) {
            material.getAdditionalRenderState()
                    .setBlendMode(RenderState.BlendMode.Alpha);
        }

        geometria.setMaterial(material);
        geometria.setLocalTranslation(x, y, z);

        return geometria;
    }

    private BitmapText adicionarTexto(
            BitmapFont fonte,
            String conteudo,
            float tamanho,
            ColorRGBA cor,
            float x,
            float y,
            float z) {

        BitmapText texto = new BitmapText(fonte);

        texto.setText(conteudo);
        texto.setSize(tamanho);
        texto.setColor(cor);
        texto.setLocalTranslation(x, y, z);

        node.attachChild(texto);

        return texto;
    }

    private void centralizar(
            BitmapText texto,
            float centroX,
            float y) {

        texto.setLocalTranslation(
                centroX - texto.getLineWidth() / 2f,
                y,
                texto.getLocalTranslation().z
        );
    }

    // ======================================================
    // CONTROLE DA TELA
    // ======================================================

    public Node getNode() {
        return node;
    }

    public Geometry getBotaoVoltar() {
        return botaoVoltar;
    }

    public void mostrar() {
        atualizarRanking();
        visivel = true;
        node.setCullHint(Node.CullHint.Never);
    }

    public void esconder() {
        visivel = false;
        node.setCullHint(Node.CullHint.Always);
    }

    public boolean estaVisivel() {
        return visivel;
    }
}

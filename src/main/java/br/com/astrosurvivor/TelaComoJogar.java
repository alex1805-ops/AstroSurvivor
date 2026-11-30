
package br.com.astrosurvivor;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

public class TelaComoJogar {

    private final Node node = new Node("TelaComoJogar");

    private Geometry botaoVoltar;

    private boolean visivel = false;

    private final ColorRGBA ciano =
            new ColorRGBA(0.10f, 0.82f, 1f, 1f);

    private final ColorRGBA branco =
            new ColorRGBA(0.84f, 0.94f, 1f, 1f);

    private final ColorRGBA fundoPainel =
            new ColorRGBA(0.015f, 0.045f, 0.075f, 0.98f);

    private final ColorRGBA fundoCard =
            new ColorRGBA(0.025f, 0.085f, 0.13f, 0.96f);

    private final float larguraPainel;
    private final float alturaPainel;
    private final float painelX;
    private final float painelY;

    public TelaComoJogar(
            AssetManager assets,
            BitmapFont fonte,
            float larguraTela,
            float alturaTela) {

        larguraPainel = Math.min(940f, larguraTela * 0.84f);
        alturaPainel = Math.min(640f, alturaTela * 0.88f);

        painelX = (larguraTela - larguraPainel) / 2f;
        painelY = (alturaTela - alturaPainel) / 2f;

        criarFundo(assets, larguraTela, alturaTela);
        criarPainel(assets);
        criarCabecalho(fonte, assets);
        criarCards(assets, fonte);
        criarBotaoVoltar(assets, fonte);

        node.setCullHint(Node.CullHint.Always);
    }

    // ======================================================
    // FUNDO ESCURECIDO
    // ======================================================

    private void criarFundo(
            AssetManager assets,
            float largura,
            float altura) {

        Geometry fundo = criarRetangulo(
                assets,
                "FundoEscurecido",
                largura,
                altura,
                0,
                0,
                new ColorRGBA(0f, 0.008f, 0.025f, 0.78f),
                10
        );

        node.attachChild(fundo);
    }

    // ======================================================
    // PAINEL PRINCIPAL
    // ======================================================

    private void criarPainel(AssetManager assets) {

        Geometry painel = criarRetangulo(
                assets,
                "PainelPrincipal",
                larguraPainel,
                alturaPainel,
                painelX,
                painelY,
                fundoPainel,
                11
        );

        node.attachChild(painel);

        // Borda externa
        criarBorda(
                assets,
                painelX,
                painelY,
                larguraPainel,
                alturaPainel,
                3f,
                12
        );

        // Pequenos detalhes nos cantos
        node.attachChild(criarRetangulo(
                assets,
                "DetalheSuperiorEsquerdo",
                45f,
                4f,
                painelX,
                painelY + alturaPainel - 8f,
                ciano,
                14
        ));

        node.attachChild(criarRetangulo(
                assets,
                "DetalheInferiorDireito",
                45f,
                4f,
                painelX + larguraPainel - 45f,
                painelY + 4f,
                ciano,
                14
        ));
    }

    private void criarBorda(
            AssetManager assets,
            float x,
            float y,
            float largura,
            float altura,
            float espessura,
            float z) {

        ColorRGBA corBorda =
                new ColorRGBA(0.04f, 0.55f, 0.78f, 0.95f);

        node.attachChild(criarRetangulo(
                assets, "BordaSuperior",
                largura, espessura,
                x, y + altura - espessura,
                corBorda, z
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaInferior",
                largura, espessura,
                x, y,
                corBorda, z
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaEsquerda",
                espessura, altura,
                x, y,
                corBorda, z
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaDireita",
                espessura, altura,
                x + largura - espessura, y,
                corBorda, z
        ));
    }

    // ======================================================
    // CABEÇALHO
    // ======================================================

    
private void criarCabecalho(
        BitmapFont fonte,
        AssetManager assets) {

                // Identificação do sistema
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
                        "SYSTEM ONLINE",
                        14,
                        new ColorRGBA(0.25f, 1f, 0.65f, 1f),
                        painelX + larguraPainel - 170f,
                        painelY + alturaPainel - 35f,
                        16
                );

                // Linha divisória abaixo da identificação
                node.attachChild(criarRetangulo(
                        assets,
                        "LinhaDivisoriaCabecalho",
                        larguraPainel - 70f,
                        2f,
                        painelX + 35f,
                        painelY + alturaPainel - 65f,
                        ciano,
                        15
                ));

                // Título principal
                BitmapText titulo = adicionarTexto(
                        fonte,
                        "COMO JOGAR",
                        42,
                        branco,
                        0,
                        0,
                        16
                );

                centralizar(
                        titulo,
                        painelX + larguraPainel / 2f,
                        painelY + alturaPainel - 95f
                );

                // Subtítulo
                BitmapText subtitulo = adicionarTexto(
                        fonte,
                        "GUIA DE SOBREVIVENCIA",
                        15,
                        ciano,
                        0,
                        0,
                        16
                );

                centralizar(
                        subtitulo,
                        painelX + larguraPainel / 2f,
                        painelY + alturaPainel - 150f
                );
        }

        // ======================================================
        // CARDS DE INSTRUÇÕES
        // ======================================================
    
        private void criarCards(
                AssetManager assets,
                BitmapFont fonte) {

                float margem = 38f;
                float espacoHorizontal = 18f;

                float larguraCard =
                        (larguraPainel - margem * 2f - espacoHorizontal) / 2f;

                float alturaCard = 105f;

                float xEsquerda = painelX + margem;
                float xDireita = xEsquerda + larguraCard + espacoHorizontal;

                float ySuperior = painelY + 350f;
                float yMeio = painelY + 230f;
                float yInferior = painelY + 110f;

                // 01 - CONTROLES
                criarCard(
                        assets,
                        fonte,
                        "01 // CONTROLES E COMBATE",
                        new String[]{
                                "WASD - Movimentam a nave pelo mapa.",
                                "MOUSE ESQUERDO - Dispara contra inimigos.",
                                "ESC - Abre o menu de pausa.",
                                "Mantenha-se em movimento para sobreviver."
                        },
                        xEsquerda,
                        ySuperior,
                        larguraCard,
                        alturaCard
                );

                // 02 - UPGRADES DEFENSIVOS
                criarCard(
                        assets,
                        fonte,
                        "02 // UPGRADES DEFENSIVOS",
                        new String[]{
                                "VIDA: +20 de vida maxima por nivel (max. 5).",
                                "REGENERACAO: cura +30 ao adquirir.",
                                "Depois, recupera +10 a cada 60/45/30/15 segundos.",
                                "ESCUDO: +3 cargas por nivel (max. 4).",
                                "Tambem recupera +1 escudo a cada 60/45/30/15 segundos."
                        },
                        xDireita,
                        ySuperior,
                        larguraCard,
                        alturaCard
                );

                // 03 - UPGRADES OFENSIVOS
                criarCard(
                        assets,
                        fonte,
                        "03 // UPGRADES DE COMBATE",
                        new String[]{
                                "VELOCIDADE: aumenta a velocidade da nave (max. 5).",
                                "MULTI-DISPARO: possui 4 niveis de melhoria.",
                                "NV. 1: adiciona disparo traseiro.",
                                "NV. 2: adiciona disparos laterais.",
                                "NV. 3 e 4: adicionam tiros extras frontal e traseiro."
                        },
                        xEsquerda,
                        yMeio,
                        larguraCard,
                        alturaCard
                );

                // 04 - CHEFES
                criarCard(
                        assets,
                        fonte,
                        "04 // CHEFES",
                        new String[]{
                                "GIGANTE: 1.000 PV; divide-se em 4 asteroides grandes.",
                                "BLINDADO: 5.000 PV; gera 32 asteroides pequenos.",
                                "METEORO EXPLOSIVO: 1.500 PV e explode ao ser destruido.",
                                "Cada chefe exige estrategia e movimentação."
                        },
                        xDireita,
                        yMeio,
                        larguraCard,
                        alturaCard
                );

                // 05 - HORDA
                criarCard(
                        assets,
                        fonte,
                        "05 // MODO HORDA",
                        new String[]{
                                "Sobreviva durante 30 segundos.",
                                "Asteroides surgem continuamente ao seu redor.",
                                "Alcance pelo menos 1.000 pontos para vencer.",
                                "Se nao atingir a meta, o desafio recomeca."
                        },
                        xEsquerda,
                        yInferior,
                        larguraCard,
                        alturaCard
                );

                // 06 - LIMBO E PROGRESSAO
                criarCard(
                        assets,
                        fonte,
                        "06 // LIMBO E PROGRESSAO",
                        new String[]{
                                "LIMBO: ultrapassar 200 unidades do mapa e perigoso.",
                                "Voce recebe dano a cada 10 segundos nessa area.",
                                "Use a seta para encontrar o caminho de volta.",
                                "Ganhe XP, suba de nivel e escolha melhorias."
                        },
                        xDireita,
                        yInferior,
                        larguraCard,
                        alturaCard
                );
        }

        private void criarCard(
                AssetManager assets,
                BitmapFont fonte,
                String titulo,
                String[] linhas,
                float x,
                float y,
                float largura,
                float altura) {

                // Fundo do card
                Geometry card = criarRetangulo(
                        assets,
                        "Card_" + titulo,
                        largura,
                        altura,
                        x,
                        y,
                        fundoCard,
                        14
                );

                node.attachChild(card);

                // Borda superior ciano
                node.attachChild(criarRetangulo(
                        assets,
                        "LinhaCard_" + titulo,
                        largura,
                        2f,
                        x,
                        y + altura - 2f,
                        ciano,
                        15
                ));

                // Pequeno detalhe lateral
                node.attachChild(criarRetangulo(
                        assets,
                        "DetalheCard_" + titulo,
                        3f,
                        altura - 12f,
                        x + 5f,
                        y + 6f,
                        ciano,
                        15
                ));

                // Título
                adicionarTexto(
                        fonte,
                        titulo,
                        14,
                        ciano,
                        x + 16f,
                        y + altura - 25f,
                        17
                );

                // Conteúdo
                float posicaoY = y + altura - 43f;

                for (String linha : linhas) {

                        adicionarTexto(
                                fonte,
                                linha,
                                11.5f,
                                branco,
                                x + 16f,
                                posicaoY,
                                17
                        );

                        posicaoY -= 12.5f;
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
        float y = painelY + 38f;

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

        criarBorda(
                assets,
                x,
                y,
                largura,
                altura,
                2f,
                19
        );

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
    // CRIAR RETANGULOS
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

    // ======================================================
    // ADICIONAR TEXTO
    // ======================================================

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
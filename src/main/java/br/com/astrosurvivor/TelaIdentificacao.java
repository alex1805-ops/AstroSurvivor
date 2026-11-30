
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

public class TelaIdentificacao {

    private final Node node = new Node("TelaIdentificacao");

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

    private final int limiteNick = 18;

    private String nick = "";

    private BitmapText textoNick;
    private BitmapText aviso;
    private Geometry botaoConfirmar;

    private boolean visivel = false;

    public TelaIdentificacao(
            AssetManager assets,
            BitmapFont fonte,
            float larguraTela,
            float alturaTela) {

        larguraPainel = Math.min(940f, larguraTela * 0.84f);
        alturaPainel = Math.min(640f, alturaTela * 0.88f);

        painelX = (larguraTela - larguraPainel) / 2f;
        painelY = (alturaTela - alturaPainel) / 2f;

        criarFundo(assets);
        criarCabecalho(assets, fonte);
        criarCampoNick(assets, fonte);
        criarBotao(assets, fonte);

        node.setCullHint(Node.CullHint.Always);
    }

    private void criarFundo(AssetManager assets) {

        Geometry escurecimento = criarRetangulo(
                assets,
                "FundoEscuro",
                painelX - 1000f,
                painelY - 1000f,
                3000f,
                3000f,
                new ColorRGBA(0f, 0.008f, 0.025f, 0.78f),
                1f
        );

        node.attachChild(escurecimento);

        node.attachChild(criarRetangulo(
                assets,
                "PainelPrincipal",
                painelX,
                painelY,
                larguraPainel,
                alturaPainel,
                fundoPainel,
                2f
        ));

        ColorRGBA borda =
                new ColorRGBA(0.04f, 0.55f, 0.78f, 0.95f);

        node.attachChild(criarRetangulo(
                assets, "BordaSuperior",
                painelX, painelY + alturaPainel - 3f,
                larguraPainel, 3f, borda, 3f
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaInferior",
                painelX, painelY,
                larguraPainel, 3f, borda, 3f
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaEsquerda",
                painelX, painelY,
                3f, alturaPainel, borda, 3f
        ));

        node.attachChild(criarRetangulo(
                assets, "BordaDireita",
                painelX + larguraPainel - 3f, painelY,
                3f, alturaPainel, borda, 3f
        ));
    }

    private void criarCabecalho(
            AssetManager assets,
            BitmapFont fonte) {

        adicionarTexto(
                fonte,
                "ASTRO SURVIVOR // DATABASE",
                17,
                ciano,
                painelX + 40f,
                painelY + alturaPainel - 55f
        );

        adicionarTexto(
                fonte,
                "SYSTEM ONLINE",
                15,
                new ColorRGBA(0.2f, 1f, 0.55f, 1f),
                painelX + larguraPainel - 190f,
                painelY + alturaPainel - 55f
        );

        node.attachChild(criarRetangulo(
                assets,
                "LinhaCabecalho",
                painelX + 40f,
                painelY + alturaPainel - 80f,
                larguraPainel - 80f,
                2f,
                ciano,
                4f
        ));

        BitmapText titulo = adicionarTexto(
                fonte,
                "IDENTIFICAÇÃO DO PILOTO",
                38,
                branco,
                0,
                0
        );

        centralizar(
                titulo,
                painelX + larguraPainel / 2f,
                painelY + alturaPainel - 180f
        );

        BitmapText subtitulo = adicionarTexto(
                fonte,
                "INSIRA SEU NOME PARA INICIAR",
                19,
                ciano,
                0,
                0
        );

        centralizar(
                subtitulo,
                painelX + larguraPainel / 2f,
                painelY + alturaPainel - 225f
        );
    }

    private void criarCampoNick(
            AssetManager assets,
            BitmapFont fonte) {

        float larguraCampo = 500f;
        float alturaCampo = 65f;

        float x = painelX + (larguraPainel - larguraCampo) / 2f;
        float y = painelY + 250f;

        node.attachChild(criarRetangulo(
                assets,
                "CampoNick",
                x,
                y,
                larguraCampo,
                alturaCampo,
                fundoCard,
                5f
        ));

        ColorRGBA borda =
                new ColorRGBA(0.04f, 0.55f, 0.78f, 0.95f);

        node.attachChild(criarRetangulo(
                assets, "CampoBordaSuperior",
                x, y + alturaCampo - 2f,
                larguraCampo, 2f, borda, 6f
        ));

        node.attachChild(criarRetangulo(
                assets, "CampoBordaInferior",
                x, y,
                larguraCampo, 2f, borda, 6f
        ));

        textoNick = adicionarTexto(
                fonte,
                "",
                25,
                branco,
                0,
                0
        );

        atualizarTextoNick();

        aviso = adicionarTexto(
                fonte,
                "AGUARDANDO IDENTIFICAÇÃO...",
                14,
                ciano,
                0,
                0
        );

        centralizar(
                aviso,
                painelX + larguraPainel / 2f,
                y - 40f
        );
    }

    private void criarBotao(
            AssetManager assets,
            BitmapFont fonte) {

        float largura = 300f;
        float altura = 58f;

        float x = painelX + (larguraPainel - largura) / 2f;
        float y = painelY + 105f;

        botaoConfirmar = criarRetangulo(
                assets,
                "BotaoConfirmar",
                x,
                y,
                largura,
                altura,
                new ColorRGBA(0.025f, 0.16f, 0.23f, 1f),
                7f
        );

        node.attachChild(botaoConfirmar);

        ColorRGBA borda =
                new ColorRGBA(0.04f, 0.55f, 0.78f, 0.95f);

        node.attachChild(criarRetangulo(
                assets, "BotaoBordaSuperior",
                x, y + altura - 2f,
                largura, 2f, borda, 8f
        ));

        node.attachChild(criarRetangulo(
                assets, "BotaoBordaInferior",
                x, y,
                largura, 2f, borda, 8f
        ));

        node.attachChild(criarRetangulo(
                assets, "BotaoBordaEsquerda",
                x, y,
                2f, altura, borda, 8f
        ));

        node.attachChild(criarRetangulo(
                assets, "BotaoBordaDireita",
                x + largura - 2f, y,
                2f, altura, borda, 8f
        ));

        BitmapText textoBotao = adicionarTexto(
                fonte,
                "CONFIRMAR",
                22,
                branco,
                0,
                0
        );

        centralizar(
                textoBotao,
                x + largura / 2f,
                y + altura / 2f + textoBotao.getLineHeight() / 2f
        );

        BitmapText dica = adicionarTexto(
                fonte,
                "PRESSIONE ENTER PARA CONFIRMAR",
                13,
                ciano,
                0,
                0
        );

        centralizar(
                dica,
                painelX + larguraPainel / 2f,
                painelY + 55f
        );
    }

    public void adicionarCaractere(char caractere) {

        if (nick.length() >= limiteNick) {
            return;
        }

        if (Character.isLetterOrDigit(caractere)
                || caractere == '_'
                || caractere == '-') {

            nick += caractere;
            atualizarTextoNick();
        }
    }

    public void apagarUltimoCaractere() {

        if (!nick.isEmpty()) {
            nick = nick.substring(0, nick.length() - 1);
            atualizarTextoNick();
        }
    }

    private void atualizarTextoNick() {

        if (textoNick == null) {
            return;
        }

        textoNick.setText(
                nick.isEmpty() ? "DIGITE SEU NICK..." : nick
        );

        textoNick.setColor(
                nick.isEmpty()
                        ? new ColorRGBA(0.45f, 0.65f, 0.75f, 1f)
                        : branco
        );

        centralizar(
                textoNick,
                painelX + larguraPainel / 2f,
                painelY + 275f + textoNick.getLineHeight() / 2f
        );
    }

    private Geometry criarRetangulo(
            AssetManager assets,
            String nome,
            float x,
            float y,
            float largura,
            float altura,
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
            float y) {

        BitmapText texto = new BitmapText(fonte);

        texto.setText(conteudo);
        texto.setSize(tamanho);
        texto.setColor(cor);
        texto.setLocalTranslation(x, y, 10f);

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

    public String getNick() {
        return nick.trim();
    }

    public Geometry getBotaoConfirmar() {
        return botaoConfirmar;
    }

    public Node getNode() {
        return node;
    }

    public boolean estaVisivel() {
        return visivel;
    }

    public void mostrar() {
        visivel = true;
        node.setCullHint(Node.CullHint.Never);
    }

    public void esconder() {
        visivel = false;
        node.setCullHint(Node.CullHint.Always);
    }
}
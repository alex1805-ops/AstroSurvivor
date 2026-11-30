// ==========================================================
// ASTRO SURVIVOR - COMANDO DE INICIALIZAÇÃO DO JOGO
// .\mvnw.cmd clean compile exec:java
// ==========================================================

package br.com.astrosurvivor;

import java.util.ArrayList;
import java.util.List;

import com.jme3.app.SimpleApplication;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.jme3.system.AppSettings;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.scene.Spatial;
import com.jme3.math.FastMath;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.TouchEvent;

public class Main extends SimpleApplication {

        // ==========================================================
        // OBJETOS DO JOGO
        // ==========================================================

        private Player player;
        private StarField starField;
        private GerenciadorBoss gerenciadorBoss;
        private AudioManager audioManager;

        // ==========================================================
        // INIMIGOS
        // ==========================================================

        private final List<Inimigo> inimigos = new ArrayList<>();

        private float tempoSpawn = 0f;

        // Intervalo inicial entre os spans de asteroides
        private final float intervaloSpawnInicial = 2.0f;

        // Redução do intervalo a cada 10 níveis
        private final float reducaoSpawnPorMarco = 0.2f;

        // Intervalo mínimo entre os spawns
        private final float intervaloSpawnMinimo = 0.5f;

        // ==========================================================
        // PROJÉTEIS
        // ==========================================================
        private final List<Projetil> projeteis = new ArrayList<>();
        private final List<Projetil> projeteisRefletidos = new ArrayList<>();

        // ==========================================================
        // HUD
        // ==========================================================

        private BitmapText textoVida;
        private BarraVida barraVida;
        private BarraVida barraVidaBoss;
        private int score = 0;
        private BitmapText textoScore;
        private BitmapText textoNivel;
        private BitmapText textoXP;
        private BitmapText TextoEscudo;
        private Node miraMouse;

        private TelaPause telaPause;
        private TelaComoJogar telaComoJogar;
        private TelaRanking telaRanking;
        private TelaIdentificacao telaIdentificacao;

        private String nickJogador = "Jogador";
        private final RankingManager rankingManager = new RankingManager();

        private boolean recordeSalvoNaPartida = false;
        private BitmapText tituloRanking;
        private BitmapText[] rankingNicks = new BitmapText[5];
        private BitmapText[] rankingNiveis = new BitmapText[5];
        private BitmapText[] rankingScores = new BitmapText[5];

        private BitmapText cabecalhoNick;
        private BitmapText cabecalhoNivel;
        private BitmapText cabecalhoScore;

        private EstadoJogo estadoAntesPause = EstadoJogo.JOGANDO;

        private static final String PAUSAR = "Pausar";

        // ==========================================================
        // LIMBO
        // ==========================================================
        private Node avisoLimbo;
        private Node setaLimbo;

        private float alturaSeta = 2.5f;
        private float tempoSeta = 0f;
        private float velocidadePulsacao = 2.5f;

        private static final float LIMITE_MAPA = 200f;

        private boolean jogadorNoLimbo = false;

        private float tempoDanoLimbo = 0f;
        private float tempoPiscarLimbo = 0f;

        private boolean avisoVisivel = true;

        private static final float INTERVALO_DANO_LIMBO = 10f;

        // ==========================================================
        // RESETAR LIMBO
        // ==========================================================
        private void resetarLimbo() {

                jogadorNoLimbo = false;

                tempoDanoLimbo = 0f;
                tempoPiscarLimbo = 0f;
                tempoSeta = 0f;

                avisoVisivel = true;

                avisoLimbo.setCullHint(Node.CullHint.Always);

                starField.getNode().setCullHint(Node.CullHint.Never);

                if (setaLimbo != null) {
                        setaLimbo.setCullHint(Spatial.CullHint.Always);
                }
        }

        // ==========================================================
        // MENU
        // ==========================================================

        private Menu menu;
        private Node menuNode;

        // ==========================================================
        // GAME OVER
        // ==========================================================

        private Node gameOverNode;

        private Geometry fundoGameOver;

        private BitmapText tituloGameOver;
        private BitmapText textoGameOver;

        private Geometry botaoJogarNovamente;
        private BitmapText textoBotaoJogarNovamente;

        private Geometry botaoVoltarMenu;
        private BitmapText textoBotaoVoltarMenu;

        // ==========================================================
        // UPGRADES
        // ==========================================================
        private Node upgradeNode;

        private Geometry fundoUpgrade;

        private BitmapText tituloUpgrade;

        private BitmapText[] textosUpgrade = new BitmapText[5];

        private Geometry[] botoesUpgrade = new Geometry[5];

        // ==========================================================
        // ESTADO DO JOGO
        // ==========================================================

        private enum EstadoJogo {
                MENU,
                JOGANDO,
                BOSS,
                ESCOLHA_UPGRADE,
                GAME_OVER,
                PAUSADO
        }

        private EstadoJogo estadoAtual = EstadoJogo.MENU;

        // ==========================================================
        // MOVIMENTO
        // ==========================================================

        private static final String MOVIMENTO_FRENTE = "MovimentoFrente";
        private static final String MOVIMENTO_TRAS = "MovimentoTras";
        private static final String MOVIMENTO_ESQUERDA = "MovimentoEsquerda";
        private static final String MOVIMENTO_DIREITA = "MovimentoDireita";

        // ==========================================================
        // AÇÕES
        // ==========================================================

        private static final String TESTE_DANO = "TesteDano";
        private static final String CLIQUE_MOUSE = "CliqueMouse";
        private static final String UPGRADE_1 = "Upgrade1";
        private static final String UPGRADE_2 = "Upgrade2";
        private static final String UPGRADE_3 = "Upgrade3";
        private static final String UPGRADE_4 = "Upgrade4";
        private static final String UPGRADE_5 = "Upgrade5";

        private static final String TESTE_BOSS_1 = "TesteBoss1";
        private static final String TESTE_BOSS_2 = "TesteBoss2";
        private static final String TESTE_BOSS_3 = "TesteBoss3";
        private static final String TESTE_BOSS_4 = "TesteBoss4";

        // ==========================================================
        // AUXILIAR: o jogador pode agir (andar/atirar)?
        // ==========================================================

        private boolean jogadorPodeAgir() {
                return estadoAtual == EstadoJogo.JOGANDO || estadoAtual == EstadoJogo.BOSS;
        }

        // ==========================================================
        // LISTENER DE MOVIMENTO
        // ==========================================================

        private final AnalogListener analogListener = (name, value, tpf) -> {

                // CORRIGIDO: agora também funciona durante o boss
                if (!jogadorPodeAgir()) {
                        return;
                }

                if (name.equals(MOVIMENTO_FRENTE)) {
                        player.mover(Vector3f.UNIT_Z.negate(), tpf);
                }

                if (name.equals(MOVIMENTO_TRAS)) {
                        player.mover(Vector3f.UNIT_Z, tpf);
                }

                if (name.equals(MOVIMENTO_ESQUERDA)) {
                        player.mover(Vector3f.UNIT_X.negate(), tpf);
                }

                if (name.equals(MOVIMENTO_DIREITA)) {
                        player.mover(Vector3f.UNIT_X, tpf);
                }
        };

        // ==========================================================
        // LISTENER DE AÇÕES
        // ==========================================================

        private final ActionListener actionListener = new ActionListener() {

                @Override
                public void onAction(String name, boolean isPressed, float tpf) {

                        if (!isPressed) {
                                return;
                        }

                        // =========================================
                        // TESTE MANUAL DE BOSSES
                        // =========================================

                        if (name.equals(TESTE_BOSS_1)
                                        || name.equals(TESTE_BOSS_2)
                                        || name.equals(TESTE_BOSS_3)
                                        || name.equals(TESTE_BOSS_4)) {

                                if (estadoAtual == EstadoJogo.JOGANDO || estadoAtual == EstadoJogo.BOSS) {

                                        TipoBoss tipoEscolhido = null;

                                        switch (name) {
                                                case TESTE_BOSS_1:
                                                        tipoEscolhido = TipoBoss.ASTEROIDE_GIGANTE;
                                                        break;

                                                case TESTE_BOSS_2:
                                                        tipoEscolhido = TipoBoss.ASTEROIDE_GIGANTE_BLINDADO;
                                                        break;

                                                case TESTE_BOSS_3:
                                                        tipoEscolhido = TipoBoss.METEORO_EXPLOSIVO;
                                                        break;

                                                case TESTE_BOSS_4:
                                                        tipoEscolhido = TipoBoss.HORDA;
                                                        break;
                                        }

                                        if (tipoEscolhido != null) {
                                                iniciarBoss(tipoEscolhido);
                                        }
                                }
                                return;
                        }

                        // PAUSAR
                        if (name.equals(PAUSAR)) {
                                if (estadoAtual == EstadoJogo.JOGANDO || estadoAtual == EstadoJogo.BOSS) {
                                        pausarJogo();
                                } else if (estadoAtual == EstadoJogo.PAUSADO) {
                                        continuarJogo();
                                }
                                return;
                        }

                        // TESTE DE DANO
                        if (name.equals(TESTE_DANO)) {

                                if (jogadorPodeAgir()) {
                                        System.out.println("SPACE FOI APERTADO!");
                                        player.receberDano(10);
                                }

                                return;
                        }

                        // CLIQUE DO MOUSE
                        if (name.equals(CLIQUE_MOUSE)) {

                                // CORRIGIDO: também atira durante o boss
                                if (jogadorPodeAgir()) {
                                        atirar();
                                } else {
                                        processarClique();
                                }
                        }

                        // ESCOLHA DOS UPGRADES
                        if (estadoAtual == EstadoJogo.ESCOLHA_UPGRADE) {
                                switch (name) {
                                        case UPGRADE_1:
                                                selecionarUpgrade(0);
                                                return;

                                        case UPGRADE_2:
                                                selecionarUpgrade(1);
                                                return;

                                        case UPGRADE_3:
                                                selecionarUpgrade(2);
                                                return;

                                        case UPGRADE_4:
                                                selecionarUpgrade(3);
                                                return;

                                        case UPGRADE_5:
                                                selecionarUpgrade(4);
                                                return;

                                        default:
                                                break;
                                }
                        }
                }
        };

        // ==========================================================
        // PAUSE
        // ==========================================================
        private void pausarJogo() {
                estadoAntesPause = estadoAtual;
                estadoAtual = EstadoJogo.PAUSADO;

                telaPause.mostrar();
                inputManager.setCursorVisible(true);
        }

        private void continuarJogo() {
                telaPause.esconder();
                estadoAtual = estadoAntesPause;

                inputManager.setCursorVisible(
                                estadoAtual != EstadoJogo.JOGANDO && estadoAtual != EstadoJogo.BOSS);
        }

        // ==========================================================
        // PROCESSA UPGRADE
        // ==========================================================
        private void selecionarUpgrade(int indice) {
                if (estadoAtual != EstadoJogo.ESCOLHA_UPGRADE) {
                        return;
                }

                if (indice < 0 || indice > 5) {
                        return;
                }

                TipoUpgrade upgrade;

                switch (indice) {
                        case 0:
                                upgrade = TipoUpgrade.VIDA_MAXIMA;
                                break;

                        case 1:
                                upgrade = TipoUpgrade.REGENERACAO;
                                break;

                        case 2:
                                upgrade = TipoUpgrade.ESCUDO;
                                break;

                        case 3:
                                upgrade = TipoUpgrade.VELOCIDADE;
                                break;

                        default:
                                upgrade = TipoUpgrade.MULTI_DISPARO;
                                break;
                }

                if (upgrade == TipoUpgrade.VIDA_MAXIMA && player.getNivelVidaMaxima() >= 5) {
                        System.out.println("VIDA MÁXIMA JÁ ESTÁ NO NÍVEL MÁXIMO!");
                        return;
                }

                if (upgrade == TipoUpgrade.ESCUDO && player.getNivelEscudo() >= 4) {
                        System.out.println("NÍVEL MÁXIMO DE ESCUDOS ATINGIDO!");
                        return;
                }

                if (upgrade == TipoUpgrade.VELOCIDADE && player.getNivelVelocidade() >= 5) {
                        System.out.println("NÍVEL MÁXIMO DE VELOCIDADE ATINGIDO!");
                        return;
                }

                if (upgrade == TipoUpgrade.MULTI_DISPARO && player.getNivelMultiDisparo() >= 4) {
                        System.out.println("NÍVEL MÁXIMO DE MULTI_DISPARO ATINGIDO!");
                        return;
                }

                audioManager.tocarUpgrade();

                aplicarUpgrade(upgrade);
                finalizarEscolhaUpgrade();
        }

        // ==========================================================
        // ATUALIZAR OS BOTÕES DE UPGRADE
        // ==========================================================

        private void atualizarBotaoVidaMaxima() {
                boolean nivelMaximo = player.getNivelVidaMaxima() >= 5;

                if (nivelMaximo) {
                        botoesUpgrade[0].getMaterial().setColor("Color", ColorRGBA.Gray);
                        textosUpgrade[0].setText("1 - VIDA MÁXIMA (NÍVEL MÁXIMO)");
                        textosUpgrade[0].setSize(25);
                        textosUpgrade[0].setColor(ColorRGBA.DarkGray);
                } else {
                        botoesUpgrade[0].getMaterial().setColor("Color", ColorRGBA.DarkGray);
                        textosUpgrade[0].setText("1 - VIDA MÁXIMA (NÍVEL " + player.getNivelVidaMaxima() + "/5)");
                        textosUpgrade[0].setSize(25);
                        textosUpgrade[0].setColor(ColorRGBA.White);
                }

                centralizarTexto(
                                textosUpgrade[0],
                                cam.getWidth() / 2f,
                                540f);
        }

        private void atualizarBotaoRegeneracao() {
                boolean nivelMaximo = player.getNivelRegeneracao() >= 4;

                if (nivelMaximo) {
                        botoesUpgrade[1].getMaterial().setColor("Color", ColorRGBA.Gray);
                        textosUpgrade[1].setText("2 - REGENERAÇÃO (NÍVEL MÁXIMO)");
                        textosUpgrade[1].setSize(25);
                        textosUpgrade[1].setColor(ColorRGBA.DarkGray);
                } else {
                        botoesUpgrade[1].getMaterial().setColor("Color", ColorRGBA.DarkGray);
                        textosUpgrade[1].setText("2 - REGENERAÇÃO (NÍVEL " + player.getNivelRegeneracao() + "/4)");
                        textosUpgrade[1].setSize(25);
                        textosUpgrade[1].setColor(ColorRGBA.White);
                }

                centralizarTexto(
                                textosUpgrade[1],
                                cam.getWidth() / 2f,
                                460f);
        }

        private void atualizarBotaoEscudo() {
                boolean nivelMaximo = player.getNivelEscudo() >= 4;

                if (nivelMaximo) {
                        botoesUpgrade[2].getMaterial().setColor("Color", ColorRGBA.Gray);
                        textosUpgrade[2].setText("3 - ESCUDO (NÍVEL MÁXIMO)");
                        textosUpgrade[2].setSize(25);
                        textosUpgrade[2].setColor(ColorRGBA.DarkGray);
                } else {
                        botoesUpgrade[2].getMaterial().setColor("Color", ColorRGBA.DarkGray);
                        textosUpgrade[2].setText("3 - ESCUDO (NÍVEL " + player.getNivelEscudo() + "/4)");
                        textosUpgrade[2].setSize(25);
                        textosUpgrade[2].setColor(ColorRGBA.White);
                }

                centralizarTexto(
                                textosUpgrade[2],
                                cam.getWidth() / 2f,
                                380f);
        }

        private void atualizarBotaoVelocidade() {
                boolean nivelMaximo = player.getNivelVelocidade() >= 5;

                if (nivelMaximo) {
                        botoesUpgrade[3].getMaterial().setColor("Color", ColorRGBA.Gray);
                        textosUpgrade[3].setText("4 - VELOCIDADE (NÍVEL MÁXIMO)");
                        textosUpgrade[3].setSize(25);
                        textosUpgrade[3].setColor(ColorRGBA.DarkGray);
                } else {
                        botoesUpgrade[3].getMaterial().setColor("Color", ColorRGBA.DarkGray);
                        textosUpgrade[3].setText("4 - VELOCIDADE (NÍVEL " + player.getNivelVelocidade() + "/5)");
                        textosUpgrade[3].setSize(25);
                        textosUpgrade[3].setColor(ColorRGBA.White);
                }

                centralizarTexto(
                                textosUpgrade[3],
                                cam.getWidth() / 2f,
                                300f);
        }

        private void atualizarBotaoMultiDisparo() {
                boolean nivelMaximo = player.getNivelMultiDisparo() >= 4;

                if (nivelMaximo) {
                        botoesUpgrade[4].getMaterial().setColor("Color", ColorRGBA.Gray);
                        textosUpgrade[4].setText("5 - MULTI-DISPARO (NÍVEL MÁXIMO)");
                        textosUpgrade[4].setSize(25);
                        textosUpgrade[4].setColor(ColorRGBA.DarkGray);
                } else {
                        botoesUpgrade[4].getMaterial().setColor("Color", ColorRGBA.DarkGray);
                        textosUpgrade[4].setText("5 - MULTI-DISPARO (NÍVEL " + player.getNivelMultiDisparo() + "/4)");
                        textosUpgrade[4].setSize(25);
                        textosUpgrade[4].setColor(ColorRGBA.White);
                }

                centralizarTexto(
                                textosUpgrade[4],
                                cam.getWidth() / 2f,
                                220f);
        }

        // ==========================================================
        // FINALIZAR ESCOLHA DE UPGRADE
        // ==========================================================
        private void finalizarEscolhaUpgrade() {

                upgradeNode.setCullHint(Node.CullHint.Always);

                estadoAtual = EstadoJogo.JOGANDO;

                tempoSpawn = 0f;

                inputManager.setCursorVisible(false);

                System.out.println("UPGRADE ESCOLHIDO!");
                System.out.println("Voltando ao jogo...");
        }

        // ==========================================================
        // SCORE
        // ==========================================================
        private void adicionarScore(TipoAsteroide tipo) {

                int xpGanho = 0;

                switch (tipo) {

                        case PEQUENO:
                                score += 100;
                                xpGanho = 50;
                                break;

                        case MEDIO:
                                score += 200;
                                xpGanho = 100;
                                break;

                        case GRANDE:
                                score += 300;
                                xpGanho = 150;
                                break;
                }

                boolean subiuDeNivel = player.adicionarXP(xpGanho);

                if (subiuDeNivel) {
                        audioManager.tocarLevelUp();
                }

                textoScore.setText("SCORE: " + score);

                // Só inicia boss se estiver no estado JOGANDO
                if (subiuDeNivel
                                && estadoAtual == EstadoJogo.JOGANDO
                                && player.getNivel() % 10 == 0) {

                        iniciarBoss();
                }
        }

        // ==========================================================
        // MAIN
        // ==========================================================
        public static void main(String[] args) {

                Main jogo = new Main();

                AppSettings configuracoes = new AppSettings(true);
                configuracoes.setTitle("Astro Survivor");
                configuracoes.setResolution(1280, 720);
                configuracoes.setFullscreen(true);

                jogo.setSettings(configuracoes);
                jogo.start();
        }

        // ==========================================================
        // INICIALIZAÇÃO
        // ==========================================================

        @Override
        public void simpleInitApp() {

                setDisplayStatView(false);
                setDisplayFps(false);

                flyCam.setEnabled(false);

                configurarControles();

                AmbientLight luzAmbiente = new AmbientLight();
                luzAmbiente.setColor(ColorRGBA.White.mult(0.7f));
                rootNode.addLight(luzAmbiente);

                DirectionalLight luzDirecional = new DirectionalLight();
                luzDirecional.setDirection(new Vector3f(-1, -2, -3).normalizeLocal());
                luzDirecional.setColor(ColorRGBA.White);
                rootNode.addLight(luzDirecional);

                // PLAYER
                player = new Player(assetManager);
                audioManager = new AudioManager(assetManager, rootNode);
                player.setPosition(new Vector3f(0, 0, 0));
                rootNode.attachChild(player.getNode());

                gerenciadorBoss = new GerenciadorBoss(assetManager, rootNode, player);

                // ESTRELAS
                starField = new StarField(assetManager);
                rootNode.attachChild(starField.getNode());

                // CÂMERA
                cam.setLocation(new Vector3f(0, 8, 12));
                cam.lookAt(Vector3f.ZERO, Vector3f.UNIT_Y);

                cam.setFrustumPerspective(60f, (float) cam.getWidth() / cam.getHeight(), 0.1f, 1000f);

                // FONTE
                BitmapFont fonte = assetManager.loadFont("Interface/Fonts/Orbitron.fnt");

                criarHUD(fonte);
                definirVisibilidadeRanking(false);
                criarGameOver(fonte);
                criarTelaUpgrade(fonte);
                criarAvisoLimbo(fonte);
                criarSetaLimbo();

                // MIRA
                criarMiraMouse();

                // MENU
                menu = new Menu(this);
                menuNode = menu.getNode();
                guiNode.attachChild(menuNode);

                // TELA DE RANKING
                telaRanking = new TelaRanking(
                        assetManager,
                        fonte,
                        rankingManager,
                        cam.getWidth(),
                        cam.getHeight()
                );

                guiNode.attachChild(telaRanking.getNode());

                // TELA COMO JOGAR
                telaComoJogar = new TelaComoJogar(
                        assetManager,
                        fonte,
                        cam.getWidth(),
                        cam.getHeight()
                );

                guiNode.attachChild(telaComoJogar.getNode());

                // TELA DE IDENTIFICAÇÃO
                telaIdentificacao = new TelaIdentificacao(
                        assetManager,
                        fonte,
                        cam.getWidth(),
                        cam.getHeight()
                );

                guiNode.attachChild(telaIdentificacao.getNode());
                telaIdentificacao.mostrar();

                inputManager.setCursorVisible(true);
                inputManager.addRawInputListener(new RawInputListener() {

                        @Override
                        public void beginInput() {
                        }

                        @Override
                        public void endInput() {
                        }

                        @Override
                        public void onJoyAxisEvent(JoyAxisEvent evt) {
                        }

                        @Override
                        public void onJoyButtonEvent(JoyButtonEvent evt) {
                        }

                        @Override
                        public void onMouseMotionEvent(MouseMotionEvent evt) {
                        }

                        @Override
                        public void onMouseButtonEvent(MouseButtonEvent evt) {
                        }

                        @Override
                        public void onTouchEvent(TouchEvent evt) {
                        }

                        @Override
                        public void onKeyEvent(KeyInputEvent evt) {

                                if (!telaIdentificacao.estaVisivel()
                                        || !evt.isPressed()) {
                                        return;
                                }

                                if (evt.getKeyCode() == KeyInput.KEY_BACK) {
                                        telaIdentificacao.apagarUltimoCaractere();
                                        return;
                                }

                                if (evt.getKeyCode() == KeyInput.KEY_RETURN
                                        || evt.getKeyCode() == KeyInput.KEY_NUMPADENTER) {

                                        confirmarIdentificacao();
                                        return;
                                }

                                char caractere = evt.getKeyChar();

                                if (caractere != '\0' && !Character.isISOControl(caractere)) {
                                        telaIdentificacao.adicionarCaractere(caractere);
                                }
                        }
                });

                // PAUSE
                telaPause = new TelaPause(
                        assetManager,
                        fonte,
                        cam.getWidth(),
                        cam.getHeight()
                );

                guiNode.attachChild(telaPause.getNode());
        }

        // ==========================================================
        // CONTROLES
        // ==========================================================

        private void configurarControles() {

                inputManager.deleteMapping("SIMPLEAPP_Exit");

                inputManager.addMapping(MOVIMENTO_FRENTE, new KeyTrigger(KeyInput.KEY_W));
                inputManager.addMapping(MOVIMENTO_TRAS, new KeyTrigger(KeyInput.KEY_S));
                inputManager.addMapping(MOVIMENTO_ESQUERDA, new KeyTrigger(KeyInput.KEY_A));
                inputManager.addMapping(MOVIMENTO_DIREITA, new KeyTrigger(KeyInput.KEY_D));
                inputManager.addMapping(TESTE_DANO, new KeyTrigger(KeyInput.KEY_SPACE));
                inputManager.addMapping(CLIQUE_MOUSE, new MouseButtonTrigger(MouseInput.BUTTON_LEFT));

                inputManager.addMapping(UPGRADE_1, new KeyTrigger(KeyInput.KEY_1));
                inputManager.addMapping(UPGRADE_2, new KeyTrigger(KeyInput.KEY_2));
                inputManager.addMapping(UPGRADE_3, new KeyTrigger(KeyInput.KEY_3));
                inputManager.addMapping(UPGRADE_4, new KeyTrigger(KeyInput.KEY_4));
                inputManager.addMapping(UPGRADE_5, new KeyTrigger(KeyInput.KEY_5));
                inputManager.addMapping(PAUSAR, new KeyTrigger(KeyInput.KEY_ESCAPE));

                inputManager.addMapping(TESTE_BOSS_1, new KeyTrigger(KeyInput.KEY_F1));
                inputManager.addMapping(TESTE_BOSS_2, new KeyTrigger(KeyInput.KEY_F2));
                inputManager.addMapping(TESTE_BOSS_3, new KeyTrigger(KeyInput.KEY_F3));
                inputManager.addMapping(TESTE_BOSS_4, new KeyTrigger(KeyInput.KEY_F4));

                inputManager.addListener(
                                analogListener,
                                MOVIMENTO_FRENTE,
                                MOVIMENTO_TRAS,
                                MOVIMENTO_ESQUERDA,
                                MOVIMENTO_DIREITA);

                inputManager.addListener(
                                actionListener,
                                TESTE_DANO,
                                CLIQUE_MOUSE,
                                UPGRADE_1,
                                UPGRADE_2,
                                UPGRADE_3,
                                UPGRADE_4,
                                UPGRADE_5,
                                PAUSAR,
                                TESTE_BOSS_1,
                                TESTE_BOSS_2,
                                TESTE_BOSS_3,
                                TESTE_BOSS_4);
        }

        // ==========================================================
        // HUD
        // ==========================================================

        private void criarHUD(BitmapFont fonte) {

                textoVida = new BitmapText(fonte);
                textoVida.setSize(24);
                textoVida.setColor(ColorRGBA.White);
                textoVida.setText("VIDA: " + player.getVida() + "/" + player.getVidaMax());
                textoVida.setLocalTranslation(20, cam.getHeight() - 20, 0);
                guiNode.attachChild(textoVida);

                // SCORE
                textoScore = new BitmapText(fonte);
                textoScore.setSize(24);
                textoScore.setColor(ColorRGBA.White);
                textoScore.setText("SCORE: " + score);
                textoScore.setLocalTranslation(10, cam.getHeight() - 100, 0);
                guiNode.attachChild(textoScore);

                // NÍVEL
                textoNivel = new BitmapText(fonte);
                textoNivel.setSize(24);
                textoNivel.setColor(ColorRGBA.White);
                textoNivel.setText("NÍVEL: " + player.getNivel());
                textoNivel.setLocalTranslation(10, cam.getHeight() - 130, 0);
                guiNode.attachChild(textoNivel);

                // XP
                textoXP = new BitmapText(fonte);
                textoXP.setSize(20);
                textoXP.setColor(ColorRGBA.White);
                textoXP.setText("XP: " + player.getXp() + " / " + player.getXpNecessario());
                textoXP.setLocalTranslation(10, cam.getHeight() - 160, 0);
                guiNode.attachChild(textoXP);

                // ESCUDOS
                TextoEscudo = new BitmapText(fonte);
                TextoEscudo.setSize(20);
                TextoEscudo.setColor(ColorRGBA.White);
                TextoEscudo.setText("ESCUDOS: " + player.getEscudos());
                TextoEscudo.setLocalTranslation(10, cam.getHeight() - 190, 0);
                guiNode.attachChild(TextoEscudo);

                // BARRA DE VIDA
                barraVida = new BarraVida(assetManager, 20, cam.getHeight() - 80);
                guiNode.attachChild(barraVida.getNode());
                barraVida.getNode().setCullHint(Node.CullHint.Always);
                barraVida.atualizar(player.getVida(), player.getVidaMax());

                // BARRA DE VIDA DO BOSS
                barraVidaBoss = new BarraVida(assetManager, (cam.getWidth() - 300f) / 2f, 30f);
                guiNode.attachChild(barraVidaBoss.getNode());
                barraVidaBoss.getNode().setCullHint(Node.CullHint.Always);

                // RANKING
                criarRankingHUD(fonte);
                atualizarRankingHUD();
        }

        // ==========================================================
        // ATUALIZAR CÂMERA E HUD (usado em JOGANDO e BOSS)
        // ==========================================================

        private void atualizarCameraEHud() {

                Vector3f posicao = player.getPosition();

                cam.setLocation(new Vector3f(
                                posicao.x,
                                posicao.y + 8,
                                posicao.z + 12));

                cam.lookAt(posicao, Vector3f.UNIT_Y);

                textoVida.setText("VIDA: " + player.getVida() + "/" + player.getVidaMax());

                textoNivel.setText("NÍVEL: " + player.getNivel());

                textoXP.setText("XP: " + player.getXp() + " / " + player.getXpNecessario());

                TextoEscudo.setText("ESCUDOS: " + player.getEscudos());

                barraVida.atualizar(player.getVida(), player.getVidaMax());

                atualizarRankingHUD();
        }

        // ==========================================================
        // GAME OVER
        // ==========================================================

        private void criarGameOver(BitmapFont fonte) {

                gameOverNode = new Node("GameOver");
                guiNode.attachChild(gameOverNode);

                // Game Over começa escondido
                gameOverNode.setCullHint(Node.CullHint.Always);

                // FUNDO
                fundoGameOver = new Geometry(
                                "FundoGameOver",
                                new Quad(cam.getWidth(), cam.getHeight()));

                Material materialFundo = new Material(
                                assetManager,
                                "Common/MatDefs/Misc/Unshaded.j3md");

                materialFundo.setColor("Color", new ColorRGBA(0f, 0f, 0f, 0.75f));

                materialFundo.getAdditionalRenderState()
                                .setBlendMode(RenderState.BlendMode.Alpha);

                fundoGameOver.setMaterial(materialFundo);
                gameOverNode.attachChild(fundoGameOver);

                // TÍTULO
                tituloGameOver = new BitmapText(fonte);
                tituloGameOver.setSize(72);
                tituloGameOver.setColor(ColorRGBA.Red);
                tituloGameOver.setText("GAME OVER");
                centralizarTexto(tituloGameOver, cam.getWidth() / 2f, 500);
                gameOverNode.attachChild(tituloGameOver);

                // MENSAGEM
                textoGameOver = new BitmapText(fonte);
                textoGameOver.setSize(30);
                textoGameOver.setColor(ColorRGBA.White);
                textoGameOver.setText("Sua nave foi destruída!");
                centralizarTexto(textoGameOver, cam.getWidth() / 2f, 430);
                gameOverNode.attachChild(textoGameOver);

                // BOTÃO JOGAR NOVAMENTE
                botaoJogarNovamente = criarBotao(350, 70, (cam.getWidth() - 350) / 2f, 320);
                gameOverNode.attachChild(botaoJogarNovamente);

                textoBotaoJogarNovamente = criarTextoBotao(fonte, "JOGAR NOVAMENTE", botaoJogarNovamente);
                gameOverNode.attachChild(textoBotaoJogarNovamente);

                // BOTÃO VOLTAR
                botaoVoltarMenu = criarBotao(350, 70, (cam.getWidth() - 350) / 2f, 220);
                gameOverNode.attachChild(botaoVoltarMenu);

                textoBotaoVoltarMenu = criarTextoBotao(fonte, "VOLTAR AO MENU", botaoVoltarMenu);
                gameOverNode.attachChild(textoBotaoVoltarMenu);
        }

        // ==========================================================
        // CRIAR BOTÃO DO GAME OVER
        // ==========================================================

        private Geometry criarBotao(float largura, float altura, float x, float y) {

                Geometry botao = new Geometry("Botao", new Quad(largura, altura));

                Material material = new Material(
                                assetManager,
                                "Common/MatDefs/Misc/Unshaded.j3md");

                material.setColor("Color", ColorRGBA.DarkGray);

                botao.setMaterial(material);
                botao.setLocalTranslation(x, y, 2);

                return botao;
        }

        // ==========================================================
        // TEXTO DO BOTÃO
        // ==========================================================

        private BitmapText criarTextoBotao(BitmapFont fonte, String texto, Geometry botao) {

                BitmapText textoBotao = new BitmapText(fonte);

                textoBotao.setSize(28);
                textoBotao.setColor(ColorRGBA.White);
                textoBotao.setText(texto);

                float larguraBotao = 350f;
                float alturaBotao = 70f;

                float larguraTexto = textoBotao.getLineWidth();

                float x = botao.getLocalTranslation().x + (larguraBotao - larguraTexto) / 2f;

                float y = botao.getLocalTranslation().y + (alturaBotao / 2f) + 10f;

                textoBotao.setLocalTranslation(x, y, 3);

                return textoBotao;
        }

        // ==========================================================
        // CENTRALIZAR TEXTO
        // ==========================================================

        private void centralizarTexto(BitmapText texto, float centroX, float posicaoY) {

                float largura = texto.getLineWidth();

                texto.setLocalTranslation(centroX - largura / 2f, posicaoY, 3);
        }


        // ==========================================================
        // CRIAR RANKING HUD
        // ==========================================================
        private void criarRankingHUD(BitmapFont fonte) {

                tituloRanking = new BitmapText(fonte);
                tituloRanking.setSize(18);
                tituloRanking.setColor(ColorRGBA.White);
                tituloRanking.setText("TOP 5");
                guiNode.attachChild(tituloRanking);

                cabecalhoNick = new BitmapText(fonte);
                cabecalhoNivel = new BitmapText(fonte);
                cabecalhoScore = new BitmapText(fonte);

                cabecalhoNick.setSize(16);
                cabecalhoNivel.setSize(16);
                cabecalhoScore.setSize(16);

                cabecalhoNick.setText("NICK");
                cabecalhoNivel.setText("LEVEL");
                cabecalhoScore.setText("SCORE");

                cabecalhoNick.setColor(ColorRGBA.Yellow);
                cabecalhoNivel.setColor(ColorRGBA.Yellow);
                cabecalhoScore.setColor(ColorRGBA.Yellow);

                guiNode.attachChild(cabecalhoNick);
                guiNode.attachChild(cabecalhoNivel);
                guiNode.attachChild(cabecalhoScore);

                for (int i = 0; i < 5; i++) {

                        rankingNicks[i] = new BitmapText(fonte);
                        rankingNiveis[i] = new BitmapText(fonte);
                        rankingScores[i] = new BitmapText(fonte);

                        rankingNicks[i].setSize(16);
                        rankingNiveis[i].setSize(16);
                        rankingScores[i].setSize(16);

                        rankingNicks[i].setColor(ColorRGBA.White);
                        rankingNiveis[i].setColor(ColorRGBA.White);
                        rankingScores[i].setColor(ColorRGBA.White);

                        guiNode.attachChild(rankingNicks[i]);
                        guiNode.attachChild(rankingNiveis[i]);
                        guiNode.attachChild(rankingScores[i]);
                }

                atualizarRankingHUD();
        }

        // ==========================================================
        // DEFINIR A VISIBILIDADE DO RANKING
        // ==========================================================
        private void definirVisibilidadeRanking(boolean visivel) {

                BitmapText.CullHint estado = visivel
                        ? BitmapText.CullHint.Never
                        : BitmapText.CullHint.Always;

                tituloRanking.setCullHint(estado);

                cabecalhoNick.setCullHint(estado);
                cabecalhoNivel.setCullHint(estado);
                cabecalhoScore.setCullHint(estado);

                for (int i = 0; i < 5; i++) {
                        rankingNicks[i].setCullHint(estado);
                        rankingNiveis[i].setCullHint(estado);
                        rankingScores[i].setCullHint(estado);
                }
        }

        // ==========================================================
        // ATUALIZAR A HUD DO RANKING
        // ==========================================================
        
        private void atualizarRankingHUD() {

                if (tituloRanking == null) {
                        return;
                }

                List<RankingManager.Registro> ranking =
                        rankingManager.obterRanking();

                float margemDireita = 25f;
                float espacoColunas = 20f;

                float larguraNick = cabecalhoNick.getLineWidth();
                float larguraNivel = cabecalhoNivel.getLineWidth();
                float larguraScore = cabecalhoScore.getLineWidth();

                // Descobre a largura necessária para cada coluna
                for (int i = 0; i < 5; i++) {

                        String nick = "";
                        String nivel = "";
                        String score = "";

                        if (i < ranking.size()) {

                        RankingManager.Registro registro = ranking.get(i);

                        nick = registro.nick;
                        nivel = String.valueOf(registro.maiorNivel);
                        score = String.valueOf(registro.maiorScore);
                        }

                        rankingNicks[i].setText(nick);
                        rankingNiveis[i].setText(nivel);
                        rankingScores[i].setText(score);

                        larguraNick = Math.max(
                                larguraNick,
                                rankingNicks[i].getLineWidth());

                        larguraNivel = Math.max(
                                larguraNivel,
                                rankingNiveis[i].getLineWidth());

                        larguraScore = Math.max(
                                larguraScore,
                                rankingScores[i].getLineWidth());
                }

                // Calcula a largura total
                float larguraTotal = larguraNick
                        + larguraNivel
                        + larguraScore
                        + espacoColunas * 2;

                // Ancora o conjunto no canto superior direito
                float inicioX = cam.getWidth() - margemDireita - larguraTotal;

                float centroNick = inicioX + larguraNick / 2f;

                float centroNivel = inicioX + larguraNick
                        + espacoColunas + larguraNivel / 2f;

                float centroScore = inicioX + larguraNick
                        + espacoColunas + larguraNivel
                        + espacoColunas + larguraScore / 2f;

                float topo = cam.getHeight() - 25f;

                // Título
                float centroRanking = inicioX + larguraTotal / 2f;

                tituloRanking.setLocalTranslation(centroRanking - tituloRanking.getLineWidth() / 2f, topo, 5);

                // Cabeçalhos
                cabecalhoNick.setLocalTranslation(
                        centroNick - cabecalhoNick.getLineWidth() / 2f,
                        topo - 25,
                        5);

                cabecalhoNivel.setLocalTranslation(
                        centroNivel - cabecalhoNivel.getLineWidth() / 2f,
                        topo - 25,
                        5);

                cabecalhoScore.setLocalTranslation(
                        centroScore - cabecalhoScore.getLineWidth() / 2f,
                        topo - 25,
                        5);

                // Valores
                for (int i = 0; i < 5; i++) {

                        float y = topo - 48 - (i * 20);

                        rankingNicks[i].setLocalTranslation(
                                centroNick - rankingNicks[i].getLineWidth() / 2f,
                                y,
                                5);

                        rankingNiveis[i].setLocalTranslation(
                                centroNivel - rankingNiveis[i].getLineWidth() / 2f,
                                y,
                                5);

                        rankingScores[i].setLocalTranslation(
                                centroScore - rankingScores[i].getLineWidth() / 2f,
                                y,
                                5);
                }
        }

        // ==========================================================
        // UPGRADES
        // ==========================================================
        private void criarTelaUpgrade(BitmapFont fonte) {

                upgradeNode = new Node("TelaUpgrade");
                guiNode.attachChild(upgradeNode);

                // FUNDO
                fundoUpgrade = new Geometry(
                                "FundoUpgrade",
                                new Quad(cam.getWidth(), cam.getHeight()));

                Material material = new Material(
                                assetManager,
                                "Common/MatDefs/Misc/Unshaded.j3md");

                material.setColor("Color", new ColorRGBA(0f, 0f, 0f, 0.85f));

                material.getAdditionalRenderState()
                                .setBlendMode(RenderState.BlendMode.Alpha);

                fundoUpgrade.setMaterial(material);
                upgradeNode.attachChild(fundoUpgrade);

                // TÍTULO
                tituloUpgrade = new BitmapText(fonte);
                tituloUpgrade.setSize(45);
                tituloUpgrade.setColor(ColorRGBA.Yellow);
                tituloUpgrade.setText("BOSS DERROTADO!");
                centralizarTexto(tituloUpgrade, cam.getWidth() / 2f, 650);
                upgradeNode.attachChild(tituloUpgrade);

                // OPÇÕES
                String[] nomes = {
                                "1 - VIDA MÁXIMA +20",
                                "2 - REGENERAÇÃO +30",
                                "3 - ESCUDO +3",
                                "4 - VELOCIDADE +1",
                                "5 - MULTI-DISPARO"
                };

                for (int i = 0; i < 5; i++) {

                        float largura = 600f;
                        float altura = 60f;

                        float x = (cam.getWidth() - largura) / 2f;

                        float y = 500f - (i * 80f);

                        botoesUpgrade[i] = criarBotaoCustomizado(largura, altura, x, y);

                        upgradeNode.attachChild(botoesUpgrade[i]);

                        textosUpgrade[i] = new BitmapText(fonte);
                        textosUpgrade[i].setSize(25);
                        textosUpgrade[i].setColor(ColorRGBA.White);
                        textosUpgrade[i].setText(nomes[i]);

                        centralizarTexto(textosUpgrade[i], cam.getWidth() / 2f, y + 40);

                        upgradeNode.attachChild(textosUpgrade[i]);
                }

                upgradeNode.setCullHint(Node.CullHint.Always);
        }

        // ==========================================================
        // CRIAR BOTÃO CUSTOMIZADO
        // ==========================================================
        private Geometry criarBotaoCustomizado(float largura, float altura, float x, float y) {

                Geometry botao = new Geometry("BotaoUpgrade", new Quad(largura, altura));

                Material material = new Material(
                                assetManager,
                                "Common/MatDefs/Misc/Unshaded.j3md");

                material.setColor("Color", ColorRGBA.DarkGray);

                botao.setMaterial(material);
                botao.setLocalTranslation(x, y, 0);

                return botao;
        }

        // ==========================================================
        // INICIAR TELA DE UPGRADE
        // ==========================================================
        
        private void iniciarEscolhaUpgrade() {

                // Se todos os upgrades estiverem no máximo,
                // não mostra a tela de escolha.
                if (player.temTodosUpgradesNoMaximo()) {

                        upgradeNode.setCullHint(Node.CullHint.Always);

                        estadoAtual = EstadoJogo.JOGANDO;

                        tempoSpawn = 0f;

                        inputManager.setCursorVisible(false);

                        System.out.println("TODOS OS UPGRADES ESTÃO NO MÁXIMO!");
                        System.out.println("Voltando ao jogo...");

                        return;
                }

                estadoAtual = EstadoJogo.ESCOLHA_UPGRADE;

                upgradeNode.setCullHint(Node.CullHint.Never);
                atualizarBotaoVidaMaxima();
                atualizarBotaoRegeneracao();
                atualizarBotaoEscudo();
                atualizarBotaoVelocidade();
                atualizarBotaoMultiDisparo();

                player.getNode().setCullHint(Node.CullHint.Never);

                textoVida.setCullHint(BitmapText.CullHint.Never);
                barraVida.getNode().setCullHint(Node.CullHint.Never);
                textoScore.setCullHint(BitmapText.CullHint.Never);
                textoNivel.setCullHint(BitmapText.CullHint.Never);
                textoXP.setCullHint(BitmapText.CullHint.Never);
                TextoEscudo.setCullHint(BitmapText.CullHint.Never);

                inputManager.setCursorVisible(true);

                System.out.println("ESCOLHA SEU UPGRADE!");
        }

        // ==========================================================
        // CLIQUE
        // ==========================================================

        private void processarClique() {

                Vector2f cursor = inputManager.getCursorPosition();

                float mouseX = cursor.x;
                float mouseY = cursor.y;

                // TELA DE IDENTIFICAÇÃO
                if (telaIdentificacao != null && telaIdentificacao.estaVisivel()) {

                        if (mouseDentro(
                                mouseX,
                                mouseY,
                                telaIdentificacao.getBotaoConfirmar())) {

                                confirmarIdentificacao();
                        }

                        // Impede que o clique alcance o menu atrás da tela.
                        return;
                }

                // TELA DE RANKING
                if (telaRanking != null && telaRanking.estaVisivel()) {
                        if (mouseDentro(
                                mouseX,
                                mouseY,
                                telaRanking.getBotaoVoltar())) {

                                audioManager.tocarClique();
                                telaRanking.esconder();
                        }

                        return;
                }

                // TELA COMO JOGAR
                if (telaComoJogar != null && telaComoJogar.estaVisivel()) {
                        if (mouseDentro(
                                mouseX,
                                mouseY,
                                telaComoJogar.getBotaoVoltar())) {
                                        audioManager.tocarClique();
                                        telaComoJogar.esconder();
                                }
                        
                        // Impede cliques no menu que está atrás da janela
                        return;
                }

                // MENU DE PAUSA
                if (estadoAtual == EstadoJogo.PAUSADO) {

                        if (mouseDentro(mouseX, mouseY, telaPause.getBotaoContinuar())) {
                                audioManager.tocarClique();
                                continuarJogo();
                                return;
                        }

                        if (mouseDentro(mouseX, mouseY, telaPause.getBotaoReiniciar())) {
                                audioManager.tocarClique();
                                reiniciarJogo();
                                return;
                        }

                        if (mouseDentro(mouseX, mouseY, telaPause.getBotaoMenu())) {
                                audioManager.tocarClique();
                                voltarAoMenu();
                                return;
                        }
                }

                // MENU
                if (estadoAtual == EstadoJogo.MENU) {

                        if (mouseDentro(mouseX, mouseY, menu.getAreaBotaoJogar())) {
                                audioManager.tocarClique();
                                iniciarJogo();
                                return;
                        }

                        if (mouseDentro(mouseX, mouseY, menu.getAreaBotaoSair())) {
                                audioManager.tocarClique();
                                System.out.println("SAINDO DO JOGO...");
                                stop();
                                return;
                        }

                        if (mouseDentro(mouseX, mouseY, menu.getAreaBotaoRanking())) {

                                audioManager.tocarClique();

                                telaRanking.mostrar();

                                return;
                        }

                        if (mouseDentro(mouseX, mouseY, menu.getAreaBotaoComoJogar())) {

                                audioManager.tocarClique();

                                telaComoJogar.mostrar();

                                return;
                        }
                        
                }

                // GAME OVER
                if (estadoAtual == EstadoJogo.GAME_OVER) {

                        if (mouseDentro(mouseX, mouseY, botaoJogarNovamente)) {
                                audioManager.tocarClique();
                                reiniciarJogo();
                                return;
                        }

                        if (mouseDentro(mouseX, mouseY, botaoVoltarMenu)) {
                                audioManager.tocarClique();
                                voltarAoMenu();
                        }
                }
        }

        // ==========================================================
        // CONFIRMAR IDENTIFICAÇÃO DO JOGADOR
        // ==========================================================

        private void confirmarIdentificacao() {

                if (telaIdentificacao == null || !telaIdentificacao.estaVisivel()) {
                        return;
                }

                String nick = telaIdentificacao.getNick();

                if (nick.isBlank()) {
                        return;
                }

                nickJogador = nick;

                audioManager.tocarClique();

                telaIdentificacao.esconder();
                definirVisibilidadeRanking(true);

                // Atualiza o título da janela com o nick escolhido.
                getContext().setTitle("Astro Survivor - " + nickJogador);

                mostrarMenu();

                System.out.println("PILOTO IDENTIFICADO: " + nickJogador);
        }

        // ==========================================================
        // CLIQUE EM GEOMETRIA
        // ==========================================================

        private boolean mouseDentro(float mouseX, float mouseY, Geometry botao) {

                float x = botao.getLocalTranslation().x;
                float y = botao.getLocalTranslation().y;

                float largura = 350f;
                float altura = 70f;

                if (botao.getMesh() instanceof Quad) {
                        Quad quad = (Quad) botao.getMesh();
                        largura = quad.getWidth();
                        altura = quad.getHeight();
                }

                return mouseX >= x
                                && mouseX <= x + largura
                                && mouseY >= y
                                && mouseY <= y + altura;
        }

        // ==========================================================
        // INICIAR JOGO
        // ==========================================================

        private void iniciarJogo() {

                // Garante que a partida anterior não deixe dados pendentes.
                limparInimigos();
                limparProjeteis();
                limparProjeteisRefletidos();
                gerenciadorBoss.limpar();

                // Reseta o progresso do jogador.
                player.resetarProgresso();
                player.setPosition(Vector3f.ZERO);

                // Modo Teste
                //ModoTeste.ativar(player);

                // Reseta pontuação e temporizadores.
                score = 0;
                textoScore.setText("SCORE: 0");

                tempoSpawn = 0f;
                recordeSalvoNaPartida = false;

                // Reseta o Limbo e as barras.
                resetarLimbo();
                barraVidaBoss.getNode().setCullHint(Node.CullHint.Always);
                upgradeNode.setCullHint(Node.CullHint.Always);

                // Atualiza os textos e a vida.
                atualizarCameraEHud();

                // Fecha as outras telas.
                telaPause.esconder();
                menuNode.setCullHint(Node.CullHint.Always);
                menu.getNode().setCullHint(Node.CullHint.Always);
                gameOverNode.setCullHint(Node.CullHint.Always);

                // Mostra os elementos da partida.
                player.getNode().setCullHint(Node.CullHint.Never);
                starField.getNode().setCullHint(Node.CullHint.Never);

                textoVida.setCullHint(BitmapText.CullHint.Never);
                barraVida.getNode().setCullHint(Node.CullHint.Never);

                // Inicia a partida.
                estadoAtual = EstadoJogo.JOGANDO;

                criarInimigo();

                audioManager.iniciarMotorNave();
                inputManager.setCursorVisible(false);

                System.out.println("NOVA PARTIDA INICIADA!");
        }

        // ==========================================================
        // MORTE
        // ==========================================================

        private void jogadorMorreu() {

                audioManager.tocarGameOver();
                audioManager.pararSonsContinuos();

                estadoAtual = EstadoJogo.GAME_OVER;

                System.out.println("PLAYER FOI DE F!");

                player.getNode().setCullHint(Node.CullHint.Always);

                textoVida.setCullHint(BitmapText.CullHint.Always);
                barraVida.getNode().setCullHint(Node.CullHint.Always);

                gameOverNode.setCullHint(Node.CullHint.Never);

                inputManager.setCursorVisible(true);
        }

        // ==========================================================
        // ATIRAR
        // ==========================================================

        private void atirar() {

                audioManager.tocarTiro();

                Vector3f posicao = player.getNode()
                        .getWorldTranslation().clone();

                Quaternion rotacao = player.getNode()
                        .getWorldRotation();

                int nivel = player.getNivelMultiDisparo();

                boolean modoDeus = player.temTodosUpgradesNoMaximo();

                // Direções relativas à orientação da nave.
                Vector3f frente = rotacao.mult(
                        new Vector3f(0, 0, -1)).normalizeLocal();

                Vector3f tras = frente.negate();

                Vector3f direita = rotacao.mult(
                        new Vector3f(1, 0, 0)).normalizeLocal();

                Vector3f esquerda = direita.negate();

                // =========================================
                // DISPARO FRONTAL
                // =========================================

                criarProjetil(posicao.clone(), frente.clone());

                // =========================================
                // NÍVEL 1: DISPARO TRASEIRO
                // =========================================

                if (nivel >= 1) {
                        criarProjetil(posicao.clone(), tras.clone());
                }

                // =========================================
                // NÍVEL 2: DISPAROS LATERAIS
                // =========================================

                if (nivel >= 2) {
                        criarProjetil(posicao.clone(), esquerda.clone());
                        criarProjetil(posicao.clone(), direita.clone());
                }

                // =========================================
                // NÍVEL 3: DISPARO EXTRA FRONTAL
                // =========================================

                if (nivel >= 3) {

                        Vector3f posicaoExtra = posicao.clone()
                                .add(direita.mult(0.5f));

                        criarProjetil(posicaoExtra, frente.clone());
                }

                // =========================================
                // NÍVEL 4: DISPARO EXTRA TRASEIRO
                // =========================================

                if (nivel >= 4) {

                        Vector3f posicaoExtra = posicao.clone()
                                .add(direita.mult(-0.5f));

                        criarProjetil(posicaoExtra, tras.clone());
                }

                // =========================================
                // MODO DEUS: DISPAROS DIAGONAIS
                // =========================================

                if (modoDeus) {

                        Vector3f diagonalFrenteDireita = frente.clone()
                                .add(direita).normalizeLocal();

                        Vector3f diagonalFrenteEsquerda = frente.clone()
                                .add(esquerda).normalizeLocal();

                        Vector3f diagonalTrasDireita = tras.clone()
                                .add(direita).normalizeLocal();

                        Vector3f diagonalTrasEsquerda = tras.clone()
                                .add(esquerda).normalizeLocal();

                        criarProjetil(posicao.clone(), diagonalFrenteDireita);
                        criarProjetil(posicao.clone(), diagonalFrenteEsquerda);

                        criarProjetil(posicao.clone(), diagonalTrasDireita);
                        criarProjetil(posicao.clone(), diagonalTrasEsquerda);

                        System.out.println("MODO DEUS ATIVADO!");
                }

                System.out.println("Multi-disparo nível: " + nivel);
        }

        private Vector3f direcaoLocalParaMundo(Vector3f direcaoLocal) {
                Vector3f direcao = player.getNode()
                                .getWorldRotation()
                                .mult(direcaoLocal);

                // Os tiros permanecem no plano horizontal.
                direcao.y = 0f;

                return direcao.normalizeLocal();
        }

        // ==========================================================
        // MIRA
        // ==========================================================
        private void criarMiraMouse() {
                miraMouse = new Node("MiraMouse");

                Material materialMira = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");

                materialMira.setColor("Color", new ColorRGBA(0.2f, 0.9f, 1f, 1f));

                // Traço superior
                Geometry superior = new Geometry(
                                "MiraSuperior",
                                new Quad(3, 10));
                superior.setMaterial(materialMira);
                superior.setLocalTranslation(-1.5f, 8, 0);

                // Traço inferior
                Geometry inferior = new Geometry(
                                "MiraInferior",
                                new Quad(3, 10));
                inferior.setMaterial(materialMira);
                inferior.setLocalTranslation(-1.5f, -18, 0);

                // Traço esquerdo
                Geometry esquerdo = new Geometry(
                                "MiraEsquerda",
                                new Quad(10, 3));
                esquerdo.setMaterial(materialMira);
                esquerdo.setLocalTranslation(-18f, -1.5f, 0);

                // Traço direito
                Geometry direito = new Geometry(
                                "MiraDireita",
                                new Quad(10, 3));
                direito.setMaterial(materialMira);
                direito.setLocalTranslation(8, -1.5f, 0);

                // Ponto central
                Geometry centro = new Geometry(
                                "MiraCentro",
                                new Quad(3, 3));
                centro.setMaterial(materialMira);
                centro.setLocalTranslation(-1.5f, -1.5f, 0);

                miraMouse.attachChild(superior);
                miraMouse.attachChild(inferior);
                miraMouse.attachChild(esquerdo);
                miraMouse.attachChild(direito);
                miraMouse.attachChild(centro);

                guiNode.attachChild(miraMouse);

                miraMouse.setCullHint(Node.CullHint.Always);
        }

        private void atualizarMiraMouse() {

                if (miraMouse == null) {
                        return;
                }

                boolean mostrarMira = jogadorPodeAgir();

                miraMouse.setCullHint(mostrarMira ? Node.CullHint.Never : Node.CullHint.Always);

                if (!mostrarMira) {
                        return;
                }

                Vector2f posicaoMouse = inputManager.getCursorPosition();

                // Margem para manter a mira inteira dentro da tela.
                float margem = 20f;

                float x = Math.max(margem, Math.min(posicaoMouse.x, cam.getWidth() - margem));

                float y = Math.max(margem, Math.min(posicaoMouse.y, cam.getHeight() - margem));

                miraMouse.setLocalTranslation(x, y, 10);
        }

        // ==========================================================
        // MOVIMENTAÇÃO DE TELA COM O MOUSE
        // ==========================================================
        private void atualizarOrientacaoNavePeloMouse() {
                if (!jogadorPodeAgir()) {
                        return;
                }

                Vector2f cursor = inputManager.getCursorPosition();

                // Cria um raio da câmera passando pela posição do mouse.
                Vector3f origemRaio = cam.getWorldCoordinates(cursor, 0f);

                Vector3f fimRaio = cam.getWorldCoordinates(cursor, 1f);

                Vector3f direcaoRaio = fimRaio.subtract(origemRaio).normalizeLocal();

                // Evita divisão por zero.
                if (Math.abs(direcaoRaio.y) < 0.0001f) {
                        return;
                }

                // Encontra onde o raio cruza o plano horizontal Y = 0.
                float distancia = -origemRaio.y / direcaoRaio.y;

                if (distancia < 0f) {
                        return;
                }

                Vector3f alvo = origemRaio.add(
                                direcaoRaio.mult(distancia));

                Vector3f posicaoNave = player.getNode().getWorldTranslation();

                alvo.y = posicaoNave.y;

                Vector3f diferenca = alvo.subtract(posicaoNave);
                diferenca.y = 0f;

                if (diferenca.lengthSquared() > 0.0001f) {

                        Vector3f alvoInvertido = posicaoNave.subtract(diferenca);

                        player.getNode().lookAt(alvoInvertido, Vector3f.UNIT_Y);
                }
        }

        // ==========================================================
        // CRIAR PROJÉTIL
        // ==========================================================
        private void criarProjetil(Vector3f posicaoJogador, Vector3f direcao) {

                Vector3f posicaoInicial = posicaoJogador.clone().add(direcao.clone().mult(2.5f));

                Projetil projetil = new Projetil(
                                assetManager,
                                posicaoInicial,
                                direcao,
                                "Models/Disparos/disparo_plasma.obj",
                                new ColorRGBA(0.15f, 0.65f, 1f, 1f));

                projeteis.add(projetil);
                rootNode.attachChild(projetil.getNode());
        }

        private void criarProjetilRefletido(Vector3f posicaoOrigem, Vector3f posicaoAlvo) {

                Vector3f direcao = posicaoAlvo.clone().subtractLocal(posicaoOrigem);

                if (direcao.lengthSquared() < 0.001f) {
                        return;
                }

                direcao.normalizeLocal();

                Vector3f posicaoInicial = posicaoOrigem.clone()
                                .addLocal(direcao.clone().mult(2.5f));

                Projetil projetil = new Projetil(
                                assetManager,
                                posicaoInicial,
                                direcao,
                                "Models/Disparos/disparo_fogo.obj",
                                new ColorRGBA(1f, 0.35f, 0.04f, 1f));

                projeteisRefletidos.add(projetil);
                rootNode.attachChild(projetil.getNode());
        }

        private void atualizarProjeteisRefletidos(float tpf) {

                for (int i = projeteisRefletidos.size() - 1; i >= 0; i--) {

                        Projetil projetil = projeteisRefletidos.get(i);
                        projetil.atualizar(tpf);

                        Vector3f posicaoProjetil = projetil.getPosicao();
                        Vector3f posicaoNave = player.getNode().getWorldTranslation();

                        if (posicaoProjetil.distance(posicaoNave) <= 1.5f) {

                                rootNode.detachChild(projetil.getNode());
                                projeteisRefletidos.remove(i);

                                // Dano aplicado somente quando o tiro atinge a nave.
                                player.receberDano(10);

                        } else if (posicaoProjetil.distance(posicaoNave) > 60f) {

                                // Remove tiros que já passaram longe da nave.
                                rootNode.detachChild(projetil.getNode());
                                projeteisRefletidos.remove(i);
                        }
                }
        }

        private void limparProjeteisRefletidos() {

                for (Projetil projetil : projeteisRefletidos) {
                        rootNode.detachChild(projetil.getNode());
                }

                projeteisRefletidos.clear();
        }

        // ==========================================================
        // CALCULAR INTERVALO ENTRE SPAWNS
        // ==========================================================
        private float calcularIntervaloSpawn() {
                int marcosDeNivel = player.getNivel() / 10;

                float intervalo = intervaloSpawnInicial - (marcosDeNivel * reducaoSpawnPorMarco);

                return Math.max(intervaloSpawnMinimo, intervalo);
        }

        // ==========================================================
        // APLICAR UPGRADES
        // ==========================================================
        private void aplicarUpgrade(TipoUpgrade tipo) {

                audioManager.tocarUpgrade();

                switch (tipo) {

                        case VIDA_MAXIMA:
                                player.aumentarVidaMaxima(20);
                                break;

                        case REGENERACAO:
                                player.aumentarRegeneracao();
                                break;

                        case ESCUDO:
                                player.adicionarEscudo();
                                break;

                        case VELOCIDADE:
                                player.aumentarVelocidade(1f);
                                break;

                        case MULTI_DISPARO:
                                player.aumentarNivelMultiDisparo();
                                break;
                }
        }

        // ==========================================================
        // CRIAR INIMIGO
        // ==========================================================

        private void criarInimigo() {

                Vector3f posicaoJogador = player.getNode().getWorldTranslation();

                Vector3f posicaoInicial;

                int lado = (int) (Math.random() * 4);

                float distanciaNascimento = 30f;

                switch (lado) {
                        // Frente
                        case 0:
                                posicaoInicial = posicaoJogador.clone().add(
                                                (float) (Math.random() * 20f - 10f),
                                                0f,
                                                distanciaNascimento);
                                break;

                        // Trás
                        case 1:
                                posicaoInicial = posicaoJogador.clone().add(
                                                (float) (Math.random() * 20f - 10f),
                                                0f,
                                                -distanciaNascimento);
                                break;

                        // Esquerda
                        case 2:
                                posicaoInicial = posicaoJogador.clone().add(
                                                -distanciaNascimento,
                                                0f,
                                                (float) (Math.random() * 20f - 10f));
                                break;

                        // Direita
                        default:
                                posicaoInicial = posicaoJogador.clone().add(
                                                distanciaNascimento,
                                                0f,
                                                (float) (Math.random() * 20f - 10f));
                                break;
                }

                TipoAsteroide tipo = sortearTipoAsteroide();

                Inimigo inimigo = new Inimigo(
                                assetManager,
                                posicaoInicial,
                                posicaoJogador.clone(),
                                tipo);

                inimigos.add(inimigo);

                rootNode.attachChild(inimigo.getNode());
        }

        // ==========================================================
        // AVISO DO LIMBO
        // ==========================================================

        private void criarAvisoLimbo(BitmapFont fonte) {

                // Nó principal que controla as três linhas juntas
                avisoLimbo = new Node("AvisoLimbo");

                float tamanho = 34f;

                // ==================================================
                // LINHA 1 - WARNING
                // ==================================================
                BitmapText linha1 = new BitmapText(fonte);
                linha1.setSize(tamanho);
                linha1.setColor(ColorRGBA.Red);
                linha1.setText("!!! WARNING !!!");

                // ==================================================
                // LINHA 2 - ENTRADA NO LIMBO
                // ==================================================
                BitmapText linha2 = new BitmapText(fonte);
                linha2.setSize(tamanho);
                linha2.setColor(ColorRGBA.Red);
                linha2.setText("VOCÊ ENTROU NO LIMBO!");

                // ==================================================
                // LINHA 3 - RETORNO
                // ==================================================
                BitmapText linha3 = new BitmapText(fonte);
                linha3.setSize(tamanho);
                linha3.setColor(ColorRGBA.Red);
                linha3.setText("RETORNE IMEDIATAMENTE!");

                // Centraliza a terceira linha como referência
                float xBase = (cam.getWidth() - linha3.getLineWidth()) / 2f;

                // Posicionamento individual das linhas
                linha1.setLocalTranslation(xBase + 150f, 125f, 5f);
                linha2.setLocalTranslation(xBase + 7f, 90f, 5f);
                linha3.setLocalTranslation(xBase, 55f, 5f);

                // Junta as três linhas
                avisoLimbo.attachChild(linha1);
                avisoLimbo.attachChild(linha2);
                avisoLimbo.attachChild(linha3);

                // Começa escondido
                avisoLimbo.setCullHint(Node.CullHint.Always);

                guiNode.attachChild(avisoLimbo);
        }

        // ==========================================================
        // SETA LIMBO
        // ==========================================================

        private void criarSetaLimbo() {
                setaLimbo = new Node("SetaLimbo");

                // Carrega o modelo 3D
                Spatial modeloSeta = assetManager.loadModel("Models/SetaLimbo/seta_limbo.obj");

                // Ajusta o tamanho do modelo
                modeloSeta.setLocalScale(1f);

                setaLimbo.attachChild(modeloSeta);

                // Esconde a seta inicialmente
                setaLimbo.setCullHint(Spatial.CullHint.Always);

                // Adiciona ao cenário
                rootNode.attachChild(setaLimbo);
        }

        // ==========================================================
        // ATUALIZAR SETA LIMBO
        // ==========================================================

        private void atualizarSetaLimbo(float tpf) {

                if (setaLimbo == null || player == null) {
                        return;
                }

                // Esconde a seta quando o jogador não está no Limbo
                if (!jogadorNoLimbo) {
                        setaLimbo.setCullHint(Spatial.CullHint.Always);
                        return;
                }

                setaLimbo.setCullHint(Spatial.CullHint.Never);

                // Animação vertical suave
                tempoSeta += tpf * velocidadePulsacao;

                float pulsacao = FastMath.sin(tempoSeta) * 0.12f;

                // Posição atual da nave
                Vector3f posicaoJogador = player.getNode().getWorldTranslation();

                // Posiciona a seta acima da nave
                setaLimbo.setLocalTranslation(
                                posicaoJogador.x,
                                posicaoJogador.y + alturaSeta + pulsacao,
                                posicaoJogador.z);

                // Calcula a direção entre a nave e o centro do mapa
                Vector3f direcaoSegura = new Vector3f(
                                -posicaoJogador.x,
                                0f,
                                -posicaoJogador.z);

                // Evita calcular a rotação quando estiver no centro
                if (direcaoSegura.lengthSquared() < 0.001f) {
                        return;
                }

                direcaoSegura.normalizeLocal();

                // Calcula o ângulo para o modelo apontar ao centro
                float angulo = FastMath.atan2(direcaoSegura.x, direcaoSegura.z);

                // Rotaciona a seta no eixo vertical
                setaLimbo.setLocalRotation(new Quaternion().fromAngleAxis(angulo, Vector3f.UNIT_Y));
        }
        // ==========================================================
        // LIMBO
        // ==========================================================

        private void atualizarLimbo(float tpf) {
                Vector3f posicao = player.getPosition();

                // Distancia horizontal em relação ao centro do mapa.
                float distancia = (float) Math.sqrt(
                                posicao.x * posicao.x +
                                                posicao.z * posicao.z);

                boolean estaNoLimbo = distancia > LIMITE_MAPA;

                // ==================================================
                // ENTROU NO LIMBO
                // ==================================================

                if (estaNoLimbo && !jogadorNoLimbo) {
                        jogadorNoLimbo = true;

                        tempoDanoLimbo = 0f;
                        tempoPiscarLimbo = 0f;

                        avisoVisivel = true;

                        avisoLimbo.setCullHint(Node.CullHint.Never);
                        audioManager.tocarAlarmeLimbo();

                        System.out.println("JOGADOR ENTROU NO LIMBO!");
                }

                // ==================================================
                // SAIU DO LIMBO
                // ==================================================

                if (!estaNoLimbo && jogadorNoLimbo) {
                        jogadorNoLimbo = false;

                        tempoDanoLimbo = 0f;
                        tempoPiscarLimbo = 0f;

                        avisoLimbo.setCullHint(Node.CullHint.Always);
                        setaLimbo.setCullHint(Spatial.CullHint.Always);

                        starField.getNode().setCullHint(Node.CullHint.Never);

                        System.out.println("O JOGADOR RETORNOU AO ESPAÇO SEGURO!");

                        return;
                }

                // ==================================================
                // JOGADOR DENTRO DO LIMBO
                // ==================================================

                if (jogadorNoLimbo) {

                        // Remove todas as estrelas da visualização.
                        starField.getNode().setCullHint(Node.CullHint.Always);
                        atualizarSetaLimbo(tpf);

                        // Atualiza o aviso piscante.
                        tempoPiscarLimbo += tpf;

                        if (tempoPiscarLimbo >= 0.4f) {

                                avisoVisivel = !avisoVisivel;

                                tempoPiscarLimbo = 0f;

                                avisoLimbo.setCullHint(avisoVisivel ? Node.CullHint.Never : Node.CullHint.Always);

                                if (avisoVisivel) {
                                        audioManager.tocarAlarmeLimbo();
                                }
                        }

                        // Contabiliza o tempo para aplicar dano ao jogador.
                        tempoDanoLimbo += tpf;

                        if (tempoDanoLimbo >= INTERVALO_DANO_LIMBO) {

                                // Distância além do limite seguro.
                                float distanciaExtra = distancia - LIMITE_MAPA;

                                // Aumenta o dano conforme a distância.
                                int dano = 10 + (int) (distanciaExtra / 10f) * 5;

                                player.receberDano(dano);

                                tempoDanoLimbo = 0f;

                                System.out.println("LIMBO! DANO RECEBIDO: " + dano);

                                System.out.println("DISTÂNCIA ALÉM DO LIMITE: " + distanciaExtra);
                        }
                }
        }

        // ==========================================================
        // COLISAO ENTRE ASTEROIDES
        // ==========================================================

        private void verificarColisoesEntreAsteroides() {
                List<Inimigo> asteroides = new ArrayList<>(inimigos);
                List<Inimigo> remover = new ArrayList<>();
                List<Inimigo> processados = new ArrayList<>();

                List<TipoAsteroide> tiposFragmentos = new ArrayList<>();
                List<Vector3f> posicoesFragmentos = new ArrayList<>();

                for (int i = 0; i < asteroides.size(); i++) {
                        Inimigo a = asteroides.get(i);

                        if (remover.contains(a) || processados.contains(a)) {
                                continue;
                        }

                        for (int j = i + 1; j < asteroides.size(); j++) {
                                Inimigo b = asteroides.get(j);

                                if (remover.contains(b) || processados.contains(b)) {
                                        continue;
                                }

                                Vector3f posA = a.getPosicao().clone();
                                Vector3f posB = b.getPosicao().clone();

                                float raioA = obterRaioAsteroide(a.getTipo());
                                float raioB = obterRaioAsteroide(b.getTipo());

                                float distancia = posA.distance(posB);

                                if (distancia > raioA + raioB) {
                                        continue;
                                }

                                processados.add(a);
                                processados.add(b);

                                if (a.getTipo() == b.getTipo()) {
                                        refletirAsteroides(a, b, raioA, raioB);
                                } else {
                                        remover.add(a);
                                        remover.add(b);

                                        tiposFragmentos.add(a.getTipo());
                                        posicoesFragmentos.add(posA);

                                        tiposFragmentos.add(b.getTipo());
                                        posicoesFragmentos.add(posB);
                                }

                                break;
                        }
                }

                for (Inimigo asteroide : remover) {
                        rootNode.detachChild(asteroide.getNode());
                        inimigos.remove(asteroide);
                }

                for (int i = 0; i < tiposFragmentos.size(); i++) {
                        criarFragmentos(
                                        tiposFragmentos.get(i),
                                        posicoesFragmentos.get(i));
                }
        }

        private float obterRaioAsteroide(TipoAsteroide tipo) {
                switch (tipo) {
                        case PEQUENO:
                                return 0.5f;
                        case MEDIO:
                                return 1.0f;
                        case GRANDE:
                                return 1.8f;
                        default:
                                return 0.5f;
                }
        }

        // ==========================================================
        // IREFLETIR ASTEROIDES
        // ==========================================================
        private void refletirAsteroides(
                        Inimigo a,
                        Inimigo b,
                        float raioA,
                        float raioB) {

                Vector3f posA = a.getPosicao().clone();
                Vector3f posB = b.getPosicao().clone();

                Vector3f normal = posA.subtract(posB);

                if (normal.lengthSquared() < 0.0001f) {
                        normal.set(Vector3f.UNIT_X);
                } else {
                        normal.normalizeLocal();
                }

                Vector3f vA = a.getDirecao().mult(a.getVelocidade());
                Vector3f vB = b.getDirecao().mult(b.getVelocidade());

                Vector3f velocidadeRelativa = vA.subtract(vB);
                float aproximacao = velocidadeRelativa.dot(normal);

                // Só altera a trajetória se estiverem se aproximando.
                if (aproximacao < 0f) {
                        Vector3f novaVA = vA.subtract(
                                        normal.mult(aproximacao));

                        Vector3f novaVB = vB.add(
                                        normal.mult(aproximacao));

                        a.setDirecao(novaVA);
                        b.setDirecao(novaVB);
                }

                // Separa os asteroides para impedir colisões repetidas.
                float distanciaAtual = posA.distance(posB);
                float distanciaMinima = raioA + raioB + 0.05f;
                float sobreposicao = distanciaMinima - distanciaAtual;

                if (sobreposicao > 0f) {
                        Vector3f separacao = normal.mult(sobreposicao / 2f);

                        a.getNode().move(separacao);
                        b.getNode().move(separacao.negate());
                }
        }

        // ==========================================================
        // INICIAR BOSS
        // ==========================================================
        private void iniciarBoss() {
                iniciarBoss(null);
        }

        private void iniciarBoss(TipoBoss tipoEscolhido) {

                audioManager.tocarBossInicio();
                audioManager.iniciarMusicaBoss();

                estadoAtual = EstadoJogo.BOSS;

                tempoSpawn = 0f;

                limparInimigos();
                limparProjeteis();

                if (tipoEscolhido == null) {
                        gerenciadorBoss.iniciarBoss();
                } else {
                        gerenciadorBoss.iniciarBoss(tipoEscolhido);
                }

                inputManager.setCursorVisible(false);

                System.out.println("================================");
                System.out.println("TESTE DE BOSS: " + (tipoEscolhido == null ? "ALEATÓRIO" : tipoEscolhido));
                System.out.println("================================");
        }

        // ==========================================================
        // SORTEIO DE TIPO DE ASTEROIDE
        // ==========================================================
        private TipoAsteroide sortearTipoAsteroide() {

                double sorteio = Math.random();

                if (sorteio < 0.50) {
                        return TipoAsteroide.PEQUENO;
                }

                if (sorteio < 0.80) {
                        return TipoAsteroide.MEDIO;
                } else {
                        return TipoAsteroide.GRANDE;
                }
        }

        // ==========================================================
        // CRIAÇÃO DE ASTEROIDES
        // ==========================================================
        private void criarAsteroide(
                        TipoAsteroide tipo,
                        Vector3f posicaoInicial,
                        Vector3f posicaoAlvo) {

                Inimigo asteroide = new Inimigo(assetManager, posicaoInicial, posicaoAlvo, tipo);

                inimigos.add(asteroide);

                rootNode.attachChild(asteroide.getNode());
        }

        // ==========================================================
        // CRIAR FRAGMENTOS
        // ==========================================================
        private void criarFragmentos(TipoAsteroide tipoDestruido, Vector3f posicao) {

                TipoAsteroide tipoFragmento;

                switch (tipoDestruido) {
                        case MEDIO:
                                tipoFragmento = TipoAsteroide.PEQUENO;
                                break;

                        case GRANDE:
                                tipoFragmento = TipoAsteroide.MEDIO;
                                break;

                        case PEQUENO:
                        default:
                                return;
                }

                Vector3f[] deslocamentos = {
                                new Vector3f(1.5f, 0, 0),
                                new Vector3f(-1.5f, 0f, 0f),
                                new Vector3f(0f, 1.5f, 0),
                                new Vector3f(0f, -1.5f, 0)
                };

                for (Vector3f deslocamento : deslocamentos) {

                        Vector3f posicaoFragmento = posicao.clone().add(deslocamento);

                        criarAsteroide(
                                        tipoFragmento,
                                        posicaoFragmento,
                                        player.getNode().getWorldTranslation().clone());
                }
        }

        // ==========================================================
        // COLISÃO
        // ==========================================================

        private void verificarColisoesComInimigos() {

                Vector3f posicaoJogador = player.getNode().getWorldTranslation();

                for (int i = inimigos.size() - 1; i >= 0; i--) {

                        Inimigo inimigo = inimigos.get(i);

                        Vector3f posicaoInimigo = inimigo.getNode().getWorldTranslation();

                        float distanciaX = Math.abs(posicaoJogador.x - posicaoInimigo.x);
                        float distanciaY = Math.abs(posicaoJogador.y - posicaoInimigo.y);
                        float distanciaZ = Math.abs(posicaoJogador.z - posicaoInimigo.z);

                        /*
                         * Área aproximada da nave:
                         * X = Largura
                         * Y = Altura
                         * Z = Comprimento
                         *
                         * O tamanho do meteoro também é considerado
                         */

                        boolean colidiu = distanciaX <= 3.0f && distanciaY <= 1.2f && distanciaZ <= 2.5f;

                        if (colidiu) {

                                int dano = 0;

                                switch (inimigo.getTipo()) {
                                        case PEQUENO:
                                                dano = 10;
                                                break;

                                        case MEDIO:
                                                dano = 20;
                                                break;

                                        case GRANDE:
                                                dano = 30;
                                                break;
                                }

                                player.receberDano(dano);
                                audioManager.tocarDano();

                                rootNode.detachChild(inimigo.getNode());
                                inimigos.remove(i);

                                System.out.println("O jogador foi atingido por um " + inimigo.getTipo()
                                                + " causando " + dano + " de dano.");

                                if (player.getVida() <= 0) {
                                        jogadorMorreu();
                                }
                        }
                }
        }

        // ==========================================================
        // COLISÃO ENTRE PROJÉTEIS E INIMIGOS
        // ==========================================================
        private void verificarColisoesProjetilInimigo() {

                for (int p = projeteis.size() - 1; p >= 0; p--) {

                        Projetil projetil = projeteis.get(p);

                        Vector3f posicaoProjetil = projetil.getNode().getWorldTranslation();

                        boolean projetilAcertou = false;
                        boolean inimigoMorreu = false;
                        TipoAsteroide tipoMorto = null;

                        for (int i = inimigos.size() - 1; i >= 0; i--) {

                                Inimigo inimigo = inimigos.get(i);

                                Vector3f posicaoInimigo = inimigo.getNode().getWorldTranslation();

                                if (posicaoProjetil.distance(posicaoInimigo) <= 1.2f) {

                                        inimigo.receberDano(30);

                                        System.out.println("METEORO ATINGIDO");

                                        projetilAcertou = true;

                                        if (!inimigo.estaVivo()) {

                                                Vector3f posicaoDestruicao = inimigo.getPosicao().clone();

                                                tipoMorto = inimigo.getTipo();
                                                inimigoMorreu = true;

                                                rootNode.detachChild(inimigo.getNode());
                                                inimigos.remove(i);

                                                audioManager.tocarExplosao();

                                                criarFragmentos(tipoMorto, posicaoDestruicao);

                                                System.out.println("METEORO " + tipoMorto + " DESTRUÍDO");
                                        }

                                        break;
                                }
                        }

                        if (projetilAcertou) {
                                rootNode.detachChild(projetil.getNode());
                                projeteis.remove(p);
                        }

                        // Só aqui, depois de terminar de mexer nas listas
                        if (inimigoMorreu) {

                                adicionarScore(tipoMorto);

                                // Se o score iniciou o boss, as listas foram limpas: para tudo
                                if (estadoAtual != EstadoJogo.JOGANDO) {
                                        return;
                                }
                        }
                }
        }

        // ==========================================================
        // LIMPAR PROJÉTEIS DISTANTES
        // ==========================================================
        private void limparProjeteisDistantes() {

                Vector3f posicaoJogador = player.getNode().getWorldTranslation();

                for (int i = projeteis.size() - 1; i >= 0; i--) {

                        Projetil projetil = projeteis.get(i);

                        float distancia = posicaoJogador.distance(projetil.getPosicao());

                        if (distancia > 100f) {
                                rootNode.detachChild(projetil.getNode());
                                projeteis.remove(i);
                        }
                }
        }

        // ==========================================================
        // LIMPAR INIMIGOS
        // ==========================================================

        private void limparInimigos() {

                for (Inimigo inimigo : inimigos) {
                        rootNode.detachChild(inimigo.getNode());
                }

                inimigos.clear();
        }

        // ==========================================================
        // LIMPAR PROJÉTEIS
        // ==========================================================
        private void limparProjeteis() {

                for (Projetil projetil : projeteis) {
                        rootNode.detachChild(projetil.getNode());
                }

                projeteis.clear();
        }

        // ==========================================================
        // REINICIAR
        // ==========================================================

        private void reiniciarJogo() {

                recordeSalvoNaPartida = false;
                telaPause.esconder();

                score = 0;
                textoScore.setText("SCORE: " + score);

                limparInimigos();
                limparProjeteis();
                gerenciadorBoss.limpar();
                resetarLimbo();

                barraVidaBoss.getNode().setCullHint(Node.CullHint.Always);

                upgradeNode.setCullHint(Node.CullHint.Always);

                tempoSpawn = 0f;

                player.resetarProgresso();

                player.setPosition(new Vector3f(0, 0, 0));

                barraVida.atualizar(player.getVida(), player.getVidaMax());

                estadoAtual = EstadoJogo.JOGANDO;

                gameOverNode.setCullHint(Node.CullHint.Always);

                player.getNode().setCullHint(Node.CullHint.Never);

                textoVida.setCullHint(BitmapText.CullHint.Never);
                barraVida.getNode().setCullHint(Node.CullHint.Never);

                criarInimigo();

                inputManager.setCursorVisible(false);

                System.out.println("JOGO REINICIADO!");
        }

        // ==========================================================
        // VOLTAR AO MENU
        // ==========================================================

        private void voltarAoMenu() {

                if (!recordeSalvoNaPartida) {
                        rankingManager.registrarResultado(
                                        nickJogador,
                                        player.getNivel(),
                                        score);

                        recordeSalvoNaPartida = true;
                }

                telaPause.esconder();

                limparInimigos();
                limparProjeteis();
                gerenciadorBoss.limpar();
                audioManager.pararSonsContinuos();

                upgradeNode.setCullHint(Node.CullHint.Always);

                tempoSpawn = 0f;

                estadoAtual = EstadoJogo.MENU;

                gameOverNode.setCullHint(Node.CullHint.Always);

                if (menuNode.getParent() == null) {
                        guiNode.attachChild(menuNode);
                }

                menuNode.setCullHint(Node.CullHint.Never);

                player.getNode().setCullHint(Node.CullHint.Always);
                starField.getNode().setCullHint(Node.CullHint.Always);

                textoVida.setCullHint(BitmapText.CullHint.Always);
                barraVida.getNode().setCullHint(Node.CullHint.Always);

                inputManager.setCursorVisible(true);

                System.out.println("VOLTANDO AO MENU...");

                audioManager.iniciarMusicaMenu();

                atualizarRankingHUD();
        }

        // ==========================================================
        // MOSTRAR MENU
        // ==========================================================

        private void mostrarMenu() {

                audioManager.iniciarMusicaMenu();
                estadoAtual = EstadoJogo.MENU;

                menu.getNode().setCullHint(Node.CullHint.Never);
                gameOverNode.setCullHint(Node.CullHint.Always);

                player.getNode().setCullHint(Node.CullHint.Always);
                starField.getNode().setCullHint(Node.CullHint.Always);

                textoVida.setCullHint(BitmapText.CullHint.Always);
                barraVida.getNode().setCullHint(Node.CullHint.Always);

                inputManager.setCursorVisible(true);
        }

        // ==========================================================
        // ATUALIZAR BOSS
        // ==========================================================
        private void atualizarBoss(float tpf) {

                player.atualizarRegeneração(tpf);
                player.atualizarEscudo(tpf);

                gerenciadorBoss.atualizar(tpf);

                // ==================================================
                // ASTEROIDES COMUNS A PARTIR DO NÍVEL 60
                // ==================================================

                if (player.getNivel() >= 60) {

                        tempoSpawn += tpf;

                        float intervaloSpawnAtual = calcularIntervaloSpawn();

                        if (tempoSpawn >= intervaloSpawnAtual) {
                                criarInimigo();
                                tempoSpawn = 0f;
                        }

                        for (Inimigo inimigo : inimigos) {
                                inimigo.atualizar(tpf);
                        }

                        verificarColisoesEntreAsteroides();
                }

                // ==================================================
                // PONTUAÇÃO DOS BOSSES
                // ==================================================

                score += gerenciadorBoss.consumirScorePendente();

                textoScore.setText("SCORE: " + score);

                // ==================================================
                // BARRA DE VIDA DO BOSS
                // ==================================================

                int vidaBoss = gerenciadorBoss.getVidaBossAtual();
                int vidaBossMax = gerenciadorBoss.getVidaBossMaxima();

                if (vidaBossMax > 0) {

                        barraVidaBoss.getNode().setCullHint(Node.CullHint.Never);
                        barraVidaBoss.atualizar(vidaBoss, vidaBossMax);

                } else {

                        barraVidaBoss.getNode().setCullHint(Node.CullHint.Always);
                }

                gerenciadorBoss.verificarColisaoPlayer();

                // ==================================================
                // MOVIMENTAÇÃO DOS PROJÉTEIS
                // ==================================================

                for (Projetil projetil : projeteis) {
                        projetil.atualizar(tpf);
                }

                for (int i = projeteis.size() - 1; i >= 0; i--) {

                        Projetil projetil = projeteis.get(i);

                        boolean eraBossBlindado = gerenciadorBoss
                                        .getTipoBossAtual() == TipoBoss.ASTEROIDE_GIGANTE_BLINDADO
                                        && gerenciadorBoss.getVidaBossAtual() > 0;

                        boolean acertou = gerenciadorBoss.receberDano(
                                        projetil.getPosicao(),
                                        30,
                                        player.getNivel());

                        if (acertou) {

                                if (eraBossBlindado) {
                                        audioManager.tocarImpactoBlindado();
                                }

                                Vector3f origemReflexao = gerenciadorBoss.consumirPosicaoTiroRefletido();

                                if (origemReflexao != null) {

                                        System.out.println("O BOSS REFLETIU O TIRO");

                                        Vector3f posicaoNave = player.getNode().getWorldTranslation().clone();

                                        criarProjetilRefletido(origemReflexao, posicaoNave);
                                }

                                rootNode.detachChild(projetil.getNode());
                                projeteis.remove(i);
                        }
                }

                // ==================================================
                // COLISÕES DOS ASTEROIDES COMUNS DURANTE O BOSS
                // ==================================================

                if (player.getNivel() >= 60) {

                        verificarColisoesComInimigos();

                        verificarColisoesProjetilInimigo();
                }

                // ==================================================
                // ATUALIZAR PROJÉTEIS REFLETIDOS
                // ==================================================

                atualizarProjeteisRefletidos(tpf);

                limparProjeteisDistantes();

                atualizarCameraEHud();

                if (jogadorPodeAgir()) {
                        atualizarOrientacaoNavePeloMouse();
                }

                if (!player.estaVivo()) {
                        jogadorMorreu();
                        return;
                }

                // ==================================================
                // FIM DO BOSS
                // ==================================================

                if (gerenciadorBoss.acabouAgora()) {

                        audioManager.pararMusicaBoss();
                        audioManager.tocarBossMorte();

                        limparProjeteis();

                        iniciarEscolhaUpgrade();

                        audioManager.iniciarMotorNave();
                }
        }

        // ==========================================================
        // UPDATE
        // ==========================================================

        @Override
        public void simpleUpdate(float tpf) {

                atualizarMiraMouse();

                if (estadoAtual != EstadoJogo.BOSS) {
                        barraVidaBoss.getNode().setCullHint(Node.CullHint.Always);

                        limparProjeteisRefletidos();
                }

                gerenciadorBoss.atualizarOndasChoque(tpf);

                // Só executa o Limbo durante a partida
                if (estadoAtual != EstadoJogo.JOGANDO && estadoAtual != EstadoJogo.BOSS) {
                        return;
                }

                // Atualiza o sistema do Limbo.
                atualizarLimbo(tpf);

                // Verifica se o dano do limbo matou o jogador
                if (!player.estaVivo()) {
                        jogadorMorreu();
                        return;
                }

                // Atualiza o boss normalmente
                if (estadoAtual == EstadoJogo.BOSS) {
                        atualizarBoss(tpf);
                        return;
                }

                // SPAWN CONTÍNUO
                tempoSpawn += tpf;

                float intervaloSpawnAtual = calcularIntervaloSpawn();

                if (tempoSpawn >= intervaloSpawnAtual) {
                        criarInimigo();
                        tempoSpawn = 0f;
                }

                // ATUALIZAR INIMIGOS
                for (Inimigo inimigo : inimigos) {
                        inimigo.atualizar(tpf);
                }
                verificarColisoesEntreAsteroides();

                // ATUALIZAR PROJÉTEIS
                for (Projetil projetil : projeteis) {
                        projetil.atualizar(tpf);
                }

                verificarColisoesComInimigos();

                // Pode ter morrido na colisão
                if (estadoAtual != EstadoJogo.JOGANDO) {
                        return;
                }

                verificarColisoesProjetilInimigo();

                // Pode ter entrado no boss na colisão de projéteis
                if (estadoAtual != EstadoJogo.JOGANDO) {
                        return;
                }

                player.atualizarRegeneração(tpf);
                player.atualizarEscudo(tpf);

                limparProjeteisDistantes();

                atualizarCameraEHud();

                // MORTE
                if (!player.estaVivo()) {
                        jogadorMorreu();
                }

                // MIRA
                if (jogadorPodeAgir()) {
                        atualizarOrientacaoNavePeloMouse();
                }
        }
}
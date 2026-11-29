package br.com.astrosurvivor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;

public class GerenciadorBoss {

        private final AssetManager assetManager;
        private final Node rootNode;
        private final Player player;

        private final List<Inimigo> fragmentos = new ArrayList<>();
        private final List<Inimigo> minions = new ArrayList<>();

        private final List<AsteroideExplosivo> explosivos = new ArrayList<>();

        private final List<OndaChoque> ondasChoque = new ArrayList<>();

        private float tempoRestanteFragmentos = -1f;
        private static final float LIMITE_FRAGMENTOS = 40f;

        private float tempoProtecaoColisaoBoss = 0f;

        private int scorePendente = 0;
        private int scoreHorda = 0;

        private Boss bossAtual;

        private TipoBoss tipoBossAtual;

        private boolean bossAtivo = false;

        private boolean bossTerminou = false;

        private boolean tiroRefletidoPendente = false;

        private Vector3f posicaoTiroRefletidoPendente;

        // =========================================
        // HORDA
        // =========================================

        private float tempoHorda = 0f;

        private final float duracaoHorda = 30f;

        private float tempoSpawnHorda = 0f;

        private final float intervaloHorda = 0.35f;

        // =========================================
        // CONSTRUTOR
        // =========================================

        public GerenciadorBoss(
                        AssetManager assetManager,
                        Node rootNode,
                        Player player) {

                this.assetManager = assetManager;
                this.rootNode = rootNode;
                this.player = player;
        }

        // =========================================
        // INICIAR BOSS
        // =========================================

        public void iniciarBoss() {
                iniciarBoss(sortearBoss());
        }

        public void iniciarBoss(TipoBoss tipo) {

                limpar();

                scoreHorda = 0;

                tipoBossAtual = tipo;

                bossAtivo = true;
                bossTerminou = false;

                tempoHorda = 0f;
                tempoSpawnHorda = 0f;

                Vector3f posicaoPlayer = player.getPosition().clone();

                Vector3f posicaoInicial = posicaoPlayer
                                .clone()
                                .add(0, 0, -35f);

                if (tipoBossAtual == TipoBoss.HORDA) {

                        System.out.println("BOSS: HORDA");
                        System.out.println("SOBREVIVA POR " + duracaoHorda + " SEGUNDOS!");

                        return;
                }

                if (tipoBossAtual == TipoBoss.METEORO_EXPLOSIVO) {

                        AsteroideExplosivo explosivo = new AsteroideExplosivo(
                                        assetManager,
                                        posicaoInicial,
                                        posicaoPlayer,
                                        true);

                        explosivos.add(explosivo);
                        rootNode.attachChild(explosivo.getNode());

                        return;
                }

                bossAtual = new Boss(
                                assetManager,
                                posicaoInicial,
                                posicaoPlayer,
                                tipoBossAtual);

                rootNode.attachChild(bossAtual.getNode());

                System.out.println("BOSS INICIADO: " + tipoBossAtual);
        }

        // =========================================
        // SORTEAR BOSS
        // =========================================

        private TipoBoss sortearBoss() {

                TipoBoss[] bosses = TipoBoss.values();

                return bosses[new Random().nextInt(bosses.length)];
        }

        // =========================================
        // UPDATE
        // =========================================

        public void atualizar(float tpf) {

                if (!bossAtivo) {
                        return;
                }

                // =========================================
                // ONDA DE CHOQUE
                // =========================================
                if (tempoProtecaoColisaoBoss > 0f) {
                        tempoProtecaoColisaoBoss -= tpf;
                }

                // =========================================
                // HORDA
                // =========================================

                if (tipoBossAtual == TipoBoss.HORDA) {

                        atualizarHorda(tpf);

                        return;
                }

                // =========================================
                // BOSS
                // =========================================

                if (bossAtual != null) {

                        bossAtual.atualizar(tpf);
                }

                // =========================================
                // EXPLOSIVOS
                // =========================================

                for (AsteroideExplosivo explosivo : explosivos) {

                        explosivo.atualizar(tpf);
                }

                // =========================================
                // FRAGMENTOS
                // =========================================

                for (Inimigo inimigo : fragmentos) {

                        inimigo.atualizar(tpf);
                }

                // =========================================
                // MINIONS
                // =========================================

                for (Inimigo minion : minions) {
                        minion.atualizar(tpf);
                }

                // =========================================
                // TEMPO RESTANTE FRAGMENTOS
                // =========================================
                if (tempoRestanteFragmentos >= 0f) {
                        tempoRestanteFragmentos -= tpf;

                        if (tempoRestanteFragmentos <= 0f && (!fragmentos.isEmpty() || !explosivos.isEmpty())) {
                                reiniciarBossAtual();
                                return;
                        }
                }

                // =========================================
                // VERIFICA A CONCLUSÃO DO BOSS
                // =========================================
                verificarConclusao();
        }

        // =========================================
        // HORDA
        // =========================================

        private void atualizarHorda(float tpf) {

                tempoHorda += tpf;
                tempoSpawnHorda += tpf;

                for (Inimigo inimigo : fragmentos) {
                        inimigo.atualizar(tpf);
                }

                if (tempoSpawnHorda >= intervaloHorda) {
                        criarMeteoroHorda();
                        tempoSpawnHorda = 0f;
                }

                if (tempoHorda >= duracaoHorda) {
                        if (scoreHorda >= 1000) {
                                System.out.println("HORDA DERROTADA!");

                                bossAtivo = false;
                                bossTerminou = true;
                                limpar();
                        } else {
                                System.out.println("Você precisa de 1000 pontos na Horda. " + "Pontuação atual: "
                                                + scoreHorda);

                                tempoHorda = 0f;
                                tempoSpawnHorda = 0f;
                        }
                }
        }

        public boolean acabouAgora() {
                if (bossTerminou) {
                        bossTerminou = false;
                        return true;
                }
                return false;
        }

        // =========================================
        // CRIAR METEORO DA HORDA
        // =========================================

        private void criarMeteoroHorda() {

                Vector3f posicaoPlayer = player.getPosition();

                int lado = (int) (Math.random() * 4);

                float distancia = 30f;

                Vector3f posicao;

                switch (lado) {

                        case 0:
                                posicao = posicaoPlayer.clone().add((float) (Math.random() * 20f - 10f), 0, distancia);
                                break;

                        case 1:
                                posicao = posicaoPlayer.clone().add((float) (Math.random() * 20f - 10f), 0, -distancia);
                                break;

                        case 2:
                                posicao = posicaoPlayer.clone().add(-distancia, 0, (float) (Math.random() * 20f - 10f));
                                break;

                        default:
                                posicao = posicaoPlayer.clone().add(distancia, 0, (float) (Math.random() * 20f - 10f));
                }

                Inimigo inimigo = new Inimigo(
                                assetManager,
                                posicao,
                                posicaoPlayer.clone(),
                                TipoAsteroide.PEQUENO);

                fragmentos.add(inimigo);

                rootNode.attachChild(inimigo.getNode());
        }

        // =========================================
        // PROJÉTIL ACERTA BOSS
        // =========================================

        public boolean receberDano(Vector3f posicaoProjetil, int dano, int nivelJogador) {

                tiroRefletidoPendente = false;
                posicaoTiroRefletidoPendente = null;

                // Reflexão: começa em 30%, aumenta 5% a cada 10 níveis.
                int marcosNivel = nivelJogador / 10;

                float chanceReflexao = Math.min(
                                1f,
                                0.30f + marcosNivel * 0.05f);

                // BOSS PRINCIPAL
                if (bossAtual != null) {

                        float distancia = posicaoProjetil.distance(
                                        bossAtual.getPosicao());

                        if (distancia <= 5f) {

                                boolean podeRefletir = tipoBossAtual == TipoBoss.ASTEROIDE_GIGANTE || tipoBossAtual == TipoBoss.ASTEROIDE_GIGANTE_BLINDADO;

                                if (podeRefletir && Math.random() < chanceReflexao) {

                                        tiroRefletidoPendente = true;

                                        posicaoTiroRefletidoPendente = bossAtual.getPosicao().clone();
                                }

                                // Bosses gigantes podem gerar minions ao receber dano.
                                if (tipoBossAtual == TipoBoss.ASTEROIDE_GIGANTE || tipoBossAtual == TipoBoss.ASTEROIDE_GIGANTE_BLINDADO) {
                                        tentarCriarMinion(nivelJogador, bossAtual.getPosicao());
                                }

                                bossAtual.receberDano(dano);

                                if (!bossAtual.estaVivo()) {
                                        destruirBoss();
                                }

                                return true;
                        }
                }

                // METEOROS EXPLOSIVOS
                for (int i = explosivos.size() - 1; i >= 0; i--) {

                        AsteroideExplosivo explosivo = explosivos.get(i);

                        float distancia = posicaoProjetil.distance(
                                        explosivo.getPosicao());

                        if (distancia <= 2f) {

                                if (explosivo.isBoss() && tipoBossAtual == TipoBoss.METEORO_EXPLOSIVO) {

                                        if (Math.random() < chanceReflexao) {
                                                tiroRefletidoPendente = true;
                                                posicaoTiroRefletidoPendente = explosivo.getPosicao().clone();
                                        }

                                        tentarCriarMinion(nivelJogador, explosivo.getPosicao());
                                }

                                explosivo.receberDano(dano);

                                if (!explosivo.estaVivo()) {
                                        destruirExplosivo(explosivo, i);
                                }

                                return true;
                        }
                }

                // FRAGMENTOS
                for (int i = fragmentos.size() - 1; i >= 0; i--) {

                        Inimigo inimigo = fragmentos.get(i);

                        float distancia = posicaoProjetil.distance(
                                        inimigo.getPosicao());

                        if (distancia <= 1.2f) {

                                inimigo.receberDano(dano);

                                if (!inimigo.estaVivo()) {
                                        destruirFragmento(inimigo, i);
                                }

                                return true;
                        }
                }

                // MINIONS

                for (int i = minions.size() - 1; i >= 0; i--) {

                        Inimigo minion = minions.get(i);

                        float distancia = posicaoProjetil.distance(minion.getPosicao());

                        if (distancia <= 1.2f) {

                                minion.receberDano(dano);

                                if (!minion.estaVivo()) {

                                        rootNode.detachChild(minion.getNode());
                                        minions.remove(i);

                                        scorePendente += 100;
                                }

                                return true;
                        }
                }

                return false;
        }

        // =========================================
        // CRIAÇÃO DE MINIONS
        // =========================================

        private void tentarCriarMinion(int nivelJogador, Vector3f posicaoBoss) {

                if (nivelJogador < 20) {
                        return;
                }

                int marcosNivel = (nivelJogador - 20) / 10;

                float chanceMinion = Math.min(0.50f, 0.10f + marcosNivel * 0.05f);

                if (Math.random() >= chanceMinion) {
                        return;
                }

                Vector3f posicaoInicial = posicaoBoss.clone();

                float angulo = (float) (Math.random() * Math.PI * 2);
                float distancia = 5f + (float) (Math.random() * 3f);

                Vector3f deslocamento = new Vector3f(
                        (float) Math.cos(angulo) * distancia,
                        0f,
                        (float) Math.sin(angulo) * distancia
                );

                posicaoInicial.addLocal(deslocamento);

                Inimigo minion = new Inimigo(
                        assetManager,
                        posicaoInicial,
                        player.getPosition().clone(),
                        TipoAsteroide.PEQUENO);

                minions.add(minion);

                rootNode.attachChild(minion.getNode());

                System.out.println("BOSS GEROU UM MINION! Chance: " + (int) (chanceMinion * 100) + "%");
                }

        // =========================================
        // CONSUMIR TIRO REFLETIDO
        // =========================================
        public Vector3f consumirPosicaoTiroRefletido() {
                Vector3f posicao = posicaoTiroRefletidoPendente;
                posicaoTiroRefletidoPendente = null;
                tiroRefletidoPendente = false;

                return posicao == null ? null : posicao.clone();
        }

        // =========================================
        // DESTRUIR BOSS
        // =========================================

        private void destruirBoss() {

                Vector3f posicao = bossAtual.getPosicao().clone();

                rootNode.detachChild(bossAtual.getNode());

                tempoRestanteFragmentos = LIMITE_FRAGMENTOS;

                switch (tipoBossAtual) {

                        // =====================================
                        // GIGANTE
                        // =====================================

                        case ASTEROIDE_GIGANTE:
                                scorePendente += 1000;
                                criarGrandes(posicao);
                                break;

                        // =====================================
                        // BLINDADO
                        // =====================================

                        case ASTEROIDE_GIGANTE_BLINDADO:
                                scorePendente += 2000;
                                criar32Pequenos(posicao);
                                break;

                        default:
                                break;
                }

                bossAtual = null;

                verificarConclusao();
        }

        // =========================================
        // REINICIAR BOSS ATUAL
        // =========================================
        private void reiniciarBossAtual() {
                TipoBoss tipo = tipoBossAtual;

                limpar();

                tipoBossAtual = tipo;
                bossAtivo = true;
                bossTerminou = false;

                tempoRestanteFragmentos = -1f;
                tempoHorda = 0f;
                tempoSpawnHorda = 0f;

                Vector3f posicaoPlayer = player.getPosition().clone();
                Vector3f posicaoInicial = posicaoPlayer.clone().add(0, 0, -35f);

                if (tipo == TipoBoss.METEORO_EXPLOSIVO) {
                        AsteroideExplosivo explosivo = new AsteroideExplosivo(assetManager, posicaoInicial,
                                        posicaoPlayer, true);
                        explosivos.add(explosivo);
                        rootNode.attachChild(explosivo.getNode());
                } else if (tipo != TipoBoss.HORDA) {
                        bossAtual = new Boss(assetManager, posicaoInicial, posicaoPlayer, tipo);
                        rootNode.attachChild(bossAtual.getNode());
                }

                System.out.println("Tempo esgotado! O boss será reiniciado.");
        }

        // =========================================
        // GIGANTE → 4 GRANDES
        // =========================================

        private void criarGrandes(Vector3f centro) {

                for (int i = 0; i < 4; i++) {
                        Vector3f deslocamento = obterDeslocamento(i, 5f);
                        criarFragmento(TipoAsteroide.GRANDE, centro.clone().add(deslocamento));
                }
        }

        // =========================================
        // GRANDE → 4 MÉDIOS
        // =========================================

        private void criarMedios(
                        Vector3f centro) {

                for (int i = 0; i < 4; i++) {

                        Vector3f deslocamento = obterDeslocamento(
                                        i,
                                        3f);

                        criarFragmento(
                                        TipoAsteroide.MEDIO,
                                        centro.clone()
                                                        .add(deslocamento));
                }
        }

        // =========================================
        // MÉDIO → 4 PEQUENOS
        // =========================================

        private void criarPequenos(
                        Vector3f centro) {

                for (int i = 0; i < 4; i++) {

                        Vector3f deslocamento = obterDeslocamento(
                                        i,
                                        2f);

                        criarFragmento(
                                        TipoAsteroide.PEQUENO,
                                        centro.clone()
                                                        .add(deslocamento));
                }
        }

        // =========================================
        // BLINDADO → 32 PEQUENOS
        // =========================================

        private void criar32Pequenos(
                        Vector3f centro) {

                for (int i = 0; i < 32; i++) {

                        double angulo = Math.random()
                                        * Math.PI * 2;

                        float distancia = 2f
                                        + (float) (Math.random()
                                                        * 5f);

                        Vector3f posicao = centro.clone().add(
                                        (float) Math.cos(angulo)
                                                        * distancia,
                                        0,
                                        (float) Math.sin(angulo)
                                                        * distancia);

                        criarFragmento(
                                        TipoAsteroide.PEQUENO,
                                        posicao);
                }
        }

        // =========================================
        // CRIAR FRAGMENTO
        // =========================================

        private void criarFragmento(
                        TipoAsteroide tipo,
                        Vector3f posicao) {

                Inimigo inimigo = new Inimigo(
                                assetManager,
                                posicao,
                                player.getPosition()
                                                .clone(),
                                tipo);

                fragmentos.add(inimigo);

                rootNode.attachChild(
                                inimigo.getNode());
        }

        // =========================================
        // DESTRUIR FRAGMENTO
        // =========================================

        private void destruirFragmento(Inimigo inimigo, int indice) {

                Vector3f posicao = inimigo.getPosicao().clone();

                TipoAsteroide tipo = inimigo.getTipo();

                rootNode.detachChild(inimigo.getNode());

                fragmentos.remove(indice);

                int pontos = 0;

                switch (tipo) {

                        case PEQUENO:
                                pontos = 100;
                                break;

                        case MEDIO:
                                pontos = 200;
                                break;

                        case GRANDE:
                                pontos = 300;
                                break;
                }

                scorePendente += pontos;

                if (tipoBossAtual == TipoBoss.HORDA) {
                        scoreHorda += pontos;
                }

                // =====================================
                // FRAGMENTAÇÃO DO BOSS GIGANTE
                // =====================================

                if (tipoBossAtual == TipoBoss.ASTEROIDE_GIGANTE) {

                        if (tipo == TipoAsteroide.GRANDE) {

                                criarMedios(posicao);

                        } else if (tipo == TipoAsteroide.MEDIO) {

                                criarPequenos(posicao);
                        }
                }

                verificarConclusao();
        }

        // =========================================
        // DESTRUIR EXPLOSIVO
        // =========================================

        private void destruirExplosivo(AsteroideExplosivo explosivo, int indice) {
                Vector3f posicao = explosivo.getPosicao().clone();

                boolean eraBoss = explosivo.isBoss();

                OndaChoque onda = new OndaChoque(
                                assetManager,
                                posicao,
                                eraBoss ? 2f : 5f,
                                eraBoss ? 22f : 10f,
                                eraBoss ? 60 : 20);

                ondasChoque.add(onda);
                rootNode.attachChild(onda.getNode());

                rootNode.detachChild(explosivo.getNode());

                explosivos.remove(indice);

                // =====================================
                // BOSS EXPLODE
                // =====================================

                if (eraBoss) {
                        tempoRestanteFragmentos = LIMITE_FRAGMENTOS;
                        scorePendente += 1500;
                        for (int i = 0; i < 24; i++) {
                                double angulo = Math.random() * Math.PI * 2;

                                float distancia = 3f + (float) (Math.random() * 5f);

                                Vector3f posicaoFragmento = posicao.clone().add((float) Math.cos(angulo) * distancia, 0,
                                                (float) Math.sin(angulo) * distancia);

                                AsteroideExplosivo pequeno = new AsteroideExplosivo(
                                                assetManager,
                                                posicaoFragmento,
                                                player.getPosition().clone(),
                                                false);

                                explosivos.add(pequeno);

                                rootNode.attachChild(pequeno.getNode());
                        }
                        return;
                }

                // =====================================
                // PEQUENO EXPLODIU
                // =====================================

                verificarConclusao();
        }

        // =========================================
        // CONCLUSÃO
        // =========================================

        private void verificarConclusao() {

                if (!bossAtivo) {
                        return;
                }

                // HORDA
                if (tipoBossAtual == TipoBoss.HORDA) {

                        return;
                }

                // BOSS PRINCIPAL AINDA VIVO
                if (bossAtual != null) {
                        return;
                }

                // FRAGMENTOS RESTANTES
                if (!fragmentos.isEmpty()) {
                        return;
                }

                // EXPLOSIVOS RESTANTES
                if (!explosivos.isEmpty()) {
                        return;
                }

                // Remove todos os minions restantes da batalha
                limparMinions();

                // Finaliza o Boss
                bossAtivo = false;
                bossTerminou = true;

                System.out.println("================================");

                System.out.println("BOSS DERROTADO!");

                System.out.println("================================");
        }

        // =========================================
        // DESLOCAMENTO
        // =========================================

        private Vector3f obterDeslocamento(
                        int indice,
                        float distancia) {

                switch (indice) {

                        case 0:
                                return new Vector3f(
                                                distancia,
                                                0,
                                                0);

                        case 1:
                                return new Vector3f(
                                                -distancia,
                                                0,
                                                0);

                        case 2:
                                return new Vector3f(
                                                0,
                                                0,
                                                distancia);

                        default:
                                return new Vector3f(
                                                0,
                                                0,
                                                -distancia);
                }
        }

        // =========================================
        // STATUS
        // =========================================

        public boolean estaAtivo() {

                return bossAtivo;
        }

        public boolean foiDerrotado() {

                return !bossAtivo;
        }

        public TipoBoss getTipoBossAtual() {

                return tipoBossAtual;
        }

        // =========================================
        // LIMPAR
        // =========================================

        public void limpar() {

                if (bossAtual != null) {

                        rootNode.detachChild(bossAtual.getNode());

                        bossAtual = null;
                }

                for (Inimigo inimigo : fragmentos) {

                        rootNode.detachChild(inimigo.getNode());
                }

                fragmentos.clear();

                for (Inimigo minion : minions) {
                        rootNode.detachChild(minion.getNode());
                }

                minions.clear();

                for (AsteroideExplosivo explosivo : explosivos) {

                        rootNode.detachChild(explosivo.getNode());
                }

                explosivos.clear();

                bossAtivo = false;
        }

         // =========================================
        // LIMPAR MINIONS
        // =========================================

        private void limparMinions() {

                for (Inimigo minion : minions) {
                        rootNode.detachChild(minion.getNode());
                }

                minions.clear();

                System.out.println("MINIONS DA BATALHA REMOVIDOS!");
        }


        // =========================================
        // ATUALIZAR ONDAS DE CHOQUE
        // =========================================
        public void atualizarOndasChoque(float tpf) {
                for (int i = ondasChoque.size() - 1; i >= 0; i--) {
                        OndaChoque onda = ondasChoque.get(i);

                        onda.atualizar(tpf, player);

                        if (onda.terminou()) {
                                rootNode.detachChild(onda.getNode());
                                ondasChoque.remove(i);
                        }
                }
        }

        // ==========================================================
        // LEITURA DE PONTUAÇÃO SEM XP
        // ==========================================================
        public int consumirScorePendente() {
                int pontos = scorePendente;
                scorePendente = 0;
                return pontos;
        }

        // =========================================
        // COLISÃO DO PLAYER COM OS BOSSES E ASTEROIDES
        // =========================================

        public void verificarColisaoPlayer() {

                Vector3f posicaoPlayer = player.getPosition().clone();

                // =====================================
                // COLISÃO COM O BOSS GIGANTE COMUM
                // OU BLINDADO
                // =====================================

                if (bossAtual != null) {

                        float distancia = posicaoPlayer.distance(
                                        bossAtual.getPosicao());

                        if (distancia <= 6f) {

                                aplicarColisaoBoss(
                                                bossAtual.getPosicao());

                                // O boss continua existindo.
                                // Não removemos nem destruímos ele.
                                posicaoPlayer = player.getPosition().clone();
                        }
                }

                // =====================================
                // COLISÃO COM O BOSS EXPLOSIVO
                // =====================================

                for (AsteroideExplosivo explosivo : explosivos) {

                        if (!explosivo.isBoss()) {
                                continue;
                        }

                        float distancia = posicaoPlayer.distance(
                                        explosivo.getPosicao());

                        if (distancia <= 5f) {

                                aplicarColisaoBoss(
                                                explosivo.getPosicao());

                                // O meteoro explosivo gigante
                                // também permanece na tela.
                                posicaoPlayer = player.getPosition().clone();
                        }
                }

                // =====================================
                // COLISÃO COM FRAGMENTOS
                // =====================================

                for (int i = fragmentos.size() - 1; i >= 0; i--) {

                        Inimigo inimigo = fragmentos.get(i);

                        float distancia = posicaoPlayer.distance(
                                        inimigo.getPosicao());

                        if (distancia <= 3f) {

                                int dano;

                                switch (inimigo.getTipo()) {

                                        case PEQUENO:
                                                dano = 10;
                                                break;

                                        case MEDIO:
                                                dano = 20;
                                                break;

                                        default:
                                                dano = 30;
                                                break;
                                }

                                player.receberDano(dano);

                                rootNode.detachChild(
                                                inimigo.getNode());

                                fragmentos.remove(i);
                        }
                }

                // =====================================
                // COLISÃO COM MINIONS
                // =====================================

                for (int i = minions.size() - 1; i >= 0; i--) {

                        Inimigo minion = minions.get(i);

                        float distancia = player.getPosition().distance(minion.getPosicao());

                        if (distancia <= 3f) {

                                player.receberDano(10);

                                rootNode.detachChild(minion.getNode());
                                minions.remove(i);
                        }
                }

                // =====================================
                // COLISÃO COM ASTEROIDES EXPLOSIVOS
                // PEQUENOS
                // =====================================

                for (int i = explosivos.size() - 1; i >= 0; i--) {

                        AsteroideExplosivo explosivo = explosivos.get(i);

                        // O boss gigante nunca é removido
                        // por colisão com o jogador.
                        if (explosivo.isBoss()) {
                                continue;
                        }

                        float distancia = player.getPosition().distance(
                                        explosivo.getPosicao());

                        if (distancia <= 3f) {

                                player.receberDano(
                                                explosivo.getDanoExplosao());

                                rootNode.detachChild(
                                                explosivo.getNode());

                                explosivos.remove(i);
                        }
                }
        }

        // =========================================
        // APLICAR DANO E EMPURRÃO AO COLIDIR COM BOSS
        // =========================================

        private void aplicarColisaoBoss(Vector3f posicaoBoss) {

                // Impede que a colisão cause dano em todos
                // os quadros consecutivos.
                if (tempoProtecaoColisaoBoss > 0f) {
                        return;
                }

                int vidaAtual = player.getVida();

                if (vidaAtual <= 0) {
                        return;
                }

                // Dano equivalente a 50% da vida atual.
                int dano = Math.max(1, (int) Math.ceil(
                                vidaAtual * 0.50));

                player.receberDano(dano);

                // Calcula a direção para afastar a nave do boss.
                Vector3f direcaoEmpurrao = player.getPosition()
                                .subtract(posicaoBoss);

                // Evita erro caso as duas posições coincidam.
                if (direcaoEmpurrao.lengthSquared() < 0.001f) {
                        direcaoEmpurrao = Vector3f.UNIT_Z.clone();
                }

                direcaoEmpurrao.normalizeLocal();

                // Empurra a nave para longe do boss.
                player.setPosition(
                                player.getPosition().add(
                                                direcaoEmpurrao.mult(5f)));

                // Intervalo entre colisões.
                tempoProtecaoColisaoBoss = 1.5f;

                System.out.println(
                                "COLISÃO COM BOSS! Dano: " + dano);
        }

        // =========================================
        // BARRA DE VIDA DO BOSS
        // =========================================
        public int getVidaBossAtual() {
                if (bossAtual != null) {
                        return bossAtual.getVida();
                }

                for (AsteroideExplosivo explosivo : explosivos) {
                        if (explosivo.isBoss()) {
                                return explosivo.getVida();
                        }
                }

                return 0;
        }

        public int getVidaBossMaxima() {
                if (bossAtual != null) {
                        return bossAtual.getVidaMax();
                }

                for (AsteroideExplosivo explosivo : explosivos) {
                        if (explosivo.isBoss()) {
                                return explosivo.getVidaMax();
                        }
                }

                return 0;
        }

        public int getScoreHorda() {
                return scoreHorda;
        }

        // =========================================
        // QUANTIDADE DE FRAGMENTOS
        // =========================================

        public int getQuantidadeInimigos() {

                return fragmentos.size() + explosivos.size() + minions.size();
        }

}
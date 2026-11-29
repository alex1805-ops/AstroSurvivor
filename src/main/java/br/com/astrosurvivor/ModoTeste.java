package br.com.astrosurvivor;

public class ModoTeste {

    public static void ativar(Player player) {

        // VIDA MÁXIMA
        player.aumentarVidaMaxima(100);
        player.aumentarVidaMaxima(100);
        player.aumentarVidaMaxima(100);
        player.aumentarVidaMaxima(100);
        player.aumentarVidaMaxima(100);

        // REGENERAÇÃO
        for (int i = 0; i < 4; i++) {
            player.aumentarRegeneracao();
        }

        // ESCUDO
        for (int i = 0; i < 4; i++) {
            player.adicionarEscudo();
        }

        // VELOCIDADE
        for (int i = 0; i < 5; i++) {
            player.aumentarVelocidade(1f);
        }

        // MULTI-DISPARO
        for (int i = 0; i < 4; i++) {
            player.aumentarNivelMultiDisparo();
        }

        player.definirNivelTeste(40);

        System.out.println("MODO DE TESTE ATIVADO!");
    }
}

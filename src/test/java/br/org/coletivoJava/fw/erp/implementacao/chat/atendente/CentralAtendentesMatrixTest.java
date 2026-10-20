/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package br.org.coletivoJava.fw.erp.implementacao.chat.atendente;

import br.org.coletivoJava.fw.api.erp.chat.ErroConexaoServicoChat;
import br.org.coletivoJava.testes.erp.ConfigCoreTestesMatrix;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 *
 * @author salvio
 */
public class CentralAtendentesMatrixTest {

    public CentralAtendentesMatrixTest() {
    }

    public static boolean ATUALIZACAO_JANELAS_ACONTECEU = false;

    @BeforeClass
    public static void setUpClass() {
        SBCore.configurar(new ConfigCoreTestesMatrix(), SBCore.ESTADO_APP.DESENVOLVIMENTO);

    }

    /**
     * Test of log method, of class CentralAtendentesMatrix.
     */
    @Test
    public void testLog() {

        try {
            ComoUsuario usuarioLogado = RepositorioJanelasChatAtendimento.getServico().getUsuarioByEmail("salvio@casanovadigital.com.br");
            RepositorioJanelasChatAtendimento.getServico().registrarClasseDeEscutaSalas(ListenerSalasJanelaNotificaoAtendente.class);
            CarameloCode.getServicoSessao().getSessaoAtual().setUsuario(usuarioLogado);

            CarameloCode.getServicoSessao().getSessaoAtual().getNotificacoesJanelasChat();

            while (!ATUALIZACAO_JANELAS_ACONTECEU) {
                System.out.println("Aguardando Atualização das janelas" + CarameloCode.getServicoSessao().getSessaoAtual().getNotificacoesJanelasChat().getJanelas().size());
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException ex) {
                    Logger.getLogger(CentralAtendentesMatrixTest.class.getName()).log(Level.SEVERE, null, ex);
                }

            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Logger.getLogger(CentralAtendentesMatrixTest.class.getName()).log(Level.SEVERE, null, ex);
            }
            Assert.assertTrue("Esperada uma notificação", !CarameloCode.getServicoSessao().getSessaoAtual().getNotificacoesJanelasChat().getJanelas().isEmpty());

        } catch (ErroConexaoServicoChat ex) {
            Logger.getLogger(CentralAtendentesMatrixTest.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

}

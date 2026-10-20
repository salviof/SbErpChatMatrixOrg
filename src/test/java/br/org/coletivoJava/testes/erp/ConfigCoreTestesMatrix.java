/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.testes.erp;

import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.ServicoComunicacaoTestesJanelaChat;
import com.super_bits.modulosSB.SBCore.ConfigGeral.ComoContextoExecCustomizavel;
import testesFW.ConfigCoreJunitPadraoDevAcoes;

/**
 *
 * @author salvio
 */
public class ConfigCoreTestesMatrix extends ConfigCoreJunitPadraoDevAcoes {

    @Override
    public void defineClassesBasicas(ComoContextoExecCustomizavel pConfiguracao) {
        super.defineClassesBasicas(pConfiguracao);
        pConfiguracao.setCentralComunicacao(ServicoComunicacaoTestesJanelaChat.class);
        setIgnorarConfiguracaoAcoesDoSistema(true);
        setIgnorarConfiguracaoPermissoes(true);
    }

}

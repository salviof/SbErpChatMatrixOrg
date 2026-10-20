/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.fw.erp.implementacao.chat.atendente;

import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.janelaChat.GestaoNotificacaoJanelaChat;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.ArmazenamentoComunicacaoTransient;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.CentralComunicaoAbstrato;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.ServicoComunicacaoDesktop;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.chat.NotificacaoUsuarioJanelaChat;

/**
 *
 * @author salvio
 */
public class ServicoComunicacaoTestesJanelaChat extends ServicoComunicacaoDesktop {

    public ServicoComunicacaoTestesJanelaChat() {
        super(ArmazenamentoComunicacaoTransient.class);
    }

    @Override
    public NotificacaoUsuarioJanelaChat gerarGestaoNotificacaoChat(String pEmailAtendimento) {
        if (CarameloCode.getServicoSessao().getSessaoAtual().isIdentificado()) {
            return new GestaoNotificacaoJanelaChat(CarameloCode.getServicoSessao().getSessaoAtual().getUsuario(), pEmailAtendimento);
        } else {
            return null;
        }
    }

}

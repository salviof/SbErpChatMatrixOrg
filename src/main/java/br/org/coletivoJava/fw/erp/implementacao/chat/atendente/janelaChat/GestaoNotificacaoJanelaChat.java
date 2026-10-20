/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.fw.erp.implementacao.chat.atendente.janelaChat;

import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.chat.NotificacaoUsuarioJanelaChat;
import java.util.List;

/**
 *
 * @author salvio
 */
public class GestaoNotificacaoJanelaChat extends NotificacaoUsuarioJanelaChat {

    private final EscutaChatWebappPadrao escuta;

    public GestaoNotificacaoJanelaChat(ComoUsuario usuario, String pUrl) {
        super(pUrl);
        escuta = new EscutaChatWebappPadrao(this, usuario.getEmail());
        escuta.iniciar();
        setJanelas((List) escuta.getJanelasChat());
    }
}

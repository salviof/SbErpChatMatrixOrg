package br.org.coletivoJava.fw.erp.implementacao.chat;

import br.org.coletivoJava.fw.erp.implementacao.chat.sessaoMatrix.SessaoMatrix;
import br.org.coletivoJava.fw.api.erp.chat.ChatMatrixOrg;
import br.org.coletivoJava.fw.api.erp.chat.ERPChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroConexaoServicoChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroRegraDeNEgocioChat;
import br.org.coletivoJava.fw.api.erp.chat.ItfErpChatService;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoChatSalaBean;
import br.org.coletivoJava.fw.api.erp.chat.model.ItfNotificacaoUsuarioChat;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoUsuarioChat;
import br.org.coletivoJava.fw.api.erp.chat.notificacoes.SincronizacaoNotificacoes;
import br.org.coletivoJava.fw.erp.implementacao.chat.model.model.FabTipoSalaMatrix;
import br.org.coletivoJava.fw.erp.implementacao.chat.model.model.RespostaSalaApiEscuta;
import br.org.coletivoJava.fw.erp.implementacao.chat.model.model.SalaChatSessaoEscutaAtiva;
import br.org.coletivoJava.fw.erp.implementacao.chat.model.model.UsuarioChatMatrixOrg;
import br.org.coletivoJava.fw.api.erp.chat.model.ItfListenerEventoMatrix;
import br.org.coletivoJava.fw.api.erp.chat.model.ComandoDeAtendimento;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoGestorUrlClienteChat;
import br.org.coletivoJava.fw.api.erp.chat.model.ErroComandoAtendimentoInvalido;
import br.org.coletivoJava.fw.api.erp.chat.model.ItfEventoMatix;
import br.org.coletivoJava.fw.api.erp.chat.model.ItfListenerEventoComandoAtendimento;
import br.org.coletivoJava.integracoes.matrixChat.FabApiRestIntMatrixChatSalas;
import br.org.coletivoJava.integracoes.matrixChat.FabApiRestIntMatrixChatUsuarios;
import br.org.coletivoJava.integracoes.matrixChat.FabApiRestIntMatrixSpaces;
import br.org.coletivoJava.integracoes.matrixChat.FabApiRestInteMatrixChatDirect;
import br.org.coletivoJava.integracoes.matrixChat.FabApiRestMatrixMedia;
import br.org.coletivoJava.integracoes.matrixChat.FabApiRestMatrixNotificacoes;
import br.org.coletivoJava.integracoes.matrixChat.config.FabConfigApiMatrixChat;
import br.org.coletivoJava.integracoes.restIntmatrixchat.UtilsbApiMatrixChat;
import br.org.coletivoJava.integracoes.restIntmatrixchat.implementacao.GestaoTokenRestIntmatrixchat;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.ConfigGeral.arquivosConfiguracao.ConfigModulo;
import com.super_bits.modulosSB.SBCore.modulos.Mensagens.FabMensagens;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCCriptrografia;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringFiltros;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringSlugs;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringTelefone;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringsCammelCase;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.api.token.ItfTokenGestao;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ErroDadosDeContatoUsuarioNaoEncontrado;
import com.super_bits.modulosSB.SBCore.modulos.erp.ErroJsonInterpredador;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.contato.ComoContatoHumano;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.inject.Singleton;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 *
 * @author salvio
 */
@ChatMatrixOrg
@Singleton
public class ChatMatrixOrgimpl
        implements ItfErpChatService {

    private static Map<String, ComoUsuarioChat> mapaUsuarioChatByEmail = new ConcurrentHashMap<>();
    private static Map<String, ComoUsuarioChat> mapaUsuarioChatByTelefone = new ConcurrentHashMap<>();
    private static Map<String, ComoUsuarioChat> mapaUsuarioChatByCodigo = new ConcurrentHashMap<>();

    private static Map<String, ComoChatSalaBean> MAPA_SALA_POR_CODIGO = new ConcurrentHashMap<>();
    private static Map<String, String> MAPA_SALA_POR_APELIDO = new ConcurrentHashMap<>();
    private static final ConcurrentLinkedQueue<String> ORDEM_SALAS = new ConcurrentLinkedQueue<>();

    private static Map<String, SalaChatSessaoEscutaAtiva> mapasalaSessaoAtiva = new HashMap<>();
    private static Class classeEscutaSalas;
    private static Class classeEscutaNotificacao;

    private static SessaoMatrix monitor;
    private final static RespostaSalaApiEscuta respSalaApi = new RespostaSalaApiEscuta();
    private static ConfigModulo configuracao;
    private static SincronizacaoNotificacoes sinc;
    private static String codigoUsuarioAdmin;

    private static final String TAG_LOG_TOKEN = "[MTX-TOKEN]";
    private static final String TAG_LOG_USUARIO = "[MTX-USUARIO]";

    private ComoGestorUrlClienteChat gestaoUrl;

    /**
     * Usuários cuja atualização já falhou nesta execução. Evita repetir o mesmo
     * PUT a cada mensagem do contato quando o Synapse recusa a alteração - o
     * que, além do custo, dispara m.room.member em todas as salas dele. Um
     * restart limpa a lista e tenta de novo.
     */
    private static final java.util.Set<String> USUARIOS_COM_ATUALIZACAO_FALHADA = ConcurrentHashMap.newKeySet();

    private static boolean isAtualizacaoJaFalhouNestaExecucao(String pCodigoUsuario) {
        return pCodigoUsuario != null && USUARIOS_COM_ATUALIZACAO_FALHADA.contains(pCodigoUsuario);
    }

    private static void registrarFalhaDeAtualizacao(String pCodigoUsuario) {
        if (pCodigoUsuario != null) {
            USUARIOS_COM_ATUALIZACAO_FALHADA.add(pCodigoUsuario);
        }
    }

    private static void limparFalhaDeAtualizacao(String pCodigoUsuario) {
        if (pCodigoUsuario != null) {
            USUARIOS_COM_ATUALIZACAO_FALHADA.remove(pCodigoUsuario);
        }
    }

    /**
     * Telefone só com dígitos, para comparar valores que circulam em formatos
     * diferentes ("+5531..." aqui, "5531..." no threepid do Synapse).
     */
    private static String apenasDigitos(String pTelefone) {
        return pTelefone == null ? "" : pTelefone.replaceAll("[^0-9]", "");
    }

    /**
     * A instrumentação nunca pode interromper o fluxo do chat, por isso o
     * serviço de log é chamado dentro de um try.
     */
    private static void logUsuario(FabMensagens pTipo, String pMensagem) {
        try {
            CarameloCode.getServicoLogEventos().registrarLogDeEvento(pTipo, TAG_LOG_USUARIO + " " + pMensagem);
        } catch (Throwable t) {
            System.out.println(TAG_LOG_USUARIO + " " + pTipo + " " + pMensagem);
        }
    }

    /**
     * A instrumentação nunca pode interromper o fluxo do chat, por isso o
     * serviço de log é chamado dentro de um try.
     */
    private static void logToken(FabMensagens pTipo, String pMensagem) {
        try {
            CarameloCode.getServicoLogEventos().registrarLogDeEvento(pTipo, TAG_LOG_TOKEN + " " + pMensagem);
        } catch (Throwable t) {
            System.out.println(TAG_LOG_TOKEN + " " + pTipo + " " + pMensagem);
        }
    }

    @Override
    public void registrarClasseConfigUrlCliente(Class<? extends ComoGestorUrlClienteChat> pClasseEscuta) throws ErroConexaoServicoChat {
        try {
            gestaoUrl = pClasseEscuta.newInstance();
        } catch (InstantiationException | IllegalAccessException ex) {
            Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public ComoGestorUrlClienteChat getServicoUrlCliente() {
        if (gestaoUrl == null) {
            throw new UnsupportedOperationException("registre a classe responsavel por definir a url do char via registrarClasseConfigUrlCliente(Class)");
        }
        return gestaoUrl;
    }

    public void registrarClasseDeEscutaSalas(Class<? extends ItfListenerEventoMatrix> pClasseEscuta) throws ErroConexaoServicoChat {
        if (classeEscutaSalas != null) {
            if (!classeEscutaSalas.equals(pClasseEscuta)) {
                throw new UnsupportedOperationException("A classe de escuta já foi registrada");
            }
        }
        classeEscutaSalas = pClasseEscuta;
        iniciarConexaoDeEscuta();
    }

    @Override
    public String gerarSenhaPadrao(ComoUsuario pUsuario, String pCodigoUsuario) throws ErroRegraDeNEgocioChat {
        if (!pCodigoUsuario.contains(".ct:")) {
            throw new ErroRegraDeNEgocioChat("Apenas usuários do tipo contato tem senhas autogerenciadas");
        }
        ComoContatoHumano contato = null;
        try {
            contato = SBCore.getServicoPermissao().getContatoDoUsuario(pUsuario);
            if (contato == null) {
                throw new ErroRegraDeNEgocioChat("Os dados de contato do usuário " + pUsuario.getNome() + " não foram encontrados");
            }
        } catch (ErroDadosDeContatoUsuarioNaoEncontrado ex) {
            throw new ErroRegraDeNEgocioChat("Os dados de contato do usuário " + pUsuario.getNome() + " não foram encontrados");
        }

        if (contato.getEmail() != null) {

            if (pUsuario.getEmail().split("@")[1].endsWith(FabConfigApiMatrixChat.DOMINIO_FEDERADO.getValorParametroSistema())) {
                throw new ErroRegraDeNEgocioChat("Usuário possui e-mail corporativo, senhas autogerenciadas, são apenas para usuários que acessam exclusivamente pelo whasapp");
            }

        }

        StringBuilder senha = new StringBuilder();
        String telefone = null;
        try {
            telefone = SBCore.getServicoPermissao().getContatoDoUsuario(pUsuario).getCelular();
        } catch (ErroDadosDeContatoUsuarioNaoEncontrado ex) {
            Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        if (pUsuario.getTelefone() == null) {
            throw new ErroRegraDeNEgocioChat("Usuário sem telefone, senhas autogerenciadas, são apenas para usuários que acessam exclusivamente pelo whasapp");
        }

        senha.append(UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(telefone));
        senha.append(SBCore.getConfigModulo(FabConfigApiMatrixChat.class).getPropriedade(FabConfigApiMatrixChat.SEGREDO));
        String hashSenha = UtilCRCCriptrografia.getHash128HexaMD5AsString(senha.toString());
        return hashSenha;
    }

    public static String getCodigoUsuarioAdmin() {
        if (codigoUsuarioAdmin == null) {
            GestaoTokenRestIntmatrixchat gtoke = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIOS_STATUS.getGestaoToken();

            if (!gtoke.isTemTokemAtivo()) {
                gtoke.gerarNovoToken();
            }
            codigoUsuarioAdmin = gtoke.getUserID();
        }
        return codigoUsuarioAdmin;
    }

    public static ConfigModulo getConfiguracao() {
        if (configuracao == null) {
            configuracao = SBCore.getConfigModulo(FabConfigApiMatrixChat.class);
        }
        return configuracao;
    }

    public ChatMatrixOrgimpl() {

    }

    public ChatMatrixOrgimpl(ConfigModulo pConfig) {
        configuracao = pConfig;
    }

    @Override
    public ComoChatSalaBean getSalaByAlias(String pAlias) throws ErroConexaoServicoChat {
        ItfTokenGestao tokenEcontrarById = FabApiRestIntMatrixChatSalas.SALA_ENCONTRAR_POR_ALIAS.getGestaoToken();
        if (!tokenEcontrarById.isTemTokemAtivo()) {
            tokenEcontrarById.gerarNovoToken();
        }

        if (MAPA_SALA_POR_APELIDO.containsKey(pAlias)) {
            if (MAPA_SALA_POR_CODIGO.containsKey(MAPA_SALA_POR_APELIDO.get(pAlias))) {
                return MAPA_SALA_POR_CODIGO.get(MAPA_SALA_POR_APELIDO.get(pAlias));
            }
        }

        ItfRespostaWebServiceSimples respostaBuscaPeloAlias = FabApiRestIntMatrixChatSalas.SALA_ENCONTRAR_POR_ALIAS.getAcao(pAlias).getResposta();
        //{"room_id":"!sysqUVrbhFXRcPuBcH:casanovadigital.com.br","servers":["casanovadigital.com.br"]}
        //{"errcode":"M_NOT_FOUND","error":"Room alias #APELIDO_APENAS_TEST:casanovadigital.com.br not found"}
        if (respostaBuscaPeloAlias.getRespostaComoObjetoJson().containsKey("errcode")) {
            return null;
        }
        String roomId = respostaBuscaPeloAlias.getRespostaComoObjetoJson().getString("room_id");

        ComoChatSalaBean sala = getSalaByCodigo(roomId);
        if (sala != null) {
            MAPA_SALA_POR_APELIDO.put(pAlias, sala.getCodigoChat());
            registrarSala(sala.getCodigoChat(), sala);
            return sala;
        }
        return null;
    }

    @Override
    public ComoChatSalaBean getSalaByNome(String pNomeSala) throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_ENCONTRAR_POR_NOME.getAcao(pNomeSala).getResposta();

        JsonObject respJson = resposta.getRespostaComoObjetoJson();
        if (!respJson.getJsonArray("rooms").isEmpty()) {
            JsonObject jsonSala = respJson.getJsonArray("rooms").get(0).asJsonObject();
            if (respJson.getInt("total_rooms") > 0) {
                System.out.println(UtilCRCJson.getTextoByJsonObjeect(jsonSala));
                try {
                    ComoChatSalaBean sala = ERPChat.MATRIX_ORG.getDTO(UtilCRCJson.getTextoByJsonObjeect(jsonSala), ComoChatSalaBean.class);

                    return sala;
                } catch (ErroJsonInterpredador ex) {
                    SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha interpretando Json", ex);
                }
            }
        }
        return null;

    }

    private boolean isTemChaveValida() throws ErroConexaoServicoChat {
        GestaoTokenRestIntmatrixchat gestaoToken = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getGestaoToken();

        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS_BY_EMAIL.getAcao(getConfiguracao().getPropriedade(FabConfigApiMatrixChat.USUARIO_ADMIN)).getResposta();

        if (resposta == null || !resposta.isSucesso()) {
            System.out.println("Falha localizando usuário pelo e-mail:");

            gestaoToken = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getGestaoToken();
            if (!gestaoToken.validarToken()) {
                gestaoToken.renovarToken();
            }
            if (!gestaoToken.isTemTokemAtivo()) {
                throw new ErroConexaoServicoChat("Falha conectando com serviço de chat");
            }

        }

        return gestaoToken.isTemTokemAtivo();
    }

    @Override
    public ComoChatSalaBean getSalaByCodigo(String pCodigoSala) throws ErroConexaoServicoChat {
        if (!isTemChaveValida()) {
            return null;
        }
        if (pCodigoSala == null) {
            return null;
        }
        if (!pCodigoSala.startsWith("!")) {
            return null;
        }
        if (MAPA_SALA_POR_CODIGO.containsKey(pCodigoSala)) {
            registrarSala(pCodigoSala, MAPA_SALA_POR_CODIGO.get(pCodigoSala));
            return MAPA_SALA_POR_CODIGO.get(pCodigoSala);
        }
        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_ENCONTRAR_POR_ID.getAcao(pCodigoSala).getResposta();

        JsonObject respJson = resposta == null ? null : resposta.getRespostaComoObjetoJson();
        if (respJson == null || !respJson.containsKey("rooms")) {
            throw new ErroConexaoServicoChat("Resposta inválida do Matrix ao buscar a sala " + pCodigoSala
                    + " (http=" + (resposta == null ? "sem resposta" : resposta.getCodigoResposta()) + ")");
        }
        if (!respJson.getJsonArray("rooms").isEmpty()) {
            JsonObject jsonSala = respJson.getJsonArray("rooms").get(0).asJsonObject();
            if (respJson.getInt("total_rooms") > 0) {
                System.out.println(UtilCRCJson.getTextoByJsonObjeect(jsonSala));
                try {
                    ComoChatSalaBean sala = ERPChat.MATRIX_ORG.getDTO(UtilCRCJson.getTextoByJsonObjeect(jsonSala), ComoChatSalaBean.class);
                    //validando Permissoes, se encontrar divergencia, exclui a sala e retorna nulo
                    ItfRespostaWebServiceSimples respostaPermicao = FabApiRestIntMatrixChatSalas.SALA_PERMICOES_VISUALIZAR
                            .getAcao(sala.getCodigoChat())
                            .getResposta();

                    JsonObject original = respostaPermicao == null ? null : respostaPermicao.getRespostaComoObjetoJson();
                    if (original == null) {
                        // Sem resposta legível não há como validar as permissões: não excluir a sala.
                        throw new ErroConexaoServicoChat("Não foi possível ler as permissões da sala " + pCodigoSala
                                + " (http=" + (respostaPermicao == null ? "sem resposta" : respostaPermicao.getCodigoResposta()) + ")");
                    }
                    JsonObject usersAtual = original.getJsonObject("users");

                    boolean temUsuarioComPermissaoInadequada = false;
                    if (!original.containsKey("error") && usersAtual != null) {
                        temUsuarioComPermissaoInadequada = usersAtual.keySet().stream().filter(usr -> !usr.equals(getCodigoUsuarioAdmin()))
                                .filter(usrNormal -> usersAtual.getInt(usrNormal) >= 100).findFirst().isPresent();
                        if (temUsuarioComPermissaoInadequada) {
                            salaExcluir(sala);
                            return null;
                        }
                    } else {
                        if ("M_FORBIDDEN".equals(original.getString("errcode", null))) {
                            salaExcluir(sala);
                            return null;
                        }
                    }
                    registrarSala(sala.getCodigoChat(), sala);
                    return sala;
                } catch (ErroJsonInterpredador ex) {
                    SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha interpretando Json", ex);
                }
            }
        } else {
            System.out.println("Sala não encontrada com código " + pCodigoSala);
        }
        return null;
    }

    @Override
    public boolean espacoAdicionarSala(String pCodigoSpace, String pCodigoSala) throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples resp_vincular = FabApiRestIntMatrixSpaces.ESPACO_ADICIONAR_FILHO_DO_ESPACO.getAcao(pCodigoSpace, pCodigoSala, pCodigoSala).getResposta();
        return resp_vincular.isSucesso();
    }

    @Override
    public ComoChatSalaBean espacoCriar(String pNomeVisivel, String pAliasUnico) throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixSpaces.ESPACO_CRIAR.getAcao(pNomeVisivel, pAliasUnico).getResposta();
        if (resposta.isSucesso()) {
            System.out.println("RESPONDEU COM SUCESSO SEM ROMID: pegaí:");
            System.out.println(resposta.getRespostaTexto());
            JsonObject json = resposta.getRespostaComoObjetoJson();
            String codigo = json.getString("room_id");
            ComoChatSalaBean sala = getSalaByCodigo(codigo);
            return sala;
        } else {
            return getSalaByAlias(pAliasUnico);
        }
    }

    @Override
    public boolean salaLerUltimoEvento(String pCodigoSala, ComoUsuarioChat pUsuarioLeitura) throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples respUltimoEvento = FabApiRestIntMatrixChatSalas.SALA_OBTER_ULTIMO_EVENTO
                .getAcao(pCodigoSala).getResposta();
        String ultimoEvento
                = UtilCRCJson.getValorApartirDoCaminho("chunk[0].event_id", respUltimoEvento.getRespostaComoObjetoJson());
        ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_MARCAR_COMO_LIDO.getAcao(pUsuarioLeitura, pCodigoSala, ultimoEvento).getResposta();

        return resp.isSucesso();
    }

    @Override
    public JsonArray salaLerUltimasMensagens(String pCodigoSala) throws ErroConexaoServicoChat {

        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_OBTER_ULTIMAS_10_MENSAGENS.getAcao(pCodigoSala).getResposta();
        return resposta.getRespostaComoObjetoJson().getJsonArray("chunk");

    }

    private boolean isUmUsuarioAtendimento(String pCodigo) {
        if (pCodigo == null) {
            return false;
        }
        return pCodigo.contains(".at:");
    }

    public boolean isUmUsuarioContato(String pCodigo) {
        if (pCodigo == null) {
            return false;
        }
        return pCodigo.contains(".ct:");
    }

    @Override
    public boolean isUmUsuarioAtendimento(ComoUsuarioChat pUsuarioAtendimento) {
        if (pUsuarioAtendimento == null) {
            return false;
        }

        if (pUsuarioAtendimento.getEmail() != null) {
            if (pUsuarioAtendimento.getEmail().equals(FabConfigApiMatrixChat.USUARIO_ADMIN.getValorParametroSistema())) {
                return false;
            }
        }
        if (pUsuarioAtendimento.getEmail() != null && pUsuarioAtendimento.getEmail().contains("@")) {

            if (pUsuarioAtendimento.getEmail().split("@")[1].endsWith(FabConfigApiMatrixChat.DOMINIO_FEDERADO.getValorParametroSistema())) {
                return true;
            }
        }
        return isUmUsuarioAtendimento(pUsuarioAtendimento.getCodigoUsuario());
    }

    @Override
    public boolean isUmUsuarioContato(ComoUsuarioChat pUsuarioContato) {
        if (pUsuarioContato == null) {
            return false;
        }
        if (pUsuarioContato.getCodigoUsuario().equals(getUsuarioAdmin().getCodigoUsuario())) {
            return false;
        }
        if (pUsuarioContato.getEmail() != null && pUsuarioContato.getEmail().contains("@")) {

            if (pUsuarioContato.getEmail().split("@")[1].endsWith(FabConfigApiMatrixChat.DOMINIO_FEDERADO.getValorParametroSistema())) {
                return false;
            }
        }

        return isUmUsuarioContato(pUsuarioContato.getCodigoUsuario());
    }

    @Override
    public boolean salaTornarMembroAdmin(ComoChatSalaBean pSala, String pCodigoMembro) throws ErroConexaoServicoChat {
        try {
            // Busca configuração atual completa
            ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_PERMICOES_VISUALIZAR
                    .getAcao(pSala.getCodigoChat())
                    .getResposta();

            JsonObject original = resposta.getRespostaComoObjetoJson();
            JsonObject usersAtual = original.getJsonObject("users");
            System.out.println(UtilCRCJson.getTextoByJsonObjeect(original));
            String codigoAdmin = getCodigoUsuarioAdmin();
            if (codigoAdmin.equals(pCodigoMembro)) {
                ItfRespostaWebServiceSimples respostaDefinirAdmin = FabApiRestIntMatrixChatSalas.SALA_ADMIN_DEFINIR.getAcao(pSala.getCodigoChat(), pCodigoMembro).getResposta();
                System.out.println(respostaDefinirAdmin.getRespostaTexto());
            }
            int niveldeAcesso = 100;

            // Define power level do Admin
            // ====================== Monta novo "users" ======================
            JsonObjectBuilder usersBuilder = Json.createObjectBuilder();

            usersBuilder.add(codigoAdmin, niveldeAcesso);

            // Downgrade de todos os outros usuários para 99
            if (usersAtual != null) {
                for (String codUsuarioDaSala : usersAtual.keySet()) {
                    if (codUsuarioDaSala.equals(pCodigoMembro)) {
                        if (codUsuarioDaSala.equals(codigoAdmin)) {
                            usersBuilder.add(codUsuarioDaSala, 100);
                        } else {
                            usersBuilder.add(codUsuarioDaSala, 99);
                        }
                    } else {
                        if (codUsuarioDaSala.equals(codigoAdmin)) {
                            usersBuilder.add(codUsuarioDaSala, 100);
                        } else {

                            usersBuilder.add(codUsuarioDaSala, 40);

                        }
                    }

                }
            }

            // ====================== Reconstrói mantendo TUDO original ======================
            JsonObjectBuilder finalBuilder = Json.createObjectBuilder(original);  // Reaproveita tudo
            finalBuilder.add("users", usersBuilder.build());                     // Só sobrescreve "users"

            // Envia
            String jsonAtualizado = UtilCRCJson.getTextoByJsonObjeect(finalBuilder.build());

            ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_PERMICOES_ATUALIZAR
                    .getAcao(pSala.getCodigoChat(), jsonAtualizado)
                    .getResposta();

            return resp.isSucesso();

        } catch (Throwable t) {
            t.printStackTrace();
            return false;
        }
    }

    private static final int NIVEL_PODER_DONO = 100;
    private static final int NIVEL_PODER_MODERADOR = 50;

    @Override
    public boolean salaDefinirModeradores(ComoChatSalaBean pSala, List<String> pCodigosModeradores) throws ErroConexaoServicoChat {
        if (pSala == null || pSala.getCodigoChat() == null) {
            return false;
        }
        try {
            ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_PERMICOES_VISUALIZAR
                    .getAcao(pSala.getCodigoChat())
                    .getResposta();
            if (!resposta.isSucesso()) {
                return false;
            }
            JsonObject original = resposta.getRespostaComoObjetoJson();
            JsonObject usersAtual = original.getJsonObject("users");
            String codigoAdmin = getCodigoUsuarioAdmin();

            // O mapa "users" aceita qualquer user_id, mesmo de quem ainda não
            // entrou na sala: o nível vale assim que o convite for aceito.
            JsonObjectBuilder usersBuilder = Json.createObjectBuilder();
            usersBuilder.add(codigoAdmin, NIVEL_PODER_DONO);
            List<String> moderadores = new ArrayList<>();
            if (pCodigosModeradores != null) {
                for (String codigo : pCodigosModeradores) {
                    if (!UtilCRCStringValidador.isNuloOuEmbranco(codigo)
                            && !codigo.equals(codigoAdmin) && !moderadores.contains(codigo)) {
                        moderadores.add(codigo);
                        usersBuilder.add(codigo, NIVEL_PODER_MODERADOR);
                    }
                }
            }
            // Demais usuários mantêm níveis baixos; quem tinha poder de
            // moderação e saiu da lista (ex.: atendente anterior) volta ao padrão.
            if (usersAtual != null) {
                for (String codigo : usersAtual.keySet()) {
                    if (codigo.equals(codigoAdmin) || moderadores.contains(codigo)) {
                        continue;
                    }
                    int nivel = usersAtual.getInt(codigo, 0);
                    if (nivel < NIVEL_PODER_MODERADOR) {
                        usersBuilder.add(codigo, nivel);
                    }
                }
            }

            JsonObjectBuilder finalBuilder = Json.createObjectBuilder(original);
            finalBuilder.add("users", usersBuilder.build());
            finalBuilder.add("invite", NIVEL_PODER_MODERADOR);
            finalBuilder.add("kick", NIVEL_PODER_MODERADOR);
            finalBuilder.add("ban", NIVEL_PODER_MODERADOR);

            ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_PERMICOES_ATUALIZAR
                    .getAcao(pSala.getCodigoChat(), UtilCRCJson.getTextoByJsonObjeect(finalBuilder.build()))
                    .getResposta();
            if (!resp.isSucesso()) {
                System.out.println("Falha definindo moderadores da sala " + pSala.getCodigoChat() + ": " + resp.getRespostaTexto());
            }
            return resp.isSucesso();
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha definindo moderadores da sala " + pSala.getCodigoChat(), t);
            return false;
        }
    }

    @Override
    public ComoChatSalaBean getSalaRenomear(ComoChatSalaBean pSala, String pNovoNome) throws ErroConexaoServicoChat {
        FabApiRestIntMatrixChatSalas.SALA_RENOMEAR.getAcao(pSala.getCodigoChat(), pNovoNome);
        return getSalaAtualizada(pSala);
    }

    enum TIPO_INDENTIFICACAO_SALA {
        NOME,
        APELIDO,
        CODIGO
    }

    @Override
    public ComoChatSalaBean getSalaCriandoSeNaoExistir(final ComoChatSalaBean pSalaDados, String pIdentificador) throws ErroConexaoServicoChat {
        if (!isTemChaveValida()) {
            return null;
        }
        TIPO_INDENTIFICACAO_SALA tipoID = null;
        ComoChatSalaBean sala = null;

        if (!UtilCRCStringValidador.isNuloOuEmbranco(pIdentificador)) {
            if (pIdentificador.startsWith("!")) {
                tipoID = TIPO_INDENTIFICACAO_SALA.CODIGO;
            } else if (pIdentificador.startsWith("#")) {
                tipoID = TIPO_INDENTIFICACAO_SALA.APELIDO;
            } else {
                tipoID = TIPO_INDENTIFICACAO_SALA.NOME;
            }
        } else {
            tipoID = TIPO_INDENTIFICACAO_SALA.NOME;
        }
        Optional<ComoChatSalaBean> pesquisaSala = null;
        System.out.println("PROCURANDO MAPA DE SALAS ATIVAS VIA" + tipoID + " com " + pIdentificador);
        switch (tipoID) {

            case NOME:
                if (pSalaDados.getNome() == null || pSalaDados.getNome().isEmpty()) {
                    pesquisaSala = mapasalaSessaoAtiva.values().stream()
                            .filter(sl -> sl.getSala().getNome().equals(pIdentificador))
                            .map(slativa -> slativa.getSala()).findFirst();
                } else {
                    pesquisaSala = mapasalaSessaoAtiva.values().stream()
                            .filter(sl -> sl.getSala().getNome().equals(pSalaDados.getNome()))
                            .map(slativa -> slativa.getSala()).findFirst();
                }

                break;
            case APELIDO:

                pesquisaSala = mapasalaSessaoAtiva.values().stream()
                        .filter(sl -> sl.getSala().getApelido().equals(pIdentificador))
                        .map(slativa -> slativa.getSala()).findFirst();
                break;
            case CODIGO:
                pesquisaSala = mapasalaSessaoAtiva.values().stream()
                        .filter(sl -> sl.getSala().getCodigoChat().equals(pIdentificador))
                        .map(slativa -> slativa.getSala()).findFirst();
                break;
            default:
                throw new AssertionError();
        }

        if (pesquisaSala.isPresent()) {
            return pesquisaSala.get();
        }

        if (UtilCRCStringValidador.isNuloOuEmbranco(pIdentificador)) {
            System.out.println("Pesquisando sala por nome" + pSalaDados.getNome());
            sala = getSalaByNome(pSalaDados.getNome());
        } else {
            if (pIdentificador.startsWith("!")) {
                System.out.println("Pesquisando sala por codigo" + pSalaDados.getNome());
                sala = getSalaByCodigo(pIdentificador);
            } else if (pIdentificador.startsWith("#")) {
                sala = getSalaByAlias(pIdentificador);

            } else {
                sala = getSalaByNome(pSalaDados.getApelido());

            }
        }

        if (sala != null) {
            return sala;
        }
        System.out.println("Criando sala com apelido" + pSalaDados.getApelido());
        System.out.println("e nome" + pSalaDados.getNome());
        if (sala == null) {
            ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_CRIAR
                    .getAcao(pSalaDados.getNome(), pSalaDados.getApelido()).getResposta();
            if (resposta.isSucesso()) {
                System.out.println("RESPONDEU COM SUCESSO SEM ROMID: pegaí:");
                System.out.println(resposta.getRespostaTexto());
                JsonObject json = resposta.getRespostaComoObjetoJson();
                String codigo = json.getString("room_id");
                sala = getSalaByCodigo(codigo);
            } else {
                System.out.println("Erro criando sala");
                System.out.println(resposta.getRespostaTexto());
                return null;
            }
        }

        if (sala != null) {

            for (ComoUsuarioChat usuario : pSalaDados.getUsuarios()) {
                if (!sala.getUsuarios().contains(usuario)) {
                    ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_ADICIONAR_USUARIO.getAcao(sala.getCodigoChat(), usuario.getCodigoUsuario()).getResposta();
                    if (resp.isSucesso()) {
                        sala.getUsuarios().add(usuario);
                    }
                }
            }
            switch (tipoID) {

                case NOME:
                    break;
                case APELIDO:
                    break;
                case CODIGO:
                    break;
                default:
                    throw new AssertionError();
            }

            FabTipoSalaMatrix tipoSala = FabTipoSalaMatrix.getTipoByAlias(sala.getApelido());
            if (tipoSala != null) {
                ComoChatSalaBean espaco = getSalaByAlias(tipoSala.getApelidoNomeUnicoSpace());
                System.out.println("Codigo espaço:");
                System.out.println(espaco.getCodigoChat());
                ItfRespostaWebServiceSimples resp2 = FabApiRestIntMatrixSpaces.ESPACO_ADICIONAR_FILHO_DO_ESPACO.getAcao(espaco.getCodigoChat(), sala.getCodigoChat()).getResposta();
            }

        }
        return sala;
    }

    @Override
    public ComoChatSalaBean getSalaCriandoSeNaoExistir(final ComoChatSalaBean pSala) throws ErroConexaoServicoChat {
        if (pSala.getCodigoChat() != null) {
            return getSalaCriandoSeNaoExistir(pSala, pSala.getCodigoChat());
        }
        if (pSala.getApelido() != null) {
            return getSalaCriandoSeNaoExistir(pSala, pSala.getApelido());
        }
        if (pSala.getNome() != null) {
            return getSalaCriandoSeNaoExistir(pSala, pSala.getNome());
        }
        ComoChatSalaBean sala = getSalaCriandoSeNaoExistir(pSala, pSala.getCodigoChat());

        return sala;

    }

    @Override
    public boolean salaExcluir(ComoChatSalaBean pSala) throws ErroConexaoServicoChat {
        if (!isTemChaveValida()) {
            return false;
        }
        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatSalas.SALA_EXLUIR.getAcao(pSala.getCodigoChat()).getResposta();
        if (resposta.isSucesso()) {
            String pCodigoExlusao = resposta.getRespostaComoObjetoJson().getString("delete_id");

            boolean excluzaofinalizada = false;

            while (!excluzaofinalizada) {

                ItfRespostaWebServiceSimples respostaStatus = FabApiRestIntMatrixChatSalas.SALA_EXCLUSAO_STATUS.getAcao(pCodigoExlusao).getResposta();
                if (!respostaStatus.isSucesso()) {
                    throw new ErroConexaoServicoChat("FAlha consultando status da exclusão");
                }
                String status = respostaStatus.getRespostaComoObjetoJson().getString("status");
                if (status.equals("failed")) {
                    throw new ErroConexaoServicoChat(respostaStatus.getRespostaComoObjetoJson().getString("error"));
                }
                if (status.equals("complete")) {
                    removerSalaMemoria(pSala.getCodigoChat());
                    return true;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
                }

            }

        }
        return resposta.isSucesso();
    }

    @Override
    public List<ComoUsuarioChat> atualizarListaDeUsuarios() throws ErroConexaoServicoChat {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public ComoUsuarioChat getUsuarioByTelefone(String pTelefone) throws ErroConexaoServicoChat {
        pTelefone = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(pTelefone);
        if (mapaUsuarioChatByTelefone.containsKey(pTelefone)) {
            return mapaUsuarioChatByTelefone.get(pTelefone);
        }

        if (!isTemChaveValida()) {

            return null;
        }

        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS_BY_TELEFONE.getAcao(pTelefone).getResposta();
        if (!resposta.isSucesso()) {
            System.out.println("Falha localizando usuário pelo telefone:" + pTelefone);
            System.out.println(resposta.getRetorno());
            return null;
        }
        String userId = resposta.getRespostaComoObjetoJson().getString("user_id");
        ItfRespostaWebServiceSimples respostaUser = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getAcao(userId).getResposta();
        System.out.println("processando:");
        System.out.println(respostaUser.getRespostaTexto());
        try {
            ComoUsuarioChat usuario = ERPChat.MATRIX_ORG.getDTO(respostaUser.getRespostaTexto(), ComoUsuarioChat.class);
            System.out.println("DTO gerado com sucesso");
            return registraUsuarioPorTelefone(usuario);

        } catch (ErroJsonInterpredador ex) {
            System.out.println("Falha processando usuário" + ex.getMessage());
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha processando usuário" + ex.getMessage(), ex);
            return null;
        }
    }

    private ComoUsuarioChat registraUsuarioPorEmail(ComoUsuarioChat pUsuario) {
        mapaUsuarioChatByEmail.put(pUsuario.getEmail(), pUsuario);
        mapaUsuarioChatByCodigo.put(pUsuario.getCodigoUsuario(), pUsuario);
        return pUsuario;
    }

    private ComoUsuarioChat registraUsuarioPorCodigo(ComoUsuarioChat pUsuario) {

        mapaUsuarioChatByCodigo.put(pUsuario.getCodigoUsuario(), pUsuario);
        return pUsuario;
    }

    private ComoUsuarioChat registraUsuarioPorTelefone(ComoUsuarioChat pUsuario) {
        String telefone = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(pUsuario.getTelefone());
        mapaUsuarioChatByTelefone.put(telefone, pUsuario);
        mapaUsuarioChatByCodigo.put(pUsuario.getCodigoUsuario(), pUsuario);
        return pUsuario;
    }

    @Override
    public ComoUsuarioChat getUsuarioByEmail(String pEmail) throws ErroConexaoServicoChat {
        if (pEmail == null) {
            return null;
        }
        if (mapaUsuarioChatByEmail.containsKey(pEmail)) {
            return mapaUsuarioChatByEmail.get(pEmail);
        }

        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS_BY_EMAIL.getAcao(pEmail).getResposta();

        if (!resposta.isSucesso()) {
            System.out.println("Falha localizando usuário pelo e-mail:" + pEmail);

            GestaoTokenRestIntmatrixchat gestaoToken = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getGestaoToken();
            if (!gestaoToken.validarToken()) {
                gestaoToken.renovarToken();
            }
            if (!gestaoToken.isTemTokemAtivo()) {
                throw new ErroConexaoServicoChat(resposta.getRespostaTexto());

            }
        }

        resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS_BY_EMAIL.getAcao(pEmail).getResposta();

        if (resposta.isSucesso()) {
            String userId = resposta.getRespostaComoObjetoJson().getString("user_id");
            ItfRespostaWebServiceSimples respostaUser = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getAcao(userId).getResposta();
            System.out.println(respostaUser.getRespostaTexto());
            try {
                ComoUsuarioChat usuario = ERPChat.MATRIX_ORG.getDTO(respostaUser.getRespostaTexto(), ComoUsuarioChat.class);
                System.out.println("DTO gerado com sucesso");
                return registraUsuarioPorEmail(usuario);

            } catch (ErroJsonInterpredador ex) {
                System.out.println("Falha processando usuário" + ex.getMessage());
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha processando usuário" + ex.getMessage(), ex);
                return null;
            }
        }
        return null;
    }

    @Override
    public ComoUsuarioChat getUsuarioByCodigo(String pCodigo) throws ErroConexaoServicoChat {
        if (mapaUsuarioChatByCodigo.containsKey(pCodigo)) {
            return mapaUsuarioChatByCodigo.get(pCodigo);
        }
        if (!isTemChaveValida()) {
            return null;
        }
        ItfRespostaWebServiceSimples respostaUser = FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getAcao(pCodigo).getResposta();
        if (respostaUser.isSucesso()) {

            ComoUsuarioChat usuario;
            System.out.println(respostaUser.getRespostaTexto());
            try {
                usuario = ERPChat.MATRIX_ORG.getDTO(respostaUser.getRespostaTexto(), ComoUsuarioChat.class);
            } catch (ErroJsonInterpredador ex) {
                return null;
            }
            return registraUsuarioPorCodigo(usuario);
        } else {
            return null;
        }

    }

    @Override
    public List<ComoUsuarioChat> getUsuarios() throws ErroConexaoServicoChat {
        //FabApiRestIntMatrixChatUsuarios.USUARIOS_LISTAGEM;
        throw new UnsupportedOperationException("Falha criando usuaário");
    }

    @Override
    public ComoUsuarioChat usuarioCriar(ComoUsuarioChat pUsuario) throws ErroConexaoServicoChat {
        String senha = UtilMatrixERP.gerarSenha(pUsuario);
        return usuarioCriar(pUsuario, senha);
    }

    @Override
    public boolean salaAtualizarMembros(ComoChatSalaBean pSalaRecemAtualizada, List<ComoUsuarioChat> pLista) throws ErroConexaoServicoChat {
        List<ComoUsuarioChat> usuariosAdicionar = new ArrayList<>();
        List<ComoUsuarioChat> usuariosRemover = new ArrayList<>();
        String codigoAdmin = getCodigoUsuarioAdmin();
        List<String> codigosUsuariosDesejado = new ArrayList<>();
        List<String> codigosUsuariosEstadoAtual = new ArrayList<>();
        pLista.stream()
                .filter(usr -> !UtilCRCStringValidador.isNuloOuEmbranco(usr.getCodigoUsuario()))
                .map(usr -> usr.getCodigoUsuario())
                .forEach(codigosUsuariosDesejado::add);
        if (codigosUsuariosDesejado.isEmpty()) {
            return false;
        }

        pSalaRecemAtualizada.getUsuarios().stream()
                .filter(usr -> !UtilCRCStringValidador.isNuloOuEmbranco(usr.getCodigoUsuario()))
                .map(usr -> usr.getCodigoUsuario())
                .forEach(codigosUsuariosEstadoAtual::add);

        pSalaRecemAtualizada.getUsuarios().stream()
                .filter(usr -> !usr.getCodigoUsuario().equals(codigoAdmin) && !codigosUsuariosDesejado.contains(usr.getCodigoUsuario()))
                .forEach(usuariosRemover::add);

        pLista.stream()
                .filter(usr -> !usr.getCodigoUsuario().equals(codigoAdmin) && !codigosUsuariosEstadoAtual.contains(usr.getCodigoUsuario()))
                .forEach(usuariosAdicionar::add);
        if (usuariosAdicionar.isEmpty() && usuariosRemover.isEmpty()) {
            return false;
        }
        for (ComoUsuarioChat usuarioAdd : usuariosAdicionar) {
            salaAdicionarMembro(pSalaRecemAtualizada, usuarioAdd.getCodigoUsuario());
        }

        for (ComoUsuarioChat usuarioRM : usuariosRemover) {
            salaRemoverMembro(pSalaRecemAtualizada, usuarioRM.getCodigoUsuario());
        }

        return true;
    }

    /**
     *
     * Remove um usuário de uma sala.
     *
     *
     * @param pSala
     * @param pCodigoMembro
     * @return Erro em caso de falha de conexão, e false, caso o usuário não
     * tenha sido removido por não estar na sala, ou outra regra de negócio
     * @throws ErroConexaoServicoChat
     */
    @Override
    public boolean salaRemoverMembro(ComoChatSalaBean pSala, String pCodigoMembro) throws ErroConexaoServicoChat {
        try {

            validarTokenSistema();
            if (pCodigoMembro.equals(getCodigoUsuarioAdmin())) {
                return false;
            }
            String codigoAdmin = getCodigoUsuarioAdmin();
            if (!pSala.getUsuarios().stream().filter(usr -> usr.getCodigoUsuario().equals(codigoAdmin)).findFirst().isPresent()) {
                salaAdicionarMembro(pSala, getCodigoUsuarioAdmin());
            }

            ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_REMOVER_USUARIO.getAcao(pSala.getCodigoChat(), pCodigoMembro).getResposta();
            if (!resp.isSucesso()) {

                if (resp.getRespostaComoObjetoJson().containsKey("error")) {
                    if (resp.getRespostaComoObjetoJson().containsKey("errcode")) {
                        if (resp.getRespostaComoObjetoJson().getString("errcode").equals("M_FORBIDDEN")) {

                            salaTornarMembroAdmin(pSala, getUsuarioAdmin().getCodigoUsuario());
                            resp = FabApiRestIntMatrixChatSalas.SALA_REMOVER_USUARIO.getAcao(pSala.getCodigoChat(), pCodigoMembro).getResposta();
                        }
                    }
                }
            }
            return resp.isSucesso();
        } catch (ErroConexaoServicoChat t) {
            throw t;

        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha removendo membro", t);
            return false;
        }
    }

    @Override
    public boolean salaAdicionarMembro(ComoChatSalaBean pSala, String pCodigoUsuario) throws ErroConexaoServicoChat {
        if (!isTemChaveValida()) {
            return false;
        }
        ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_ADICIONAR_USUARIO.getAcao(pSala.getCodigoChat(), pCodigoUsuario).getResposta();
        return resp.isSucesso();
    }

    @Override
    public ComoUsuarioChat getUsuarioChatByLoginSessaoAtual() {
        ComoUsuario usuariologado = SBCore.getUsuarioLogado();
        ComoUsuarioChat usuario;
        try {
            usuario = getUsuarioByEmail(usuariologado.getEmail());
        } catch (ErroConexaoServicoChat ex) {
            return null;
        }
        return usuario;
    }

    private void registrarSala(String idSala, ComoChatSalaBean sala) {

        boolean jaExistia = MAPA_SALA_POR_CODIGO.containsKey(idSala);

        // Atualiza (ou insere) a sala
        MAPA_SALA_POR_CODIGO.put(idSala, sala);

        if (jaExistia) {
            // Move para o final da fila (mais recente)
            ORDEM_SALAS.remove(idSala);      // remove a posição antiga
            ORDEM_SALAS.offer(idSala);       // coloca no final
        } else {
            // Sala nova
            ORDEM_SALAS.offer(idSala);

            // Remove as mais antigas se exceder o limite
            while (MAPA_SALA_POR_CODIGO.size() > 30) {
                String idMaisAntiga = ORDEM_SALAS.poll();
                if (idMaisAntiga != null) {
                    MAPA_SALA_POR_CODIGO.remove(idMaisAntiga);
                }
            }
        }

    }

    private void removerSalaMemoria(String idSala) {
        if (idSala == null) {
            return;
        }

        if (MAPA_SALA_POR_CODIGO.containsKey(idSala)) {
            MAPA_SALA_POR_CODIGO.remove(idSala);
            ORDEM_SALAS.remove(idSala);
        }

    }

    @Override
    public ComoChatSalaBean getSalaAtualizada(ComoChatSalaBean pSala) throws ErroConexaoServicoChat {
        if (pSala == null) {
            return pSala;
        }
        if (pSala.getCodigoChat() != null) {
            removerSalaMemoria(pSala.getCodigoChat());
        }
        return getSalaByCodigo(pSala.getCodigoChat());
    }

    @Override
    public boolean usuarioAtualizarSenha(String pCodigoUsuario, String pNovaSenha) throws ErroConexaoServicoChat, ErroRegraDeNEgocioChat {
        validarTokenSistema();

        // Verificação inválida, a ideia éra garantir que o usuário aplique a senha de acordo com o email,
        // porém uma vez que o telefone tenha sido alterado, o update do telefone ficaria travado  pois para alterar o telefone precisa primeiro altera a senha, caso seja um usuário desativado
        // if (isUmUsuarioContato(pCodigoUsuario)) {
        //     if (!pNovaSenha.equals(gerarSenhaPadrao(getUsuarioByCodigo(pCodigoUsuario), pCodigoUsuario))) {
        //          throw new ErroRegraDeNEgocioChat("a senha dos usuários de contato são auto gerenciadas" + ", utilise: servico.gerarSenhaPadrao(usuario) para atualizar a senha");
        //     }
        //   }
        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_ATUALIZAR_SENHA.getAcao(pCodigoUsuario, pNovaSenha).getResposta();
        if (!resposta.isSucesso()) {
            System.out.println(resposta.getRespostaTexto());
        }
        return resposta.isSucesso();
    }

    @Override
    public boolean tokenGestaoEfetuarLogin(ComoUsuarioChat pUsuario, String pSenha) {
        ComoUsuarioChat usuarioChat;
        try {
            usuarioChat = getUsuarioByEmail(pUsuario.getEmail());
        } catch (ErroConexaoServicoChat ex) {
            return false;
        }
        if (usuarioChat == null) {
            return false;
        }

        GestaoTokenRestIntmatrixchat gestaoToken = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIO_OBTER_DADOS.getGestaoToken(pUsuario);
        if (gestaoToken.isTemTokemAtivo()) {
            return gestaoToken.isTemTokemAtivo();
        }
        gestaoToken.setLoginNomeUsuario(pUsuario.getCodigoUsuario());
        gestaoToken.setLoginSenhaUsuario(pSenha);
        gestaoToken.gerarNovoToken();
        return gestaoToken.isTemTokemAtivo();
    }

    @Override
    public boolean tokenGestaoEfetuarLogin(ComoUsuario pUsuario) {
        ComoUsuarioChat usuarioChat;
        try {
            usuarioChat = getUsuarioByEmail(pUsuario.getEmail());
        } catch (ErroConexaoServicoChat ex) {
            return false;
        }
        String senha = UtilMatrixERP.gerarSenha(usuarioChat);
        return tokenGestaoEfetuarLogin(usuarioChat, senha);

    }

    @Override
    public boolean isUsuarioOnlineByCodUser(String pCodigo) throws ErroConexaoServicoChat {
        //"presence":"online"]
        if (isTemChaveValida()) {

            ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIOS_STATUS.getAcao(pCodigo).getResposta();
            if (resposta.isSucesso()) {
                JsonObject json = UtilCRCJson.getJsonObjectByTexto(resposta.getRespostaTexto());
                if (json.getString("presence").equals("online")) {
                    return true;
                }
            } else {
                return false;
            }
        }
        return false;
    }

    public void registrarClasseEscutaNotificacoes(Class<? extends ItfListenerEventoComandoAtendimento> pClasseEscuta) throws ErroConexaoServicoChat {
        classeEscutaNotificacao = pClasseEscuta;
        if (pClasseEscuta == null) {
            throw new ErroConexaoServicoChat("A classe de escuta é obrigatória");
        }

    }

    private static ItfListenerEventoComandoAtendimento escutaComandos;

    public synchronized void escutaNotificacoes(ComandoDeAtendimento pComando) throws ErroComandoAtendimentoInvalido {
        if (classeEscutaNotificacao == null) {
            throw new ErroComandoAtendimentoInvalido("A classe de escuta das notificações não foi definida");
        }
        if (escutaComandos == null) {
            try {
                escutaComandos = (ItfListenerEventoComandoAtendimento) classeEscutaNotificacao.newInstance();
            } catch (InstantiationException | IllegalAccessException ex) {
                Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        if (pComando.getEvento().getRoom_id() != null && !pComando.getEvento().getRoom_id().isEmpty()) {
            escutaComandos.processarComando(pComando);
        }

    }

    private synchronized void iniciarConexaoDeEscuta() throws ErroConexaoServicoChat {

        if (monitor == null) {
            if (classeEscutaSalas == null) {
                throw new ErroConexaoServicoChat("a classe de escuta não foi definida");
            }
            monitor = new SessaoMatrix(this);
            monitor.start();

        }
    }
    private ItfListenerEventoMatrix verificadorAutoMonitoramento;

    private ItfListenerEventoMatrix getVerificadorMonitoramentoAutomatic() {
        if (verificadorAutoMonitoramento == null) {
            if (classeEscutaSalas != null) {
                try {
                    Constructor construtor = classeEscutaSalas.getConstructor(String.class);
                    verificadorAutoMonitoramento = (ItfListenerEventoMatrix) construtor.newInstance((String) null);
                    return verificadorAutoMonitoramento;
                } catch (NoSuchMethodException | SecurityException | InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
                    return null;
                }
            }
        } else {
            return verificadorAutoMonitoramento;
        }
        return null;
    }

    public synchronized boolean isSalaMonitoramentoAutomatica(String pNomeSala) {
        return getVerificadorMonitoramentoAutomatic().isSalaComAutoMonitoramento(pNomeSala);
    }

    public synchronized boolean isSalaMonitoramentoAutomatica(String pCodigoSala, String pNomeSala, ItfEventoMatix pEvento) {
        if (mapasalaSessaoAtiva.containsKey(pCodigoSala)) {
            return true;
        }
        if (getVerificadorMonitoramentoAutomatic() == null) {
            return false;
        }
        try {

            if (getVerificadorMonitoramentoAutomatic().isSalaComAutoMonitoramento(pNomeSala)) {
                return verificadorAutoMonitoramento.isEventoAtivaMonitoramento(pCodigoSala, pEvento);
            }

        } catch (Throwable t) {
            SBCore.RelatarErroAoUsuario(FabErro.SOLICITAR_REPARO, "falha verificando monitoramento automatico para " + pNomeSala, t);
            return false;
        }
        return false;
    }

    public synchronized boolean isTemSalaSessaoAtiva(String pCodigo) {

        return mapasalaSessaoAtiva.containsKey(pCodigo);

    }

    public boolean isSalaEscutaDefinida() {
        return classeEscutaSalas != null;
    }

    public synchronized SalaChatSessaoEscutaAtiva salaAbrirSessao(ComoChatSalaBean pSala) throws ErroConexaoServicoChat {

        iniciarConexaoDeEscuta();
        if (pSala == null || UtilCRCStringValidador.isNuloOuEmbranco(pSala.getCodigoChat())) {
            throw new UnsupportedOperationException("Codigo da sala não enviado");
        }
        if (mapasalaSessaoAtiva.containsKey(pSala.getCodigoChat())) {
            System.out.println("A sala " + pSala.getCodigoChat() + " Já se encontrava na escuta");
            return mapasalaSessaoAtiva.get(pSala.getCodigoChat());
        }

        try {

            Constructor construtor = classeEscutaSalas.getConstructor(String.class);

            SalaChatSessaoEscutaAtiva novaSala = new SalaChatSessaoEscutaAtiva(pSala, (ItfListenerEventoMatrix) construtor.newInstance(pSala.getCodigoChat()));
            System.out.println("Novo Listener adicionado para sala " + novaSala.getSala().getCodigoChat());
            monitor.adicionarLister(novaSala);
            mapasalaSessaoAtiva.put(pSala.getCodigoChat(), novaSala);
            return mapasalaSessaoAtiva.get(pSala.getCodigoChat());
        } catch (NoSuchMethodException ex) {
            throw new UnsupportedOperationException("A classe de escuta não possui um método construtor com " + ComoChatSalaBean.class.getSimpleName());
        } catch (SecurityException ex) {
            throw new UnsupportedOperationException("A classe de escuta não possui um método público de construtor com " + ComoChatSalaBean.class.getSimpleName());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
            throw new UnsupportedOperationException("Falha instanciando" + classeEscutaSalas.getSimpleName());
        }

    }

    public String salaEnviarMesagem(ComoChatSalaBean pSala, String pMensagem) throws ErroConexaoServicoChat {
        return salaEnviarMesagem(pSala, null, null, pMensagem);
    }

    @Override
    public String salaEnviarMesagem(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, String pcodigoMensagem, String pMensagem) throws ErroConexaoServicoChat {
        ComoChatSalaBean sala = null;

        if (pSala.getCodigoChat() == null) {
            sala = getSalaCriandoSeNaoExistir(pSala);
        } else {
            sala = pSala;
        }
        if (pUsuario != null) {
            if (pUsuario.getCodigoUsuario().equals(getUsuarioAdmin().getCodigoUsuario())) {
                pUsuario = null;
            }
        }

        String codigoMensagem = pcodigoMensagem;
        if (UtilCRCStringValidador.isNuloOuEmbranco(codigoMensagem)) {
            codigoMensagem = String.valueOf((new Date().getTime() + pMensagem.hashCode()));
        }
        ItfRespostaWebServiceSimples resp = null;

        boolean temTokenvalido;
        try {
            if (pUsuario == null) {
                temTokenvalido = validarTokenSistema();
            } else {
                temTokenvalido = validarTokenOuGerarNovo(pUsuario, pUsuario.getCodigoUsuario(), null);
            }
        } catch (ErroRegraDeNEgocioChat ex) {
            // Esta exceção era engolida em silêncio, e a falha chegava mascarada
            // como "Falha encaminhando mensagem para <sala>" lá na ponta.
            logToken(FabMensagens.ERRO, "Regra de negócio impediu obter token para "
                    + (pUsuario == null ? "o usuário do sistema" : pUsuario.getCodigoUsuario())
                    + " ao enviar na sala " + pSala.getApelido() + ": " + ex.getMessage());
            temTokenvalido = false;
        }

        if (!temTokenvalido) {
            logToken(FabMensagens.ERRO, "Sem token válido para "
                    + (pUsuario == null ? "o usuário do sistema" : pUsuario.getCodigoUsuario())
                    + "; a mensagem " + codigoMensagem + " NÃO foi enviada na sala " + pSala.getApelido()
                    + ". É esta a causa real quando a ponta reclama de 'Falha encaminhando mensagem'.");
            return null;
        }
        if (pUsuario == null) {

            resp = FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_TEXTO_SIMPLES
                    .getAcao(pSala.getCodigoChat(), codigoMensagem, pMensagem).getResposta();
        } else {
            final ComoUsuarioChat usuarioMensagem = pUsuario;
            if (!pSala.getUsuarios().stream().filter(usr -> usr.getCodigoUsuario().equals(usuarioMensagem.getCodigoUsuario())).findFirst().isPresent()) {
                salaAdicionarMembro(pSala, pUsuario.getCodigoUsuario());
            }

            GestaoTokenRestIntmatrixchat gestao = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_TEXTO_SIMPLES.getGestaoToken(pUsuario);

            if (!gestao.isTemTokemAtivo()) {
                throw new ErroConexaoServicoChat("Falha autenticando com o usuário " + pUsuario.getNome());
            }
            resp = FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_TEXTO_SIMPLES
                    .getAcao(pUsuario, pSala.getCodigoChat(), codigoMensagem, pMensagem).getResposta();
        }
        if (!resp.isSucesso()) {
            throw new ErroConexaoServicoChat("Falha enviando mensagem de texto simples " + resp.getRespostaTexto());
        } else {
            System.out.println("mensagem enviada com sucesso");
            return resp.getRespostaComoObjetoJson().getString("event_id");
        }

    }

    /**
     * Define quem publica a mídia na sala: o próprio usuário (ex.: o contato
     * que mandou o arquivo pelo WhatsApp) ou, se não houver token para ele, o
     * usuário do sistema - melhor sair como @auxiliadora do que perder o
     * arquivo.
     *
     * @return o usuário que publica, ou null para publicar como sistema
     */
    private ComoUsuarioChat getAutorPublicacaoMidia(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, FabApiRestIntMatrixChatSalas pApi) {
        if (pUsuario == null || pUsuario.getCodigoUsuario() == null
                || pUsuario.getCodigoUsuario().equals(getUsuarioAdmin().getCodigoUsuario())) {
            return null;
        }
        try {
            if (!validarTokenOuGerarNovo(pUsuario, pUsuario.getCodigoUsuario(), null)) {
                logToken(FabMensagens.ALERTA, "Sem token para " + pUsuario.getCodigoUsuario()
                        + "; a mídia será publicada como sistema na sala " + pSala.getApelido());
                return null;
            }
            final String codigoUsuario = pUsuario.getCodigoUsuario();
            if (pSala.getUsuarios() == null || !pSala.getUsuarios().stream()
                    .anyMatch(usr -> codigoUsuario.equals(usr.getCodigoUsuario()))) {
                salaAdicionarMembro(pSala, codigoUsuario);
            }
            if (!pApi.getGestaoToken(pUsuario).isTemTokemAtivo()) {
                logToken(FabMensagens.ALERTA, "Token inativo para " + codigoUsuario
                        + "; a mídia será publicada como sistema na sala " + pSala.getApelido());
                return null;
            }
            return pUsuario;
        } catch (Throwable t) {
            logToken(FabMensagens.ALERTA, "Falha preparando " + pUsuario.getCodigoUsuario() + " para publicar mídia na sala "
                    + pSala.getApelido() + "; será publicada como sistema. " + t.getClass().getSimpleName() + ": " + t.getMessage());
            return null;
        }
    }

    /**
     * Publica o evento de mídia (arquivo já enviado ao servidor) em nome do
     * autor; se o servidor recusar, repete como sistema.
     */
    private ItfRespostaWebServiceSimples publicarEventoMidia(FabApiRestIntMatrixChatSalas pApi, ComoChatSalaBean pSala,
            ComoUsuarioChat pUsuario, String pCodigoMensagem, String pNomeArquivo, String pUri) {
        ComoUsuarioChat autor = getAutorPublicacaoMidia(pSala, pUsuario, pApi);
        if (autor != null) {
            ItfRespostaWebServiceSimples resp = pApi.getAcao(autor, pSala.getCodigoChat(), pCodigoMensagem, pNomeArquivo, pUri).getResposta();
            if (resp != null && resp.isSucesso()) {
                return resp;
            }
            logToken(FabMensagens.ALERTA, "Matrix recusou a mídia publicada por " + autor.getCodigoUsuario() + " na sala "
                    + pSala.getApelido() + "; repetindo como sistema. resposta="
                    + (resp == null ? "null" : resp.getCodigoResposta() + " " + resp.getRespostaTexto()));
        }
        return pApi.getAcao(pSala.getCodigoChat(), pCodigoMensagem, pNomeArquivo, pUri).getResposta();
    }

    @Override
    public String salaEnviarReacao(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, String pCodigoTransacao,
            String pCodigoEventoReagido, String pEmoji) throws ErroConexaoServicoChat {
        if (pSala == null || pSala.getCodigoChat() == null
                || UtilCRCStringValidador.isNuloOuEmbranco(pCodigoEventoReagido) || UtilCRCStringValidador.isNuloOuEmbranco(pEmoji)) {
            logToken(FabMensagens.ALERTA, "Reação ignorada: sala, evento reagido ou emoji não informado. transacao=" + pCodigoTransacao);
            return null;
        }
        // Mesma ordem de parâmetros da mídia: transação e dois valores do corpo.
        ItfRespostaWebServiceSimples resp = publicarEventoMidia(FabApiRestIntMatrixChatSalas.SALA_ENVIAR_REACAO,
                pSala, pUsuario, pCodigoTransacao, pCodigoEventoReagido, pEmoji);
        if (resp == null || !resp.isSucesso()) {
            throw new ErroConexaoServicoChat("Falha enviando reação na sala " + pSala.getApelido() + ": "
                    + (resp == null ? "sem resposta" : resp.getCodigoResposta() + " " + resp.getRespostaTexto()));
        }
        return resp.getRespostaComoObjetoJson().getString("event_id");
    }

    @Override
    public String salaEnviarImagem(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, String pCodigoMensagem, String pNomeArquivo, InputStream pInput) throws ErroConexaoServicoChat {
        if (pInput == null) {
            throw new ErroConexaoServicoChat("Falha registrando imagem, stream de imagem nulo enviado");
        }
        ItfRespostaWebServiceSimples resp = FabApiRestMatrixMedia.UPLOAD_ARQUIVO.getAcao(pNomeArquivo,
                pInput).getResposta();
        System.out.println(resp.getRespostaTexto());

        if (!resp.isSucesso()) {

            throw new ErroConexaoServicoChat("Falha registrando arquivo no serviço de mensagens" + resp.getRespostaTexto());
        }

        String codigoMensagem = pCodigoMensagem;
        if (UtilCRCStringValidador.isNuloOuEmbranco(codigoMensagem)) {
            codigoMensagem = String.valueOf((new Date().getTime() + pInput.hashCode() + pUsuario.hashCode()));
        }
        String uriImagem = resp.getRespostaComoObjetoJson().getString("content_uri");
        System.out.println("Enviando imagem com uri" + uriImagem);
        ItfRespostaWebServiceSimples respEnvioImagem = publicarEventoMidia(FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_IMAGEM,
                pSala, pUsuario, codigoMensagem, pNomeArquivo, uriImagem);

        return respEnvioImagem.getRespostaComoObjetoJson().getString("event_id");

    }

    @Override
    public String salaEnviarDocumento(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, String pCodigoMensagem, String pNomeArquivo, InputStream pInput) throws ErroConexaoServicoChat {
        if (pInput == null) {
            throw new ErroConexaoServicoChat("Falha registrando imagem, stream de imagem nulo enviado");
        }
        ItfRespostaWebServiceSimples resp = FabApiRestMatrixMedia.UPLOAD_ARQUIVO.getAcao(pNomeArquivo,
                pInput).getResposta();
        System.out.println(resp.getRespostaTexto());

        if (!resp.isSucesso()) {
            return salaEnviarMesagem(pSala, null, pCodigoMensagem, "Ouve falha enviando um documento para o servidor Matrix");
            //throw new ErroConexaoServicoChat("Falha registrando no serviço de mensagens");
        }

        String codigoMensagem = pCodigoMensagem;
        if (UtilCRCStringValidador.isNuloOuEmbranco(codigoMensagem)) {
            codigoMensagem = String.valueOf((new Date().getTime() + pInput.hashCode() + pUsuario.hashCode()));
        }
        String uriImagem = resp.getRespostaComoObjetoJson().getString("content_uri");
        ItfRespostaWebServiceSimples respEnvioImagem = publicarEventoMidia(FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_DOCUMENTO,
                pSala, pUsuario, codigoMensagem, pNomeArquivo, uriImagem);

        return respEnvioImagem.getRespostaComoObjetoJson().getString("event_id");

    }

    @Override
    public String salaEnviarVideo(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, String codigoMensagem, String pNomeArquivo, InputStream pInput) throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples resp = FabApiRestMatrixMedia.UPLOAD_ARQUIVO.getAcao(pNomeArquivo,
                pInput).getResposta();
        System.out.println(resp.getRespostaTexto());

        if (!resp.isSucesso()) {
            throw new ErroConexaoServicoChat("Falha registrando arquivo no serviço de mensagens");
        }
        String uriImagem = resp.getRespostaComoObjetoJson().getString("content_uri");
        ItfRespostaWebServiceSimples respEnvioImagem = FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_VIDEO.
                getAcao(pSala.getCodigoChat(), codigoMensagem, pNomeArquivo, uriImagem).getResposta();
        return respEnvioImagem.getRespostaComoObjetoJson().getString("event_id");
    }

    @Override
    public String salaEnviarAudio(ComoChatSalaBean pSala, ComoUsuarioChat pUsuario, String pcodigoMensagem, String pNomeArquivo, InputStream pInput) throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples resp = FabApiRestMatrixMedia.UPLOAD_ARQUIVO.getAcao(pNomeArquivo,
                pInput).getResposta();
        System.out.println(resp.getRespostaTexto());

        String codigoMensagem = pcodigoMensagem;
        if (UtilCRCStringValidador.isNuloOuEmbranco(codigoMensagem)) {
            codigoMensagem = String.valueOf((new Date().getTime() + pInput.hashCode() + pUsuario.hashCode()));
        }

        if (!resp.isSucesso()) {

            throw new ErroConexaoServicoChat("Falha registrando arquivo no serviço de mensagens");
        }
        String uriImagem = resp.getRespostaComoObjetoJson().getString("content_uri");
        ItfRespostaWebServiceSimples respEnvioImagem = publicarEventoMidia(FabApiRestIntMatrixChatSalas.SALA_ENVIAR_MENSAGEM_AUDIO,
                pSala, pUsuario, codigoMensagem, pNomeArquivo, uriImagem);
        if (!respEnvioImagem.isSucesso()) {

            throw new ErroConexaoServicoChat("Falha enviando mensagem");
        }

        return respEnvioImagem.getRespostaComoObjetoJson().getString("event_id");
    }

    @Override
    public List<ItfNotificacaoUsuarioChat> getUltimasNotificacoesUsuarioAdmin() throws ErroConexaoServicoChat {
        ItfRespostaWebServiceSimples resp = FabApiRestMatrixNotificacoes.MINHAS_NOTIFICACOES_LISTAR.getAcao().getResposta();
        JsonObject respJson = resp.getRespostaComoObjetoJson();
        List<ItfNotificacaoUsuarioChat> notificacoes = new ArrayList<>();
        if (respJson != null) {
            if (respJson.containsKey("notifications")) {
                JsonArray jsonArray = respJson.getJsonArray("notifications");
                for (JsonValue notificacaoJson : jsonArray) {
                    try {

                        ItfNotificacaoUsuarioChat notificacao = ERPChat.MATRIX_ORG.getDTO(notificacaoJson.toString(),
                                ItfNotificacaoUsuarioChat.class);
                        notificacoes.add(notificacao);

                    } catch (ErroJsonInterpredador ex) {
                        Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }

            }

        }
        return notificacoes;
    }

    @Override
    public String enviarDirect(String pCodigoUsuario, String pMensagem) throws ErroConexaoServicoChat {

        if (!isTemChaveValida()) {
            throw new ErroConexaoServicoChat("Falha validando chave de acesso admin");
        }

        if (RepostorioDirectsAdmin.getRoomIDDirectAdminByUsuario(pCodigoUsuario) == null) {
            ItfRespostaWebServiceSimples resp = FabApiRestInteMatrixChatDirect.DIRECT_CRIAR_SALA.getAcao(pCodigoUsuario).getResposta();
            if (resp.isSucesso()) {
                String roomID = resp.getRespostaComoObjetoJson().getString("room_id");

                RepostorioDirectsAdmin.adicionarNovoDirect(pCodigoUsuario, roomID);
            }
        }

        String roomId = RepostorioDirectsAdmin.getRoomIDDirectAdminByUsuario(pCodigoUsuario);

        ComoChatSalaBean saladirect = getSalaByCodigo(roomId);

        boolean temUsuario = saladirect.getUsuarios().stream().filter(usr -> usr.getCodigoUsuario().equals(pCodigoUsuario)).findFirst().isPresent();
        if (!temUsuario) {
            salaAdicionarMembro(saladirect, pCodigoUsuario);
        }

        return salaEnviarMesagem(saladirect, pMensagem);

    }

    @Override
    public boolean usuarioLogadoObterChaveAcesso(String pUserName, String pSenha) {
        GestaoTokenRestIntmatrixchat gestao = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIOS_STATUS.getGestaoToken(SBCore.getUsuarioLogado());
        if (gestao.validarToken()) {
            return true;
        }

        gestao.excluirToken();
        gestao.setLoginNomeUsuario(pUserName);
        gestao.setLoginSenhaUsuario(pSenha);
        gestao.gerarNovoToken();
        return gestao.isTemTokemAtivo();
    }

    @Override
    public boolean usuarioLogadovalidarChaveAcessoRegistrada() {
        GestaoTokenRestIntmatrixchat gestao = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIOS_STATUS.getGestaoToken(SBCore.getUsuarioLogado());
        if (gestao == null) {
            return false;
        }
        return gestao.validarToken();
    }

    @Override
    public boolean validarTokenOuGerarNovo(ComoUsuario pUsuario, String pCodigo, String pSenha) throws ErroRegraDeNEgocioChat, ErroConexaoServicoChat {
        String senha = pSenha;
        String codUsuario = pCodigo;
        if (pCodigo == null && pUsuario != null && pUsuario instanceof ComoUsuarioChat) {
            codUsuario = ((ComoUsuarioChat) pUsuario).getCodigoUsuario();
        }

        if (pUsuario != null) {
            if (getUsuarioAdmin().getCodigoUsuario().equals(pCodigo)) {
                pUsuario = null;
            }
        }

        GestaoTokenRestIntmatrixchat gestao = null;
        if (pUsuario == null) {
            gestao = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIOS_STATUS.getGestaoToken();
        } else {
            gestao = (GestaoTokenRestIntmatrixchat) FabApiRestIntMatrixChatUsuarios.USUARIOS_STATUS.getGestaoToken(pUsuario);
        }

        if (gestao == null) {
            return false;
        }

        boolean validacaoToken = gestao.validarToken();
        if (validacaoToken) {
            return true;
        } else {

            gestao.excluirToken();
            if (pUsuario != null) {

                if (pSenha == null) {
                    //codUsuario = pUsuario.getCodigoUsuario();
                    // codUsuario = codUsuario.substring(1, codUsuario.indexOf(":"));
                    ComoUsuarioChat usuariochat = getUsuarioByCodigo(pCodigo);

                    if (isUmUsuarioContato(usuariochat)) {
                        senha = gerarSenhaPadrao(pUsuario, codUsuario);
                        usuarioAtualizarSenha(codUsuario, senha);
                    }

                }

                if (UtilCRCStringValidador.isNuloOuEmbranco(codUsuario) || UtilCRCStringValidador.isNuloOuEmbranco(senha)) {
                    logToken(FabMensagens.ERRO, "Não foi possível montar credencial para " + codUsuario
                            + ": codigoUsuarioEmBranco=" + UtilCRCStringValidador.isNuloOuEmbranco(codUsuario)
                            + " senhaEmBranco=" + UtilCRCStringValidador.isNuloOuEmbranco(senha)
                            + ". Para usuário de contato a senha vem do gerarSenhaPadrao,"
                            + " que depende do contato estar vinculado ao usuário.");
                    return false;
                }
                gestao.setLoginNomeUsuario(codUsuario);
                gestao.setLoginSenhaUsuario(senha);
            }
            gestao.gerarNovoToken();
            boolean conexaoUsuarioValidade = gestao.validarToken();
            if (conexaoUsuarioValidade) {
                return true;
            }

            if (senha != null && codUsuario != null) {
                if (pUsuario.getEmail() == null) {
                    usuarioAtualizarSenha(codUsuario, senha);
                }
            }

            gestao.excluirToken();
            gestao.setLoginNomeUsuario(codUsuario);
            gestao.setLoginSenhaUsuario(senha);
            gestao.gerarNovoToken();
            conexaoUsuarioValidade = gestao.validarToken();
            if (!conexaoUsuarioValidade) {
                logToken(FabMensagens.ERRO, "Login no Matrix falhou para " + codUsuario
                        + " mesmo após regerar senha e token."
                        + " Enquanto isso não resolver, nenhuma mensagem desse contato chega no atendimento.");
            }
            return conexaoUsuarioValidade;
        }

    }

    @Override
    public boolean validarTokenSistema() {
        try {
            return validarTokenOuGerarNovo(null, codigoUsuarioAdmin, codigoUsuarioAdmin);
        } catch (ErroRegraDeNEgocioChat | ErroConexaoServicoChat ex) {
            return false;
        }
    }

    @Override
    public ComoUsuarioChat usuarioAtualizar(String pCodigo, String pNome, String pEmail, String pTelefone) throws ErroConexaoServicoChat {
        String telefone = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(pTelefone);
        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_ATUALIZAR.getAcao(
                pCodigo,
                pNome,
                pEmail,
                telefone
        ).getResposta();

        if (!resposta.isSucesso()) {
            // O erro do Synapse aqui só ia para o console. Um 500
            // M_UNKNOWN neste endpoint normalmente é threepid (msisdn ou email)
            // já vinculado a outro usuário: a causa exata sai no log do Synapse.
            logUsuario(FabMensagens.ERRO, "Falha atualizando o usuário " + pCodigo
                    + " no Matrix. nome=" + pNome + " email=" + pEmail + " telefone=" + telefone
                    + " resposta=" + resposta.getRespostaTexto());
            resposta.dispararMensagens();
            return null;
        } else {

            System.out.println("Usuário atualizado com sucesso");
        }
        try {
            System.out.println("Criando DTO");
            ComoUsuarioChat usaurio = ERPChat.MATRIX_ORG.getDTO(resposta.getRespostaTexto(), ComoUsuarioChat.class);

            return registraUsuarioPorCodigo(usaurio);
        } catch (ErroJsonInterpredador ex) {
            System.out.println("FALHA Criando DTO");
            Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public ComoUsuarioChat usuarioAtualizar(ComoUsuarioChat pUsuario) throws ErroConexaoServicoChat {
        validarTokenSistema();
        return usuarioAtualizar(pUsuario.getCodigoUsuario(), pUsuario.getNome(), pUsuario.getEmailPrincipal(), pUsuario.getTelefone());
    }

    @Override
    public ComoUsuarioChat usuarioCriar(ComoUsuarioChat pUsuario, String pSenha) throws ErroConexaoServicoChat {
        if (!isTemChaveValida()) {
            System.out.println("NÃO TEM CHAVE VÁLIDA IMPOSSÍVEL CRIAR USUÁRIO");
            return null;
        }
        if (pUsuario.getEmail() != null) {

        }
        if (pUsuario.getCodigoUsuario() == null) {
            throw new UnsupportedOperationException("Usuário sem código enviado");
        }

        // Usuário de contato é criado sem e-mail, e o mapa é um ConcurrentHashMap,
        // que lança NullPointerException em get(null).
        if (pUsuario.getEmail() != null) {
            ComoUsuarioChat usuarioJaEmMemoria = mapaUsuarioChatByEmail.get(pUsuario.getEmail());
            if (usuarioJaEmMemoria != null) {
                return usuarioJaEmMemoria;
            }
        }

        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_CRIAR.getAcao(
                pUsuario.getCodigoUsuario(),
                pUsuario.getNome(),
                pUsuario.getEmail(),
                pUsuario.getTelefone(),
                pSenha).getResposta();
        if (!resposta.isSucesso()) {
            System.out.println(resposta.getRespostaTexto());
            resposta.dispararMensagens();
            System.out.println("Falha criando usuário ");
            return null;
        } else {
            System.out.println("Usuário criado com sucesso");
        }
        try {
            System.out.println("Criando DTO");
            ComoUsuarioChat usaurio = ERPChat.MATRIX_ORG.getDTO(resposta.getRespostaTexto(), ComoUsuarioChat.class);

            return registraUsuarioPorCodigo(usaurio);
        } catch (ErroJsonInterpredador ex) {
            System.out.println("FALHA Criando DTO");
            Logger.getLogger(ChatMatrixOrgimpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public boolean salaNotificarLeitura(String pCodigoSala, ComoUsuarioChat pUsuario, String pCodigoReciboMatix) {

        try {
            validarTokenOuGerarNovo(pUsuario, pUsuario.getCodigoUsuario(), gerarSenhaPadrao(pUsuario, pUsuario.getCodigoUsuario()));
        } catch (ErroRegraDeNEgocioChat | ErroConexaoServicoChat ex) {
            return false;
        }

        ItfRespostaWebServiceSimples resp = FabApiRestIntMatrixChatSalas.SALA_MARCAR_COMO_LIDO.getAcao(pUsuario, pCodigoSala, pCodigoReciboMatix).getResposta();
        return resp.isSucesso();
    }

    @Override
    public String gerarAliasIdentificadorCanonico(String pNomeCurtoAlias) {
        return UtilMatrixERP.gerarAliasSalaIDCanonico(pNomeCurtoAlias);

    }

    @Override
    public ComoUsuarioChat getUsuarioAdmin() {
        try {
            return getUsuarioByCodigo(getCodigoUsuarioAdmin());
        } catch (ErroConexaoServicoChat ex) {
            return null;
        }
    }

    @Override
    public String gerarCodigoUsuarioContato(String pWhatsappTelefone) throws ErroRegraDeNEgocioChat, ErroConexaoServicoChat {

        String telefone = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(pWhatsappTelefone);
        if (telefone == null) {
            throw new ErroRegraDeNEgocioChat("O Telefone não é válido");
        }

        ComoUsuarioChat usuarioPorTelefone = getUsuarioByTelefone(telefone);
        String codigo = gerarCodigoUsuario("contato", telefone, "ct");
        if (usuarioPorTelefone != null) {

            if (!usuarioPorTelefone.getCodigoUsuario().equals(codigo)) {
                /// outro usuário está usando este telefone, caso seja um usuário do contato ele precisa ser exluido, e um novo criado



                if (isUmUsuarioAtendimento(usuarioPorTelefone)) {

                    if (usuarioPorTelefone.getEmail() != null && usuarioPorTelefone.getEmail().contains("@")) {
                        if (usuarioPorTelefone.getEmail().split("@")[1].endsWith(FabConfigApiMatrixChat.DOMINIO_FEDERADO.getValorParametroSistema())) {

                            ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_DESVINCULAR_TELEFONE.getAcao(usuarioPorTelefone.getCodigoUsuario(), usuarioPorTelefone.getEmail()).getResposta();

                            if (resposta.isSucesso()) {
                                esquecerUsuarioDoCache(usuarioPorTelefone);
                                throw new ErroRegraDeNEgocioChat("O usuário de atendimento " + usuarioPorTelefone.getNome() + " " + usuarioPorTelefone.getEmail() + " está usando seu telefone, mas já removi este telefone do usuário, por fabor tente novamente");
                            } else {
                                throw new ErroRegraDeNEgocioChat("O usuário de atendimento " + usuarioPorTelefone.getNome() + " " + usuarioPorTelefone.getEmail() + " está usando seu telefone, entre em contato, re remova esse numero de telefone do atendimento");
                            }
                        }
                    }
                    throw new ErroRegraDeNEgocioChat("O usuário de atendimento " + usuarioPorTelefone.getNome() + " " + usuarioPorTelefone.getEmail() + " está usando seu telefone, entre em contato, re remova esse numero de telefone do atendimento");
                } else {
                    desativarUsuarioContatoConflitante(usuarioPorTelefone, codigo, telefone);
                }
            }

        }

        // usr = getUsuarioByTelefone(pWhatsappTelefone);
        // if (usr == null) {
        //      return codigo;
        //  }
        return codigo;

    }

    /**
     * Libera o telefone desativando o usuário de contato que o detém.
     *
     * Acontece quando o mesmo telefone gerou códigos de usuário diferentes ao
     * longo do tempo - por exemplo o número cru do WhatsApp, sem o nono dígito,
     * contra o número normalizado. Enquanto o threepid msisdn continuar
     * vinculado ao usuário antigo, o Synapse recusa a atualização do novo e
     * nenhuma mensagem do contato chega ao atendimento.
     *
     * A desativação (POST /_synapse/admin/v1/deactivate) remove os threepids da
     * conta, que é o que precisamos liberar; o id do usuário continua existindo
     * no servidor, com o histórico dele.
     *
     * Só desativa usuário de contato: atendimento é recusado antes de chegar
     * aqui, e admin ou usuário humano do sistema nunca é tocado.
     */
    private void desativarUsuarioContatoConflitante(ComoUsuarioChat pUsuarioConflitante, String pCodigoDesejado,
            String pTelefone) throws ErroRegraDeNEgocioChat {

        String codigoConflitante = pUsuarioConflitante.getCodigoUsuario();

        if (codigoConflitante == null || codigoConflitante.equals(pCodigoDesejado)) {
            return;
        }
        if (codigoConflitante.equals(getUsuarioAdmin().getCodigoUsuario())) {
            throw new ErroRegraDeNEgocioChat("O telefone " + pTelefone
                    + " está vinculado ao usuário administrador do chat. Remova o telefone dele manualmente.");
        }
        if (!isUmUsuarioContato(codigoConflitante)) {
            throw new ErroRegraDeNEgocioChat("O telefone " + pTelefone + " está vinculado ao usuário "
                    + codigoConflitante + ", que não é um usuário de contato."
                    + " Nada foi desativado; resolva o vínculo manualmente no Synapse.");
        }

        logUsuario(FabMensagens.ALERTA, "O telefone " + pTelefone + " está vinculado ao usuário de contato "
                + codigoConflitante + ", mas o usuário correto para esse telefone é " + pCodigoDesejado
                + ". Desativando o antigo para liberar o threepid.");

        ItfRespostaWebServiceSimples resposta = FabApiRestIntMatrixChatUsuarios.USUARIO_REMOVER
                .getAcao(codigoConflitante).getResposta();

        if (resposta == null || !resposta.isSucesso()) {
            logUsuario(FabMensagens.ERRO, "Falha desativando o usuário de contato " + codigoConflitante
                    + " que detém o telefone " + pTelefone + ". resposta="
                    + (resposta == null ? "nula" : resposta.getRespostaTexto()));
            throw new ErroRegraDeNEgocioChat("O telefone " + pTelefone + " está vinculado ao usuário "
                    + codigoConflitante + " e não foi possível liberá-lo.");
        }

        esquecerUsuarioDoCache(pUsuarioConflitante);
        logUsuario(FabMensagens.ALERTA, "Usuário de contato " + codigoConflitante
                + " desativado; o telefone " + pTelefone + " está livre para o usuário " + pCodigoDesejado + ".");
    }

    /**
     * Tira o usuário dos caches em memória. Sem isso o registro desativado
     * continuaria sendo devolvido pelas buscas por código, telefone e e-mail
     * até o serviço reiniciar.
     */
    private void esquecerUsuarioDoCache(ComoUsuarioChat pUsuario) {
        if (pUsuario == null) {
            return;
        }
        if (pUsuario.getCodigoUsuario() != null) {
            mapaUsuarioChatByCodigo.remove(pUsuario.getCodigoUsuario());
        }
        if (pUsuario.getTelefone() != null) {
            mapaUsuarioChatByTelefone.remove(UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(pUsuario.getTelefone()));
            mapaUsuarioChatByTelefone.remove(pUsuario.getTelefone());
        }
        if (pUsuario.getEmail() != null) {
            mapaUsuarioChatByEmail.remove(pUsuario.getEmail());
        }
    }

    @Override
    public ComoUsuarioChat gerarUsuarioContato(String pNome, String pTelefoneInternacional) throws ErroConexaoServicoChat, ErroRegraDeNEgocioChat {
        String telefoneInternacional = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(pTelefoneInternacional);

        //telefoneInternacional = telefoneInternacional.replace("+", "");
        if (telefoneInternacional == null) {
            throw new ErroRegraDeNEgocioChat("Telefone inválido" + pTelefoneInternacional);
        }
        String codigoUsuario = gerarCodigoUsuarioContato(telefoneInternacional);
        ComoUsuarioChat usuario = getUsuarioByCodigo(codigoUsuario);

        if (usuario == null) {

            UsuarioChatMatrixOrg usuariochat = new UsuarioChatMatrixOrg();
            usuariochat.setNome(pNome);
            usuariochat.setTelefone(telefoneInternacional);
            usuariochat.setCodigoUsuario(codigoUsuario);
            ComoUsuarioChat novoUsuario = usuarioCriar(usuariochat);
            if (novoUsuario == null) {
                throw new ErroConexaoServicoChat("Falha criando usuário tipo contato");
            }
            // Aqui "usuario" é sempre null, por definição deste ramo: a senha padrão
            // tem de ser gerada para o usuário que acabou de ser criado.
            usuarioAtualizarSenha(codigoUsuario, gerarSenhaPadrao(novoUsuario, codigoUsuario));

            usuario = novoUsuario;
        } else {
            // O telefone é comparado só por dígitos: o Synapse guarda o msisdn
            // em E.164 sem "+" e aqui o valor circula com "+". Comparando o
            // texto cru a diferença nunca se resolvia, e toda mensagem do
            // contato disparava um PUT no usuário - que além do custo dispara
            // m.room.member em todas as salas dele.
            boolean teveAlteracao = !apenasDigitos(usuario.getTelefone()).equals(apenasDigitos(telefoneInternacional));

            if (usuario.getNome() == null || !usuario.getNome().equals(pNome)) {
                teveAlteracao = true;
            }

            if (teveAlteracao && isAtualizacaoJaFalhouNestaExecucao(usuario.getCodigoUsuario())) {
                // Já falhou nesta execução: não insiste a cada mensagem. Um
                // restart tenta de novo.
                teveAlteracao = false;
            }

            if (teveAlteracao) {
                UsuarioChatMatrixOrg usuarioAtualizacao = new UsuarioChatMatrixOrg();
                usuarioAtualizacao.setNome(pNome);
                usuarioAtualizacao.setTelefone(telefoneInternacional);
                usuarioAtualizacao.setCodigoUsuario(usuario.getCodigoUsuario());
                ComoUsuarioChat usuarioAtualizado = usuarioAtualizar(usuarioAtualizacao);

                // Atualizar nome e telefone é complementar ao atendimento: se
                // falhar, seguimos com o usuário que já existe. Antes o retorno
                // nulo substituía o usuário válido, e quem chamou
                // (getContato -> gerarUsuarioContato) quebrava por causa de um
                // PUT que não impede a conversa de acontecer.
                if (usuarioAtualizado == null) {
                    registrarFalhaDeAtualizacao(usuario.getCodigoUsuario());
                    logUsuario(FabMensagens.ALERTA, "Não foi possível atualizar o usuário de contato "
                            + usuario.getCodigoUsuario() + " (nome \"" + pNome + "\", telefone "
                            + telefoneInternacional + "). Seguindo com o cadastro atual para não interromper"
                            + " o atendimento; o threepid de telefone segue como estava até a próxima execução.");
                } else {
                    limparFalhaDeAtualizacao(usuario.getCodigoUsuario());
                    usuario = usuarioAtualizado;
                }
            }

        }
        return usuario;
    }

    @Override
    public ComoUsuarioChat gerarUsuarioAtendimento(String pNome, String pEmail) throws ErroConexaoServicoChat, ErroRegraDeNEgocioChat {
        ComoUsuarioChat usuario = getUsuarioByEmail(pEmail);
        if (pNome == null || pEmail == null || pNome.isEmpty() || pEmail.isEmpty()) {
            throw new ErroRegraDeNEgocioChat("O nome e email são obrigatórios para criação de usuários de atendimento");
        }
        if (pEmail.contains("@")) {
            throw new ErroRegraDeNEgocioChat("e-mail não é válido");
        }
        if (usuario == null) {

            UsuarioChatMatrixOrg usuariochat = new UsuarioChatMatrixOrg();
            usuariochat.setNome(pNome);
            usuariochat.setEmail(pEmail);
            String nomeOriginal = pNome;

            String usuarioPart1 = UtilCRCStringsCammelCase.getCamelByTextoPrimeiraLetraMaiuscula(nomeOriginal);
            usuarioPart1 = UtilCRCStringSlugs.gerarSlugSimples(usuarioPart1);

            usuariochat.setApelido(usuarioPart1);
            String codigoUsuario = gerarCodigoUsuarioAtendimento(pNome, pEmail);

            usuariochat.setCodigoUsuario(codigoUsuario);
            ComoUsuarioChat novoUsuario = usuarioCriar(usuariochat);
            usuario = novoUsuario;
        }
        return usuario;
    }

    private String gerarCodigoUsuario(String pIdentificadoHumano, String pIdentificadorSistema, String pTipo) {

        String identificadorHumano = UtilCRCStringsCammelCase.getCamelCaseTextoSemAcentuacaoECaracterEspecial(pIdentificadoHumano);
        identificadorHumano = UtilCRCStringFiltros.getPrimeirasXLetrasDaString(identificadorHumano, 50);
        String identificadorSistema = UtilCRCStringFiltros.removeCaracteresEspeciaisAcentoMantendoApenasLetrasNumerosEspaco(pIdentificadorSistema);
        String codigoUsuario = UtilsbApiMatrixChat.gerarCodigoBySlugUser(identificadorHumano + "." + identificadorSistema + "." + pTipo);
        return codigoUsuario;
    }

    @Override
    public String gerarCodigoUsuarioAtendimento(String pNome, String pEmail) throws ErroConexaoServicoChat, ErroRegraDeNEgocioChat {
        if (pNome == null || pNome.length() < 2) {
            throw new ErroRegraDeNEgocioChat("O nome não é válido");
        }
        if (pEmail == null || !pEmail.contains(".") || !pEmail.contains("@")) {
            throw new ErroRegraDeNEgocioChat("O email não é válido");
        }
        ComoUsuarioChat usr = getUsuarioByEmail(pEmail);
        String codigoEstadoDaArte = gerarCodigoUsuario(pNome, pEmail, "at");
        if (usr != null) {
            if (isUmUsuarioAtendimento(usr)) {
                return usr.getCodigoUsuario();
            } else {
                return codigoEstadoDaArte;
            }

        } else {

            return codigoEstadoDaArte;
        }

    }

}

package com.inventi.inventidemo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.inventi.inventidemo.model.Perfil;
import com.inventi.inventidemo.model.Usuario;
import com.inventi.inventidemo.repository.UsuarioRepository;
import com.inventi.inventidemo.util.SenhaUtil;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AcessoPorPerfilTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    private MockHttpSession entrar(String email, String senha) throws Exception {
        MvcResult resultado = mvc.perform(post("/login")
                .param("email", email).param("senha", senha)).andReturn();
        return (MockHttpSession) resultado.getRequest().getSession(false);
    }

    @Test
    void semLoginRedirecionaParaOLogin() throws Exception {
        mvc.perform(get("/home")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void senhaErradaVoltaParaOLogin() throws Exception {
        mvc.perform(post("/login").param("email", "admin@inventi.com").param("senha", "errada"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void administradorEntraEVaiParaOPainel() throws Exception {
        mvc.perform(post("/login").param("email", "admin@inventi.com").param("senha", "admin123"))
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    void solicitanteEntraEVaiParaSolicitacao() throws Exception {
        mvc.perform(post("/login").param("email", "solicitante@inventi.com").param("senha", "user123"))
                .andExpect(redirectedUrl("/solicitacao"));
    }

    @Test
    void solicitanteNaoAcessaTelasAdministrativas() throws Exception {
        MockHttpSession sessao = entrar("solicitante@inventi.com", "user123");
        mvc.perform(get("/equipamentos").session(sessao)).andExpect(redirectedUrl("/solicitacao"));
        mvc.perform(get("/usuarios").session(sessao)).andExpect(redirectedUrl("/solicitacao"));
    }

    @Test
    void administradorNaoUsaATelaDoSolicitante() throws Exception {
        MockHttpSession sessao = entrar("admin@inventi.com", "admin123");
        mvc.perform(get("/solicitacao").session(sessao)).andExpect(redirectedUrl("/home"));
    }

    @Test
    void usuarioInativoNaoConsegueEntrar() throws Exception {
        Usuario inativo = new Usuario();
        inativo.setNome("Inativo Teste");
        inativo.setEmail("inativo.teste@inventi.com");
        inativo.setSenha(SenhaUtil.gerarHash("senha-teste"));
        inativo.setPerfil(Perfil.USUARIO);
        inativo.setAtivo(false);
        usuarioRepository.saveAndFlush(inativo);

        mvc.perform(post("/login").param("email", "inativo.teste@inventi.com").param("senha", "senha-teste"))
                .andExpect(redirectedUrl("/login"));
    }

        private Usuario criarUsuario(String email, String senha, Perfil perfil, boolean ativo) {
        Usuario usuario = new Usuario();
        usuario.setNome("Teste " + email);
        usuario.setEmail(email);
        usuario.setSenha(SenhaUtil.gerarHash(senha));
        usuario.setPerfil(perfil);
        usuario.setAtivo(ativo);
        return usuarioRepository.saveAndFlush(usuario);
    }

    @Test
    void administradorRebaixadoPerdeOAcessoNaMesmaSessao() throws Exception {
        Usuario admin = criarUsuario("admin.rebaixado@inventi.com", "senha-teste", Perfil.ADMINISTRADOR, true);
        MockHttpSession sessao = entrar("admin.rebaixado@inventi.com", "senha-teste");

        admin.setPerfil(Perfil.USUARIO);
        usuarioRepository.saveAndFlush(admin);

        mvc.perform(get("/equipamentos").session(sessao)).andExpect(redirectedUrl("/solicitacao"));
    }

    @Test
    void usuarioInativadoPerdeOAcessoNaMesmaSessao() throws Exception {
        Usuario admin = criarUsuario("admin.inativado@inventi.com", "senha-teste", Perfil.ADMINISTRADOR, true);
        MockHttpSession sessao = entrar("admin.inativado@inventi.com", "senha-teste");

        admin.setAtivo(false);
        usuarioRepository.saveAndFlush(admin);

        mvc.perform(get("/home").session(sessao)).andExpect(redirectedUrl("/login"));
    }
}
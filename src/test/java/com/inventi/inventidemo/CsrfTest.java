package com.inventi.inventidemo;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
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
class CsrfTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void loginSemTokenCsrfEhRecusado() throws Exception {
        mvc.perform(post("/login").param("email", "admin@inventi.com").param("senha", "admin123"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginComTokenCsrfFunciona() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("email", "admin@inventi.com").param("senha", "admin123"))
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    void acaoAdministrativaSemTokenNaoExecuta() throws Exception {
        Usuario alvo = new Usuario();
        alvo.setNome("Alvo CSRF");
        alvo.setEmail("alvo.csrf@inventi.com");
        alvo.setSenha(SenhaUtil.gerarHash("senha-teste"));
        alvo.setPerfil(Perfil.USUARIO);
        alvo.setAtivo(true);
        alvo = usuarioRepository.saveAndFlush(alvo);

        MvcResult login = mvc.perform(post("/login").with(csrf())
                .param("email", "admin@inventi.com").param("senha", "admin123")).andReturn();
        MockHttpSession sessao = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(post("/usuarios/" + alvo.getId() + "/alternar-status").session(sessao))
                .andExpect(redirectedUrl("/login"));

        assertTrue(usuarioRepository.findById(alvo.getId()).orElseThrow().isAtivo());
    }
}
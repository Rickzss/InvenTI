package com.inventi.inventidemo.config;

import java.io.IOException;

import org.springframework.web.servlet.HandlerInterceptor;

import com.inventi.inventidemo.controller.LoginController;
import com.inventi.inventidemo.model.Usuario;
import com.inventi.inventidemo.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Controle de acesso por perfil:
 *  - sem login             -> /login
 *  - Solicitante (USUARIO) -> somente /solicitacao (nunca vê o menu administrativo)
 *  - Administrador         -> todas as telas administrativas (/solicitacao é só do solicitante)
 *
 * A cada requisição o usuário é conferido no banco: se foi inativado ou removido, a sessão
 * é encerrada, e se mudou de perfil, vale o perfil atual e não o do momento do login.
 */
public class AuthInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarioRepository;

    public AuthInterceptor(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {

        String contexto = request.getContextPath();
        String caminho = request.getRequestURI().substring(contexto.length());

        HttpSession sessao = request.getSession(false);
        Object atributo = (sessao == null) ? null : sessao.getAttribute(LoginController.SESSAO);

        if (!(atributo instanceof UsuarioSessao naSessao)) {
            response.sendRedirect(contexto + "/login");
            return false;
        }

        Usuario atual = usuarioRepository.findById(naSessao.getId()).orElse(null);
        if (atual == null || !atual.isAtivo()) {
            sessao.invalidate();
            response.sendRedirect(contexto + "/login");
            return false;
        }

        // Atualiza a sessão com os dados atuais (nome e perfil aparecem no menu)
        UsuarioSessao usuario = new UsuarioSessao(atual);
        sessao.setAttribute(LoginController.SESSAO, usuario);

        boolean rotaSolicitante = caminho.equals("/solicitacao") || caminho.startsWith("/solicitacao/");

        if (!usuario.isAdministrador() && !rotaSolicitante) {
            response.sendRedirect(contexto + "/solicitacao");
            return false;
        }
        if (usuario.isAdministrador() && rotaSolicitante) {
            response.sendRedirect(contexto + "/home");
            return false;
        }
        return true;
    }
}
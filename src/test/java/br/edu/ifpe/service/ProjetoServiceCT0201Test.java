package br.edu.ifpe.service;

import br.edu.ifpe.dominio.model.Projeto;
import br.edu.ifpe.dominio.model.Usuario;
import br.edu.ifpe.dominio.model.repository.ProjetoRepository;
import br.edu.ifpe.dominio.service.ProjetoService;
import br.edu.ifpe.dominio.utils.StatusProjeto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

@DisplayName("CT-02.01 - Usuário não coordenador não pode gerenciar projetos")
class ProjetoServiceCT0201Test {

    private static final Integer PROJETO_ID = 10;

    @Test
    @DisplayName("Usuário não coordenador não pode editar um projeto existente")
    void usuarioNaoCoordenadorNaoPodeGerenciarProjeto() {
        // Arrange
        Usuario usuario = criarUsuarioNaoCoordenador();
        Projeto projetoExistente = criarProjeto("Projeto original", StatusProjeto.EM_CORRECAO);
        Projeto novosDados = criarProjeto("Tentativa de alteração", StatusProjeto.EM_CORRECAO);
        ProjetoService service = new ProjetoService();

        try (MockedStatic<ProjetoRepository> repositorio = mockStatic(ProjetoRepository.class)) {
            repositorio.when(() -> ProjetoRepository.read(PROJETO_ID))
                    .thenReturn(projetoExistente);

            // Act
            SecurityException excecao = assertThrows(
                    SecurityException.class,
                    () -> service.editarProjeto(usuario, PROJETO_ID, novosDados)
            );

            // Assert
            assertTrue(
                    excecao.getMessage().toLowerCase().contains("apenas coordenadores podem gerenciar projetos"),
                    "A mensagem deve informar que somente coordenadores podem gerenciar projetos."
            );
            assertEquals("Projeto original", projetoExistente.getTitulo(),
                    "O projeto deve permanecer inalterado.");
            repositorio.verify(() -> ProjetoRepository.update(PROJETO_ID, novosDados), never());
        }
    }

    private Usuario criarUsuarioNaoCoordenador() {
        Usuario usuario = new Usuario();
        usuario.setNomeCompleto("Discente Teste");
        // O enum fornecido ainda não possui ROLE_DISCENTE. ROLE_AVALIADOR representa
        // aqui um perfil existente que não tem a função de coordenador.
        usuario.getPerfis().add(Usuario.Perfil.ROLE_AVALIADOR);
        return usuario;
    }

    private Projeto criarProjeto(String titulo, StatusProjeto status) {
        Projeto projeto = new Projeto();
        projeto.setId(PROJETO_ID);
        projeto.setTitulo(titulo);
        projeto.setResumo("Projeto utilizado no teste CT-02.01.");
        projeto.setStatus(status);
        return projeto;
    }
}
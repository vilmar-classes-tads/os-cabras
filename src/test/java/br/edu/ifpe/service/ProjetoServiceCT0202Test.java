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

@DisplayName("CT-02.02 - Usuário não coordenador não pode editar rascunhos")
class ProjetoServiceCT0202Test {

    private static final Integer PROJETO_ID = 20;

    @Test
    @DisplayName("Usuário não coordenador não pode editar um projeto em rascunho")
    void usuarioNaoCoordenadorNaoPodeEditarRascunho() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setNomeCompleto("Discente Teste");
        // O enum fornecido ainda não possui ROLE_DISCENTE; usamos um perfil
        // existente que não é coordenador.
        usuario.getPerfis().add(Usuario.Perfil.ROLE_AVALIADOR);

        Projeto rascunho = new Projeto();
        rascunho.setId(PROJETO_ID);
        rascunho.setTitulo("Rascunho original");
        rascunho.setStatus(StatusProjeto.RASCUNHO);

        Projeto novosDados = new Projeto();
        novosDados.setTitulo("Tentativa de edição");
        novosDados.setStatus(StatusProjeto.RASCUNHO);

        ProjetoService service = new ProjetoService();

        try (MockedStatic<ProjetoRepository> repositorio = mockStatic(ProjetoRepository.class)) {
            repositorio.when(() -> ProjetoRepository.read(PROJETO_ID)).thenReturn(rascunho);

            // Act
            SecurityException excecao = assertThrows(
                    SecurityException.class,
                    () -> service.editarProjeto(usuario, PROJETO_ID, novosDados)
            );

            // Assert
            assertTrue(
                    excecao.getMessage().toLowerCase().contains("apenas coordenadores podem editar rascunhos"),
                    "A mensagem deve informar que somente coordenadores podem editar rascunhos."
            );
            assertEquals("Rascunho original", rascunho.getTitulo(),
                    "O rascunho deve permanecer inalterado.");
            assertEquals(StatusProjeto.RASCUNHO, rascunho.getStatus());
            repositorio.verify(() -> ProjetoRepository.update(PROJETO_ID, novosDados), never());
        }
    }
}
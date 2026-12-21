package br.edu.ifpe.service;

import br.edu.ifpe.dominio.model.Projeto;
import br.edu.ifpe.dominio.model.Usuario;
import br.edu.ifpe.dominio.model.repository.ProjetoRepository;
import br.edu.ifpe.dominio.service.ProjetoService;
import br.edu.ifpe.dominio.utils.StatusProjeto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

@DisplayName("CT-02.03 - Coordenador não pode editar projeto fora dos status permitidos")
class ProjetoServiceCT0203Test {

    private static final Integer PROJETO_ID = 30;

    @ParameterizedTest(name = "Edição bloqueada quando o status é {0}")
    @EnumSource(
            value = StatusProjeto.class,
            mode = EnumSource.Mode.EXCLUDE,
            names = {"RASCUNHO", "EM_CORRECAO"}
    )
    @DisplayName("Coordenador não pode editar projeto submetido ou em outro status não editável")
    void coordenadorNaoPodeEditarProjetoForaDosStatusPermitidos(StatusProjeto status) {
        // Arrange
        Usuario coordenador = criarCoordenador();
        Projeto projetoExistente = criarProjeto("Projeto original", status);
        Projeto novosDados = criarProjeto("Tentativa de alteração", status);
        ProjetoService service = new ProjetoService();

        try (MockedStatic<ProjetoRepository> repositorio = mockStatic(ProjetoRepository.class)) {
            repositorio.when(() -> ProjetoRepository.read(PROJETO_ID))
                    .thenReturn(projetoExistente);

            // Act
            IllegalStateException excecao = assertThrows(
                    IllegalStateException.class,
                    () -> service.editarProjeto(coordenador, PROJETO_ID, novosDados)
            );

            // Assert
            String mensagem = excecao.getMessage().toLowerCase();
            assertTrue(
                    mensagem.contains("projetos submetidos não podem ser editados")
                            || mensagem.contains("não é possível editar um projeto neste status"),
                    "A exceção deve explicar que o status atual não permite a edição."
            );
            assertEquals("Projeto original", projetoExistente.getTitulo(),
                    "O projeto deve permanecer inalterado.");
            repositorio.verify(() -> ProjetoRepository.update(PROJETO_ID, novosDados), never());
        }
    }

    @Test
    @DisplayName("Coordenador pode editar projeto em status Em Correção")
    void coordenadorPodeEditarProjetoEmCorrecao() {
        // Arrange
        Usuario coordenador = criarCoordenador();
        Projeto projetoExistente = criarProjeto("Projeto em correção", StatusProjeto.EM_CORRECAO);
        Projeto novosDados = criarProjeto("Projeto corrigido", StatusProjeto.EM_CORRECAO);
        ProjetoService service = new ProjetoService();

        try (MockedStatic<ProjetoRepository> repositorio = mockStatic(ProjetoRepository.class)) {
            repositorio.when(() -> ProjetoRepository.read(PROJETO_ID)).thenReturn(projetoExistente);
            repositorio.when(() -> ProjetoRepository.update(PROJETO_ID, novosDados)).thenReturn(true);

            // Act + Assert
            assertDoesNotThrow(() -> service.editarProjeto(coordenador, PROJETO_ID, novosDados));
            repositorio.verify(() -> ProjetoRepository.update(PROJETO_ID, novosDados));
        }
    }

    private Usuario criarCoordenador() {
        Usuario usuario = new Usuario();
        usuario.setNomeCompleto("Coordenador Teste");
        usuario.getPerfis().add(Usuario.Perfil.ROLE_COORDENADOR);
        return usuario;
    }

    private Projeto criarProjeto(String titulo, StatusProjeto status) {
        Projeto projeto = new Projeto();
        projeto.setId(PROJETO_ID);
        projeto.setTitulo(titulo);
        projeto.setResumo("Projeto utilizado no teste CT-02.03.");
        projeto.setStatus(status);
        return projeto;
    }
}

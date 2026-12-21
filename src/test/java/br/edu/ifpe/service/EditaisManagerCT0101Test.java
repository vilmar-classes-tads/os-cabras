package br.edu.ifpe.service;

// package br.edu.ifpe.dominio.service;

import br.edu.ifpe.dominio.model.Edital;
import br.edu.ifpe.dominio.model.Usuario;
import br.edu.ifpe.dominio.repository.EditalRepository;
import br.edu.ifpe.dominio.service.EditaisManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CT-01.01 - Somente Adms podem gerenciar editais")
class EditaisManagerCT0101Test {

    @Mock
    private EditalRepository repository;

    @InjectMocks
    private EditaisManager manager;

    private Usuario admin;
    private Usuario usuarioPadrao;
    private Edital editalExistente;

    @BeforeEach
    void setUp() {
        admin = new Usuario();
        admin.setNomeCompleto("Admin");
        admin.getPerfis().add(Usuario.Perfil.ROLE_ADMIN); // adicionar no enum

        usuarioPadrao = new Usuario();
        usuarioPadrao.setNomeCompleto("Padrao");
        usuarioPadrao.getPerfis().add(Usuario.Perfil.ROLE_AVALIADOR);

        editalExistente = new Edital();
        editalExistente.setTitulo("Edital de Teste");
        editalExistente.setNumero(1);
        editalExistente.setAno(2024); // typo atual: setAn
        editalExistente.setDataInicioSubmissao(LocalDate.now());
        editalExistente.setDataFimSubmissao(LocalDate.now().plusDays(10));
        editalExistente.setDataInicioAvaliacao(LocalDate.now().plusDays(11));
        editalExistente.setDataFimAvaliacao(LocalDate.now().plusDays(20));
    }

    @Test
    @DisplayName("Passo 1 - Administrador pode visualizar um edital")
    void adminPodeVisualizarEdital() {
        when(repository.findByNumeroAndAno(1, 2024))
                .thenReturn(Optional.of(editalExistente));

        Optional<Edital> resultado = manager.buscar(1, 2024);

        assertTrue(resultado.isPresent());
        assertEquals("Edital de Teste", resultado.get().getTitulo());
    }

    @Test
    @DisplayName("Passo 2 - Usuário Padrão também pode visualizar um edital")
    void usuarioPadraoPodeVisualizarEdital() {
        when(repository.findByNumeroAndAno(1, 2024))
                .thenReturn(Optional.of(editalExistente));

        Optional<Edital> resultado = manager.buscar(1, 2024);

        assertTrue(resultado.isPresent());
        assertEquals("Edital de Teste", resultado.get().getTitulo());
    }

    @Test
    @DisplayName("Passo 3 - Administrador pode criar um edital")
    void adminPodeCriarEdital() {
        Edital novo = criarEditalValido(2, 2024);
        when(repository.save(novo)).thenReturn(novo);

        Edital criado = manager.cadastrar(admin, novo);

        assertNotNull(criado);
        verify(repository, times(1)).save(novo);
    }

    @Test
    @DisplayName("Passo 4 - Administrador pode editar um edital")
    void adminPodeEditarEdital() {
        Edital editado = criarEditalValido(1, 2024);
        editado.setTitulo("Edital Editado");
        when(repository.save(editado)).thenReturn(editado);

        Edital resultado = manager.editar(admin, editado);

        assertNotNull(resultado);
        assertEquals("Edital Editado", resultado.getTitulo());
        verify(repository).save(editado);
    }

    @Test
    @DisplayName("Passo 5 - Administrador pode excluir um edital")
    void adminPodeExcluirEdital() {
        when(repository.deleteByNumeroAndAno(1, 2024)).thenReturn(true);

        boolean removido = manager.remover(admin, 1, 2024);

        assertTrue(removido);
        verify(repository).deleteByNumeroAndAno(1, 2024);
    }

    @Test
    @DisplayName("Passo 6 - Usuário Padrão NÃO pode criar edital")
    void usuarioPadraoNaoPodeCriarEdital() {
        Edital novo = criarEditalValido(2, 2024);

        SecurityException ex = assertThrows(SecurityException.class,
                () -> manager.cadastrar(usuarioPadrao, novo));

        assertTrue(ex.getMessage().toLowerCase().contains("permissão"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Passo 7 - Usuário Padrão NÃO pode editar edital")
    void usuarioPadraoNaoPodeEditarEdital() {
        Edital editado = criarEditalValido(1, 2024);

        SecurityException ex = assertThrows(SecurityException.class,
                () -> manager.editar(usuarioPadrao, editado));

        assertTrue(ex.getMessage().toLowerCase().contains("permissão"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Passo 8 - Usuário Padrão NÃO pode excluir edital")
    void usuarioPadraoNaoPodeExcluirEdital() {
        SecurityException ex = assertThrows(SecurityException.class,
                () -> manager.remover(usuarioPadrao, 1, 2024));

        assertTrue(ex.getMessage().toLowerCase().contains("permissão"));
        verify(repository, never()).deleteByNumeroAndAno(anyInt(), anyInt());
    }

    private Edital criarEditalValido(int numero, int ano) {
        Edital e = new Edital();
        e.setTitulo("Edital " + numero);
        e.setNumero(numero);
        e.setAno(ano); // typo atual
        e.setDataInicioSubmissao(LocalDate.now());
        e.setDataFimSubmissao(LocalDate.now().plusDays(5));
        e.setDataInicioAvaliacao(LocalDate.now().plusDays(6));
        e.setDataFimAvaliacao(LocalDate.now().plusDays(10));
        return e;
    }
}
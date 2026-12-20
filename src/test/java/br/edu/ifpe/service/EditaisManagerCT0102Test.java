package br.edu.ifpe.service;

import br.edu.ifpe.dominio.model.Edital;
import br.edu.ifpe.dominio.model.Usuario;
import br.edu.ifpe.dominio.repository.EditalRepository;
import br.edu.ifpe.dominio.service.EditaisManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CT-01.02 - Receber campos e criar o edital")
class EditaisManagerCT0102Test {

    @Mock
    private EditalRepository repository;

    @InjectMocks
    private EditaisManager manager;

    private Usuario admin;
    private Edital editalValido;

    @BeforeEach
    void setUp() {
        // Precondição: usuário com perfil Administrador
        admin = new Usuario();
        admin.setNomeCompleto("Administrador");
        admin.getPerfis().add(Usuario.Perfil.ROLE_ADMIN);

        // Dados do CT-01.02 convertidos para o modelo Edital
        editalValido = new Edital();
        editalValido.setTitulo("EditalX");
        editalValido.setNumero(1234);
        editalValido.setAno(2026); // se ainda estiver com typo no código: setAn(2026)
        editalValido.setDataInicioSubmissao(LocalDate.of(2026, 3, 1));
        editalValido.setDataFimSubmissao(LocalDate.of(2026, 3, 31));
        editalValido.setDataInicioAvaliacao(LocalDate.of(2026, 4, 1));
        editalValido.setDataFimAvaliacao(LocalDate.of(2026, 4, 30));
    }

    @Test
    @DisplayName("Passo 1 e 2 - Admin preenche dados válidos e cria o edital com sucesso")
    void adminCriaEditalComDadosValidos() {
        // Arrange
        when(repository.save(editalValido)).thenReturn(editalValido);

        // Act
        Edital criado = manager.cadastrar(admin, editalValido);
        // Se ainda não tiver a sobrecarga com Usuario:
        // Edital criado = manager.cadastrar(editalValido);

        // Assert
        assertNotNull(criado, "O edital criado não deve ser nulo");
        assertEquals("EditalX", criado.getTitulo());
        assertEquals(1234, criado.getNumero());
        assertEquals(2026, criado.getAno());
        assertEquals(LocalDate.of(2026, 3, 1), criado.getDataInicioSubmissao());
        assertEquals(LocalDate.of(2026, 3, 31), criado.getDataFimSubmissao());
        assertEquals(LocalDate.of(2026, 4, 1), criado.getDataInicioAvaliacao());
        assertEquals(LocalDate.of(2026, 4, 30), criado.getDataFimAvaliacao());

        verify(repository, times(1)).save(editalValido);
    }

    @Test
    @DisplayName("Passo 2 - Deve salvar o edital exatamente com os dados preenchidos (ArgumentCaptor)")
    void devePersistirEditalComCamposPreenchidos() {
        // Arrange
        when(repository.save(any(Edital.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        manager.cadastrar(admin, editalValido); // ou manager.cadastrar(editalValido);

        // Assert - captura o objeto passado ao repositório
        ArgumentCaptor<Edital> captor = ArgumentCaptor.forClass(Edital.class);
        verify(repository).save(captor.capture());

        Edital salvo = captor.getValue();
        assertEquals("EditalX", salvo.getTitulo());
        assertEquals(1234, salvo.getNumero());
        assertEquals(2026, salvo.getAno());
    }

    @Test
    @DisplayName("Validação - Não deve cadastrar edital com intervalo de submissão inválido")
    void naoDeveCadastrarComIntervaloSubmissaoInvalido() {
        // Arrange: início depois do fim
        editalValido.setDataInicioSubmissao(LocalDate.of(2026, 3, 31));
        editalValido.setDataFimSubmissao(LocalDate.of(2026, 3, 1));

        // Act + Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.cadastrar(admin, editalValido)); // ou manager.cadastrar(editalValido)

        assertTrue(ex.getMessage().contains("submissão"));

        // O repositório não pode ser chamado quando a validação falha
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Validação - Não deve cadastrar edital com intervalo de avaliação inválido")
    void naoDeveCadastrarComIntervaloAvaliacaoInvalido() {
        editalValido.setDataInicioAvaliacao(LocalDate.of(2026, 4, 30));
        editalValido.setDataFimAvaliacao(LocalDate.of(2026, 4, 1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.cadastrar(admin, editalValido));

        assertTrue(ex.getMessage().contains("avaliação"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Validação - Não deve cadastrar edital nulo")
    void naoDeveCadastrarEditalNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.cadastrar(admin, null)); // ou manager.cadastrar(null)

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Validação - Datas nulas devem ser rejeitadas")
    void naoDeveCadastrarComDatasNulas() {
        editalValido.setDataInicioSubmissao(null);

        assertThrows(IllegalArgumentException.class,
                () -> manager.cadastrar(admin, editalValido));

        verify(repository, never()).save(any());
    }
}
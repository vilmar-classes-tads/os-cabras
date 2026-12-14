package br.edu.ifpe;


import br.edu.ifpe.dominio.model.Usuario;
import br.edu.ifpe.dominio.model.repository.UsuarioRepository; // ajuste se o Repository estiver em outro subpacote
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {


    @Mock
    private UsuarioRepository usuarioRepository;


    @InjectMocks
    private UsuarioService usuarioService;


    @Test
    @DisplayName("CT-00.01: deve cadastrar usuário com todos os campos preenchidos")
    void deveCadastrarUsuarioComTodosOsCampos() {
        // ===== ARRANGE =====
        Usuario usuario = Usuario.builder()
                .nome("Discente")
                .cpf("849.234.780-55")
                .email("discente@gmail.com")
                .senha("123456")
                .campus("Recife")
                .areaFormacao("ADS")
                .titulacao("Tecnólogo")
                .nomeSocial("Deescente")
                .sexo("Masculino")
                .linkLattes("https://lattesoalgo.com")
                .telefone("1121342637")
                .build();


        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));


        // ===== ACT =====
        Usuario resultado = usuarioService.cadastrar(usuario);


        // ===== ASSERT =====
        assertNotNull(resultado);
        assertEquals("Discente", resultado.getNome());
        assertEquals("849.234.780-55", resultado.getCpf());
        assertEquals("discente@gmail.com", resultado.getEmail());
        assertEquals("Recife", resultado.getCampus());
        assertEquals("ADS", resultado.getAreaFormacao());
        assertEquals("Tecnólogo", resultado.getTitulacao());
        assertEquals("Deescente", resultado.getNomeSocial());
        assertEquals("Masculino", resultado.getSexo());
        assertEquals("https://lattesoalgo.com", resultado.getLinkLattes());
        assertEquals("1121342637", resultado.getTelefone());
        verify(usuarioRepository, times(1)).save(usuario);
    }
}
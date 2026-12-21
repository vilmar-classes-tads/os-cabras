package br.edu.ifpe.dominio.service;

import br.edu.ifpe.dominio.model.Edital;
import br.edu.ifpe.dominio.repository.EditalRepository;
import br.edu.ifpe.dominio.utils.ValidadorEdital;
import br.edu.ifpe.dominio.model.Usuario;
import java.util.List;
import java.util.Optional;


public class EditaisManager
{

    private final EditalRepository repository;

    public EditaisManager()
    {
        this(new EditalRepository());
    }

    public EditaisManager(EditalRepository repository)
    {
        if (repository == null) {
            throw new IllegalArgumentException("Repositório não pode ser nulo.");
        }
        this.repository = repository;
    }

    public Edital cadastrar(Edital edital)
    {
        if (edital == null) {
            throw new IllegalArgumentException("Edital não pode ser nulo.");
        }

        validarIntervalo(
                "submissão",
                edital.getDataInicioSubmissao(),
                edital.getDataFimSubmissao()
        );
        validarIntervalo(
                "avaliação",
                edital.getDataInicioAvaliacao(),
                edital.getDataFimAvaliacao()
        );

        return repository.save(edital);
    }

    public List<Edital> listar()
    {
        return repository.findAll();
    }


    public Optional<Edital> buscar(int numero, int ano)
    {
        return repository.findByNumeroAndAno(numero, ano);
    }

    public boolean remover(int numero, int ano)
    {
        return repository.deleteByNumeroAndAno(numero, ano);
    }

    public int total()
    {
        return repository.count();
    }

    public void limpar()
    {
        repository.clear();
    }


    private void validarIntervalo(String nomeIntervalo, java.time.LocalDate inicio, java.time.LocalDate fim)
    {
        if (!ValidadorEdital.validadorIntervaloDatas(inicio, fim))
        {
            throw new IllegalArgumentException(
                    "Intervalo de datas de " + nomeIntervalo + " inválido. " +
                    "A data de início deve ser anterior ou igual à data de fim, e ambas não podem ser nulas."
            );
        }
    }
    
    
    
    //novas adições necessárias aos testes, não tínhamos antes
    // A issue fala especificadamente de um papel de ADM
    private void verificarPermissao(Usuario usuario) {
        if (usuario == null || !usuario.getPerfis().contains(Usuario.Perfil.ROLE_ADMIN)) {
            throw new SecurityException("Você não tem permissão para gerenciar editais.");
        }
    }

    public Edital cadastrar(Usuario usuario, Edital edital) {
        verificarPermissao(usuario);
        return cadastrar(edital); // reutiliza a lógica existente
    }

    public Edital editar(Usuario usuario, Edital edital) {
        verificarPermissao(usuario);
        if (edital == null) {
            throw new IllegalArgumentException("Edital não pode ser nulo.");
        }
        // Exemplo simples: sobrescreve via save
        return repository.save(edital);
    }

    public boolean remover(Usuario usuario, int numero, int ano) {
        verificarPermissao(usuario);
        return repository.deleteByNumeroAndAno(numero, ano);
    }
}


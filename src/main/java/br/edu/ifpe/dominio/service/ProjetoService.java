
package br.edu.ifpe.dominio.service;

import br.edu.ifpe.dominio.model.Projeto;
import br.edu.ifpe.dominio.model.Usuario;
import br.edu.ifpe.dominio.model.repository.ProjetoRepository;
import br.edu.ifpe.dominio.utils.StatusProjeto;
import br.edu.ifpe.dominio.utils.ValidadorProjeto;

public class ProjetoService {

    // Método original: mantém a implementação existente.
    public void editarProjeto(Integer id, Projeto novosDados) {

        Projeto projetoEncontrado = ProjetoRepository.read(id);

        // 1. Verifica se o projeto existe
        if (projetoEncontrado == null) {
            throw new IllegalArgumentException("Projeto não encontrado.");
        }

        // 2. Verifica se o status permite edição
        if (!ValidadorProjeto.podeEditar(projetoEncontrado.getStatus())) {
            throw new IllegalStateException(
                "Não é possível editar um projeto neste status."
            );
        }

        // 3. Atualiza os dados do projeto
        boolean atualizado = ProjetoRepository.update(id, novosDados);

        if (!atualizado) {
            throw new IllegalStateException(
                "Não foi possível atualizar o projeto."
            );
        }
    }

    // Nova sobrecarga: verifica as permissões antes de editar.
    public void editarProjeto(Usuario usuario, Integer id, Projeto novosDados) {

        Projeto projetoEncontrado = ProjetoRepository.read(id);

        // 1. Verifica se o projeto existe
        if (projetoEncontrado == null) {
            throw new IllegalArgumentException("Projeto não encontrado.");
        }

        // 2. Verifica se o usuário possui permissão de coordenador
        boolean coordenador = usuario != null
                && usuario.getPerfis() != null
                && usuario.getPerfis().contains(Usuario.Perfil.ROLE_COORDENADOR);

        if (!coordenador) {

            // Mensagem específica para tentativa de edição de rascunho
            if (projetoEncontrado.getStatus() == StatusProjeto.RASCUNHO) {
                throw new SecurityException(
                    "Apenas coordenadores podem editar rascunhos."
                );
            }

            throw new SecurityException(
                "Apenas coordenadores podem gerenciar projetos."
            );
        }

        // 3. Reutiliza a implementação original
        editarProjeto(id, novosDados);
    }
}
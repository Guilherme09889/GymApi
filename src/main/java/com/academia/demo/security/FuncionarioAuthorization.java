package com.academia.demo.security;

import com.academia.demo.data.Role;
import com.academia.demo.repository.FuncionárioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

// Usado via SpEL nos @PreAuthorize de FuncionarioService (@funcionarioAuthorization.podeAlterar(...)).
// Existe porque a regra "admin não pode mexer em outro admin" depende do dado que
// está no banco (a role do alvo), então não dá pra escrever só com hasRole(...).
@Component("funcionarioAuthorization")
public class FuncionarioAuthorization {

    private final FuncionárioRepository funcionarioRepository;

    public FuncionarioAuthorization(FuncionárioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    public boolean podeAlterar(Integer idAlvo, Authentication authentication) {
        // authentication.getName() é o subject do JWT, isto é, o id de quem está logado
        if (idAlvo.toString().equals(authentication.getName())) {
            return true;
        }

        return funcionarioRepository.findById(idAlvo)
                .map(alvo -> alvo.getRole() != Role.ADMIN)
                .orElse(true); // id inexistente: deixa o service tratar o "não encontrado"
    }

    // Mesma regra do podeAlterar, mais uma trava extra: o último admin do sistema
    // não pode se autoexcluir (senão o sistema fica sem nenhum admin). Quem chega
    // até aqui já passou pelo .hasRole("ADMIN") da rota, então autoexclusão sempre
    // é um admin se excluindo - não precisa checar a role de novo.
    public boolean podeExcluir(Integer idAlvo, Authentication authentication) {
        if (!podeAlterar(idAlvo, authentication)) {
            return false;
        }

        boolean autoExclusao = idAlvo.toString().equals(authentication.getName());
        if (!autoExclusao) {
            return true;
        }

        long totalAdmins = funcionarioRepository.countByRole(Role.ADMIN);
        return totalAdmins > 1;
    }

}


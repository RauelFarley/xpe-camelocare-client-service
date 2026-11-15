package br.com.rfsoft.camelocare.client.repository;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CyclistRepository extends JpaRepository<Cyclist, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByEmail(String email);

    Optional<Cyclist> findByCpf(String cpf);
}

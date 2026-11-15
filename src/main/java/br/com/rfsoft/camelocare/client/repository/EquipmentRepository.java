package br.com.rfsoft.camelocare.client.repository;

import br.com.rfsoft.camelocare.client.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findByCyclistId(Long cyclistId);

    boolean existsByCyclistId(Long cyclistId);
}

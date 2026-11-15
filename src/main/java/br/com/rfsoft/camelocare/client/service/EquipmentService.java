package br.com.rfsoft.camelocare.client.service;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import br.com.rfsoft.camelocare.client.entity.Equipment;
import br.com.rfsoft.camelocare.client.enums.EquipmentType;
import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;
import br.com.rfsoft.camelocare.client.exception.ResourceNotFoundException;
import br.com.rfsoft.camelocare.client.repository.CyclistRepository;
import br.com.rfsoft.camelocare.client.repository.EquipmentRepository;
import br.com.rfsoft.camelocare.client.service.command.EquipmentCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipmentService {

    private final EquipmentRepository equipment;
    private final CyclistRepository cyclists;

    public EquipmentService(EquipmentRepository equipment, CyclistRepository cyclists) {
        this.equipment = equipment;
        this.cyclists = cyclists;
    }

    @Transactional
    public Equipment create(Long cyclistId, EquipmentCommand command) {
        Cyclist cyclist = cyclists.findById(cyclistId)
                .orElseThrow(() -> new ResourceNotFoundException("Ciclista não encontrado."));
        EquipmentCommand data = normalize(command);
        return equipment.save(new Equipment(cyclist, data.name(), data.type(), data.brand(), data.model()));
    }

    public Equipment findById(Long id) {
        return equipment.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado."));
    }

    public List<Equipment> findByCyclistId(Long cyclistId) {
        if (!cyclists.existsById(cyclistId)) {
            throw new ResourceNotFoundException("Ciclista não encontrado.");
        }
        return equipment.findByCyclistId(cyclistId);
    }

    @Transactional
    public Equipment update(Long id, EquipmentCommand command) {
        Equipment item = findById(id);
        EquipmentCommand data = normalize(command);

        item.setName(data.name());
        item.setType(data.type());
        item.setBrand(data.brand());
        item.setModel(data.model());
        return item;
    }

    private EquipmentCommand normalize(EquipmentCommand command) {
        if (command == null || command.name() == null || command.name().isBlank()) {
            throw new BusinessValidationException("Nome do equipamento é obrigatório.");
        }
        EquipmentType type = command.type();
        if (type == null) {
            throw new BusinessValidationException("Tipo do equipamento é obrigatório.");
        }
        if (type != EquipmentType.BICYCLE && type != EquipmentType.ELECTRIC_BICYCLE) {
            throw new BusinessValidationException("Tipo de equipamento não permitido.");
        }
        return new EquipmentCommand(command.name().strip(), type,
                command.brand() == null ? null : command.brand().strip(),
                command.model() == null ? null : command.model().strip());
    }
}

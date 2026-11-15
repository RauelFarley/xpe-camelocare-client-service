package br.com.rfsoft.camelocare.client.service;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import br.com.rfsoft.camelocare.client.entity.Equipment;
import br.com.rfsoft.camelocare.client.enums.EquipmentType;
import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;
import br.com.rfsoft.camelocare.client.exception.ResourceNotFoundException;
import br.com.rfsoft.camelocare.client.repository.CyclistRepository;
import br.com.rfsoft.camelocare.client.repository.EquipmentRepository;
import br.com.rfsoft.camelocare.client.service.command.EquipmentCommand;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    private static final EquipmentCommand VALID =
            new EquipmentCommand("Bicicleta", EquipmentType.BICYCLE, null, null);

    private final Cyclist owner = new Cyclist("Ciclista", "52998224725", "cyclist@example.test", null);

    @Mock
    private CyclistRepository cyclists;

    @Mock
    private EquipmentRepository equipment;

    @InjectMocks
    private EquipmentService service;

    @ParameterizedTest
    @EnumSource(names = {"BICYCLE", "ELECTRIC_BICYCLE"})
    void createsAllowedEquipmentAndNormalizesFields(EquipmentType type) {
        when(cyclists.findById(1L)).thenReturn(Optional.of(owner));
        when(equipment.save(any(Equipment.class))).thenAnswer(call -> call.getArgument(0));

        Equipment saved = service.create(1L, new EquipmentCommand(" Bicicleta ", type, " Marca ", " Modelo "));
        assertThat(saved.getName()).isEqualTo("Bicicleta");
        assertThat(saved.getType()).isEqualTo(type);
        assertThat(saved.getBrand()).isEqualTo("Marca");
        assertThat(saved.getModel()).isEqualTo("Modelo");
        assertThat(saved.getCyclist()).isSameAs(owner);
        assertThat(owner.getEquipment()).containsExactly(saved);
    }

    @Test
    void rejectsCreationForMissingCyclist() {
        assertThatThrownBy(() -> service.create(1L, VALID)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(equipment);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejectsMissingName(String name) {
        when(cyclists.findById(1L)).thenReturn(Optional.of(owner));

        assertThatThrownBy(() -> service.create(1L, new EquipmentCommand(name, EquipmentType.BICYCLE, null, null)))
                .isInstanceOf(BusinessValidationException.class);
        verifyNoInteractions(equipment);
    }

    @Test
    void rejectsMissingType() {
        when(cyclists.findById(1L)).thenReturn(Optional.of(owner));

        assertThatThrownBy(() -> service.create(1L, new EquipmentCommand("Bicicleta", null, null, null)))
                .isInstanceOf(BusinessValidationException.class);
        verifyNoInteractions(equipment);
    }

    @ParameterizedTest
    @EnumSource(names = {"SCOOTER", "OTHER"})
    void rejectsUnsupportedTypesOnCreate(EquipmentType type) {
        when(cyclists.findById(1L)).thenReturn(Optional.of(owner));

        assertThatThrownBy(() -> service.create(1L, new EquipmentCommand("Equipamento", type, null, null)))
                .isInstanceOf(BusinessValidationException.class);
        verifyNoInteractions(equipment);
    }

    @Test
    void findsById() {
        Equipment item = existingEquipment();
        assertThat(service.findById(2L)).isSameAs(item);
    }

    @Test
    void rejectsMissingEquipment() {
        assertThatThrownBy(() -> service.findById(2L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listsEquipmentForCyclist() {
        Equipment item = new Equipment(owner, "Bicicleta", EquipmentType.BICYCLE, null, null);
        when(cyclists.existsById(1L)).thenReturn(true);
        when(equipment.findByCyclistId(1L)).thenReturn(List.of(item));

        assertThat(service.findByCyclistId(1L)).containsExactly(item);
    }

    @Test
    void rejectsListingForMissingCyclist() {
        assertThatThrownBy(() -> service.findByCyclistId(1L)).isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(equipment);
    }

    @Test
    void returnsEmptyListForExistingCyclistWithoutEquipment() {
        when(cyclists.existsById(1L)).thenReturn(true);
        when(equipment.findByCyclistId(1L)).thenReturn(List.of());

        assertThat(service.findByCyclistId(1L)).isEmpty();
    }

    @Test
    void updatesEquipmentAndPreservesOwner() {
        Equipment item = existingEquipment();
        Equipment updated = service.update(2L,
                new EquipmentCommand(" Elétrica ", EquipmentType.ELECTRIC_BICYCLE, " Marca ", " Modelo "));

        assertThat(updated).isSameAs(item);
        assertThat(updated.getName()).isEqualTo("Elétrica");
        assertThat(updated.getType()).isEqualTo(EquipmentType.ELECTRIC_BICYCLE);
        assertThat(updated.getBrand()).isEqualTo("Marca");
        assertThat(updated.getModel()).isEqualTo("Modelo");
        assertThat(updated.getCyclist()).isSameAs(owner);
        assertThat(owner.getEquipment()).containsExactly(item);
    }

    @Test
    void rejectsUnsupportedTypeOnUpdateWithoutChangingEntity() {
        Equipment item = existingEquipment();
        assertThatThrownBy(() -> service.update(2L, new EquipmentCommand("Novo", EquipmentType.OTHER, null, null)))
                .isInstanceOf(BusinessValidationException.class);
        assertThat(item.getType()).isEqualTo(EquipmentType.BICYCLE);
        assertThat(item.getName()).isEqualTo("Bicicleta");
    }

    private Equipment existingEquipment() {
        Equipment item = new Equipment(owner, "Bicicleta", EquipmentType.BICYCLE, null, null);
        when(equipment.findById(2L)).thenReturn(Optional.of(item));
        return item;
    }
}

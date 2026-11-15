package br.com.rfsoft.camelocare.client.service;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;
import br.com.rfsoft.camelocare.client.exception.DuplicateResourceException;
import br.com.rfsoft.camelocare.client.exception.ResourceNotFoundException;
import br.com.rfsoft.camelocare.client.repository.CyclistRepository;
import br.com.rfsoft.camelocare.client.service.command.CyclistCommand;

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
class CyclistServiceTest {

    private static final String CPF = "52998224725";
    private static final String EMAIL = "cyclist@example.test";
    private static final CyclistCommand VALID = new CyclistCommand("Ciclista", CPF, EMAIL, null);

    @Mock
    private CyclistRepository cyclists;

    @InjectMocks
    private CyclistService service;

    @Test
    void createsAndNormalizesCyclist() {
        when(cyclists.save(any(Cyclist.class))).thenAnswer(call -> call.getArgument(0));
        Cyclist saved = service.create(new CyclistCommand(
                " Ciclista ", " 529.982.247-25 ", " CYCLIST@EXAMPLE.TEST ", " 1234 "));

        assertThat(saved.getName()).isEqualTo("Ciclista");
        assertThat(saved.getCpf()).isEqualTo(CPF);
        assertThat(saved.getEmail()).isEqualTo(EMAIL);
        assertThat(saved.getPhone()).isEqualTo("1234");
        verify(cyclists).existsByCpf(CPF);
        verify(cyclists).existsByEmail(EMAIL);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejectsMissingName(String name) {
        assertThatThrownBy(() -> service.create(new CyclistCommand(name, CPF, EMAIL, null)))
                .isInstanceOf(BusinessValidationException.class);
        verifyNoInteractions(cyclists);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "52998224724", "11111111111", "a52998224725"})
    void rejectsInvalidCpf(String cpf) {
        assertThatThrownBy(() -> service.create(new CyclistCommand("Ciclista", cpf, EMAIL, null)))
                .isInstanceOf(BusinessValidationException.class);
        verifyNoInteractions(cyclists);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"sem-arroba", "cyclist@example", "cyclist @example.test"})
    void rejectsInvalidEmail(String email) {
        assertThatThrownBy(() -> service.create(new CyclistCommand("Ciclista", CPF, email, null)))
                .isInstanceOf(BusinessValidationException.class);
        verifyNoInteractions(cyclists);
    }

    @Test
    void rejectsDuplicateCpfOnCreate() {
        when(cyclists.existsByCpf(CPF)).thenReturn(true);
        assertThatThrownBy(() -> service.create(VALID)).isInstanceOf(DuplicateResourceException.class);
        verify(cyclists, never()).save(any());
    }

    @Test
    void rejectsDuplicateEmailOnCreate() {
        when(cyclists.existsByEmail(EMAIL)).thenReturn(true);
        assertThatThrownBy(() -> service.create(VALID)).isInstanceOf(DuplicateResourceException.class);
        verify(cyclists, never()).save(any());
    }

    @Test
    void findsById() {
        Cyclist cyclist = existingCyclist();
        assertThat(service.findById(1L)).isSameAs(cyclist);
    }

    @Test
    void rejectsMissingId() {
        assertThatThrownBy(() -> service.findById(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listsCyclists() {
        Cyclist cyclist = new Cyclist("Ciclista", CPF, EMAIL, null);
        when(cyclists.findAll()).thenReturn(List.of(cyclist));
        assertThat(service.findAll()).containsExactly(cyclist);
    }

    @Test
    void updatesChangedFields() {
        Cyclist cyclist = existingCyclist();
        Cyclist updated = service.update(1L, new CyclistCommand(
                " Novo nome ", "168.995.350-09", " NEW@EXAMPLE.TEST ", " 9876 "));

        assertThat(updated).isSameAs(cyclist);
        assertThat(updated.getName()).isEqualTo("Novo nome");
        assertThat(updated.getCpf()).isEqualTo("16899535009");
        assertThat(updated.getEmail()).isEqualTo("new@example.test");
        assertThat(updated.getPhone()).isEqualTo("9876");
        verify(cyclists).existsByCpf("16899535009");
        verify(cyclists).existsByEmail("new@example.test");
    }

    @Test
    void keepsOwnCpfAndEmailWithoutDuplicateChecks() {
        Cyclist cyclist = existingCyclist();
        assertThat(service.update(1L, VALID)).isSameAs(cyclist);
        verify(cyclists, never()).existsByCpf(any());
        verify(cyclists, never()).existsByEmail(any());
    }

    @Test
    void rejectsAnotherCyclistsCpfWithoutChangingEntity() {
        Cyclist cyclist = existingCyclist();
        when(cyclists.existsByCpf("16899535009")).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L,
                new CyclistCommand("Novo", "16899535009", EMAIL, null)))
                .isInstanceOf(DuplicateResourceException.class);
        assertThat(cyclist.getName()).isEqualTo("Ciclista");
        assertThat(cyclist.getCpf()).isEqualTo(CPF);
    }

    @Test
    void rejectsAnotherCyclistsEmailWithoutChangingEntity() {
        Cyclist cyclist = existingCyclist();
        when(cyclists.existsByEmail("other@example.test")).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L,
                new CyclistCommand("Novo", CPF, "other@example.test", null)))
                .isInstanceOf(DuplicateResourceException.class);
        assertThat(cyclist.getName()).isEqualTo("Ciclista");
        assertThat(cyclist.getEmail()).isEqualTo(EMAIL);
    }

    private Cyclist existingCyclist() {
        Cyclist cyclist = new Cyclist("Ciclista", CPF, EMAIL, null);
        when(cyclists.findById(1L)).thenReturn(Optional.of(cyclist));
        return cyclist;
    }
}

package br.com.rfsoft.camelocare.client.service;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;
import br.com.rfsoft.camelocare.client.exception.DuplicateResourceException;
import br.com.rfsoft.camelocare.client.exception.ResourceNotFoundException;
import br.com.rfsoft.camelocare.client.repository.CyclistRepository;
import br.com.rfsoft.camelocare.client.service.command.CyclistCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class CyclistService {

    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");

    private final CyclistRepository cyclists;

    public CyclistService(CyclistRepository cyclists) {
        this.cyclists = cyclists;
    }

    @Transactional
    public Cyclist create(CyclistCommand command) {
        CyclistCommand data = normalize(command);
        checkUniqueness(data, null, null);
        return cyclists.save(new Cyclist(data.name(), data.cpf(), data.email(), data.phone()));
    }

    public Cyclist findById(Long id) {
        return cyclists.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciclista não encontrado."));
    }

    public List<Cyclist> findAll() {
        return cyclists.findAll();
    }

    @Transactional
    public Cyclist update(Long id, CyclistCommand command) {
        Cyclist cyclist = findById(id);
        CyclistCommand data = normalize(command);
        checkUniqueness(data, cyclist.getCpf(), cyclist.getEmail());

        cyclist.setName(data.name());
        cyclist.setCpf(data.cpf());
        cyclist.setEmail(data.email());
        cyclist.setPhone(data.phone());
        return cyclist;
    }

    private CyclistCommand normalize(CyclistCommand command) {
        if (command == null || command.name() == null || command.name().isBlank()) {
            throw new BusinessValidationException("Nome do ciclista é obrigatório.");
        }
        String cpf = CpfValidator.normalize(command.cpf());
        String email = command.email() == null ? "" : command.email().strip().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new BusinessValidationException("E-mail inválido.");
        }
        String phone = command.phone() == null ? null : command.phone().strip();
        return new CyclistCommand(command.name().strip(), cpf, email, phone);
    }

    private void checkUniqueness(CyclistCommand data, String currentCpf, String currentEmail) {
        if (!data.cpf().equals(currentCpf) && cyclists.existsByCpf(data.cpf())) {
            throw new DuplicateResourceException("CPF já cadastrado.");
        }
        if (!data.email().equals(currentEmail) && cyclists.existsByEmail(data.email())) {
            throw new DuplicateResourceException("E-mail já cadastrado.");
        }
    }
}

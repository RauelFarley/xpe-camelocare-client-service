package br.com.rfsoft.camelocare.client.repository;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CyclistRepositoryTest {

    @Autowired
    private CyclistRepository cyclists;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savesCyclistAndFindsItById() {
        Cyclist saved = saveCyclist();
        entityManager.clear();

        assertThat(saved.getId()).isNotNull();
        Cyclist found = cyclists.findById(saved.getId()).orElseThrow();
        assertThat(found.getName()).isEqualTo("Ciclista de teste");
        assertThat(found.getCpf()).isEqualTo("00000000001");
        assertThat(found.getEmail()).isEqualTo("cyclist@example.test");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isEqualTo(found.getCreatedAt());
    }

    @Test
    void findsCyclistByCpf() {
        Cyclist saved = saveCyclist();

        assertThat(cyclists.findByCpf(saved.getCpf())).get()
                .extracting(Cyclist::getId).isEqualTo(saved.getId());
    }

    @Test
    void checksExistingAndMissingCpf() {
        Cyclist saved = saveCyclist();

        assertThat(cyclists.existsByCpf(saved.getCpf())).isTrue();
        assertThat(cyclists.existsByCpf("00000000002")).isFalse();
    }

    @Test
    void checksExistingAndMissingEmail() {
        Cyclist saved = saveCyclist();

        assertThat(cyclists.existsByEmail(saved.getEmail())).isTrue();
        assertThat(cyclists.existsByEmail("missing@example.test")).isFalse();
    }

    @Test
    void rejectsDuplicateCpf() {
        Cyclist saved = saveCyclist();

        assertThatThrownBy(() -> cyclists.saveAndFlush(
                new Cyclist("Outro ciclista", saved.getCpf(), "other@example.test", null)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasRootCauseInstanceOf(java.sql.SQLIntegrityConstraintViolationException.class);
    }

    @Test
    void rejectsDuplicateEmail() {
        Cyclist saved = saveCyclist();

        assertThatThrownBy(() -> cyclists.saveAndFlush(
                new Cyclist("Outro ciclista", "00000000002", saved.getEmail(), null)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasRootCauseInstanceOf(java.sql.SQLIntegrityConstraintViolationException.class);
    }

    private Cyclist saveCyclist() {
        return cyclists.saveAndFlush(
                new Cyclist("Ciclista de teste", "00000000001", "cyclist@example.test", null));
    }
}

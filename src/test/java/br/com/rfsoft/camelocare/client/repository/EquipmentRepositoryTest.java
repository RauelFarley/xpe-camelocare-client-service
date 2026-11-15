package br.com.rfsoft.camelocare.client.repository;

import br.com.rfsoft.camelocare.client.entity.Equipment;
import br.com.rfsoft.camelocare.client.enums.EquipmentType;
import org.springframework.jdbc.core.JdbcTemplate;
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
class EquipmentRepositoryTest {

    @Autowired
    private CyclistRepository cyclists;

    @Autowired
    private EquipmentRepository equipment;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void savesEquipmentWithItsCyclist() {
        Cyclist cyclist = saveCyclist("00000000001");
        Equipment saved = saveEquipment(cyclist, "Bicicleta", EquipmentType.BICYCLE);
        entityManager.clear();

        assertThat(saved.getId()).isNotNull();
        Equipment found = equipment.findById(saved.getId()).orElseThrow();
        assertThat(found.getName()).isEqualTo("Bicicleta");
        assertThat(found.getCyclist().getId()).isEqualTo(cyclist.getId());
    }

    @Test
    void findsMultipleEquipmentItemsOnlyForTheirCyclist() {
        Cyclist cyclist = saveCyclist("00000000001");
        Cyclist other = saveCyclist("00000000002");
        Equipment first = saveEquipment(cyclist, "Bicicleta", EquipmentType.BICYCLE);
        Equipment second = saveEquipment(cyclist, "Elétrica", EquipmentType.ELECTRIC_BICYCLE);
        saveEquipment(other, "Outra bicicleta", EquipmentType.BICYCLE);

        assertThat(equipment.findByCyclistId(cyclist.getId()))
                .extracting(Equipment::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId());
    }

    @Test
    void checksExistenceAndReturnsEmptyListForCyclistWithoutEquipment() {
        Cyclist cyclist = saveCyclist("00000000001");
        Cyclist other = saveCyclist("00000000002");
        saveEquipment(cyclist, "Bicicleta", EquipmentType.BICYCLE);

        assertThat(equipment.existsByCyclistId(cyclist.getId())).isTrue();
        assertThat(equipment.existsByCyclistId(other.getId())).isFalse();
        assertThat(equipment.findByCyclistId(other.getId())).isEmpty();
    }

    @Test
    void rejectsEquipmentWithoutCyclistAtDatabaseLevel() {
        // JDBC exercises the NOT NULL constraint beyond the entity constructor guard.
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO equipment (cyclist_id, name, type, created_at, updated_at)
                VALUES (NULL, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """, "Bicicleta", EquipmentType.BICYCLE.name()))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasRootCauseInstanceOf(java.sql.SQLIntegrityConstraintViolationException.class);
    }

    @Test
    void storesEquipmentTypeAsText() {
        Cyclist cyclist = saveCyclist("00000000001");
        Equipment saved = saveEquipment(cyclist, "Elétrica", EquipmentType.ELECTRIC_BICYCLE);

        String storedType = jdbc.queryForObject(
                "SELECT type FROM equipment WHERE id = ?", String.class, saved.getId());

        assertThat(storedType).isEqualTo("ELECTRIC_BICYCLE");
    }

    private Cyclist saveCyclist(String cpf) {
        return cyclists.saveAndFlush(new Cyclist("Ciclista de teste", cpf, cpf + "@example.test", null));
    }

    private Equipment saveEquipment(Cyclist cyclist, String name, EquipmentType type) {
        return equipment.saveAndFlush(new Equipment(cyclist, name, type, null, null));
    }
}

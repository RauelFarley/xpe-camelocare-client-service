package br.com.rfsoft.camelocare.client.controller;

import br.com.rfsoft.camelocare.client.entity.Equipment;
import br.com.rfsoft.camelocare.client.entity.Cyclist;
import br.com.rfsoft.camelocare.client.enums.EquipmentType;
import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;
import br.com.rfsoft.camelocare.client.exception.ResourceNotFoundException;
import br.com.rfsoft.camelocare.client.service.EquipmentService;
import br.com.rfsoft.camelocare.client.service.command.EquipmentCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EquipmentController.class)
class EquipmentControllerTest {

    private static final String COLLECTION = "/api/v1/cyclists/3/equipment";
    private static final String ITEM = "/api/v1/equipment/7";
    private static final String BODY = """
            {"name":"Bicicleta","type":"BICYCLE","brand":"Marca","model":"Modelo"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EquipmentService service;

    @Test
    void createsResource() throws Exception {
        Equipment value = resource();
        when(service.create(3L, new EquipmentCommand("Bicicleta", EquipmentType.BICYCLE, "Marca", "Modelo"))).thenReturn(value);

        mvc.perform(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", ITEM))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.createdAt").value("2026-11-15T12:00:00"))
                .andExpect(jsonPath("$.cyclistId").value(3))
                .andExpect(jsonPath("$.cyclist").doesNotExist());
    }

    @Test
    void findsResource() throws Exception {
        Equipment value = resource();
        when(service.findById(7L)).thenReturn(value);

        mvc.perform(get(ITEM)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void listsResources() throws Exception {
        Equipment value = resource();
        when(service.findByCyclistId(3L)).thenReturn(List.of(value));

        mvc.perform(get(COLLECTION)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void listsEmptyCollection() throws Exception {
        when(service.findByCyclistId(3L)).thenReturn(List.of());

        mvc.perform(get(COLLECTION)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void updatesResource() throws Exception {
        Equipment value = resource();
        when(service.update(7L, new EquipmentCommand("Bicicleta", EquipmentType.BICYCLE, "Marca", "Modelo"))).thenReturn(value);

        mvc.perform(put(ITEM).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.cyclistId").value(3));
    }

    @Test
    void rejectsMissingFields() throws Exception {
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content("{}"), 400)
                .andExpect(jsonPath("$.fields").isArray());
        verifyNoInteractions(service);
    }

    @Test
    void missingEquipment() throws Exception {
        when(service.findById(7L)).thenThrow(new ResourceNotFoundException("Equipamento não encontrado."));
        problem(get(ITEM), 404);
    }
    @Test
    void missingCyclistForEquipmentList() throws Exception {
        when(service.findByCyclistId(3L)).thenThrow(new ResourceNotFoundException("Ciclista não encontrado."));
        problem(get(COLLECTION), 404);
    }
    @Test
    void unsupportedType() throws Exception {
        when(service.create(eq(3L), any())).thenThrow(new BusinessValidationException("Tipo de equipamento não permitido."));
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace("BICYCLE", "SCOOTER")), 400);
    }
    @Test
    void unknownEnumValue() throws Exception {
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace("BICYCLE", "UNKNOWN")), 400);
        verifyNoInteractions(service);
    }

    private ResultActions problem(RequestBuilder request, int code) throws Exception {
        return mvc.perform(request)
                .andExpect(status().is(code))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").isString());
    }

    private Equipment resource() {
        Equipment value = mock(Equipment.class);
        when(value.getId()).thenReturn(7L);
        when(value.getCreatedAt()).thenReturn(LocalDateTime.of(2026, 11, 15, 12, 0));
        Cyclist owner = mock(Cyclist.class);
        when(owner.getId()).thenReturn(3L);
        when(value.getCyclist()).thenReturn(owner);
        return value;
    }
}

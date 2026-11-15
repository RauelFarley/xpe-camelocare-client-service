package br.com.rfsoft.camelocare.client.controller;

import br.com.rfsoft.camelocare.client.entity.Cyclist;
import br.com.rfsoft.camelocare.client.exception.BusinessValidationException;
import br.com.rfsoft.camelocare.client.exception.DuplicateResourceException;
import br.com.rfsoft.camelocare.client.exception.ResourceNotFoundException;
import br.com.rfsoft.camelocare.client.service.CyclistService;
import br.com.rfsoft.camelocare.client.service.command.CyclistCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

@WebMvcTest(CyclistController.class)
class CyclistControllerTest {

    private static final String COLLECTION = "/api/v1/cyclists";
    private static final String ITEM = "/api/v1/cyclists/7";
    private static final String BODY = """
            {"name":"Ciclista","cpf":"52998224725","email":"cyclist@example.test","phone":"1234"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CyclistService service;

    @Test
    void createsResource() throws Exception {
        Cyclist value = resource();
        when(service.create(new CyclistCommand("Ciclista", "52998224725", "cyclist@example.test", "1234"))).thenReturn(value);

        mvc.perform(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", ITEM))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.createdAt").value("2026-11-15T12:00:00"))
                .andExpect(jsonPath("$.cpf").value("52998224725"))
                .andExpect(jsonPath("$.equipment").doesNotExist());
    }

    @Test
    void findsResource() throws Exception {
        Cyclist value = resource();
        when(service.findById(7L)).thenReturn(value);

        mvc.perform(get(ITEM)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void listsResources() throws Exception {
        Cyclist value = resource();
        when(service.findAll()).thenReturn(List.of(value));

        mvc.perform(get(COLLECTION)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void listsEmptyCollection() throws Exception {
        when(service.findAll()).thenReturn(List.of());

        mvc.perform(get(COLLECTION)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void updatesResource() throws Exception {
        Cyclist value = resource();
        when(service.update(7L, new CyclistCommand("Ciclista", "52998224725", "cyclist@example.test", "1234"))).thenReturn(value);

        mvc.perform(put(ITEM).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void rejectsMissingFields() throws Exception {
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content("{}"), 400)
                .andExpect(jsonPath("$.fields").isArray());
        verifyNoInteractions(service);
    }

    @Test
    void missingCyclist() throws Exception {
        when(service.findById(7L)).thenThrow(new ResourceNotFoundException("Ciclista não encontrado."));
        problem(get(ITEM), 404);
    }
    @Test
    void businessCpfValidation() throws Exception {
        when(service.create(any())).thenThrow(new BusinessValidationException("CPF inválido."));
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content(BODY), 400)
                .andExpect(jsonPath("$.detail").value("CPF inválido."));
    }
    @Test
    void duplicateCyclist() throws Exception {
        when(service.create(any())).thenThrow(new DuplicateResourceException("CPF já cadastrado."));
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content(BODY), 409);
    }
    @Test
    void malformedJson() throws Exception {
        problem(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content("{"), 400);
        verifyNoInteractions(service);
    }
    @Test
    void invalidPathId() throws Exception {
        problem(get(COLLECTION + "/abc"), 400);
        verifyNoInteractions(service);
    }
    @Test
    void commitWrappedUniqueViolation() throws Exception {
        when(service.update(eq(7L), any())).thenThrow(new TransactionSystemException("Commit failed",
                new DataIntegrityViolationException("internal constraint",
                        new SQLException("private data", "23505"))));
        problem(put(ITEM).contentType(MediaType.APPLICATION_JSON).content(BODY), 409)
                .andExpect(jsonPath("$.detail").value("Já existe um registro com os dados informados."));
    }
    @Test
    void otherIntegrityViolationPropagates() throws Exception {
        DataIntegrityViolationException failure = new DataIntegrityViolationException(
                "internal constraint", new SQLException("private data", "23503"));
        when(service.create(any())).thenThrow(failure);
        assertThatThrownBy(() -> mvc.perform(post(COLLECTION).contentType(MediaType.APPLICATION_JSON).content(BODY)))
                .hasRootCauseInstanceOf(SQLException.class);
    }

    private ResultActions problem(RequestBuilder request, int code) throws Exception {
        return mvc.perform(request)
                .andExpect(status().is(code))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.title").isString())
                .andExpect(jsonPath("$.detail").isString());
    }

    private Cyclist resource() {
        Cyclist value = mock(Cyclist.class);
        when(value.getId()).thenReturn(7L);
        when(value.getCreatedAt()).thenReturn(LocalDateTime.of(2026, 11, 15, 12, 0));
        when(value.getCpf()).thenReturn("52998224725");
        return value;
    }
}

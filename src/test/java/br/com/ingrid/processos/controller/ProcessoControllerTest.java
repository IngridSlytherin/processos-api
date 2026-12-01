package br.com.ingrid.processos.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de INTEGRAÇÃO: sobem a aplicação inteira (controller + service + JPA + H2)
 * e fazem requisições HTTP simuladas com MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProcessoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("Fluxo completo: cria, movimenta, arquiva e não deixa movimentar depois")
    void fluxoCompleto() throws Exception {
        String json = """
                {"numero": "1000001-00.2026.8.26.0001", "classe": "Cível",
                 "assunto": "Indenização", "dataDistribuicao": "2026-02-01"}
                """;

        String location = mvc.perform(post("/processos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(post(location + "/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\": \"Petição inicial juntada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimentacoes", hasSize(2)));

        mvc.perform(patch(location + "/arquivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARQUIVADO"));

        mvc.perform(post(location + "/movimentacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\": \"Tentativa depois de arquivar\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Devolve 400 com os campos inválidos")
    void validacao() throws Exception {
        mvc.perform(post("/processos").contentType(MediaType.APPLICATION_JSON).content("{\"numero\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.numero").exists())
                .andExpect(jsonPath("$.campos.classe").exists());
    }

    @Test
    @DisplayName("Devolve 404 para processo inexistente")
    void naoEncontrado() throws Exception {
        mvc.perform(get("/processos/999999"))
                .andExpect(status().isNotFound());
    }
}

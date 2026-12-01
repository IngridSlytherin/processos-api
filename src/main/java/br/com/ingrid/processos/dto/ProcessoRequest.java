package br.com.ingrid.processos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO de entrada: o que o cliente envia no POST.
 * "record" (Java 16+) gera construtor, getters, equals e toString.
 */
public record ProcessoRequest(
        @NotBlank(message = "O número é obrigatório")
        @Size(max = 30)
        String numero,

        @NotBlank(message = "A classe é obrigatória")
        @Size(max = 100)
        String classe,

        @Size(max = 255)
        String assunto,

        @NotNull(message = "A data de distribuição é obrigatória")
        @PastOrPresent(message = "A data de distribuição não pode estar no futuro")
        LocalDate dataDistribuicao
) {
}

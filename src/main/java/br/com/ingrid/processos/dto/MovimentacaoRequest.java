package br.com.ingrid.processos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MovimentacaoRequest(
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 255)
        String descricao
) {
}

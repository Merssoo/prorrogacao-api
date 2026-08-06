package com.prorrogacao_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.prorrogacao_api.model.enums.CrestShape;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateTeamRequest(
        @NotBlank(message = "Nome do time é obrigatório.") @Size(max = 100, message = "Nome muito longo.") String name,
        String crestUrl,
        CrestShape crestShape,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate foundationDate,
        @Size(max = 100, message = "Cidade muito longa.") String city,
        @Size(max = 280, message = "Descrição muito longa.") String description,
        @Size(max = 150, message = "Nome do campo muito longo.") String homeField
) {
}

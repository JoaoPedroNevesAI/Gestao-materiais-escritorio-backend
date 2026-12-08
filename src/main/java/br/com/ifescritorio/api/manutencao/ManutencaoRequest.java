package br.com.ifescritorio.api.manutencao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ManutencaoRequest {

	@NotNull
	@Positive
	private Long patrimonioId;

    @NotBlank
    @Size(max = 500)
    private String descricao;
}
package br.com.ifescritorio.api.movimentacao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MovimentacaoRequest {

	@NotNull
	@Positive
	private Long patrimonioId;

    @NotNull
    @Positive
    private Long localDestinoId;

    @Size(max = 500)
    private String observacao;
}
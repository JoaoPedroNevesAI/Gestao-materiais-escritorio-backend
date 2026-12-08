package br.com.ifescritorio.api.movimentacao;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AprovarMovimentacaoRequest {

    @Size(max = 500)
    private String observacaoAdmin;
}
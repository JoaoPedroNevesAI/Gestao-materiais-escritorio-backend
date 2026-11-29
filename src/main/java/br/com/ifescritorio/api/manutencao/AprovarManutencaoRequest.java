package br.com.ifescritorio.api.manutencao;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AprovarManutencaoRequest {

    @Size(max = 500)
    private String observacaoAdmin;
}
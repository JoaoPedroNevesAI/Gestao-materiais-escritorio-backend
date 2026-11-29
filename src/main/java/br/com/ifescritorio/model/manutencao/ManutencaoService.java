package br.com.ifescritorio.model.manutencao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.ifescritorio.model.auditoria.AuditoriaDados;
import br.com.ifescritorio.model.auditoria.AuditoriaService;
import br.com.ifescritorio.model.auditoria.TipoAcaoAuditoria;
import br.com.ifescritorio.model.notificacao.NotificacaoService;
import br.com.ifescritorio.model.notificacao.TipoNotificacao;
import br.com.ifescritorio.model.patrimonio.Patrimonio;
import br.com.ifescritorio.model.patrimonio.PatrimonioRepository;
import br.com.ifescritorio.model.usuario.Usuario;
import br.com.ifescritorio.util.exception.EntidadeNaoEncontradaException;
import br.com.ifescritorio.util.exception.RegraNegocioException;

@Service
public class ManutencaoService {

    @Autowired
    private ManutencaoRepository repository;

    @Autowired
    private PatrimonioRepository patrimonioRepository;

    @Autowired
    private NotificacaoService notificacaoService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Transactional
    public Manutencao solicitar(
            Long patrimonioId,
            String descricao,
            Usuario usuario) {

        if (usuario == null) {
            throw new RegraNegocioException(
                    "Usuário solicitante não identificado.");
        }

        Patrimonio patrimonio =
                patrimonioRepository.findById(patrimonioId)
                        .orElseThrow(() ->
                                new EntidadeNaoEncontradaException(
                                        "Patrimonio",
                                        patrimonioId));

        Manutencao manutencao =
                Manutencao.builder()
                        .patrimonio(patrimonio)
                        .solicitante(usuario)
                        .descricao(descricao)
                        .status(StatusManutencao.PENDENTE)
                        .dataSolicitacao(LocalDateTime.now())
                        .build();

        Manutencao salva =
                repository.save(manutencao);

        auditoriaService.registrar(
                TipoAcaoAuditoria.SOLICITACAO,
                "MANUTENCAO",
                salva.getId(),
                "Solicitação de manutenção criada para o patrimônio "
                        + patrimonio.getCodigoPatrimonio(),
                null,
                dadosManutencao(salva));

        notificacaoService.notificarAdministradores(
                "Nova manutenção pendente",
                "Foi solicitada uma manutenção para o patrimônio "
                        + patrimonio.getCodigoPatrimonio()
                        + ".",
                TipoNotificacao.MANUTENCAO,
                salva.getId()
        );

        return salva;
    }

    @Transactional
    public Manutencao aprovar(
            Long id,
            String observacaoAdmin) {

        Manutencao manutencao =
                repository.findById(id)
                        .orElseThrow(() ->
                                new EntidadeNaoEncontradaException(
                                        "Manutencao",
                                        id));

        validarSolicitacaoPendente(manutencao);

        Map<String, Object> dadosAnteriores = dadosManutencao(manutencao);

        manutencao.setStatus(
                StatusManutencao.APROVADA);

        manutencao.setObservacaoAdmin(
                observacaoAdmin);

        Manutencao salva =
                repository.save(manutencao);

        auditoriaService.registrar(
                TipoAcaoAuditoria.APROVACAO,
                "MANUTENCAO",
                salva.getId(),
                "Solicitação de manutenção aprovada",
                dadosAnteriores,
                dadosManutencao(salva));

        if (salva.getSolicitante() != null) {

            notificacaoService.criar(
                    salva.getSolicitante(),
                    "Manutenção aprovada",
                    "A manutenção do patrimônio "
                            + salva.getPatrimonio()
                                   .getCodigoPatrimonio()
                            + " foi aprovada.",
                    TipoNotificacao.MANUTENCAO,
                    salva.getId()
            );
        }

        return salva;
    }

    @Transactional
    public Manutencao reprovar(
            Long id,
            String observacaoAdmin) {

        Manutencao manutencao =
                repository.findById(id)
                        .orElseThrow(() ->
                                new EntidadeNaoEncontradaException(
                                        "Manutencao",
                                        id));

        validarSolicitacaoPendente(manutencao);

        Map<String, Object> dadosAnteriores = dadosManutencao(manutencao);

        manutencao.setStatus(
                StatusManutencao.REPROVADA);

        manutencao.setObservacaoAdmin(
                observacaoAdmin);

        Manutencao salva =
                repository.save(manutencao);

        auditoriaService.registrar(
                TipoAcaoAuditoria.REPROVACAO,
                "MANUTENCAO",
                salva.getId(),
                "Solicitação de manutenção reprovada",
                dadosAnteriores,
                dadosManutencao(salva));

        if (salva.getSolicitante() != null) {

            notificacaoService.criar(
                    salva.getSolicitante(),
                    "Manutenção reprovada",
                    "A manutenção do patrimônio "
                            + salva.getPatrimonio()
                                   .getCodigoPatrimonio()
                            + " foi reprovada.",
                    TipoNotificacao.MANUTENCAO,
                    salva.getId()
            );
        }

        return salva;
    }

    @Transactional
    public Manutencao concluir(
            Long id,
            String observacaoAdmin) {

        Manutencao manutencao =
                repository.findById(id)
                        .orElseThrow(() ->
                                new EntidadeNaoEncontradaException(
                                        "Manutencao",
                                        id));

        if (manutencao.getStatus() != StatusManutencao.APROVADA) {
            throw new RegraNegocioException(
                    "Somente uma manutenção aprovada pode ser concluída.");
        }

        Map<String, Object> dadosAnteriores = dadosManutencao(manutencao);

        manutencao.setStatus(
                StatusManutencao.CONCLUIDA);

        manutencao.setObservacaoAdmin(
                observacaoAdmin);

        Manutencao salva =
                repository.save(manutencao);

        auditoriaService.registrar(
                TipoAcaoAuditoria.CONCLUSAO,
                "MANUTENCAO",
                salva.getId(),
                "Manutenção concluída",
                dadosAnteriores,
                dadosManutencao(salva));

        if (salva.getSolicitante() != null) {

            notificacaoService.criar(
                    salva.getSolicitante(),
                    "Manutenção concluída",
                    "A manutenção do patrimônio "
                            + salva.getPatrimonio()
                                   .getCodigoPatrimonio()
                            + " foi concluída.",
                    TipoNotificacao.MANUTENCAO,
                    salva.getId()
            );
        }

        return salva;
    }

    private Map<String, Object> dadosManutencao(Manutencao manutencao) {

        return AuditoriaDados.mapa(
                "patrimonioId", manutencao.getPatrimonio() != null
                        ? manutencao.getPatrimonio().getId() : null,
                "codigoPatrimonio", manutencao.getPatrimonio() != null
                        ? manutencao.getPatrimonio().getCodigoPatrimonio() : null,
                "status", manutencao.getStatus() != null
                        ? manutencao.getStatus().name() : null,
                "solicitanteId", manutencao.getSolicitante() != null
                        ? manutencao.getSolicitante().getId() : null);
    }

    /**
     * Lista todas as manutenções pendentes.
     */
    public List<Manutencao> listarPendentes() {

        return repository.findByStatus(
                StatusManutencao.PENDENTE);
    }

    /**
     * Lista o histórico de manutenções de um patrimônio.
     */
    public List<Manutencao> listarPorPatrimonio(
            Long patrimonioId) {

        patrimonioRepository.findById(patrimonioId)
                .orElseThrow(() ->
                        new EntidadeNaoEncontradaException(
                                "Patrimonio",
                                patrimonioId));

        return repository
                .findByPatrimonioIdOrderByDataSolicitacaoDesc(
                        patrimonioId);
    }

    private void validarSolicitacaoPendente(Manutencao manutencao) {

        if (manutencao.getStatus() != StatusManutencao.PENDENTE) {
            throw new RegraNegocioException(
                    "A solicitação de manutenção não está pendente.");
        }
    }
}
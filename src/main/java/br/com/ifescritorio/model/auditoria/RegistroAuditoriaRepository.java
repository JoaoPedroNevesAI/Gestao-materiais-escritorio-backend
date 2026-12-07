package br.com.ifescritorio.model.auditoria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.Predicate;

@Repository
public interface RegistroAuditoriaRepository
        extends JpaRepository<RegistroAuditoria, Long>,
                JpaSpecificationExecutor<RegistroAuditoria> {

    default Page<RegistroAuditoria> buscar(
            Long usuarioId,
            TipoAcaoAuditoria acao,
            String entidade,
            Long registroId,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            Pageable pageable) {

        Specification<RegistroAuditoria> specification =
                (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (usuarioId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("usuarioId"),
                                usuarioId));
            }

            if (acao != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("acao"),
                                acao));
            }

            if (entidade != null && !entidade.isBlank()) {
                predicates.add(
                        criteriaBuilder.equal(
                                criteriaBuilder.upper(root.get("entidade")),
                                entidade.trim().toUpperCase(Locale.ROOT)));
            }

            if (registroId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("registroId"),
                                registroId));
            }

            if (dataInicio != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.<LocalDateTime>get("dataHora"),
                                dataInicio));
            }

            if (dataFim != null) {
                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.<LocalDateTime>get("dataHora"),
                                dataFim));
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0]));
        };

        return findAll(specification, pageable);
    }
}

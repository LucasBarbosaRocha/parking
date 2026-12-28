package io.github.lucasbarbosarocha.parking.core.service;

import io.github.lucasbarbosarocha.parking.core.exception.CodigoUniqueViolationException;
import io.github.lucasbarbosarocha.parking.core.exception.EntityNotFoundException;
import io.github.lucasbarbosarocha.parking.core.exception.VagaDisponivelException;
import io.github.lucasbarbosarocha.parking.dataprovider.database.repository.VagaRepository;
import io.github.lucasbarbosarocha.parking.domain.entity.Vaga;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VagaService {

    private final VagaRepository vagaRepository;

    @Transactional
    public Vaga salvar(Vaga vaga) {
        try {
            return vagaRepository.save(vaga);
        } catch (DataIntegrityViolationException ex) {
            throw new CodigoUniqueViolationException("Vaga", vaga.getCodigo());
        }
    }

    @Transactional(readOnly = true)
    public Vaga buscarPorCodigo(String codigo) {
        return vagaRepository.findByCodigo(codigo).orElseThrow(() -> new EntityNotFoundException("Vaga", codigo));
    }

    @Transactional(readOnly = true)
    public Vaga buscarPorVagaLivre() {
        return vagaRepository.findFirstByStatus(Vaga.StatusVaga.LIVRE).orElseThrow(() -> new VagaDisponivelException());
    }
}

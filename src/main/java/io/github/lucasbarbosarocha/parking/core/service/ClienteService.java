package io.github.lucasbarbosarocha.parking.core.service;

import io.github.lucasbarbosarocha.parking.core.exception.CpfUniqueViolationException;
import io.github.lucasbarbosarocha.parking.core.exception.EntityNotFoundException;
import io.github.lucasbarbosarocha.parking.dataprovider.database.repository.ClienteRepository;
import io.github.lucasbarbosarocha.parking.dataprovider.database.repository.projection.ClienteProjection;
import io.github.lucasbarbosarocha.parking.domain.entity.Cliente;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public Cliente salvar(Cliente cliente) {
        try {
            return clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException ex) {
            throw new CpfUniqueViolationException(cliente.getCpf());
        }
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Cliente", String.valueOf(id)));
    }

    @Transactional(readOnly = true)
    public Page<ClienteProjection> buscarTodos(Pageable pageable) {
        return clienteRepository.findAllPageable(pageable);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorUsuarioId(Long id) {
        return clienteRepository.findByUsuarioId(id);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorCpf(String cpf) {
        return clienteRepository.findByCpf(cpf).orElseThrow(() -> new EntityNotFoundException("Cliente", cpf));
    }
}

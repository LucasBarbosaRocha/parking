package io.github.lucasbarbosarocha.parking.dataprovider.database.repository;

import io.github.lucasbarbosarocha.parking.domain.entity.Vaga;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    Optional<Vaga> findByCodigo(String codigo);

    Optional<Vaga> findFirstByStatus(Vaga.StatusVaga statusVaga);
}

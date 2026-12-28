package io.github.lucasbarbosarocha.parking.util;

import io.github.lucasbarbosarocha.parking.infrastructure.util.EstacionamentoUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EstacionamentoUtilsTest {

    @ParameterizedTest(name = "{0} minutos custam {1}")
    @CsvSource({"10, 5.00", "15, 5.00", "16, 9.25", "60, 9.25", "61, 11.00", "75, 11.00", "76, 12.75", "120, 16.25"})
    void deveCalcularCustoPorTempo(long minutos, BigDecimal esperado) {
        LocalDateTime entrada = LocalDateTime.of(2024, 1, 1, 8, 0);

        assertEquals(esperado, EstacionamentoUtils.calcularCusto(entrada, entrada.plusMinutes(minutos)));
    }

    @Test
    @DisplayName("deve dar 30% de desconto a cada 10 estacionamentos completos")
    void deveDarDescontoACadaDezVezes() {
        BigDecimal custo = new BigDecimal("10.00");

        assertEquals(new BigDecimal("0.00"), EstacionamentoUtils.calcularDesconto(custo, 0));
        assertEquals(new BigDecimal("0.00"), EstacionamentoUtils.calcularDesconto(custo, 9));
        assertEquals(new BigDecimal("3.00"), EstacionamentoUtils.calcularDesconto(custo, 10));
    }
}

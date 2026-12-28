package io.github.lucasbarbosarocha.parking.application.controller;

import io.github.lucasbarbosarocha.parking.application.exception.ErrorMessage;
import io.github.lucasbarbosarocha.parking.core.service.VagaService;
import io.github.lucasbarbosarocha.parking.domain.dto.VagaCreateDto;
import io.github.lucasbarbosarocha.parking.domain.dto.VagaResponseDto;
import io.github.lucasbarbosarocha.parking.domain.dto.mapper.VagaMapper;
import io.github.lucasbarbosarocha.parking.domain.entity.Vaga;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Tag(name = "Vagas", description = "Contém todas as opereções relativas ao recurso de uma vaga")
@RestController
@RequestMapping("api/v1/vagas")
@RequiredArgsConstructor
public class VagaController {

    private final VagaService vagaService;

    @Operation(
        summary = "Criar uma nova vaga",
        description = "Recurso para criar uma nova vaga.Requisição exige uso de um bearer token. Acesso restrito a Role='ADMIN'",
        security = @SecurityRequirement(name = "security"),
        responses = {@ApiResponse(
            responseCode = "201",
            description = "Recurso criado com sucesso",
            headers = @Header(name = "Location", description = "URL do recurso criado")
        ), @ApiResponse(
            responseCode = "409",
            description = "Vaga já cadastrada",
            content = @Content(
                mediaType = " application/json;charset=UTF-8",
                schema = @Schema(implementation = ErrorMessage.class)
            )
        ), @ApiResponse(
            responseCode = "422",
            description = "Recurso não processado por falta de dados ou dados inválidos",
            content = @Content(
                mediaType = " application/json;charset=UTF-8",
                schema = @Schema(implementation = ErrorMessage.class)
            )
        ), @ApiResponse(
            responseCode = "403",
            description = "Recurso não permito ao perfil de CLIENTE",
            content = @Content(
                mediaType = " application/json;charset=UTF-8",
                schema = @Schema(implementation = ErrorMessage.class)
            )
        )}
    )
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> create(@RequestBody @Valid VagaCreateDto dto) {
        Vaga vaga = VagaMapper.toVaga(dto);
        vagaService.salvar(vaga);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigo}").buildAndExpand(vaga.getCodigo()).toUri();
        return ResponseEntity.created(location).build();
    }

    @Operation(
        summary = "Localizar uma vaga",
        description = "Recurso para retornar uma vaga pelo seu códigoRequisição exige uso de um bearer token. Acesso restrito a Role='ADMIN'",
        security = @SecurityRequirement(name = "security"),
        responses = {@ApiResponse(
            responseCode = "200",
            description = "Recurso criado com sucesso",
            content = @Content(
                mediaType = " application/json;charset=UTF-8",
                schema = @Schema(implementation = VagaResponseDto.class)
            )
        ), @ApiResponse(
            responseCode = "404",
            description = "Vaga não localizada",
            content = @Content(
                mediaType = " application/json;charset=UTF-8",
                schema = @Schema(implementation = ErrorMessage.class)
            )
        ), @ApiResponse(
            responseCode = "403",
            description = "Recurso não permito ao perfil de CLIENTE",
            content = @Content(
                mediaType = " application/json;charset=UTF-8",
                schema = @Schema(implementation = ErrorMessage.class)
            )
        )}
    )
    @GetMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VagaResponseDto> getByCodigo(@PathVariable String codigo) {
        Vaga vaga = vagaService.buscarPorCodigo(codigo);
        return ResponseEntity.ok(VagaMapper.toDto(vaga));
    }
}

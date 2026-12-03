package br.ufrn.lp2.reservaespacos.controller;

import br.ufrn.lp2.reservaespacos.domain.Auditorio;
import br.ufrn.lp2.reservaespacos.domain.Espaco;
import br.ufrn.lp2.reservaespacos.domain.Laboratorio;
import br.ufrn.lp2.reservaespacos.domain.SalaDeAula;
import br.ufrn.lp2.reservaespacos.domain.Usuario;
import br.ufrn.lp2.reservaespacos.service.EspacoService;
import br.ufrn.lp2.reservaespacos.service.UsuarioService;
import br.ufrn.lp2.reservaespacos.security.UsuarioAtual;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacos")
public class EspacoController {

    private final EspacoService espacoService;
    private final UsuarioService usuarioService;
    private final UsuarioAtual atual;

    public EspacoController(EspacoService espacoService, UsuarioService usuarioService, UsuarioAtual atual) {
        this.espacoService = espacoService;
        this.usuarioService = usuarioService;
        this.atual = atual;
    }

    public record CadastrarEspacoRequest(
        String tipo,
        String nome,
        String departamento,
        Integer capacidade,
        Integer qtdProjetores,
        Integer area,
        Boolean possuiSistemaDeSom
    ) {
    }

    public record AtualizarEspacoRequest(
        String nome,
        String departamento,
        Integer capacidade,
        Integer qtdProjetores
    ) {
    }

    public record EspacoResponse(
        UUID id,
        String tipo,
        String nome,
        String departamento,
        Integer capacidade,
        boolean reservado,
        Integer qtdProjetores,
        Integer area,
        Boolean possuiSistemaDeSom
    ) {
        public static EspacoResponse from(Espaco espaco) {
            String tipo = espaco.getClass().getSimpleName();
            Integer area = null;
            Boolean possuiSistemaDeSom = null;

            if (espaco instanceof SalaDeAula sala) {
                tipo = "SALA_DE_AULA";
                area = sala.getArea();
            } else if (espaco instanceof Auditorio auditorio) {
                tipo = "AUDITORIO";
                possuiSistemaDeSom = auditorio.isPossuiSistemaDeSom();
            } else if (espaco instanceof Laboratorio) {
                tipo = "LABORATORIO";
            }

            return new EspacoResponse(
                espaco.getId(),
                tipo,
                espaco.getNome(),
                espaco.getDepartamento(),
                espaco.getCapacidade(),
                espaco.isReservado(),
                espaco.getQtdProjetores(),
                area,
                possuiSistemaDeSom
            );
        }
    }

    public record PodeReservarResponse(UUID espacoId, UUID usuarioId, boolean podeReservar) {
    }

    @GetMapping
    public List<EspacoResponse> listar(
        @RequestParam(required = false) String nome,
        @RequestParam(required = false) String departamento,
        @RequestParam(required = false) Integer capacidadeMinima
    ) {
        boolean temNome = nome != null && !nome.isBlank();
        boolean temDepartamento = departamento != null && !departamento.isBlank();
        boolean temCapacidade = capacidadeMinima != null;

        List<Espaco> resultado;
        if (temNome) {
            resultado = espacoService.buscarPorNome(nome);
        } else if (temDepartamento) {
            resultado = espacoService.buscarPorDepartamento(departamento);
        } else if (temCapacidade) {
            resultado = espacoService.buscarPorCapacidadeMinima(capacidadeMinima);
        } else {
            resultado = espacoService.listar();
        }

        return resultado.stream()
            .filter(e -> !temDepartamento || e.getDepartamento().equalsIgnoreCase(departamento))
            .filter(e -> !temCapacidade || e.getCapacidade() >= capacidadeMinima)
            .map(EspacoResponse::from)
            .toList();
    }

    @GetMapping("/{id}")
    public EspacoResponse buscar(@PathVariable UUID id) {
        return EspacoResponse.from(espacoService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<EspacoResponse> cadastrar(@RequestBody CadastrarEspacoRequest request) {
        atual.exigirAdmin();
        validarCamposComuns(request.nome(), request.departamento(), request.capacidade(), request.qtdProjetores());
        if (request.tipo() == null || request.tipo().isBlank()) {
            throw new IllegalArgumentException("Tipo de espaco e obrigatorio");
        }

        Espaco novoEspaco = switch (request.tipo().trim().toUpperCase(Locale.ROOT)) {
            case "SALA_DE_AULA" -> {
                if (request.area() == null || request.area() <= 0) {
                    throw new IllegalArgumentException("Area valida e obrigatoria para sala de aula");
                }
                yield new SalaDeAula(
                    request.nome(),
                    request.departamento(),
                    request.capacidade(),
                    request.qtdProjetores(),
                    request.area()
                );
            }
            case "AUDITORIO" -> {
                if (request.possuiSistemaDeSom() == null) {
                    throw new IllegalArgumentException("Informe se o auditorio possui sistema de som");
                }
                yield new Auditorio(
                    request.nome(),
                    request.departamento(),
                    request.capacidade(),
                    request.qtdProjetores(),
                    request.possuiSistemaDeSom()
                );
            }
            case "LABORATORIO" -> new Laboratorio(
                request.nome(),
                request.departamento(),
                request.capacidade(),
                request.qtdProjetores()
            );
            default -> throw new IllegalArgumentException(
                "Tipo de espaco invalido. Use SALA_DE_AULA, AUDITORIO ou LABORATORIO"
            );
        };

        Espaco salvo = espacoService.cadastrar(novoEspaco);
        return ResponseEntity.status(HttpStatus.CREATED).body(EspacoResponse.from(salvo));
    }

    @PutMapping("/{id}")
    public EspacoResponse atualizar(@PathVariable UUID id, @RequestBody AtualizarEspacoRequest request) {
        atual.exigirAdmin();
        validarCamposComuns(request.nome(), request.departamento(), request.capacidade(), request.qtdProjetores());
        Espaco atualizado = espacoService.atualizar(
            id,
            request.nome(),
            request.departamento(),
            request.capacidade(),
            request.qtdProjetores()
        );
        return EspacoResponse.from(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        atual.exigirAdmin();
        espacoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pode-reservar")
    @Transactional(readOnly = true)
    public PodeReservarResponse podeSerReservadoPor(
        @PathVariable UUID id,
        @RequestParam UUID usuarioId
    ) {
        atual.exigirProprioOuAdmin(usuarioId);
        Usuario usuario = usuarioService.buscar(usuarioId);
        boolean pode = espacoService.podeSerReservadoPor(id, usuario);
        return new PodeReservarResponse(id, usuarioId, pode);
    }

    private void validarCamposComuns(String nome, String departamento, Integer capacidade, Integer qtdProjetores) {
        if (nome == null || nome.isBlank()
            || departamento == null || departamento.isBlank()
            || capacidade == null || capacidade <= 0
            || qtdProjetores == null || qtdProjetores < 0) {
            throw new IllegalArgumentException("Dados do espaco invalidos");
        }
    }
}

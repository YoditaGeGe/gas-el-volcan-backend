package com.elvolcan.backend.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.elvolcan.backend.entity.EstadoPedido;
import com.elvolcan.backend.entity.Pedido;
import com.elvolcan.backend.security.AccesoActual;
import com.elvolcan.backend.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping({"/api/v1/pedidos"})
@Tag(name = "Pedidos", description = "Pedidos de cilindros. Al crear uno se descuenta 1 del stock.")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Listar pedidos")
    public CollectionModel<EntityModel<Pedido>> obtenerTodos(
            @Parameter(description = "Opcional. PENDIENTE, ASIGNADO, EN_CAMINO, ENTREGADO o CANCELADO.")
            @RequestParam(required = false) EstadoPedido estado) {
        List<Pedido> pedidos;
        if (estado != null) {
            pedidos = pedidoService.obtenerPorEstado(estado);
        } else {
            pedidos = pedidoService.obtenerTodos();
        }
        if (!AccesoActual.esAdmin()) {
            String email = AccesoActual.usuario();
            pedidos = pedidos.stream()
                    .filter(pedido -> pedido.getCliente() != null
                            && pedido.getCliente().getEmail() != null
                            && pedido.getCliente().getEmail().equalsIgnoreCase(email))
                    .toList();
        }

        List<EntityModel<Pedido>> pedidosConLinks = pedidos.stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(
                pedidosConLinks,
                linkTo(methodOn(PedidoController.class).obtenerTodos(estado)).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un pedido", description = "El admin ve cualquiera. Un cliente solo los suyos.")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        Pedido pedido = pedidoService.buscarPorId(id).orElse(null);
        if (pedido == null) {
            return ResponseEntity.notFound().build();
        }
        if (!puedeVer(pedido)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(toModel(pedido));
    }

    @PostMapping
    @Operation(summary = "Crear un pedido", description = "Hay que mandar cliente.id y producto.id. Si no hay stock responde 409.")
    public ResponseEntity<?> crear(@RequestBody Pedido pedido) {
        try {
            return pedidoService.guardar(pedido)
                    .<ResponseEntity<?>>map(creado -> ResponseEntity.status(HttpStatus.CREATED).body(creado))
                    .orElseGet(() -> ResponseEntity.badRequest().body("Cliente o producto inválido"));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar estado, pago o repartidor")
    public ResponseEntity<Pedido> actualizar(@PathVariable Long id, @RequestBody Pedido pedido) {
        return pedidoService.actualizar(id, pedido)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar un pedido")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!pedidoService.eliminarPorId(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private boolean puedeVer(Pedido pedido) {
        if (AccesoActual.esAdmin()) {
            return true;
        }
        String email = AccesoActual.usuario();
        return pedido.getCliente() != null
                && pedido.getCliente().getEmail() != null
                && pedido.getCliente().getEmail().equalsIgnoreCase(email);
    }

    private EntityModel<Pedido> toModel(Pedido pedido) {
        return EntityModel.of(
                pedido,
                linkTo(methodOn(PedidoController.class).obtenerPorId(pedido.getId())).withSelfRel(),
                linkTo(methodOn(PedidoController.class).obtenerTodos(null)).withRel("pedidos"),
                linkTo(methodOn(ClienteController.class).obtenerPorId(pedido.getCliente().getId())).withRel("cliente"),
                linkTo(methodOn(ProductoController.class).obtenerPorId(pedido.getProducto().getId())).withRel("producto"));
    }
}

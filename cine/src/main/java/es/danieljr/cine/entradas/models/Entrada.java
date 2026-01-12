package es.danieljr.cine.entradas.models;

import es.danieljr.cine.compras.models.Compra;
import es.danieljr.cine.facturas.models.Factura;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "entradas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"compra", "factura"})
@EqualsAndHashCode(exclude = {"compra", "factura"})
public class Entrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrada")
    private Long idEntrada;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private Double precio;

    @Column(name = "metodo_pago", nullable = false)
    private String metodoPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;

    @OneToOne(mappedBy = "entrada", cascade = CascadeType.ALL, orphanRemoval = true)
    private Factura factura;

    @Column(name = "created_at", nullable = true)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;
}


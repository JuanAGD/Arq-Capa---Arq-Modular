package co.usta.taller_monolito.inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Producto administrado por el dominio de inventario.
 */
@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    /**
     * Descuenta unidades del stock disponible.
     */
    public void descontarStock(int cantidad) {
        this.stock -= cantidad;
    }

    /**
     * Repone unidades al stock disponible (compras, devoluciones, cancelaciones).
     */
    public void reponerStock(int cantidad) {
        this.stock += cantidad;
    }

    public boolean tieneStockSuficiente(int cantidad) {
        return this.stock != null && this.stock >= cantidad;
    }
}

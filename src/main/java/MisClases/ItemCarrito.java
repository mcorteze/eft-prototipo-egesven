package MisClases;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ITEM_CARRITO")
public class ItemCarrito {

    @EmbeddedId
    private ItemCarritoId id;

    @ManyToOne
    @MapsId("idCarrito")
    @JoinColumn(name = "id_carrito")
    private Carrito carrito;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idProducto")
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    protected ItemCarrito() {
    }

    public ItemCarrito(Carrito carrito, Producto producto, int cantidad) {
        this.id = new ItemCarritoId(carrito.getIdCarrito(), producto.getIdProducto());
        this.carrito = carrito;
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public BigDecimal subtotal() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    public Carrito getCarrito() {
        return carrito;
    }

    public Producto getProducto() {
        return producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}

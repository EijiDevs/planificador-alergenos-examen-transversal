package proto;

import java.util.List;

/**
 * Fixed example data for the prototype. Values are already formatted as the screens show them,
 * so the controllers only put them in tables and lists (no business logic).
 * Getters follow the JavaBeans style because PropertyValueFactory, used in the FXML columns, looks for them.
 */
public final class DatosDeEjemplo {

    private DatosDeEjemplo() {}

    /** One row of the shift queue. */
    public static class FilaCola {
        private final String posicion, pedido, producto, lotes, limpieza, fabricacion, termina, despacho;
        private final boolean urgente;

        FilaCola(String posicion, String pedido, boolean urgente, String producto, String lotes,
                 String limpieza, String fabricacion, String termina, String despacho) {
            this.posicion = posicion; this.pedido = pedido; this.urgente = urgente; this.producto = producto;
            this.lotes = lotes; this.limpieza = limpieza; this.fabricacion = fabricacion;
            this.termina = termina; this.despacho = despacho;
        }

        public String getPosicion() { return posicion; }
        public String getPedido() { return pedido; }
        public boolean isUrgente() { return urgente; }
        public String getProducto() { return producto; }
        public String getLotes() { return lotes; }
        public String getLimpieza() { return limpieza; }
        public String getFabricacion() { return fabricacion; }
        public String getTermina() { return termina; }
        public String getDespacho() { return despacho; }
    }

    public static class Pedido {
        private final String codigo, producto, lotes, entrega, urgente, despacho, estado;
        private final boolean atrasado;

        Pedido(String codigo, String producto, String lotes, String entrega, String urgente,
               String despacho, String estado, boolean atrasado) {
            this.codigo = codigo; this.producto = producto; this.lotes = lotes; this.entrega = entrega;
            this.urgente = urgente; this.despacho = despacho; this.estado = estado; this.atrasado = atrasado;
        }

        public String getCodigo() { return codigo; }
        public String getProducto() { return producto; }
        public String getLotes() { return lotes; }
        public String getEntrega() { return entrega; }
        public String getUrgente() { return urgente; }
        public String getDespacho() { return despacho; }
        public String getEstado() { return estado; }
        public boolean isAtrasado() { return atrasado; }
    }

    public static class Producto {
        private final String sku, nombre, minutosLote, alergenos, estado;

        Producto(String sku, String nombre, String minutosLote, String alergenos, String estado) {
            this.sku = sku; this.nombre = nombre; this.minutosLote = minutosLote;
            this.alergenos = alergenos; this.estado = estado;
        }

        public String getSku() { return sku; }
        public String getNombre() { return nombre; }
        public String getMinutosLote() { return minutosLote; }
        public String getAlergenos() { return alergenos; }
        public String getEstado() { return estado; }
    }

    public static final List<FilaCola> COLA = List.of(
            new FilaCola("1", "P-103", true, "Galleta con Leche y Maní", "1", "Cambio rápido, 15 min", "50 min", "09:05", "11:00 alcanza"),
            new FilaCola("2", "P-101", false, "Galleta de Agua Clásica", "2", "Lavado profundo, 180 min", "120 min", "14:05", ""),
            new FilaCola("3", "P-104", false, "Galleta de Agua Integral", "1", "Cambio rápido, 15 min", "60 min", "15:20", ""),
            new FilaCola("4", "P-102", false, "Galleta con Leche", "2", "Cambio rápido, 15 min", "90 min", "17:05", ""));

    /** Pending orders (the plan date is 15-12-2026, so P-100 is late). */
    public static final List<Pedido> PEDIDOS_PENDIENTES = List.of(
            new Pedido("P-100", "Galleta con Leche", "1", "14-12-2026", "", "", "Pendiente", true),
            new Pedido("P-101", "Galleta de Agua Clásica", "2", "15-12-2026", "", "", "Pendiente", false),
            new Pedido("P-102", "Galleta con Leche", "2", "15-12-2026", "", "", "Pendiente", false),
            new Pedido("P-103", "Galleta con Leche y Maní", "1", "15-12-2026", "Sí", "11:00", "Pendiente", false),
            new Pedido("P-104", "Galleta de Agua Integral", "1", "15-12-2026", "", "", "Pendiente", false),
            new Pedido("P-105", "Galleta de Agua Clásica", "3", "16-12-2026", "", "", "Pendiente", false),
            new Pedido("P-106", "Galleta con Leche", "2", "16-12-2026", "Sí", "10:00", "Pendiente", false),
            new Pedido("P-107", "Galleta con Leche y Chocolate", "1", "17-12-2026", "", "", "Pendiente", false));

    /** Orders already in a confirmed plan; they only count in the total of the Pedidos tab. */
    public static final List<Pedido> PEDIDOS_PLANIFICADOS = List.of(
            new Pedido("P-098", "Galleta de Agua Clásica", "2", "14-12-2026", "", "", "Planificado", false),
            new Pedido("P-099", "Galleta con Leche", "1", "14-12-2026", "", "", "Planificado", false));

    /** Pending orders not yet in the shift queue (left list of the table). */
    public static final List<Pedido> FUERA_DE_LA_COLA = List.of(
            PEDIDOS_PENDIENTES.get(0), PEDIDOS_PENDIENTES.get(5), PEDIDOS_PENDIENTES.get(6), PEDIDOS_PENDIENTES.get(7));

    public static final List<Producto> PRODUCTOS = List.of(
            new Producto("GAL-001", "Galleta de Agua Clásica", "60 min", "Sin alérgenos", "Activo"),
            new Producto("GAL-002", "Galleta de Agua Integral", "60 min", "Gluten", "Activo"),
            new Producto("GAL-003", "Galleta con Leche", "45 min", "Leche", "Activo"),
            new Producto("GAL-004", "Galleta con Leche y Maní", "50 min", "Leche, Maní", "Activo"),
            new Producto("GAL-005", "Galleta con Leche y Chocolate", "45 min", "Leche", "Activo"),
            new Producto("GAL-006", "Galleta de Avena y Huevo", "55 min", "Huevo, Gluten", "Activo"),
            new Producto("GAL-007", "Galleta de Soya", "40 min", "Soya", "Desactivado"));

    public static final List<String> NOMBRES_ACTIVOS = List.of(
            "Galleta de Agua Clásica", "Galleta de Agua Integral", "Galleta con Leche",
            "Galleta con Leche y Maní", "Galleta con Leche y Chocolate", "Galleta de Avena y Huevo");
}

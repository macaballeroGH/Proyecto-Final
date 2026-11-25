package com.example.beautymanager.Servicio.servicioImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.beautymanager.Modelo.DTO.ActualizarProductoDTO;
import com.example.beautymanager.Modelo.DTO.AumentoMasivoPreciosDTO;
import com.example.beautymanager.Modelo.DTO.CrearProductoDTO;
import com.example.beautymanager.Modelo.DTO.DetalleAumentoMasivoDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerProductoDTO;
import com.example.beautymanager.Modelo.Entidad.ProductoEntity;
import com.example.beautymanager.Modelo.Enums.CarpetaArchivoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoProductoEnums;
import com.example.beautymanager.Repositorio.ProductoRepository;
import com.example.beautymanager.Servicio.ArchivoService;
import com.example.beautymanager.Servicio.AuditoriaService;
import com.example.beautymanager.Servicio.ProductoService;
import com.example.beautymanager.exception.BusinessException;

import jakarta.transaction.Transactional;

@Service
public class ProductoServiceImpl implements ProductoService {
    
    private final ProductoRepository productoRepository;

    private final ArchivoService archivoService;

    private final AuditoriaService auditoriaService;


    public ProductoServiceImpl(ProductoRepository productoRepository, ArchivoService archivoService, AuditoriaService auditoriaService){

        this.productoRepository = productoRepository;

        this.archivoService = archivoService;

        this.auditoriaService = auditoriaService;
    }

    //======================
    //Crear
    //======================
    @Override
    public ObtenerProductoDTO crearProducto(CrearProductoDTO crearProducto) {

        if(crearProducto == null) {
            throw new BusinessException("El producto no puede ser nulo");
        }

        if(crearProducto.getNombre() == null || crearProducto.getNombre().isBlank()) {
            throw new BusinessException("El nombre del producto es obligatorio");
        }

        String nombre = crearProducto.getNombre().trim();

        if(productoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BusinessException("Ya existe un producto con ese nombre");
        }

        if(crearProducto.getPrecio() == null || crearProducto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El precio del producto debe ser mayor a cero");
        }

        if(crearProducto.getStock() == null || crearProducto.getStock() < 0) {
            throw new BusinessException("Stock invalido");
        }

        ProductoEntity producto = new ProductoEntity();

        producto.setNombre(nombre);
        producto.setDescripcion(crearProducto.getDescripcion());
        producto.setPrecio(crearProducto.getPrecio());
        producto.setStock(crearProducto.getStock());

        if (crearProducto.getStock() == 0) {
            producto.setEstadoProducto(EstadoProductoEnums.SIN_STOCK);
        } else if (crearProducto.getEstado() == null) {
            producto.setEstadoProducto(EstadoProductoEnums.ACTIVO);
        } else {
            producto.setEstadoProducto(crearProducto.getEstado());
        }

        
ProductoEntity guardado =
    productoRepository.save(producto);

auditoriaService.registrarCambioSesion(
    "CREAR_PRODUCTO",
    "producto",
    guardado.getId(),
    "Se creó el producto: " + guardado.getNombre(),
    Map.of(),
    datosAuditoriaProducto(guardado)
);

return toMap(guardado);

    }

    //======================
    //Actualizar
    //======================
    @Transactional
    @Override
    public ObtenerProductoDTO actualizarProducto(Long id, ActualizarProductoDTO actualizarProducto) {

        //====================================
        //Buscar producto
        //====================================

        ProductoEntity producto = productoRepository
            .findById(id)
            .orElseThrow(() ->
                new BusinessException(
                    "Producto no encontrado"
                )
            );

        //====================================
        //Validar datos recibidos
        //====================================

        if (actualizarProducto == null) {

            throw new BusinessException(
                "Datos inválidos"
            );
        }

        //====================================
        //Guardar valores anteriores
        //====================================

        Map<String, Object> valoresAnteriores =
            datosAuditoriaProducto(producto);

        //====================================
        //Actualizar nombre
        //====================================

        if (
            actualizarProducto.getNombre() != null &&
            !actualizarProducto.getNombre().isBlank()
        ) {

            String nuevoNombre =
                actualizarProducto.getNombre().trim();

            if (
                !producto.getNombre()
                    .equalsIgnoreCase(nuevoNombre) &&
                productoRepository.existsByNombreIgnoreCase(
                    nuevoNombre
                )
            ) {

                throw new BusinessException(
                    "Ya existe un producto con ese nombre"
                );
            }

            producto.setNombre(nuevoNombre);
        }

        //====================================
        //Actualizar descripción
        //====================================

        if (
            actualizarProducto.getDescripcion() != null
        ) {

            producto.setDescripcion(
                actualizarProducto.getDescripcion().trim()
            );
        }

        //====================================
        //Actualizar precio
        //====================================

        if (
            actualizarProducto.getPrecio() != null
        ) {

            if (
                actualizarProducto.getPrecio()
                    .compareTo(BigDecimal.ZERO) <= 0
            ) {

                throw new BusinessException(
                    "Precio inválido"
                );
            }

            producto.setPrecio(
                actualizarProducto.getPrecio()
            );
        }

        //====================================
        //Actualizar stock
        //====================================

        if (
            actualizarProducto.getStock() != null
        ) {

            if (
                actualizarProducto.getStock() < 0
            ) {

                throw new BusinessException(
                    "Stock inválido"
                );
            }

            producto.setStock(
                actualizarProducto.getStock()
            );
        }

        //====================================
        //Actualizar estado
        //====================================

        if (
            actualizarProducto.getEstado() != null
        ) {

            producto.setEstadoProducto(
                actualizarProducto.getEstado()
            );
        }

        //====================================
        //Guardar producto actualizado
        //====================================

        ProductoEntity guardado =
            productoRepository.save(producto);

        //====================================
        //Registrar auditoría
        //====================================

        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_PRODUCTO",
            "producto",
            guardado.getId(),
            "Se actualizó el producto: "
                + guardado.getNombre(),
            valoresAnteriores,
            datosAuditoriaProducto(guardado)
        );

        //====================================
        //Devolver producto actualizado
        //====================================

        return toMap(guardado);
    }

    //=======================
    //Eliminar
    //=======================
    @Override
    public void eliminarProducto(Long id) {

        ProductoEntity producto = productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Producto no encontrado"));

        if(producto.getDetalleCompra() != null && !producto.getDetalleCompra().isEmpty()){
            throw new BusinessException("No se puede eliminar un producto con compras asociadas");
        }

        if (producto.getFoto() != null && !producto.getFoto().isBlank()) {
            archivoService.eliminarArchivo(producto.getFoto(), CarpetaArchivoEnums.PRODUCTOS);
        }

        productoRepository.delete(producto);
    }

    //=======================
    //Obtener por id
    //=======================
    @Override
    public ObtenerProductoDTO obtenerPorId(Long id) {

        ProductoEntity producto = productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Producto no encontrado"));

        return toMap(producto);
    }

    //=======================
    //Listar
    //=======================
    @Override
    public List<ObtenerProductoDTO> listarProducto() {
        
        return productoRepository.findAll().stream().map(this::toMap).toList();
    }

    //========================
    //Descontar stock
    //========================
    @Override
    @Transactional
    public void descontarStock(Long idProducto, Integer cantidad) {

        if(idProducto == null || idProducto <= 0){
            throw new BusinessException("ID de producto inválido");
        }

        if(cantidad == null || cantidad <= 0){
            throw new BusinessException("La cantidad debe ser mayor a cero");
        }

        //========================
        //Obtener producto bloqueado
        //========================
        ProductoEntity producto = productoRepository
            .buscarPorIdConBloqueo(idProducto)
            .orElseThrow(() ->
                new BusinessException("Producto no encontrado")
            );

        //========================
        //Validar estado
        //========================
        if(producto.getEstadoProducto() != EstadoProductoEnums.ACTIVO){
            throw new BusinessException(
                "El producto no está disponible para la venta: "
                + producto.getNombre()
            );
        }

        //========================
        //Validar stock
        //========================
        if(producto.getStock() == null ||
           producto.getStock() < cantidad){

            throw new BusinessException(
                "Stock insuficiente para el producto: "
                + producto.getNombre()
            );
        }

        //========================
        //Descontar unidades
        //========================
        int stockRestante = producto.getStock() - cantidad;

        producto.setStock(stockRestante);

        //========================
        //Actualizar estado
        //========================
        if(stockRestante == 0){

            producto.setEstadoProducto(
                EstadoProductoEnums.SIN_STOCK
            );
        }

        //========================
        //Guardar producto
        //========================
        productoRepository.save(producto);
    }
    
    //=========================
    //Aumentar stock
    //=========================
    @Override
    @Transactional
    public void aumentarStock(Long idProducto, Integer cantidad) {

        ProductoEntity producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new BusinessException("Producto no encontrado"));

        if(cantidad == null || cantidad <= 0){
            throw new BusinessException("Cantidad invalida");
        }

        producto.setStock(producto.getStock() + cantidad);

        productoRepository.save(producto);
    }

    //=======================
    //Actualizar foto
    //=======================
    @Override
    @Transactional
    public void actualizarFotoProducto(Long idProducto, MultipartFile foto) {

        if (idProducto == null || idProducto <= 0) {
            throw new BusinessException("ID de producto inválido");
        }

        if (foto == null || foto.isEmpty()) {
            throw new BusinessException("La fotografía es obligatoria");
        }

        ProductoEntity producto = productoRepository.findById(idProducto)
            .orElseThrow(() -> new BusinessException("Producto no encontrado"));

        String fotoAnterior = producto.getFoto();

        String nombreArchivo = archivoService.guardarArchivo(foto, CarpetaArchivoEnums.PRODUCTOS);

        producto.setFoto(nombreArchivo);
        productoRepository.save(producto);

        if (fotoAnterior != null && !fotoAnterior.isBlank()) {
            archivoService.eliminarArchivo(fotoAnterior, CarpetaArchivoEnums.PRODUCTOS);
        }
    }

    //=======================
    //Eliminar foto
    //=======================
    @Override
    @Transactional
    public void eliminarFotoProducto(Long idProducto) {

        if (idProducto == null || idProducto <= 0) {
            throw new BusinessException("ID de producto inválido");
        }

        ProductoEntity producto = productoRepository.findById(idProducto)
            .orElseThrow(() -> new BusinessException("Producto no encontrado"));

        if (producto.getFoto() == null || producto.getFoto().isBlank()) {
            throw new BusinessException("El producto no tiene una fotografía");
        }

        archivoService.eliminarArchivo(producto.getFoto(), CarpetaArchivoEnums.PRODUCTOS);

        producto.setFoto(null);
        productoRepository.save(producto);
    }

    @Override
    public ObtenerProductoDTO toMap(ProductoEntity producto) {

        ObtenerProductoDTO obtenerProductoDTO = new ObtenerProductoDTO();

        obtenerProductoDTO.setIdProducto(producto.getId());
        obtenerProductoDTO.setNombre(producto.getNombre());
        obtenerProductoDTO.setDescripcion(producto.getDescripcion()); 
        obtenerProductoDTO.setFoto(archivoService.obtenerRutaArchivo(producto.getFoto(), CarpetaArchivoEnums.PRODUCTOS));
        obtenerProductoDTO.setPrecio(producto.getPrecio());
        obtenerProductoDTO.setStock(producto.getStock());
        obtenerProductoDTO.setEstadoProducto(producto.getEstadoProducto());

        return obtenerProductoDTO;
    }


    //========================================
    //Validar solicitud de aumento masivo
    //========================================

    private List<Long> validarAumentoMasivo(
        AumentoMasivoPreciosDTO datos
    ) {

        if (
            datos == null ||
            datos.getPorcentaje() == null
        ) {
            throw new BusinessException(
                "Ingresá un porcentaje de aumento"
            );
        }

        BigDecimal porcentaje = datos.getPorcentaje();

        if (
            porcentaje.compareTo(BigDecimal.ZERO) <= 0 ||
            porcentaje.compareTo(new BigDecimal("1000")) > 0
        ) {
            throw new BusinessException(
                "El porcentaje debe ser mayor que cero y no superar 1000%"
            );
        }

        if (
            datos.getIdsProductos() == null ||
            datos.getIdsProductos().isEmpty()
        ) {
            throw new BusinessException(
                "Seleccioná al menos un producto"
            );
        }

        TreeSet<Long> ids = new TreeSet<>();

        for (Long id : datos.getIdsProductos()) {

            if (id == null || id <= 0) {
                throw new BusinessException(
                    "La selección contiene un producto inválido"
                );
            }

            if (!ids.add(id)) {
                throw new BusinessException(
                    "La selección contiene productos duplicados"
                );
            }
        }

        return new ArrayList<>(ids);
    }

    //========================================
    //Calcular el nuevo precio
    //========================================

    private BigDecimal calcularPrecioAumentado(
        BigDecimal precioActual,
        BigDecimal porcentaje
    ) {

        if (
            precioActual == null ||
            precioActual.compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new BusinessException(
                "Se encontró un producto con precio inválido"
            );
        }

        BigDecimal factor =
            new BigDecimal("100").add(porcentaje);

        return precioActual
            .multiply(factor)
            .divide(
                new BigDecimal("100"),
                2,
                RoundingMode.HALF_UP
            );
    }

    //========================================
    //Previsualizar sin modificar precios
    //========================================

    @Override
    public List<DetalleAumentoMasivoDTO>
        previsualizarAumentoMasivo(
            AumentoMasivoPreciosDTO datos
        ) {

        List<Long> ids = validarAumentoMasivo(datos);

        List<ProductoEntity> productos =
            productoRepository.findAllById(ids);

        if (productos.size() != ids.size()) {
            throw new BusinessException(
                "Uno o más productos ya no existen"
            );
        }

        productos.sort(
            Comparator.comparing(ProductoEntity::getId)
        );

        List<DetalleAumentoMasivoDTO> resultado =
            new ArrayList<>();

        for (ProductoEntity producto : productos) {

            BigDecimal anterior = producto.getPrecio();

            BigDecimal nuevo = calcularPrecioAumentado(
                anterior,
                datos.getPorcentaje()
            );

            resultado.add(
                new DetalleAumentoMasivoDTO(
                    producto.getId(),
                    producto.getNombre(),
                    anterior,
                    nuevo
                )
            );
        }

        return resultado;
    }

    //========================================
    //Aplicar aumento en una transacción
    //========================================

    @Override
    @Transactional
    public List<DetalleAumentoMasivoDTO>
        aplicarAumentoMasivo(
            AumentoMasivoPreciosDTO datos
        ) {

        List<Long> ids = validarAumentoMasivo(datos);

        Map<Long, BigDecimal> preciosEsperados =
            datos.getPreciosEsperados();

        if (
            preciosEsperados == null ||
            preciosEsperados.size() != ids.size()
        ) {
            throw new BusinessException(
                "Debés previsualizar los precios antes de confirmar"
            );
        }

        List<ProductoEntity> productos =
            new ArrayList<>();

        List<DetalleAumentoMasivoDTO> resultado =
            new ArrayList<>();

        //====================================
        //Guardar precios originales
        //para la auditoría
        //====================================

        Map<Long, BigDecimal> preciosAnteriores =
            new LinkedHashMap<>();

        for (Long id : ids) {

            //====================================
            //Bloquear producto
            //====================================

            //Bloqueo de fila para evitar cambios
            //simultáneos mientras se aplica el aumento.

            ProductoEntity producto =
                productoRepository
                    .buscarPorIdConBloqueo(id)
                    .orElseThrow(() -> new BusinessException(
                        "Producto no encontrado: " + id
                    ));

            BigDecimal anterior = producto.getPrecio();

            BigDecimal esperado = preciosEsperados.get(id);

            //====================================
            //Validar precio previsualizado
            //====================================

            if (
                anterior == null ||
                esperado == null ||
                anterior.compareTo(esperado) != 0
            ) {
                throw new BusinessException(
                    "El precio de " + producto.getNombre()
                    + " cambió. Volvé a previsualizar el aumento."
                );
            }

            //====================================
            //Guardar precio anterior
            //====================================

            preciosAnteriores.put(
                producto.getId(),
                anterior
            );

            //====================================
            //Calcular nuevo precio
            //====================================

            BigDecimal nuevo = calcularPrecioAumentado(
                anterior,
                datos.getPorcentaje()
            );

            producto.setPrecio(nuevo);

            productos.add(producto);

            resultado.add(
                new DetalleAumentoMasivoDTO(
                    producto.getId(),
                    producto.getNombre(),
                    anterior,
                    nuevo
                )
            );
        }

        //====================================
        //Guardar modificaciones
        //====================================

        //Todas las modificaciones se guardan
        //dentro de la misma transacción.

        productoRepository.saveAll(productos);

        //====================================
        //Registrar auditoría de cada producto
        //====================================

        for (ProductoEntity producto : productos) {

            BigDecimal precioAnterior =
                preciosAnteriores.get(producto.getId());

            BigDecimal precioNuevo =
                producto.getPrecio();

            //No registrar modificaciones
            //cuando el precio permanece igual.

            if (
                precioAnterior == null ||
                precioNuevo == null ||
                precioAnterior.compareTo(precioNuevo) == 0
            ) {
                continue;
            }

            //====================================
            //Auditar aumento aplicado
            //====================================

            auditoriaService.registrarCambioSesion(
                "ACTUALIZAR_PRECIO_MASIVO",
                "producto",
                producto.getId(),
                "Se aplicó un aumento masivo del "
                    + datos.getPorcentaje().toPlainString()
                    + "% al producto: "
                    + producto.getNombre(),
                Map.of(
                    "precio", precioAnterior
                ),
                Map.of(
                    "precio", precioNuevo,
                    "porcentajeAplicado",
                    datos.getPorcentaje()
                )
            );
        }

        //====================================
        //Devolver resultados
        //====================================

        return resultado;
    }


    //========================================
    //Datos auditables del producto
    //========================================

    private Map<String, Object> datosAuditoriaProducto(
        ProductoEntity producto
    ) {

        Map<String, Object> datos =
            new LinkedHashMap<>();

        datos.put("nombre", producto.getNombre());

        datos.put(
            "descripcion",
            producto.getDescripcion()
        );

        datos.put("precio", producto.getPrecio());

        datos.put("stock", producto.getStock());

        datos.put(
            "estado",
            producto.getEstadoProducto()
        );

        return datos;
    }

}

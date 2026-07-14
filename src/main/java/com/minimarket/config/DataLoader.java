package com.minimarket.config;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;

/**
 * Cargador de datos de prueba para la aplicación Minimarket.
 * Se ejecuta automáticamente al iniciar la aplicación si la BD está vacía.
 */
@Configuration
public class DataLoader implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private InventarioRepository inventarioRepository;
    
    @Autowired
    private VentaRepository ventaRepository;
    
    @Autowired
    private DetalleVentaRepository detalleVentaRepository;
    
    @Autowired
    private CarritoRepository carritoRepository;

    @Override
    public void run(String... args) throws Exception {
        // Solo cargar datos si no existen usuarios aún
        if (usuarioRepository.count() == 0) {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            
            // Crear roles
            Rol adminRole = new Rol("ADMIN");
            rolRepository.save(adminRole);
            
            Rol userRole = new Rol("USER");
            rolRepository.save(userRole);
            
            Rol vendedorRole = new Rol("VENDEDOR");
            rolRepository.save(vendedorRole);
            
            // Crear usuarios
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(encoder.encode("admin123"));
            Set<Rol> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            admin.setRoles(adminRoles);
            usuarioRepository.save(admin);
            
            Usuario user1 = new Usuario();
            user1.setUsername("user1");
            user1.setPassword(encoder.encode("user123"));
            Set<Rol> userRoles = new HashSet<>();
            userRoles.add(userRole);
            user1.setRoles(userRoles);
            usuarioRepository.save(user1);
            
            // Crear categorías
            Categoria lacteos = new Categoria();
            lacteos.setNombre("Lacteos");
            categoriaRepository.save(lacteos);
            
            Categoria bebidas = new Categoria();
            bebidas.setNombre("Bebidas");
            categoriaRepository.save(bebidas);
            
            Categoria alimentos = new Categoria();
            alimentos.setNombre("Alimentos");
            categoriaRepository.save(alimentos);
            
            // Crear productos
            Producto leche = new Producto();
            leche.setNombre("Leche");
            leche.setPrecio(2500.0);
            leche.setStock(100);
            leche.setCategoria(lacteos);
            productoRepository.save(leche);
            
            Producto queso = new Producto();
            queso.setNombre("Queso");
            queso.setPrecio(3500.0);
            queso.setStock(50);
            queso.setCategoria(lacteos);
            productoRepository.save(queso);
            
            Producto yogurt = new Producto();
            yogurt.setNombre("Yogurt");
            yogurt.setPrecio(2000.0);
            yogurt.setStock(75);
            yogurt.setCategoria(lacteos);
            productoRepository.save(yogurt);
            
            Producto jugo = new Producto();
            jugo.setNombre("Jugo Natural");
            jugo.setPrecio(1500.0);
            jugo.setStock(200);
            jugo.setCategoria(bebidas);
            productoRepository.save(jugo);
            
            Producto cafe = new Producto();
            cafe.setNombre("Cafe");
            cafe.setPrecio(4000.0);
            cafe.setStock(120);
            cafe.setCategoria(bebidas);
            productoRepository.save(cafe);
            
            Producto pan = new Producto();
            pan.setNombre("Pan");
            pan.setPrecio(1200.0);
            pan.setStock(300);
            pan.setCategoria(alimentos);
            productoRepository.save(pan);
            
            Producto arroz = new Producto();
            arroz.setNombre("Arroz");
            arroz.setPrecio(5000.0);
            arroz.setStock(100);
            arroz.setCategoria(alimentos);
            productoRepository.save(arroz);
            
            // Crear movimientos de inventario
            Inventario mov1 = new Inventario();
            mov1.setCantidad(50);
            mov1.setFechaMovimiento(new Date());
            mov1.setTipoMovimiento("Entrada");
            mov1.setProducto(leche);
            inventarioRepository.save(mov1);
            
            Inventario mov2 = new Inventario();
            mov2.setCantidad(30);
            mov2.setFechaMovimiento(new Date());
            mov2.setTipoMovimiento("Entrada");
            mov2.setProducto(queso);
            inventarioRepository.save(mov2);
            
            Inventario mov3 = new Inventario();
            mov3.setCantidad(25);
            mov3.setFechaMovimiento(new Date());
            mov3.setTipoMovimiento("Salida");
            mov3.setProducto(leche);
            inventarioRepository.save(mov3);
            
            // Crear ventas
            Venta venta1 = new Venta();
            venta1.setFecha(new Date());
            venta1.setUsuario(admin);
            ventaRepository.save(venta1);
            
            Venta venta2 = new Venta();
            venta2.setFecha(new Date());
            venta2.setUsuario(admin);
            ventaRepository.save(venta2);
            
            // Crear detalles de venta
            DetalleVenta detalle1 = new DetalleVenta();
            detalle1.setCantidad(2);
            detalle1.setPrecio(2500.0);
            detalle1.setProducto(leche);
            detalle1.setVenta(venta1);
            detalleVentaRepository.save(detalle1);
            
            DetalleVenta detalle2 = new DetalleVenta();
            detalle2.setCantidad(3);
            detalle2.setPrecio(1500.0);
            detalle2.setProducto(jugo);
            detalle2.setVenta(venta1);
            detalleVentaRepository.save(detalle2);
            
            DetalleVenta detalle3 = new DetalleVenta();
            detalle3.setCantidad(1);
            detalle3.setPrecio(4000.0);
            detalle3.setProducto(cafe);
            detalle3.setVenta(venta2);
            detalleVentaRepository.save(detalle3);
            
            DetalleVenta detalle4 = new DetalleVenta();
            detalle4.setCantidad(5);
            detalle4.setPrecio(1200.0);
            detalle4.setProducto(pan);
            detalle4.setVenta(venta2);
            detalleVentaRepository.save(detalle4);
            
            // Crear items del carrito
            Carrito carrito1 = new Carrito();
            carrito1.setCantidad(1);
            carrito1.setProducto(leche);
            carrito1.setUsuario(user1);
            carritoRepository.save(carrito1);
            
            Carrito carrito2 = new Carrito();
            carrito2.setCantidad(2);
            carrito2.setProducto(jugo);
            carrito2.setUsuario(user1);
            carritoRepository.save(carrito2);
            
            Carrito carrito3 = new Carrito();
            carrito3.setCantidad(1);
            carrito3.setProducto(cafe);
            carrito3.setUsuario(user1);
            carritoRepository.save(carrito3);
            
            System.out.println("✅ Datos de prueba cargados correctamente");
            System.out.println("   - Usuario admin / admin123");
            System.out.println("   - Usuario user1 / user123");
        }
    }
}

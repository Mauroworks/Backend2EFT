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
import com.minimarket.entity.Sucursal;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.SucursalRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;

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

    @Autowired
    private SucursalRepository sucursalRepository;

    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepository.count() == 0) {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            Rol adminRole = new Rol("ADMINISTRADOR");
            rolRepository.save(adminRole);

            Rol cajeroRole = new Rol("CAJERO");
            rolRepository.save(cajeroRole);

            Rol clienteRole = new Rol("CLIENTE");
            rolRepository.save(clienteRole);

            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(encoder.encode("admin123"));
            Set<Rol> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            admin.setRoles(adminRoles);
            usuarioRepository.save(admin);

            Usuario cajero1 = new Usuario();
            cajero1.setUsername("cajero1");
            cajero1.setPassword(encoder.encode("cajero123"));
            Set<Rol> cajeroRoles = new HashSet<>();
            cajeroRoles.add(cajeroRole);
            cajero1.setRoles(cajeroRoles);
            usuarioRepository.save(cajero1);

            Usuario cliente1 = new Usuario();
            cliente1.setUsername("cliente1");
            cliente1.setPassword(encoder.encode("cliente123"));
            Set<Rol> clienteRoles = new HashSet<>();
            clienteRoles.add(clienteRole);
            cliente1.setRoles(clienteRoles);
            usuarioRepository.save(cliente1);

            Sucursal sucursalCentro = new Sucursal();
            sucursalCentro.setNombre("Minimarket Centro");
            sucursalCentro.setDireccion("Av. Principal 123, Santiago");
            sucursalCentro.setTelefono("+56912345678");
            sucursalRepository.save(sucursalCentro);

            Sucursal sucursalNorte = new Sucursal();
            sucursalNorte.setNombre("Minimarket Norte");
            sucursalNorte.setDireccion("Calle Norte 456, Valparaíso");
            sucursalNorte.setTelefono("+56987654321");
            sucursalRepository.save(sucursalNorte);

            Categoria lacteos = new Categoria();
            lacteos.setNombre("Lacteos");
            categoriaRepository.save(lacteos);

            Categoria bebidas = new Categoria();
            bebidas.setNombre("Bebidas");
            categoriaRepository.save(bebidas);

            Categoria alimentos = new Categoria();
            alimentos.setNombre("Alimentos");
            categoriaRepository.save(alimentos);

            Categoria limpieza = new Categoria();
            limpieza.setNombre("Limpieza");
            categoriaRepository.save(limpieza);

            Producto leche = new Producto();
            leche.setNombre("Leche");
            leche.setPrecio(2500.0);
            leche.setStock(100);
            leche.setCategoria(lacteos);
            leche.setSucursal(sucursalCentro);
            productoRepository.save(leche);

            Producto queso = new Producto();
            queso.setNombre("Queso");
            queso.setPrecio(3500.0);
            queso.setStock(50);
            queso.setCategoria(lacteos);
            queso.setSucursal(sucursalCentro);
            productoRepository.save(queso);

            Producto yogurt = new Producto();
            yogurt.setNombre("Yogurt");
            yogurt.setPrecio(2000.0);
            yogurt.setStock(75);
            yogurt.setCategoria(lacteos);
            yogurt.setSucursal(sucursalNorte);
            productoRepository.save(yogurt);

            Producto jugo = new Producto();
            jugo.setNombre("Jugo Natural");
            jugo.setPrecio(1500.0);
            jugo.setStock(200);
            jugo.setCategoria(bebidas);
            jugo.setSucursal(sucursalCentro);
            productoRepository.save(jugo);

            Producto cafe = new Producto();
            cafe.setNombre("Cafe");
            cafe.setPrecio(4000.0);
            cafe.setStock(120);
            cafe.setCategoria(bebidas);
            cafe.setSucursal(sucursalNorte);
            productoRepository.save(cafe);

            Producto pan = new Producto();
            pan.setNombre("Pan");
            pan.setPrecio(1200.0);
            pan.setStock(300);
            pan.setCategoria(alimentos);
            pan.setSucursal(sucursalCentro);
            productoRepository.save(pan);

            Producto arroz = new Producto();
            arroz.setNombre("Arroz");
            arroz.setPrecio(5000.0);
            arroz.setStock(100);
            arroz.setCategoria(alimentos);
            arroz.setSucursal(sucursalNorte);
            productoRepository.save(arroz);

            Producto detergente = new Producto();
            detergente.setNombre("Detergente");
            detergente.setPrecio(1800.0);
            detergente.setStock(150);
            detergente.setCategoria(limpieza);
            detergente.setSucursal(sucursalCentro);
            productoRepository.save(detergente);

            Producto jabon = new Producto();
            jabon.setNombre("Jabon");
            jabon.setPrecio(900.0);
            jabon.setStock(200);
            jabon.setCategoria(limpieza);
            jabon.setSucursal(sucursalNorte);
            productoRepository.save(jabon);

            Producto gaseosa = new Producto();
            gaseosa.setNombre("Gaseosa Cola");
            gaseosa.setPrecio(1200.0);
            gaseosa.setStock(180);
            gaseosa.setCategoria(bebidas);
            gaseosa.setSucursal(sucursalCentro);
            productoRepository.save(gaseosa);

            Producto fideos = new Producto();
            fideos.setNombre("Fideos");
            fideos.setPrecio(1500.0);
            fideos.setStock(250);
            fideos.setCategoria(alimentos);
            fideos.setSucursal(sucursalNorte);
            productoRepository.save(fideos);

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

            Inventario mov4 = new Inventario();
            mov4.setCantidad(40);
            mov4.setFechaMovimiento(new Date());
            mov4.setTipoMovimiento("Entrada");
            mov4.setProducto(jugo);
            inventarioRepository.save(mov4);

            Inventario mov5 = new Inventario();
            mov5.setCantidad(15);
            mov5.setFechaMovimiento(new Date());
            mov5.setTipoMovimiento("Salida");
            mov5.setProducto(cafe);
            inventarioRepository.save(mov5);

            Venta venta1 = new Venta();
            venta1.setFecha(new Date());
            venta1.setUsuario(admin);
            ventaRepository.save(venta1);

            Venta venta2 = new Venta();
            venta2.setFecha(new Date());
            venta2.setUsuario(cajero1);
            ventaRepository.save(venta2);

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

            Carrito carrito1 = new Carrito();
            carrito1.setCantidad(1);
            carrito1.setProducto(leche);
            carrito1.setUsuario(cliente1);
            carritoRepository.save(carrito1);

            Carrito carrito2 = new Carrito();
            carrito2.setCantidad(2);
            carrito2.setProducto(jugo);
            carrito2.setUsuario(cliente1);
            carritoRepository.save(carrito2);

            Carrito carrito3 = new Carrito();
            carrito3.setCantidad(1);
            carrito3.setProducto(cafe);
            carrito3.setUsuario(cliente1);
            carritoRepository.save(carrito3);

            System.out.println("=== Datos de prueba cargados ===");
            System.out.println("   Roles: ADMINISTRADOR, CAJERO, CLIENTE");
            System.out.println("   Usuarios: admin/admin123, cajero1/cajero123, cliente1/cliente123");
            System.out.println("   Sucursales: Minimarket Centro, Minimarket Norte");
            System.out.println("   Productos: 10 items en 4 categorias");
        }
    }
}

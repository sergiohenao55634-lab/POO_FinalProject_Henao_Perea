# ProyectoPoo
# Video Game Store

Sistema de gestión interno para una tienda de videojuegos, hecho en Java con arquitectura por capas (`ui`, `domain`, `data`).

## Integrantes

| Nombre | Código |
|--------|--------|
| Sergio Alejandro Henao Caicedo| 55634 |
| Jose Luis Perea Martinez | 48835|

## Descripción general

Aplicación de uso interno para los empleados de una tienda de videojuegos. Permite administrar el catálogo y el inventario (videojuegos, consolas y accesorios), registrar empleados y clientes, registrar y anular ventas, y consultar listados e ingresos. Incluye un componente de apoyo a decisiones (`Recommender`) que sugiere qué productos reabastecer y qué videojuegos recomendar a un cliente según su historial de compras.

El estado completo del sistema se guarda con archivos serializados (`ObjectOutputStream` / `ObjectInputStream`) y los productos se pueden exportar a CSV.

## Estructura del proyecto

```
src/
├── Main.java
├── ui/        ConsoleMenu
├── domain/    Product, VideoGame, Console, Accessory, Employee,
│              Customer, SaleItem, Sale, Store, Recommender
└── data/      FileManager, CsvExporter
```

## Instrucciones para ejecutar

Requisito: Java 25 (OpenJDK 25). Desde la raíz del proyecto, en PowerShell:

```bash
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

## Ejemplo de entrada/salida

Registro de un videojuego desde el menú de productos:

```
Product type: 1) Video game  2) Console  3) Accessory
Type: 1
Code: 55634
Name: halo
Base price: 3500
Initial stock: 6
Platform (for example PC, PS5): xbox
Genre (for example Action, RPG): action
Age rating: 16
Release year: 2004
Product registered: [55634] Video Game - halo - $2800,00 - Stock: 6
```

El precio base es 3500, pero el producto muestra 2800: el videojuego tiene 5 años o más y recibe 20% de descuento. Cada tipo de producto calcula su precio final con su propia regla (polimorfismo).

Registro de una venta:

```
New sale S-0001. Add products (blank code to finish).
Product code: 55634
halo - $2800,00 - available: 6
Quantity: 2
Product code:
Sale S-0001 - 2026-11-28 - alejanro henao - Total: $5600,00
   halo (55634) x2 @ $2800,00 = $5600,00
Confirm sale? (y/n): y
```

Listado del catálogo después de la venta (el stock bajó de 6 a 4):

```
CODE     CATEGORY    NAME                             BASE       SALE  STOCK
55634    Video Game  halo                          3500,00    2800,00      4
         Platform: xbox | Genre: action | Age: 16+ | Year: 2004 | old game discount
1 product(s).
```

Anulación de la venta (el stock vuelve a 6 y la venta queda en el historial):

```
Cancel this sale and return the units to stock? (y/n): y
Sale cancelled. It stays in the history.
```

## Reglas de negocio

- **Descuentos por tipo de producto (polimorfismo):**
  - `VideoGame`: 20% si salió hace 5 años o más.
  - `Console`: 15% si es reacondicionada.
  - `Accessory`: 10% si hay 20 o más unidades en stock.
- Una venta necesita al menos un producto, un empleado activo y stock suficiente. Si algo falla, no se descuenta nada.
- Al registrar una venta se descuenta el stock; al anularla, se devuelve.
- El precio de cada línea de venta se guarda al momento de la venta y no cambia aunque el producto cambie de precio después.
- El cliente es opcional en una venta (comprador anónimo).

## Operaciones permitidas (CRUD) y restricciones

| Entidad | Operaciones | Restricción |
|---------|-------------|-------------|
| Product | Registrar, buscar, listar, modificar nombre y precio, ajustar stock, desactivar/activar, eliminar | Solo se elimina si no tiene ventas. Con historial se desactiva. El código es único e inmodificable. |
| Employee | Registrar, buscar, listar, modificar nombre, desactivar/activar, eliminar | Solo se elimina sin ventas. Con historial se desactiva. Un empleado inactivo no puede registrar ventas. |
| Customer | Registrar, buscar, listar, modificar nombre, correo y teléfono, desactivar/activar, eliminar | Solo se elimina sin ventas. Con historial se desactiva. Correo y teléfono se validan. Es opcional en una venta. |
| Sale | Registrar, buscar, listar, anular | No se modifica ni se elimina: se anula, se devuelve el stock y queda en el historial. |

## Apoyo a decisiones

La clase `Recommender` usa el historial de ventas, sin librerías externas:

- **Reabastecimiento:** sugiere productos activos con poco stock (5 o menos) o que se venden más rápido de lo que tienen, ordenados por unidades vendidas, con la cantidad sugerida a pedir.
- **Recomendación para un cliente:** detecta su plataforma y género favoritos según sus compras y recomienda videojuegos disponibles que aún no ha comprado. Si no tiene compras, recomienda los más vendidos.
- **Por género o plataforma:** lista los videojuegos disponibles de un género o plataforma, los más vendidos primero.

## Persistencia y exportación

- **Guardar y cargar:** la opción *Save / Load* del menú guarda la tienda completa (productos, empleados, clientes y ventas) en un archivo serializado y la recupera en la siguiente ejecución.
- **Exportar CSV:** la opción *Export CSV* genera un archivo con encabezados `code,category,name,base_price,sale_price,stock,active`.

## Diagrama de clases

```mermaid
classDiagram
    class Product {
        <<abstract>>
        -String code
        -String name
        -double price
        -int stock
        -boolean active
        +isAvailable() boolean
        +addStock(int quantity) void
        +removeStock(int quantity) void
        +deactivate() void
        +calculateSalePrice() double
        +getCategory() String
    }
    class VideoGame {
        -String platform
        -String genre
        -int ageRating
        -int releaseYear
        +isOldGame() boolean
        +isAllowedForAge(int age) boolean
        +calculateSalePrice() double
    }
    class Console {
        -String brand
        -int storageGb
        -boolean refurbished
        +calculateSalePrice() double
    }
    class Accessory {
        -String type
        -String compatiblePlatform
        -boolean wireless
        +isOnClearance() boolean
        +calculateSalePrice() double
    }
    class Employee {
        -String employeeId
        -String fullName
        -boolean active
        +deactivate() void
    }
    class Customer {
        -String customerId
        -String fullName
        -String email
        -String phone
        -boolean active
        +setEmail(String email) void
        +setPhone(String phone) void
        +deactivate() void
    }
    class SaleItem {
        -int quantity
        -double unitPrice
        +getSubtotal() double
    }
    class Sale {
        -String saleId
        -LocalDateTime dateTime
        -boolean registered
        -boolean cancelled
        +addItem(Product product, int quantity) void
        +calculateTotal() double
    }
    class Store {
        -String name
        -String location
        +addProduct(Product product) void
        +registerSale(Sale sale) void
        +cancelSale(String saleId) void
        +calculateTotalRevenue() double
    }
    class Recommender {
        <<utility>>
        +suggestRestock(Store store, int days)$ List
        +recommendForCustomer(Store store, Customer customer, int limit)$ List
        +bestSellingGames(Store store, int limit)$ List
    }

    Product <|-- VideoGame
    Product <|-- Console
    Product <|-- Accessory
    Store "1" *-- "0..*" Product
    Store "1" *-- "0..*" Employee
    Store "1" *-- "0..*" Customer
    Store "1" *-- "0..*" Sale
    Sale "1" *-- "1..*" SaleItem
    Sale "0..*" --> "1" Employee
    Sale "0..*" --> "0..1" Customer
    SaleItem "0..*" --> "1" Product
    Recommender ..> Store : reads
    Recommender ..> Customer : reads
```
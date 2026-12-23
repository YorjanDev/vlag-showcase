-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Dec 23, 2026 at 02:08 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `restaurantecomandas`
--

-- --------------------------------------------------------

--
-- Table structure for table `categoria`
--

CREATE TABLE `categoria` (
  `id_categoria` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `categoria`
--

INSERT INTO `categoria` (`id_categoria`, `nombre`, `descripcion`) VALUES
(1, 'Platillos Principales', NULL),
(2, 'Entradas', NULL),
(3, 'Bebidas', NULL),
(4, 'Postres', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `detalle_pedido`
--

CREATE TABLE `detalle_pedido` (
  `id_detalle` int(11) NOT NULL,
  `id_pedido` int(11) NOT NULL,
  `id_producto` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL DEFAULT 1,
  `precio_unitario_usd` decimal(10,2) NOT NULL,
  `notas` varchar(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `detalle_pedido`
--

INSERT INTO `detalle_pedido` (`id_detalle`, `id_pedido`, `id_producto`, `cantidad`, `precio_unitario_usd`, `notas`) VALUES
(1, 1, 5, 1, 15.00, ''),
(2, 1, 6, 1, 4.50, 'hola'),
(3, 2, 6, 5, 4.50, ''),
(4, 2, 5, 3, 15.00, ''),
(5, 3, 5, 2, 15.00, '');

-- --------------------------------------------------------

--
-- Table structure for table `empleado`
--

CREATE TABLE `empleado` (
  `id_empleado` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(20) DEFAULT NULL,
  `cedula_empleado` varchar(20) NOT NULL,
  `direccion` varchar(150) DEFAULT NULL,
  `usuario` varchar(50) NOT NULL,
  `contrasena` varchar(255) NOT NULL,
  `rol` varchar(30) NOT NULL,
  `estado` varchar(20) DEFAULT 'Activo'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `empleado`
--

INSERT INTO `empleado` (`id_empleado`, `nombre`, `telefono`, `cedula_empleado`, `direccion`, `usuario`, `contrasena`, `rol`, `estado`) VALUES
(1, 'Administrador Vegalia', '0414-0000000', 'V-00000000', 'Local Vegalia', 'admin', '$2a$12$nzDiAUFJql8dxj6z8oa7yeu1/BI7M2jcrFGq8qbg3i9sZGZOo1Ve2', 'Administrador', 'Activo'),
(2, 'Jose gonzales', '04146548714', '3158543/', 'av 6 calle 49 av 40 ', 'jose', '$2a$12$nzDiAUFJql8dxj6z8oa7yeu1/BI7M2jcrFGq8qbg3i9sZGZOo1Ve2', 'empleado', 'Activo'),
(3, 'neyris', '04146825843', '32384268', 'sur america', 'neyris', '$2a$12$w3NRq1rGEraHMALiMhn2MuEHSYh2PEsjMvqvTtelEnuC7pfYyJRmW', 'empleado', 'Activo'),
(8, 'abraham', '33333333', '3333333', 'la comuna', 'abraham', '$2a$12$6RnY6lt/3FqvUZQTEQznGe0jeg7Ro.P2c8/JXMeqn4Ix3bv50cYAu', 'Mesero', 'Activo'),
(10, 'Prueba1', '333333', '3242424', 'Barrio la matanzera', 'Prueba1', '$2a$12$9NCPk.VCrQz2enH.vyU0KO0P4ecEqjWfaEBIkeF0ipW3iDEeqg4/m', 'Administrador', 'Activo'),
(11, 'Prueba2', '44444444', '33333333', 'chamarreta', 'prueba2', '$2a$12$i9c6Y9anhVuiam1dJX/Ox.TrSHQDxnjLHiSrhLri.tj5NMvNugalu', 'Administrador', 'Activo'),
(12, 'Prueba3', '33333333', '7777777', 'altos del sol amado', 'Prueba3', '$2a$12$6aoVfUAu9tJOTSsAycOMGu0JjGxP.gYbpagnwMyjulHPxSHTI5TAi', 'Cocina', 'Activo'),
(13, 'prueba4', '66666666', '5555555', 'sierra maestra', 'prueba4', '$2a$12$0f.VXzg6rOMiWnFJLgUM7OpSY9.7apz5yx.q5p/ONxXtwLM2B2Kam', 'Administrador', 'Activo');

-- --------------------------------------------------------

--
-- Table structure for table `factura`
--

CREATE TABLE `factura` (
  `id_factura` int(11) NOT NULL,
  `id_pedido` int(11) NOT NULL,
  `id_tasa` int(11) NOT NULL,
  `fecha_pago` datetime DEFAULT current_timestamp(),
  `total_usd` decimal(10,2) NOT NULL,
  `total_bs` decimal(14,2) NOT NULL,
  `metodo_pago` varchar(50) NOT NULL,
  `estado_pago` varchar(20) DEFAULT 'Pagado'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `factura`
--

INSERT INTO `factura` (`id_factura`, `id_pedido`, `id_tasa`, `fecha_pago`, `total_usd`, `total_bs`, `metodo_pago`, `estado_pago`) VALUES
(1, 1, 2, '2026-10-28 01:10:51', 22.62, 19124.08, 'Punto de Venta', 'Pagado');

-- --------------------------------------------------------

--
-- Table structure for table `gestion_cliente`
--

CREATE TABLE `gestion_cliente` (
  `id_cliente` int(11) NOT NULL,
  `nombre` varchar(15) NOT NULL,
  `apellido` varchar(15) NOT NULL,
  `cedula` int(20) NOT NULL,
  `direccion` varchar(50) NOT NULL,
  `telefono` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `gestion_cliente`
--

INSERT INTO `gestion_cliente` (`id_cliente`, `nombre`, `apellido`, `cedula`, `direccion`, `telefono`) VALUES
(1, 'robin', 'perezoso', 32435568, 'en el corazon de valeria', ''),
(2, 'Robin', 'Leon', 32898467, 'av 6 calle 90 Maracaibo', '04246608574'),
(3, 'Cliente', 'Rápido', 0, 'Local', '0000'),
(4, 'Yorko', 'berlon', 132425, 'Restaurante Vegalia', '041400000');

-- --------------------------------------------------------

--
-- Table structure for table `mesa`
--

CREATE TABLE `mesa` (
  `id_mesa` int(11) NOT NULL,
  `numero_mesa` int(11) NOT NULL,
  `capacidad` int(11) NOT NULL DEFAULT 4,
  `estado` varchar(20) DEFAULT 'Libre',
  `codigo_qr` varchar(255) DEFAULT NULL,
  `id_mesa_padre` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `mesa`
--

INSERT INTO `mesa` (`id_mesa`, `numero_mesa`, `capacidad`, `estado`, `codigo_qr`, `id_mesa_padre`) VALUES
(1, 1, 2, 'Libre', NULL, NULL),
(2, 2, 2, 'Libre', NULL, NULL),
(3, 3, 4, 'Libre', NULL, NULL),
(4, 4, 4, 'Libre', NULL, NULL),
(5, 5, 4, 'Libre', NULL, NULL),
(6, 6, 4, 'Libre', NULL, NULL),
(7, 7, 6, 'Libre', NULL, NULL),
(8, 8, 6, 'Libre', NULL, NULL),
(9, 9, 8, 'Libre', NULL, NULL),
(10, 10, 4, 'Libre', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `pedido`
--

CREATE TABLE `pedido` (
  `id_pedido` int(11) NOT NULL,
  `id_empleado` int(11) DEFAULT NULL,
  `id_mesa` int(11) DEFAULT NULL,
  `id_cliente` int(11) NOT NULL,
  `fecha_hora` datetime DEFAULT current_timestamp(),
  `tipo_pedido` varchar(20) DEFAULT 'Mesa',
  `estado` varchar(30) DEFAULT 'Pendiente'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pedido`
--

INSERT INTO `pedido` (`id_pedido`, `id_empleado`, `id_mesa`, `id_cliente`, `fecha_hora`, `tipo_pedido`, `estado`) VALUES
(1, 1, NULL, 3, '2026-10-28 01:09:08', 'Para Llevar', 'Cancelado'),
(2, 1, NULL, 3, '2026-10-28 01:17:52', 'Para Llevar', 'Listo'),
(3, 1, NULL, 3, '2026-10-28 01:18:15', 'Para Llevar', 'En Preparación');

-- --------------------------------------------------------

--
-- Table structure for table `producto`
--

CREATE TABLE `producto` (
  `id_producto` int(11) NOT NULL,
  `id_categoria` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `precio_usd` decimal(10,2) NOT NULL,
  `estado` varchar(20) DEFAULT 'Disponible',
  `imagen` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `producto`
--

INSERT INTO `producto` (`id_producto`, `id_categoria`, `nombre`, `descripcion`, `precio_usd`, `estado`, `imagen`) VALUES
(5, 1, 'Pizza', 'Pizza familiar + 1 ingrediente', 15.00, 'Activo', 'imagenesproductos\\1793148126901_PizzaIcon.jpg'),
(6, 1, 'Hamburguesa Mini', 'Hamburguesa mini con carne y papas fritas', 4.50, 'Activo', 'imagenesproductos\\1793148632914_smash-burger-1024x683.jpg');

-- --------------------------------------------------------

--
-- Table structure for table `tasa_cambio`
--

CREATE TABLE `tasa_cambio` (
  `id_tasa` int(11) NOT NULL,
  `valor_bs_por_usd` decimal(12,2) NOT NULL,
  `fecha_actualizacion` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tasa_cambio`
--

INSERT INTO `tasa_cambio` (`id_tasa`, `valor_bs_por_usd`, `fecha_actualizacion`) VALUES
(1, 75.50, '2026-10-04 14:43:51'),
(2, 845.45, '2026-10-04 14:52:01');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `categoria`
--
ALTER TABLE `categoria`
  ADD PRIMARY KEY (`id_categoria`);

--
-- Indexes for table `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  ADD PRIMARY KEY (`id_detalle`),
  ADD KEY `id_pedido` (`id_pedido`),
  ADD KEY `id_producto` (`id_producto`);

--
-- Indexes for table `empleado`
--
ALTER TABLE `empleado`
  ADD PRIMARY KEY (`id_empleado`),
  ADD UNIQUE KEY `usuario` (`usuario`);

--
-- Indexes for table `factura`
--
ALTER TABLE `factura`
  ADD PRIMARY KEY (`id_factura`),
  ADD UNIQUE KEY `id_pedido` (`id_pedido`),
  ADD KEY `id_tasa` (`id_tasa`);

--
-- Indexes for table `gestion_cliente`
--
ALTER TABLE `gestion_cliente`
  ADD PRIMARY KEY (`id_cliente`);

--
-- Indexes for table `mesa`
--
ALTER TABLE `mesa`
  ADD PRIMARY KEY (`id_mesa`),
  ADD UNIQUE KEY `numero_mesa` (`numero_mesa`);

--
-- Indexes for table `pedido`
--
ALTER TABLE `pedido`
  ADD PRIMARY KEY (`id_pedido`),
  ADD KEY `id_empleado` (`id_empleado`),
  ADD KEY `id_mesa` (`id_mesa`),
  ADD KEY `id_cliente` (`id_cliente`);

--
-- Indexes for table `producto`
--
ALTER TABLE `producto`
  ADD PRIMARY KEY (`id_producto`),
  ADD KEY `id_categoria` (`id_categoria`);

--
-- Indexes for table `tasa_cambio`
--
ALTER TABLE `tasa_cambio`
  ADD PRIMARY KEY (`id_tasa`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `categoria`
--
ALTER TABLE `categoria`
  MODIFY `id_categoria` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  MODIFY `id_detalle` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `empleado`
--
ALTER TABLE `empleado`
  MODIFY `id_empleado` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `factura`
--
ALTER TABLE `factura`
  MODIFY `id_factura` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `gestion_cliente`
--
ALTER TABLE `gestion_cliente`
  MODIFY `id_cliente` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `mesa`
--
ALTER TABLE `mesa`
  MODIFY `id_mesa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `pedido`
--
ALTER TABLE `pedido`
  MODIFY `id_pedido` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `producto`
--
ALTER TABLE `producto`
  MODIFY `id_producto` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `tasa_cambio`
--
ALTER TABLE `tasa_cambio`
  MODIFY `id_tasa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  ADD CONSTRAINT `detalle_pedido_ibfk_1` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `detalle_pedido_ibfk_2` FOREIGN KEY (`id_producto`) REFERENCES `producto` (`id_producto`) ON UPDATE CASCADE;

--
-- Constraints for table `factura`
--
ALTER TABLE `factura`
  ADD CONSTRAINT `factura_ibfk_1` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON UPDATE CASCADE,
  ADD CONSTRAINT `factura_ibfk_2` FOREIGN KEY (`id_tasa`) REFERENCES `tasa_cambio` (`id_tasa`) ON UPDATE CASCADE;

--
-- Constraints for table `pedido`
--
ALTER TABLE `pedido`
  ADD CONSTRAINT `pedido_ibfk_1` FOREIGN KEY (`id_empleado`) REFERENCES `empleado` (`id_empleado`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `pedido_ibfk_2` FOREIGN KEY (`id_mesa`) REFERENCES `mesa` (`id_mesa`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `pedido_ibfk_3` FOREIGN KEY (`id_cliente`) REFERENCES `gestion_cliente` (`id_cliente`) ON UPDATE CASCADE;

--
-- Constraints for table `producto`
--
ALTER TABLE `producto`
  ADD CONSTRAINT `producto_ibfk_1` FOREIGN KEY (`id_categoria`) REFERENCES `categoria` (`id_categoria`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

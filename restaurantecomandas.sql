-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 02-11-2026 a las 04:42:36
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `restaurantecomandas`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria`
--
CREATE DATABASE IF NOT EXISTS restaurantecomandas;
USE restaurantecomandas;

DROP TABLE IF EXISTS factura;
DROP TABLE IF EXISTS detalle_pedido;
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS mesa;
DROP TABLE IF EXISTS gestion_cliente;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS tasa_cambio;
DROP TABLE IF EXISTS categoria;

CREATE TABLE `categoria` (
  `id_categoria` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria`
--

INSERT INTO `categoria` (`id_categoria`, `nombre`, `descripcion`) VALUES
(1, 'Platillos Principales', NULL),
(2, 'Entradas', NULL),
(3, 'Bebidas', NULL),
(4, 'Postres', NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `citas`
--

CREATE TABLE `citas` (
  `id` int(11) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `id_servicio` int(11) NOT NULL,
  `fecha_hora` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `citas`
--

INSERT INTO `citas` (`id`, `cliente_id`, `id_servicio`, `fecha_hora`) VALUES
(1, 1, 1, '24/12/2026 4:00pm');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `clientes`
--

CREATE TABLE `clientes` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `clientes`
--

INSERT INTO `clientes` (`id`, `nombre`, `telefono`) VALUES
(1, 'Kevin Molina', '04246336081'),
(2, 'Ismael Leon', '04146586247');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `detalle_pedido`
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
-- Volcado de datos para la tabla `detalle_pedido`
--

INSERT INTO `detalle_pedido` (`id_detalle`, `id_pedido`, `id_producto`, `cantidad`, `precio_unitario_usd`, `notas`) VALUES
(1, 1, 6, 2, 4.50, ''),
(2, 2, 5, 1, 15.00, ''),
(3, 3, 5, 2, 15.00, ''),
(4, 4, 5, 2, 15.00, '');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `empleado`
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
-- Volcado de datos para la tabla `empleado`
--

INSERT INTO `empleado` (`id_empleado`, `nombre`, `telefono`, `cedula_empleado`, `direccion`, `usuario`, `contrasena`, `rol`, `estado`) VALUES
(1, 'Administrador Vegalia', '0414-0000000', 'V-00000000', 'Local Vegalia', 'admin', '$2a$12$nzDiAUFJql8dxj6z8oa7yeu1/BI7M2jcrFGq8qbg3i9sZGZOo1Ve2', 'Administrador', 'Activo'),
(2, 'Jose gonzales', '04146548714', '3158543/', 'av 6 calle 49 av 40', 'jose', '$2a$12$BBv1aH9z2ZCcllET6wvcDe48iPeOIIfb2O6GZs1YVrj24r34CqZjS', 'Cocina', 'Activo'),
(3, 'neyris', '04146825843', '32384268', 'sur america', 'neyris', '$2a$12$w3NRq1rGEraHMALiMhn2MuEHSYh2PEsjMvqvTtelEnuC7pfYyJRmW', 'empleado', 'Activo'),
(8, 'abraham', '33333333', '3333333', NULL, 'abraham', '$2a$12$jPTUmP2LfIK.zpaout8SyeBEFkF40E9lLKuZp/DxrkFWZiqva9IsG', 'Mesero', 'Activo'),
(10, 'Prueba1', '333333', '3242424', 'Barrio la matanzera', 'Prueba1', '$2a$12$9NCPk.VCrQz2enH.vyU0KO0P4ecEqjWfaEBIkeF0ipW3iDEeqg4/m', 'Administrador', 'Activo'),
(11, 'Prueba2', '44444444', '33333333', 'chamarreta', 'prueba2', '$2a$12$i9c6Y9anhVuiam1dJX/Ox.TrSHQDxnjLHiSrhLri.tj5NMvNugalu', 'Administrador', 'Activo'),
(12, 'Prueba3', '33333333', '7777777', 'altos del sol amado', 'Prueba3', '$2a$12$6aoVfUAu9tJOTSsAycOMGu0JjGxP.gYbpagnwMyjulHPxSHTI5TAi', 'Cocina', 'Activo'),
(13, 'prueba4', '66666666', '5555555', 'sierra maestra', 'prueba4', '$2a$12$0f.VXzg6rOMiWnFJLgUM7OpSY9.7apz5yx.q5p/ONxXtwLM2B2Kam', 'Administrador', 'Activo');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `empleados`
--

CREATE TABLE `empleados` (
  `id` int(11) NOT NULL,
  `usuario` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `empleados`
--

INSERT INTO `empleados` (`id`, `usuario`, `password`) VALUES
(1, 'admin', '1234');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `factura`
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
-- Volcado de datos para la tabla `factura`
--

INSERT INTO `factura` (`id_factura`, `id_pedido`, `id_tasa`, `fecha_pago`, `total_usd`, `total_bs`, `metodo_pago`, `estado_pago`) VALUES
(1, 1, 2, '2026-10-31 00:09:41', 10.44, 8826.50, 'Efectivo USD', 'Pagado'),
(2, 2, 2, '2026-11-01 13:22:51', 17.40, 14710.83, 'Efectivo USD', 'Pagado'),
(3, 3, 2, '2026-11-01 13:57:23', 34.80, 29421.66, 'Efectivo USD', 'Pagado');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `gestion_cliente`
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
-- Volcado de datos para la tabla `gestion_cliente`
--

INSERT INTO `gestion_cliente` (`id_cliente`, `nombre`, `apellido`, `cedula`, `direccion`, `telefono`) VALUES
(1, 'robin', 'perezoso', 32435568, 'en el corazon de valeria', ''),
(2, 'Robin', 'Leon', 32898467, 'av 6 calle 90 Maracaibo', '04246608574'),
(3, 'Cliente', 'Rápido', 0, 'Local', '0000'),
(4, 'Jorge Arias', '', 20862927, 'Restaurante Vegalia', '');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `mesa`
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
-- Volcado de datos para la tabla `mesa`
--

INSERT INTO `mesa` (`id_mesa`, `numero_mesa`, `capacidad`, `estado`, `codigo_qr`, `id_mesa_padre`) VALUES
(1, 1, 2, 'Ocupada', NULL, NULL),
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
-- Estructura de tabla para la tabla `pedido`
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
-- Volcado de datos para la tabla `pedido`
--

INSERT INTO `pedido` (`id_pedido`, `id_empleado`, `id_mesa`, `id_cliente`, `fecha_hora`, `tipo_pedido`, `estado`) VALUES
(1, 1, NULL, 3, '2026-10-31 00:08:06', 'Para Llevar', 'Cancelado'),
(2, 1, NULL, 4, '2026-10-31 00:27:47', 'Para Llevar', 'Cancelado'),
(3, 1, 1, 2, '2026-11-01 13:57:13', 'Mesa', 'Cancelado'),
(4, 1, 1, 4, '2026-11-01 21:11:58', 'Mesa', 'Pendiente');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `producto`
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
-- Volcado de datos para la tabla `producto`
--

INSERT INTO `producto` (`id_producto`, `id_categoria`, `nombre`, `descripcion`, `precio_usd`, `estado`, `imagen`) VALUES
(5, 1, 'Pizza', 'Pizza familiar + 1 ingrediente', 15.00, 'Activo', 'imagenesproductos\\1793148126901_PizzaIcon.jpg'),
(6, 1, 'Hamburguesa Mini', 'Hamburguesa mini con carne y papas fritas', 4.50, 'Activo', 'imagenesproductos\\1793148632914_smash-burger-1024x683.jpg');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `servicios`
--

CREATE TABLE `servicios` (
  `id` int(11) NOT NULL,
  `nombre_servicio` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `servicios`
--

INSERT INTO `servicios` (`id`, `nombre_servicio`) VALUES
(1, 'Corte Caballero'),
(2, 'Corte Dama'),
(3, 'Perfilado de Barba'),
(4, 'Tinte / Coloración'),
(5, 'Tratamiento Capilar');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tasa_cambio`
--

CREATE TABLE `tasa_cambio` (
  `id_tasa` int(11) NOT NULL,
  `valor_bs_por_usd` decimal(12,2) NOT NULL,
  `fecha_actualizacion` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `tasa_cambio`
--

INSERT INTO `tasa_cambio` (`id_tasa`, `valor_bs_por_usd`, `fecha_actualizacion`) VALUES
(1, 75.50, '2026-10-04 14:43:51'),
(2, 845.45, '2026-10-04 14:52:01');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `categoria`
--
ALTER TABLE `categoria`
  ADD PRIMARY KEY (`id_categoria`);

--
-- Indices de la tabla `citas`
--
ALTER TABLE `citas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `cliente_id` (`cliente_id`),
  ADD KEY `id_servicio` (`id_servicio`);

--
-- Indices de la tabla `clientes`
--
ALTER TABLE `clientes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `telefono` (`telefono`);

--
-- Indices de la tabla `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  ADD PRIMARY KEY (`id_detalle`),
  ADD KEY `id_pedido` (`id_pedido`),
  ADD KEY `id_producto` (`id_producto`);

--
-- Indices de la tabla `empleado`
--
ALTER TABLE `empleado`
  ADD PRIMARY KEY (`id_empleado`),
  ADD UNIQUE KEY `usuario` (`usuario`);

--
-- Indices de la tabla `empleados`
--
ALTER TABLE `empleados`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `factura`
--
ALTER TABLE `factura`
  ADD PRIMARY KEY (`id_factura`),
  ADD UNIQUE KEY `id_pedido` (`id_pedido`),
  ADD KEY `id_tasa` (`id_tasa`);

--
-- Indices de la tabla `gestion_cliente`
--
ALTER TABLE `gestion_cliente`
  ADD PRIMARY KEY (`id_cliente`);

--
-- Indices de la tabla `mesa`
--
ALTER TABLE `mesa`
  ADD PRIMARY KEY (`id_mesa`),
  ADD UNIQUE KEY `numero_mesa` (`numero_mesa`);

--
-- Indices de la tabla `pedido`
--
ALTER TABLE `pedido`
  ADD PRIMARY KEY (`id_pedido`),
  ADD KEY `id_empleado` (`id_empleado`),
  ADD KEY `id_mesa` (`id_mesa`),
  ADD KEY `id_cliente` (`id_cliente`);

--
-- Indices de la tabla `producto`
--
ALTER TABLE `producto`
  ADD PRIMARY KEY (`id_producto`),
  ADD KEY `id_categoria` (`id_categoria`);

--
-- Indices de la tabla `servicios`
--
ALTER TABLE `servicios`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `tasa_cambio`
--
ALTER TABLE `tasa_cambio`
  ADD PRIMARY KEY (`id_tasa`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `categoria`
--
ALTER TABLE `categoria`
  MODIFY `id_categoria` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `citas`
--
ALTER TABLE `citas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `clientes`
--
ALTER TABLE `clientes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  MODIFY `id_detalle` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `empleado`
--
ALTER TABLE `empleado`
  MODIFY `id_empleado` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT de la tabla `empleados`
--
ALTER TABLE `empleados`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `factura`
--
ALTER TABLE `factura`
  MODIFY `id_factura` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `gestion_cliente`
--
ALTER TABLE `gestion_cliente`
  MODIFY `id_cliente` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `mesa`
--
ALTER TABLE `mesa`
  MODIFY `id_mesa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT de la tabla `pedido`
--
ALTER TABLE `pedido`
  MODIFY `id_pedido` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `producto`
--
ALTER TABLE `producto`
  MODIFY `id_producto` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT de la tabla `servicios`
--
ALTER TABLE `servicios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de la tabla `tasa_cambio`
--
ALTER TABLE `tasa_cambio`
  MODIFY `id_tasa` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `citas`
--
ALTER TABLE `citas`
  ADD CONSTRAINT `citas_ibfk_1` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  ADD CONSTRAINT `citas_ibfk_2` FOREIGN KEY (`id_servicio`) REFERENCES `servicios` (`id`);

--
-- Filtros para la tabla `detalle_pedido`
--
ALTER TABLE `detalle_pedido`
  ADD CONSTRAINT `detalle_pedido_ibfk_1` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `detalle_pedido_ibfk_2` FOREIGN KEY (`id_producto`) REFERENCES `producto` (`id_producto`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `factura`
--
ALTER TABLE `factura`
  ADD CONSTRAINT `factura_ibfk_1` FOREIGN KEY (`id_pedido`) REFERENCES `pedido` (`id_pedido`) ON UPDATE CASCADE,
  ADD CONSTRAINT `factura_ibfk_2` FOREIGN KEY (`id_tasa`) REFERENCES `tasa_cambio` (`id_tasa`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `pedido`
--
ALTER TABLE `pedido`
  ADD CONSTRAINT `pedido_ibfk_1` FOREIGN KEY (`id_empleado`) REFERENCES `empleado` (`id_empleado`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `pedido_ibfk_2` FOREIGN KEY (`id_mesa`) REFERENCES `mesa` (`id_mesa`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `pedido_ibfk_3` FOREIGN KEY (`id_cliente`) REFERENCES `gestion_cliente` (`id_cliente`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `producto`
--
ALTER TABLE `producto`
  ADD CONSTRAINT `producto_ibfk_1` FOREIGN KEY (`id_categoria`) REFERENCES `categoria` (`id_categoria`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

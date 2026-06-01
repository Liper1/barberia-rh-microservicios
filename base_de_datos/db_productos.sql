-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Versión del servidor: 10.4.32-MariaDB

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `db_productos`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria_producto`
--

CREATE TABLE `categoria_producto` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria_producto`
--

INSERT INTO `categoria_producto` (`id`, `nombre`) VALUES
(1, 'Ceras'),
(2, 'Geles'),
(3, 'Shampoos'),
(4, 'Aceites'),
(5, 'Accesorios');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `producto`
--

CREATE TABLE `producto` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `precio` decimal(38,2) DEFAULT NULL,
  `stock` int(11) DEFAULT NULL,
  `activo` bit(1) DEFAULT NULL,
  `categoria_producto_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `producto`
--

INSERT INTO `producto` (`id`, `nombre`, `descripcion`, `precio`, `stock`, `activo`, `categoria_producto_id`) VALUES
(1, 'Cera Mate Strong', 'Cera de fijación fuerte con acabado mate', 5990.00, 25, b'1', 1),
(2, 'Gel Fijador Extremo', 'Gel de fijación extrema para todo tipo de cabello', 3990.00, 30, b'1', 2),
(3, 'Shampoo Hombre 3 en 1', 'Shampoo, acondicionador y gel de ducha', 4500.00, 20, b'1', 3),
(4, 'Aceite de Barba Premium', 'Aceite nutritivo para barba y piel', 7990.00, 15, b'1', 4),
(5, 'Peine de Bolsillo', 'Peine compacto para llevar a todas partes', 1500.00, 50, b'1', 5),
(6, 'Cera Brillo Natural', 'Cera de fijación media con acabado brillante', 5500.00, 18, b'1', 1),
(7, 'Shampoo Anticaspa', 'Shampoo especial para control de caspa', 4990.00, 0, b'0', 3);

--
-- Índices para tablas volcadas
--

ALTER TABLE `categoria_producto`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `producto`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKcategoria_producto` (`categoria_producto_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

ALTER TABLE `categoria_producto`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

ALTER TABLE `producto`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Restricciones para tablas volcadas
--

ALTER TABLE `producto`
  ADD CONSTRAINT `FKcategoria_producto` FOREIGN KEY (`categoria_producto_id`) REFERENCES `categoria_producto` (`id`);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

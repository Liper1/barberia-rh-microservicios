-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 15-05-2026 a las 16:56:51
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
-- Base de datos: `db_servicios`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria_servicio`
--

CREATE TABLE `categoria_servicio` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria_servicio`
--

INSERT INTO `categoria_servicio` (`id`, `nombre`) VALUES
(1, 'Cortes'),
(2, 'Barba'),
(3, 'Tratamientos'),
(4, 'Combos');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `servicio`
--

CREATE TABLE `servicio` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `duracion` int(11) DEFAULT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  `precio` decimal(38,2) DEFAULT NULL,
  `categoria_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `servicio`
--

INSERT INTO `servicio` (`id`, `activo`, `descripcion`, `duracion`, `nombre`, `precio`, `categoria_id`) VALUES
(1, b'1', 'Corte clásico a tijera o máquina', 30, 'Corte de cabello', 5000.00, 1),
(2, b'1', 'Fade o degradado moderno', 45, 'Corte degradado', 7000.00, 1),
(3, b'1', 'Corte para niños hasta 10 años', 20, 'Corte infantil', 4000.00, 1),
(4, b'1', 'Perfilado y arreglo de barba', 20, 'Arreglo de barba', 4500.00, 2),
(5, b'1', 'Afeitado con navaja y toalla caliente', 30, 'Afeitado clásico', 6000.00, 2),
(6, b'1', 'Hidratación profunda del cabello', 40, 'Tratamiento capilar', 9000.00, 3),
(7, b'1', 'Tinte de cabello completo', 90, 'Coloración completa', 15000.00, 3),
(8, b'1', 'Corte de cabello y arreglo de barba', 50, 'Combo corte + barba', 10000.00, 4),
(9, b'1', 'Corte, barba y tratamiento capilar', 90, 'Combo premium', 18000.00, 4),
(10, b'0', 'Ya no disponible', 30, 'Servicio descontinuado', 3000.00, 1);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `categoria_servicio`
--
ALTER TABLE `categoria_servicio`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `servicio`
--
ALTER TABLE `servicio`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK5xjc6ssvqa8j7vbbo2gsqng42` (`categoria_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `categoria_servicio`
--
ALTER TABLE `categoria_servicio`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `servicio`
--
ALTER TABLE `servicio`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `servicio`
--
ALTER TABLE `servicio`
  ADD CONSTRAINT `FK5xjc6ssvqa8j7vbbo2gsqng42` FOREIGN KEY (`categoria_id`) REFERENCES `categoria_servicio` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

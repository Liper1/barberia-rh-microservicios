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
-- Base de datos: `db_herramientas`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria_herramienta`
--

CREATE TABLE `categoria_herramienta` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria_herramienta`
--

INSERT INTO `categoria_herramienta` (`id`, `nombre`) VALUES
(1, 'Máquinas de corte'),
(2, 'Tijeras'),
(3, 'Navajas'),
(4, 'Peines'),
(5, 'Otros');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `estado_herramienta`
--

CREATE TABLE `estado_herramienta` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `estado_herramienta`
--

INSERT INTO `estado_herramienta` (`id`, `nombre`) VALUES
(1, 'Disponible'),
(2, 'En mantenimiento'),
(3, 'Dada de baja');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `herramienta`
--

CREATE TABLE `herramienta` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `marca` varchar(255) DEFAULT NULL,
  `modelo` varchar(255) DEFAULT NULL,
  `fecha_adquisicion` date DEFAULT NULL,
  `activo` bit(1) DEFAULT NULL,
  `categoria_herramienta_id` bigint(20) DEFAULT NULL,
  `estado_herramienta_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `herramienta`
--

INSERT INTO `herramienta` (`id`, `nombre`, `descripcion`, `marca`, `modelo`, `fecha_adquisicion`, `activo`, `categoria_herramienta_id`, `estado_herramienta_id`) VALUES
(1, 'Máquina Inalámbrica Pro', 'Máquina de corte profesional inalámbrica', 'Wahl', 'Senior Cordless', '2024-01-15', b'1', 1, 1),
(2, 'Tijera Profesional 6.5"', 'Tijera japonesa de acero inoxidable', 'Kamisori', 'KC-65', '2024-02-10', b'1', 2, 1),
(3, 'Navaja Clásica', 'Navaja de afeitar para acabados profesionales', 'Dovo', 'Bismarck', '2023-11-20', b'1', 3, 1),
(4, 'Peine de Carbono', 'Peine resistente al calor', 'YS Park', 'G07', '2024-03-05', b'1', 4, 1),
(5, 'Máquina Corta Barba', 'Máquina de perfilado y acabado', 'Andis', 'T-Outliner', '2024-01-20', b'0', 1, 2);

--
-- Índices para tablas volcadas
--

ALTER TABLE `categoria_herramienta`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `estado_herramienta`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `herramienta`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKcategoria_herramienta` (`categoria_herramienta_id`),
  ADD KEY `FKestado_herramienta` (`estado_herramienta_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

ALTER TABLE `categoria_herramienta`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

ALTER TABLE `estado_herramienta`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

ALTER TABLE `herramienta`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Restricciones para tablas volcadas
--

ALTER TABLE `herramienta`
  ADD CONSTRAINT `FKcategoria_herramienta` FOREIGN KEY (`categoria_herramienta_id`) REFERENCES `categoria_herramienta` (`id`),
  ADD CONSTRAINT `FKestado_herramienta` FOREIGN KEY (`estado_herramienta_id`) REFERENCES `estado_herramienta` (`id`);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

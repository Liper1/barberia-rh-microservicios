-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 15-05-2026 a las 16:54:54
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
-- Base de datos: `db_barberos`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `barbero`
--

CREATE TABLE `barbero` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) DEFAULT NULL,
  `apellidos` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `nombres` varchar(255) DEFAULT NULL,
  `rut` varchar(255) DEFAULT NULL,
  `telefono` varchar(255) DEFAULT NULL,
  `especialidad_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `barbero`
--

INSERT INTO `barbero` (`id`, `activo`, `apellidos`, `email`, `nombres`, `rut`, `telefono`, `especialidad_id`) VALUES
(1, b'1', 'Silva', 'pedro.silva@barberia.com', 'Pedro', '44444444-4', '944444444', 1),
(2, b'1', 'Fuentes', 'diego.fuentes@barberia.com', 'Diego', '55555555-5', '955555555', 2),
(3, b'1', 'Castro', 'andres.castro@barberia.com', 'Andrés', '66666666-6', '966666666', 3),
(4, b'0', 'Vargas', 'roberto.vargas@barberia.com', 'Roberto', '77777777-7', '977777777', 4);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `especialidad`
--

CREATE TABLE `especialidad` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `especialidad`
--

INSERT INTO `especialidad` (`id`, `nombre`) VALUES
(1, 'Corte Clásico'),
(2, 'Barba y Bigote'),
(3, 'Coloración'),
(4, 'Corte Moderno');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `horario_barbero`
--

CREATE TABLE `horario_barbero` (
  `id` bigint(20) NOT NULL,
  `dia_semana` varchar(255) DEFAULT NULL,
  `hora_fin` time(6) DEFAULT NULL,
  `hora_inicio` time(6) DEFAULT NULL,
  `barbero_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `horario_barbero`
--

INSERT INTO `horario_barbero` (`id`, `dia_semana`, `hora_fin`, `hora_inicio`, `barbero_id`) VALUES
(1, 'LUNES', '18:00:00.000000', '09:00:00.000000', 1),
(2, 'MARTES', '18:00:00.000000', '09:00:00.000000', 1),
(3, 'MIERCOLES', '18:00:00.000000', '09:00:00.000000', 1),
(4, 'JUEVES', '18:00:00.000000', '09:00:00.000000', 1),
(5, 'VIERNES', '18:00:00.000000', '09:00:00.000000', 1),
(6, 'LUNES', '19:00:00.000000', '10:00:00.000000', 2),
(7, 'MARTES', '19:00:00.000000', '10:00:00.000000', 2),
(8, 'MIERCOLES', '19:00:00.000000', '10:00:00.000000', 2),
(9, 'SABADO', '14:00:00.000000', '09:00:00.000000', 2),
(10, 'LUNES', '17:00:00.000000', '08:00:00.000000', 3),
(11, 'JUEVES', '17:00:00.000000', '08:00:00.000000', 3),
(12, 'VIERNES', '17:00:00.000000', '08:00:00.000000', 3);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `barbero`
--
ALTER TABLE `barbero`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK1lh0lqhp6mjeu5dgdsdowql4m` (`especialidad_id`);

--
-- Indices de la tabla `especialidad`
--
ALTER TABLE `especialidad`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `horario_barbero`
--
ALTER TABLE `horario_barbero`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKops7668udmvdmolbt20ierwk0` (`barbero_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `barbero`
--
ALTER TABLE `barbero`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `especialidad`
--
ALTER TABLE `especialidad`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT de la tabla `horario_barbero`
--
ALTER TABLE `horario_barbero`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `barbero`
--
ALTER TABLE `barbero`
  ADD CONSTRAINT `FK1lh0lqhp6mjeu5dgdsdowql4m` FOREIGN KEY (`especialidad_id`) REFERENCES `especialidad` (`id`);

--
-- Filtros para la tabla `horario_barbero`
--
ALTER TABLE `horario_barbero`
  ADD CONSTRAINT `FKops7668udmvdmolbt20ierwk0` FOREIGN KEY (`barbero_id`) REFERENCES `barbero` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

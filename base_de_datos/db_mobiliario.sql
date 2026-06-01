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
-- Base de datos: `db_mobiliario`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `categoria_mobiliario`
--

CREATE TABLE `categoria_mobiliario` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `categoria_mobiliario`
--

INSERT INTO `categoria_mobiliario` (`id`, `nombre`) VALUES
(1, 'Sillas de barbero'),
(2, 'Espejos'),
(3, 'Lavacabezas'),
(4, 'Iluminación'),
(5, 'Mesas'),
(6, 'Otros');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `estado_mobiliario`
--

CREATE TABLE `estado_mobiliario` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `estado_mobiliario`
--

INSERT INTO `estado_mobiliario` (`id`, `nombre`) VALUES
(1, 'Disponible'),
(2, 'En mantenimiento'),
(3, 'Dado de baja');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `mobiliario`
--

CREATE TABLE `mobiliario` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `marca` varchar(255) DEFAULT NULL,
  `modelo` varchar(255) DEFAULT NULL,
  `fecha_adquisicion` date DEFAULT NULL,
  `activo` bit(1) DEFAULT NULL,
  `categoria_mobiliario_id` bigint(20) DEFAULT NULL,
  `estado_mobiliario_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `mobiliario`
--

INSERT INTO `mobiliario` (`id`, `nombre`, `descripcion`, `marca`, `modelo`, `fecha_adquisicion`, `activo`, `categoria_mobiliario_id`, `estado_mobiliario_id`) VALUES
(1, 'Silla Barbero Clásica 1', 'Silla hidráulica reclinable para barbero', 'Takara Belmont', 'Empress', '2022-03-10', b'1', 1, 1),
(2, 'Silla Barbero Clásica 2', 'Silla hidráulica reclinable para barbero', 'Takara Belmont', 'Empress', '2022-03-10', b'1', 1, 1),
(3, 'Espejo Principal', 'Espejo de pared 120x80 cm con iluminación LED', 'Miroir', 'LED-Pro', '2022-04-15', b'1', 2, 1),
(4, 'Lavacabezas', 'Lavacabezas con sillón reclinable y grifo mezclador', 'Gamma&Bross', 'Dream', '2023-01-20', b'1', 3, 1),
(5, 'Lámpara de Techo LED', 'Iluminación principal del local', 'Philips', 'SceneSwitch', '2022-05-01', b'1', 4, 2),
(6, 'Mesa de Trabajo 1', 'Mesa con cajones para herramientas y productos', 'Creaciones Pro', 'CP-200', '2022-03-10', b'1', 5, 1);

--
-- Índices para tablas volcadas
--

ALTER TABLE `categoria_mobiliario`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `estado_mobiliario`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `mobiliario`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKcategoria_mobiliario` (`categoria_mobiliario_id`),
  ADD KEY `FKestado_mobiliario` (`estado_mobiliario_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

ALTER TABLE `categoria_mobiliario`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

ALTER TABLE `estado_mobiliario`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

ALTER TABLE `mobiliario`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- Restricciones para tablas volcadas
--

ALTER TABLE `mobiliario`
  ADD CONSTRAINT `FKcategoria_mobiliario` FOREIGN KEY (`categoria_mobiliario_id`) REFERENCES `categoria_mobiliario` (`id`),
  ADD CONSTRAINT `FKestado_mobiliario` FOREIGN KEY (`estado_mobiliario_id`) REFERENCES `estado_mobiliario` (`id`);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

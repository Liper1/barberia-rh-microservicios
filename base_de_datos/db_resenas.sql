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
-- Base de datos: `db_resenas`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `resena`
--

CREATE TABLE `resena` (
  `id` bigint(20) NOT NULL,
  `cliente_id` bigint(20) DEFAULT NULL,
  `barbero_id` bigint(20) DEFAULT NULL,
  `cita_id` bigint(20) DEFAULT NULL,
  `puntuacion` int(11) DEFAULT NULL,
  `comentario` varchar(255) DEFAULT NULL,
  `fecha_resena` datetime(6) DEFAULT NULL,
  `aprobada` bit(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `resena`
--

INSERT INTO `resena` (`id`, `cliente_id`, `barbero_id`, `cita_id`, `puntuacion`, `comentario`, `fecha_resena`, `aprobada`) VALUES
(1, 1, 1, 1, 5, 'Excelente servicio, el corte quedó perfecto', '2026-05-20 11:00:00.000000', b'1'),
(2, 2, 2, 2, 4, 'Muy buen trabajo con la barba, recomendado', '2026-05-21 12:30:00.000000', b'1'),
(3, 3, 1, 3, 5, 'Increíble atención, volvería sin dudar', '2026-05-22 15:00:00.000000', b'1'),
(4, 4, 3, 4, 3, 'Bien pero tardó un poco más de lo esperado', '2026-05-23 10:15:00.000000', b'0'),
(5, 5, 2, 5, 5, 'El mejor barbero de la ciudad', '2026-05-24 17:00:00.000000', b'0');

--
-- Índices para tablas volcadas
--

ALTER TABLE `resena`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

ALTER TABLE `resena`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

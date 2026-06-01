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
-- Base de datos: `db_recordatorios`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `tipo_recordatorio`
--

CREATE TABLE `tipo_recordatorio` (
  `id` bigint(20) NOT NULL,
  `nombre` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `tipo_recordatorio`
--

INSERT INTO `tipo_recordatorio` (`id`, `nombre`) VALUES
(1, 'Email'),
(2, 'SMS'),
(3, 'WhatsApp');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `recordatorio`
--

CREATE TABLE `recordatorio` (
  `id` bigint(20) NOT NULL,
  `cita_id` bigint(20) DEFAULT NULL,
  `cliente_id` bigint(20) DEFAULT NULL,
  `mensaje` varchar(255) DEFAULT NULL,
  `fecha_envio` datetime(6) DEFAULT NULL,
  `enviado` bit(1) DEFAULT NULL,
  `tipo_recordatorio_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `recordatorio`
--

INSERT INTO `recordatorio` (`id`, `cita_id`, `cliente_id`, `mensaje`, `fecha_envio`, `enviado`, `tipo_recordatorio_id`) VALUES
(1, 1, 1, 'Recuerda tu cita mañana a las 10:00', '2026-05-19 09:00:00.000000', b'1', 1),
(2, 2, 2, 'Recuerda tu cita mañana a las 11:30', '2026-05-20 10:00:00.000000', b'1', 2),
(3, 3, 3, 'Recuerda tu cita mañana a las 14:00', '2026-05-21 13:00:00.000000', b'0', 3),
(4, 4, 4, 'Recuerda tu cita mañana a las 09:00', '2026-05-22 08:00:00.000000', b'0', 1),
(5, 5, 5, 'Recuerda tu cita mañana a las 16:30', '2026-05-23 15:00:00.000000', b'0', 2);

--
-- Índices para tablas volcadas
--

ALTER TABLE `tipo_recordatorio`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `recordatorio`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKtipo_recordatorio` (`tipo_recordatorio_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

ALTER TABLE `tipo_recordatorio`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

ALTER TABLE `recordatorio`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Restricciones para tablas volcadas
--

ALTER TABLE `recordatorio`
  ADD CONSTRAINT `FKtipo_recordatorio` FOREIGN KEY (`tipo_recordatorio_id`) REFERENCES `tipo_recordatorio` (`id`);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

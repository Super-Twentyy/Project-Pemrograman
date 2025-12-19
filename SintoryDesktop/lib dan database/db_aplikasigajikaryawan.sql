-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 18 Des 2025 pada 13.14
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_aplikasigajikaryawan`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbgaji`
--

CREATE TABLE `tbgaji` (
  `ktp` varchar(16) NOT NULL,
  `kodepekerjaan` varchar(10) NOT NULL,
  `gajibersih` decimal(15,2) DEFAULT 0.00,
  `gajikotor` decimal(15,2) DEFAULT 0.00,
  `tunjangan` decimal(15,2) DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tbgaji`
--

INSERT INTO `tbgaji` (`ktp`, `kodepekerjaan`, `gajibersih`, `gajikotor`, `tunjangan`) VALUES
('100', 'RR001', 10.00, 10.00, 10.00),
('100', 'RR002', 11500.00, 1500.00, 1444.00),
('100', 'RR003', 50000000.00, 2000.00, 100.00),
('101', 'RR005', 100000.00, 120000.00, 150000.00),
('1111', 'RR001', 100.00, 100.00, 100.00),
('1122', 'RR004', 5200000.00, 5300000.00, 150000.00),
('12345', 'RR002', 6000000.00, 7000000.00, 120000.00),
('12345', 'RR003', 1000.00, 1000.00, 1000.00),
('123456', 'RR001', 10000000.00, 11000000.00, 200000.00),
('1234567', 'RR002', 1000.00, 200.00, 100.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbkaryawan`
--

CREATE TABLE `tbkaryawan` (
  `ktp` varchar(16) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `ruang` int(11) DEFAULT NULL,
  `password` varchar(32) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tbkaryawan`
--

INSERT INTO `tbkaryawan` (`ktp`, `nama`, `ruang`, `password`) VALUES
('100', 'Risky Rianto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('101', 'Risky Rianto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('1111', 'yanto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('1122', 'Risky Rianto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('11223', 'Risky Rianto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('1122334455', 'Saya Sendiri', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('12345', 'Risky Rianto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('123456', 'Risky Rianto', 1, 'ac43724f16e9241d990427ab7c8f4228'),
('1234567', 'Risky Rianto New', 1, 'ac43724f16e9241d990427ab7c8f4228');

-- --------------------------------------------------------

--
-- Struktur dari tabel `tbpekerjaan`
--

CREATE TABLE `tbpekerjaan` (
  `kodepekerjaan` varchar(10) NOT NULL,
  `namapekerjaan` varchar(100) NOT NULL,
  `jumlahtugas` int(11) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `tbpekerjaan`
--

INSERT INTO `tbpekerjaan` (`kodepekerjaan`, `namapekerjaan`, `jumlahtugas`) VALUES
('RR001', 'Akuntan', 5),
('RR0010', 'Gamer', 5),
('RR002', 'System Analyst', 3),
('RR003', 'FInance', 3),
('RR004', 'Admin Sosmed', 1),
('RR005', 'Business ', 1),
('RR009', 'Programmer Mobile', 5);

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `tbgaji`
--
ALTER TABLE `tbgaji`
  ADD PRIMARY KEY (`ktp`,`kodepekerjaan`),
  ADD KEY `fk_gaji_pekerjaan` (`kodepekerjaan`);

--
-- Indeks untuk tabel `tbkaryawan`
--
ALTER TABLE `tbkaryawan`
  ADD PRIMARY KEY (`ktp`);

--
-- Indeks untuk tabel `tbpekerjaan`
--
ALTER TABLE `tbpekerjaan`
  ADD PRIMARY KEY (`kodepekerjaan`);

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `tbgaji`
--
ALTER TABLE `tbgaji`
  ADD CONSTRAINT `fk_gaji_karyawan` FOREIGN KEY (`ktp`) REFERENCES `tbkaryawan` (`ktp`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_gaji_pekerjaan` FOREIGN KEY (`kodepekerjaan`) REFERENCES `tbpekerjaan` (`kodepekerjaan`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

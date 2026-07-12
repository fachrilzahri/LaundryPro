-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jul 12, 2026 at 08:57 AM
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
-- Database: `laundrypro_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `tb_layanan`
--

CREATE TABLE `tb_layanan` (
  `id_layanan` int(11) NOT NULL,
  `nama_layanan` varchar(100) NOT NULL,
  `harga_per_kg` decimal(10,2) NOT NULL,
  `estimasi_waktu` varchar(50) DEFAULT NULL,
  `status` enum('aktif','nonaktif') DEFAULT 'aktif',
  `deskripsi` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tb_layanan`
--

INSERT INTO `tb_layanan` (`id_layanan`, `nama_layanan`, `harga_per_kg`, `estimasi_waktu`, `status`, `deskripsi`) VALUES
(1, 'Cuci + Setrika', 7000.00, '2-3 hari', 'aktif', 'Cuci & setrika lengkap'),
(2, 'Cuci Kering', 5000.00, '1-2 hari', 'aktif', 'Cuci tanpa setrika'),
(3, 'Setrika Saja', 4000.00, '1 hari', 'aktif', 'Tanpa cuci'),
(4, 'Express', 12000.00, '6 jam', 'aktif', 'Selesai dalam 6 jam'),
(5, 'Cuci Karpet', 15000.00, '3-4 hari', 'aktif', 'Layanan khusus karpet'),
(7, 'Cuci Gorden', 20000.00, '1-2 hari', 'nonaktif', 'Layanan khusus Gorden'),
(8, 'Cuci Selimut', 10000.00, '1 hari', 'nonaktif', 'Layanan Khusus Selimut');

-- --------------------------------------------------------

--
-- Table structure for table `tb_order`
--

CREATE TABLE `tb_order` (
  `id_order` int(11) NOT NULL,
  `kode_order` varchar(20) NOT NULL,
  `id_pelanggan` int(11) DEFAULT NULL,
  `id_layanan` int(11) DEFAULT NULL,
  `berat_kg` decimal(5,2) NOT NULL,
  `total_harga` decimal(10,2) DEFAULT NULL,
  `status` enum('Diterima','Dicuci','Disetrika','Siap Diambil','Selesai') DEFAULT 'Diterima',
  `catatan` text DEFAULT NULL,
  `tgl_masuk` datetime DEFAULT current_timestamp(),
  `estimasi_selesai` date DEFAULT NULL,
  `hari_terlambat` int(11) NOT NULL DEFAULT 0 COMMENT 'Jumlah hari order melewati estimasi_selesai saat siap diambil',
  `diskon_persen` decimal(5,2) NOT NULL DEFAULT 0.00 COMMENT 'Persentase potongan kompensasi keterlambatan yang diberikan',
  `potongan_rp` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT 'Nominal potongan (Rp) hasil dari diskon_persen x total_harga',
  `total_akhir` decimal(12,2) DEFAULT NULL COMMENT 'Total tagihan setelah dikurangi potongan_rp; NULL = belum dihitung / pakai total_harga'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tb_order`
--

INSERT INTO `tb_order` (`id_order`, `kode_order`, `id_pelanggan`, `id_layanan`, `berat_kg`, `total_harga`, `status`, `catatan`, `tgl_masuk`, `estimasi_selesai`, `hari_terlambat`, `diskon_persen`, `potongan_rp`, `total_akhir`) VALUES
(1, 'LD-001', 3, 1, 15.00, 105000.00, 'Selesai', '', '2026-06-26 11:06:42', '2026-06-28', 0, 0.00, 0.00, NULL),
(2, 'LD-002', 1, 1, 8.00, 56000.00, 'Selesai', '', '2026-06-27 14:05:12', '2026-06-29', 0, 0.00, 0.00, NULL),
(3, 'LD-003', 1, 2, 4.00, 20000.00, 'Selesai', '-', '2026-06-27 14:18:11', '2026-06-29', 0, 0.00, 0.00, NULL),
(4, 'LD-004', 13, 1, 10.00, 70000.00, 'Selesai', '-', '2026-06-27 15:29:44', '2026-06-29', 0, 0.00, 0.00, NULL),
(5, 'LD-005', 15, 2, 5.00, 25000.00, 'Selesai', 'Jangan lupa disikat', '2026-06-27 16:55:03', '2026-06-29', 0, 0.00, 0.00, NULL),
(6, 'LD-006', 10, 3, 7.00, 28000.00, 'Selesai', '-', '2026-06-27 16:58:10', '2026-06-29', 0, 0.00, 0.00, NULL),
(7, 'LD-007', 11, 2, 7.00, 35000.00, 'Selesai', 'Yang Wangiii', '2026-06-28 00:06:07', '2026-06-30', 0, 0.00, 0.00, NULL),
(8, 'LD-008', 14, 3, 2.00, 8000.00, 'Selesai', '-', '2026-06-28 00:06:42', '2026-06-30', 0, 0.00, 0.00, NULL),
(9, 'LD-009', 1, 4, 7.00, 84000.00, 'Selesai', '-', '2026-06-28 00:07:46', '2026-06-30', 0, 0.00, 0.00, NULL),
(10, 'LD-010', 16, 1, 3.00, 21000.00, 'Selesai', 'Dipacking rapih', '2026-06-28 12:54:06', '2026-06-29', 0, 0.00, 0.00, NULL),
(11, 'LD-011', 9, 4, 12.00, 144000.00, 'Selesai', '-', '2026-06-28 20:21:50', '2026-06-30', 11, 20.00, 28800.00, 115200.00),
(12, 'LD-012', 17, 8, 2.00, 20000.00, 'Selesai', '-', '2026-06-29 20:41:12', '2026-07-01', 0, 0.00, 0.00, NULL),
(13, 'LD-013', 18, 4, 5.00, 60000.00, 'Selesai', 'Harus disetrika rapih', '2026-07-07 14:39:26', '2026-07-07', 0, 0.00, 0.00, NULL),
(14, 'LD-014', 19, 1, 5.00, 35000.00, 'Selesai', '', '2026-07-07 14:50:05', '2026-07-09', 0, 0.00, 0.00, NULL),
(15, 'LD-015', 13, 4, 5.00, 60000.00, 'Selesai', '-', '2026-07-10 15:31:03', '2026-07-10', 0, 0.00, 0.00, NULL),
(16, 'LD-016', 11, 4, 10.00, 120000.00, 'Selesai', '-', '2026-07-10 15:52:51', '2026-07-10', 0, 0.00, 0.00, NULL),
(17, 'LD-017', 8, 3, 15.00, 60000.00, 'Selesai', '-', '2026-07-10 16:00:52', '2026-07-11', 0, 0.00, 0.00, NULL),
(18, 'LD-018', 14, 4, 7.00, 84000.00, 'Selesai', '-', '2026-07-10 16:14:36', '2026-07-10', 0, 0.00, 0.00, NULL),
(19, 'LD-019', 5, 4, 20.00, 240000.00, 'Selesai', '-', '2026-07-10 16:31:44', '2026-07-10', 0, 0.00, 0.00, NULL),
(20, 'LD-020', 15, 4, 3.00, 36000.00, 'Selesai', '-', '2026-07-10 16:34:31', '2026-07-10', 0, 0.00, 0.00, NULL),
(21, 'LD-021', 17, 4, 5.00, 60000.00, 'Selesai', '-', '2026-07-11 12:15:20', '2026-07-11', 0, 0.00, 0.00, 60000.00),
(22, 'LD-022', 15, 4, 10.00, 120000.00, 'Diterima', '-', '2026-07-11 12:15:45', '2026-07-11', 0, 0.00, 0.00, NULL),
(23, 'LD-023', 15, 2, 5.00, 25000.00, 'Selesai', '-', '2026-07-11 18:54:39', '2026-07-10', 1, 5.00, 1250.00, 23750.00),
(24, 'LD-024', 16, 4, 4.00, 48000.00, 'Selesai', '-', '2026-07-12 11:40:27', '2026-07-12', 0, 0.00, 0.00, 48000.00),
(25, 'LD-025', 11, 1, 14.00, 98000.00, 'Diterima', '-', '2026-07-12 12:22:38', '2026-07-15', 0, 0.00, 0.00, NULL),
(26, 'LD-026', 13, 2, 10.00, 50000.00, 'Siap Diambil', '-', '2026-07-12 12:22:59', '2026-07-14', 0, 0.00, 0.00, 50000.00);

-- --------------------------------------------------------

--
-- Table structure for table `tb_pelanggan`
--

CREATE TABLE `tb_pelanggan` (
  `id_pelanggan` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `no_hp` varchar(20) NOT NULL,
  `alamat` text DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tb_pelanggan`
--

INSERT INTO `tb_pelanggan` (`id_pelanggan`, `nama`, `no_hp`, `alamat`, `created_at`) VALUES
(1, 'Budi Santoso', '08123456789', 'Jl. Merdeka No. 12', '2026-06-26 10:10:59'),
(2, 'Siti Aminah', '08234567890', 'Jl. Sudirman No. 5', '2026-06-26 10:10:59'),
(3, 'Rehan Oli Bekas', '08345678901', 'Jl. Diponegoro No. 3', '2026-06-26 10:10:59'),
(4, 'Rina Susanti', '08456789012', 'Jl. Gatot Subroto No. 9', '2026-06-26 10:10:59'),
(5, 'Dewi Wulandari', '08567890123', 'Jl. Ahmad Yani No. 22', '2026-06-26 10:10:59'),
(8, 'Bambang Pacul', '08456156485', 'Jl. Swiss', '2026-06-27 14:36:19'),
(9, 'Puan Mahalini', '08456975246', 'Jl. Tongkol', '2026-06-27 14:37:17'),
(10, 'Roy Kiyoshi', '08579613458', 'Jl. Karma Buruk', '2026-06-27 14:37:52'),
(11, 'Pak Vincent', '08412467862', 'Jl. Orang Dua', '2026-06-27 14:38:44'),
(12, 'Bahlil Ganteng', '08465279546', 'Jl. Pertamax Mahal', '2026-06-27 15:19:26'),
(13, 'Megacan', '08764531957', 'Jl. Indosat', '2026-06-27 15:20:11'),
(14, 'Bowo', '08756342817', 'Jl. Sengketa', '2026-06-27 15:20:59'),
(15, 'Anton Urut', '08123548941', 'Jl. Minyak Tawon', '2026-06-27 15:21:32'),
(16, 'Fauzan', '08247875698', 'Jl. Songka', '2026-06-28 12:52:36'),
(17, 'Nayun', '08334455663', 'Jl.lily No.5', '2026-06-29 20:35:50'),
(18, 'Jannah', '08124974564', 'Jl. Larompong', '2026-07-07 14:34:32'),
(19, 'Nadin', '08567890031', 'Jl. Swadaya', '2026-07-07 14:49:08');

-- --------------------------------------------------------

--
-- Table structure for table `tb_pembayaran`
--

CREATE TABLE `tb_pembayaran` (
  `id_pembayaran` int(11) NOT NULL,
  `id_order` int(11) DEFAULT NULL,
  `nominal_bayar` decimal(10,2) DEFAULT NULL,
  `kembalian` decimal(10,2) DEFAULT NULL,
  `metode` enum('tunai','transfer') DEFAULT 'tunai',
  `tgl_bayar` datetime DEFAULT current_timestamp(),
  `id_pengguna` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tb_pembayaran`
--

INSERT INTO `tb_pembayaran` (`id_pembayaran`, `id_order`, `nominal_bayar`, `kembalian`, `metode`, `tgl_bayar`, `id_pengguna`) VALUES
(1, 1, 110000.00, 5000.00, 'transfer', '2026-06-26 11:08:05', 1),
(2, 2, 60000.00, 4000.00, 'tunai', '2026-06-27 14:07:13', 1),
(3, 3, 50000.00, 30000.00, 'tunai', '2026-06-27 15:30:46', 2),
(4, 4, 100000.00, 30000.00, 'tunai', '2026-06-27 16:36:40', 1),
(5, 6, 30000.00, 2000.00, 'tunai', '2026-06-27 16:59:06', 1),
(6, 7, 50000.00, 15000.00, 'transfer', '2026-06-28 00:09:45', 1),
(7, 10, 50000.00, 29000.00, 'transfer', '2026-06-28 12:55:19', 2),
(8, 12, 50000.00, 30000.00, 'tunai', '2026-06-29 20:45:37', 1),
(9, 13, 60000.00, 0.00, 'transfer', '2026-07-07 14:42:07', 2),
(10, 14, 40000.00, 5000.00, 'tunai', '2026-07-07 14:52:23', 2),
(11, 8, 10000.00, 2000.00, 'tunai', '2026-07-09 20:18:40', 1),
(12, 15, 70000.00, 10000.00, 'tunai', '2026-07-10 15:32:14', 1),
(13, 16, 120000.00, 0.00, 'transfer', '2026-07-10 15:53:52', 1),
(14, 17, 70000.00, 10000.00, 'tunai', '2026-07-10 16:01:40', 1),
(15, 18, 90000.00, 6000.00, 'tunai', '2026-07-10 16:22:13', 1),
(16, 19, 240000.00, 0.00, 'transfer', '2026-07-10 16:32:19', 1),
(17, 20, 40000.00, 4000.00, 'tunai', '2026-07-10 16:35:02', 1),
(18, 23, 25000.00, 1250.00, 'tunai', '2026-07-11 18:55:44', 1),
(19, 21, 60000.00, 0.00, 'tunai', '2026-07-11 23:11:54', 1),
(20, 24, 50000.00, 2000.00, 'tunai', '2026-07-12 11:40:57', 1),
(21, 11, 116000.00, 800.00, 'tunai', '2026-07-12 13:08:11', 1);

-- --------------------------------------------------------

--
-- Table structure for table `tb_pengaturan`
--

CREATE TABLE `tb_pengaturan` (
  `id` int(11) NOT NULL DEFAULT 1,
  `nama_usaha` varchar(150) NOT NULL,
  `telepon` varchar(50) DEFAULT NULL,
  `alamat` varchar(255) DEFAULT NULL,
  `jam_buka` varchar(10) DEFAULT NULL,
  `jam_tutup` varchar(10) DEFAULT NULL,
  `cetak_otomatis` tinyint(1) NOT NULL DEFAULT 1,
  `konfirmasi_hapus` tinyint(1) NOT NULL DEFAULT 1,
  `notifikasi_terlambat` tinyint(1) NOT NULL DEFAULT 1,
  `kompensasi_aktif` tinyint(1) NOT NULL DEFAULT 1 COMMENT 'Aktif/nonaktifkan fitur kompensasi keterlambatan',
  `diskon_per_hari` decimal(5,2) NOT NULL DEFAULT 5.00 COMMENT 'Persentase potongan per hari keterlambatan',
  `diskon_maksimal` decimal(5,2) NOT NULL DEFAULT 20.00 COMMENT 'Batas maksimal persentase potongan'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tb_pengaturan`
--

INSERT INTO `tb_pengaturan` (`id`, `nama_usaha`, `telepon`, `alamat`, `jam_buka`, `jam_tutup`, `cetak_otomatis`, `konfirmasi_hapus`, `notifikasi_terlambat`, `kompensasi_aktif`, `diskon_per_hari`, `diskon_maksimal`) VALUES
(1, 'Laundry Bersih Jaya', '022-1234567', 'Jl. Merdeka No. 10', '07:00', '21:00', 1, 1, 1, 1, 5.00, 20.00);

-- --------------------------------------------------------

--
-- Table structure for table `tb_pengguna`
--

CREATE TABLE `tb_pengguna` (
  `id_pengguna` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('admin','kasir') DEFAULT 'kasir',
  `status` enum('aktif','nonaktif') DEFAULT 'aktif'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tb_pengguna`
--

INSERT INTO `tb_pengguna` (`id_pengguna`, `nama`, `username`, `password`, `role`, `status`) VALUES
(1, 'Fachril', 'admin', '202cb962ac59075b964b07152d234b70', 'admin', 'aktif'),
(2, 'Elvara', 'kasir', '202cb962ac59075b964b07152d234b70', 'kasir', 'aktif');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `tb_layanan`
--
ALTER TABLE `tb_layanan`
  ADD PRIMARY KEY (`id_layanan`);

--
-- Indexes for table `tb_order`
--
ALTER TABLE `tb_order`
  ADD PRIMARY KEY (`id_order`),
  ADD UNIQUE KEY `kode_order` (`kode_order`),
  ADD KEY `id_pelanggan` (`id_pelanggan`),
  ADD KEY `id_layanan` (`id_layanan`);

--
-- Indexes for table `tb_pelanggan`
--
ALTER TABLE `tb_pelanggan`
  ADD PRIMARY KEY (`id_pelanggan`);

--
-- Indexes for table `tb_pembayaran`
--
ALTER TABLE `tb_pembayaran`
  ADD PRIMARY KEY (`id_pembayaran`),
  ADD KEY `id_order` (`id_order`),
  ADD KEY `id_pengguna` (`id_pengguna`);

--
-- Indexes for table `tb_pengaturan`
--
ALTER TABLE `tb_pengaturan`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tb_pengguna`
--
ALTER TABLE `tb_pengguna`
  ADD PRIMARY KEY (`id_pengguna`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `tb_layanan`
--
ALTER TABLE `tb_layanan`
  MODIFY `id_layanan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `tb_order`
--
ALTER TABLE `tb_order`
  MODIFY `id_order` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=27;

--
-- AUTO_INCREMENT for table `tb_pelanggan`
--
ALTER TABLE `tb_pelanggan`
  MODIFY `id_pelanggan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT for table `tb_pembayaran`
--
ALTER TABLE `tb_pembayaran`
  MODIFY `id_pembayaran` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT for table `tb_pengguna`
--
ALTER TABLE `tb_pengguna`
  MODIFY `id_pengguna` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `tb_order`
--
ALTER TABLE `tb_order`
  ADD CONSTRAINT `tb_order_ibfk_1` FOREIGN KEY (`id_pelanggan`) REFERENCES `tb_pelanggan` (`id_pelanggan`) ON DELETE SET NULL,
  ADD CONSTRAINT `tb_order_ibfk_2` FOREIGN KEY (`id_layanan`) REFERENCES `tb_layanan` (`id_layanan`) ON DELETE SET NULL;

--
-- Constraints for table `tb_pembayaran`
--
ALTER TABLE `tb_pembayaran`
  ADD CONSTRAINT `tb_pembayaran_ibfk_1` FOREIGN KEY (`id_order`) REFERENCES `tb_order` (`id_order`) ON DELETE SET NULL,
  ADD CONSTRAINT `tb_pembayaran_ibfk_2` FOREIGN KEY (`id_pengguna`) REFERENCES `tb_pengguna` (`id_pengguna`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

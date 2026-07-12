import java.sql.Connection;
import java.sql.ResultSet;

/**
 * Pengaturan — cache nilai pengaturan umum LaundryPro di memori.
 * Dimuat sekali saat login (lihat AppFrame.aksiLogin) dan disegarkan lagi
 * setiap kali PanelPengaturan berhasil menyimpan perubahan, supaya panel
 * lain (mis. PanelPembayaran untuk cetak nota, PanelMonitoring untuk
 * notifikasi order terlambat & kompensasi keterlambatan) bisa memakai
 * nilai terbaru tanpa query ulang.
 */
public class Pengaturan {

    /** Cetak nota otomatis begitu transaksi pembayaran selesai */
    public static boolean cetakOtomatis       = true;

    /** Tampilkan dialog konfirmasi sebelum menghapus data */
    public static boolean konfirmasiHapus     = true;

    /** Tandai/highlight order yang melewati estimasi waktu selesai */
    public static boolean notifikasiTerlambat = true;

    /** Aktifkan kompensasi otomatis (potongan harga) untuk order yang telat */
    public static boolean kompensasiAktif = true;

    /** Persentase potongan harga per hari keterlambatan */
    public static double  diskonPerHari   = 5.0;

    /** Batas maksimal persentase potongan, supaya toko tidak rugi berlebihan
     *  meskipun order telat sangat lama */
    public static double  diskonMaksimal  = 20.0;

    /** Muat ulang nilai dari tabel tb_pengaturan (baris id=1) */
    public static void muat() {
        String sql = "SELECT cetak_otomatis, konfirmasi_hapus, notifikasi_terlambat, " +
                     "kompensasi_aktif, diskon_per_hari, diskon_maksimal " +
                     "FROM tb_pengaturan WHERE id=1";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            if (rs.next()) {
                cetakOtomatis       = rs.getBoolean(1);
                konfirmasiHapus     = rs.getBoolean(2);
                notifikasiTerlambat = rs.getBoolean(3);
                kompensasiAktif     = rs.getBoolean(4);
                diskonPerHari       = rs.getDouble(5);
                diskonMaksimal      = rs.getDouble(6);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /**
     * Hitung persentase diskon kompensasi keterlambatan berdasarkan jumlah
     * hari order melewati estimasi selesai.
     * Aturan: persen = hariTerlambat x diskonPerHari, dibatasi diskonMaksimal
     * supaya potongan tidak membengkak tanpa batas pada keterlambatan lama.
     *
     * @param hariTerlambat jumlah hari melewati estimasi (0 / negatif = tidak telat)
     * @return persentase diskon (0 jika tidak telat atau fitur nonaktif)
     */
    public static double hitungDiskonPersen(int hariTerlambat) {
        if (!kompensasiAktif || hariTerlambat <= 0) return 0;
        double persen = hariTerlambat * diskonPerHari;
        return Math.min(persen, diskonMaksimal);
    }
}

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelMonitoring extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField txtCari;
    private JComboBox<String> cmbStatus;
    private JLabel lblRingkasanTerlambat;

    private static final String[] URUTAN = {
        "Diterima","Dicuci","Disetrika","Siap Diambil","Selesai"
    };

    public PanelMonitoring(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        // Header
        JPanel hdr = Theme.pageHeader("Monitoring Status Cucian", "Status / Semua Order Aktif");
        add(hdr, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(Theme.PAGE_BG);
        center.setBorder(new EmptyBorder(14, 16, 14, 16));

        // Progress bar status
        center.add(buatProgressBar(), BorderLayout.NORTH);

        // Filter + ringkasan + tabel
        JPanel main = new JPanel(new BorderLayout(0, 8));
        main.setBackground(Theme.PAGE_BG);

        JPanel topWrap = new JPanel(new BorderLayout(0, 6));
        topWrap.setBackground(Theme.PAGE_BG);
        topWrap.add(buatFilterBar(), BorderLayout.NORTH);
        topWrap.add(buatRingkasanBar(), BorderLayout.SOUTH);

        main.add(topWrap, BorderLayout.NORTH);
        main.add(buatTabelPanel(), BorderLayout.CENTER);
        main.add(buatAksiBar(), BorderLayout.SOUTH);

        center.add(main, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buatProgressBar() {
        JPanel p = new JPanel(new GridLayout(1, 5, 0, 0));
        p.setBackground(Theme.PAGE_BG);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.setBorder(new EmptyBorder(0, 0, 6, 0));
        String[] labels = {"1. Diterima","2. Dicuci","3. Disetrika","4. Siap Diambil","5. Selesai"};
        Color[]  colors = {Theme.TEXT_SEC, Theme.BLUE, Theme.ORANGE, Theme.GREEN, Theme.TEAL};
        for (int i = 0; i < labels.length; i++) {
            JLabel l = new JLabel(labels[i], SwingConstants.CENTER);
            l.setFont(new Font("Arial", Font.BOLD, 11));
            l.setForeground(colors[i]);
            l.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, colors[i]));
            p.add(l);
        }
        return p;
    }

    private JPanel buatFilterBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setBackground(Theme.PAGE_BG);
        txtCari = Theme.inputField();
        txtCari.putClientProperty("JTextField.placeholderText","Cari no. order / nama pelanggan...");
        txtCari.setPreferredSize(new Dimension(220, 34));

        cmbStatus = Theme.comboBox();
        cmbStatus.addItem("Semua Status");
        for (int i = 0; i < URUTAN.length - 1; i++) cmbStatus.addItem(URUTAN[i]);
        cmbStatus.setPreferredSize(new Dimension(140, 34));

        
        JButton btnRefresh = Theme.btnSekunder("↻ Refresh");
        btnRefresh.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        
        btnRefresh.addActionListener(e -> muatData());

        p.add(new JLabel("Cari:")); p.add(txtCari);
        p.add(new JLabel("Status:")); p.add(cmbStatus);
        p.add(btnRefresh);
        return p;
    }

    /** Baris ringkasan "⚠ N order terlambat" — muncul hanya kalau ada order
     *  terlambat DAN toggle "Notifikasi order terlambat" di Pengaturan ON.
     *  Pola sama seperti lblTotalKritis di monitoring stok AlfaERP. */
    private JPanel buatRingkasanBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(0, 0, 2, 0));

        lblRingkasanTerlambat = new JLabel("");
        lblRingkasanTerlambat.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        lblRingkasanTerlambat.setOpaque(true);
        lblRingkasanTerlambat.setBorder(new EmptyBorder(5, 12, 5, 12));
        lblRingkasanTerlambat.setVisible(false);

        p.add(lblRingkasanTerlambat);
        return p;
    }

    private void perbaruiRingkasan(int jumlahTerlambat) {
        if (!Pengaturan.notifikasiTerlambat || jumlahTerlambat <= 0) {
            lblRingkasanTerlambat.setVisible(false);
            return;
        }
        lblRingkasanTerlambat.setText("\u26A0  " + jumlahTerlambat +
            (jumlahTerlambat == 1 ? " order terlambat" : " order terlambat"));
        lblRingkasanTerlambat.setBackground(Theme.RED_BG);
        lblRingkasanTerlambat.setForeground(Theme.RED);
        lblRingkasanTerlambat.setVisible(true);
    }

    private JScrollPane buatTabelPanel() {
        // Kolom terakhir "HariTerlambat" disembunyikan — dipakai internal
        // untuk badge & pengurutan, bukan untuk ditampilkan apa adanya.
        String[] col = {"ID","No Order","Pelanggan","Layanan","Berat","Est. Selesai","Status","HariTerlambat"};
        model = new DefaultTableModel(col, 0) { public boolean isCellEditable(int r,int c){return false;} };
        tbl   = new JTable(model);
        Theme.styleTable(tbl);
        Theme.hideCol(tbl, 0);
        Theme.hideCol(tbl, 7);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(130);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(60);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(90);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(170);

        // Override renderer default supaya baris order yang TERLAMBAT (estimasi
        // selesai sudah lewat & status belum Selesai) disorot merah — hanya
        // kalau toggle "Notifikasi order terlambat" di Pengaturan Umum ON.
        tbl.setDefaultRenderer(Object.class, (table, val, sel, foc, row, c) -> {
            JLabel lb = new JLabel(val == null ? "" : val.toString());
            lb.setFont(Theme.F_BODY);
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true);

            boolean terlambat = Pengaturan.notifikasiTerlambat && isTerlambat(row);
            Color bg;
            if (sel) bg = Theme.ROW_SELECT;
            else if (terlambat) bg = new Color(0xFCE8E8);
            else bg = (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));

            lb.setBackground(bg);
            lb.setForeground(terlambat && !sel ? Theme.RED : Theme.TEXT_PRI);
            return lb;
        });

        // Badge status — tampilkan "Terlambat X hari" (bukan cuma tanda ⚠)
        // supaya staff langsung tahu urgensinya.
        tbl.getColumnModel().getColumn(6).setCellRenderer((table,val,sel,foc,row,c) -> {
            String teks = val==null?"":val.toString();
            int hari = hariTerlambat(row);
            boolean terlambat = Pengaturan.notifikasiTerlambat && hari > 0;
            JLabel lb = Theme.badge(teks);
            if (terlambat) {
                lb.setText(teks + " \u26A0 " + hari + (hari == 1 ? " hari" : " hari"));
                lb.setPreferredSize(new Dimension(150, 24));
                lb.setBackground(Theme.RED_BG);
                lb.setForeground(Theme.RED);
            }
            if (sel) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });
        return Theme.scroll(tbl);
    }

    /** Cek apakah order pada baris tersebut terlambat (hari terlambat > 0) */
    private boolean isTerlambat(int row) {
        return hariTerlambat(row) > 0;
    }

    /** Ambil jumlah hari terlambat dari kolom tersembunyi (hasil DATEDIFF di SQL) */
    private int hariTerlambat(int row) {
        if (row < 0 || row >= model.getRowCount()) return 0;
        Object val = model.getValueAt(row, 7);
        return val == null ? 0 : ((Number) val).intValue();
    }

    private JPanel buatAksiBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setBackground(Theme.PAGE_BG);
        JButton btnUpdate = Theme.btnPrimer("▶  Update Status");
        btnUpdate.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        btnUpdate.setBackground(Theme.GREEN);
        btnUpdate.addActionListener(e -> updateStatus());
        JLabel info = new JLabel("  Pilih order → klik Update Status untuk maju ke tahap berikutnya.");
        info.setFont(Theme.F_SMALL); info.setForeground(Theme.TEXT_SEC);
        p.add(btnUpdate); p.add(info);
        return p;
    }

    public void refresh() { muatData(); }

    private void muatData() {
        model.setRowCount(0);
        String kw  = txtCari.getText().trim();
        String st  = (String) cmbStatus.getSelectedItem();

        // DATEDIFF(CURDATE(), estimasi_selesai) > 0 → sudah lewat estimasi.
        // Dipakai untuk kolom tersembunyi HariTerlambat, badge, dan sorting.
        StringBuilder sql = new StringBuilder(
            "SELECT o.id_order,o.kode_order,p.nama,l.nama_layanan,o.berat_kg," +
            "DATE_FORMAT(o.estimasi_selesai,'%d/%m/%Y'),o.status," +
            "DATEDIFF(CURDATE(), o.estimasi_selesai) " +
            "FROM tb_order o " +
            "JOIN tb_pelanggan p ON o.id_pelanggan=p.id_pelanggan " +
            "JOIN tb_layanan l   ON o.id_layanan=l.id_layanan " +
            "WHERE o.status!='Selesai' ");
        if (!kw.isEmpty())
            sql.append("AND (o.kode_order LIKE '%").append(kw).append("%' OR p.nama LIKE '%").append(kw).append("%') ");
        if (!"Semua Status".equals(st))
            sql.append("AND o.status='").append(st).append("' ");

        // Urutkan order terlambat ke atas — tapi hanya kalau notifikasi
        // terlambat aktif; kalau OFF, urutan tetap sederhana (id terbaru dulu).
        if (Pengaturan.notifikasiTerlambat)
            sql.append("ORDER BY (DATEDIFF(CURDATE(), o.estimasi_selesai) > 0) DESC, o.id_order DESC");
        else
            sql.append("ORDER BY o.id_order DESC");

        int jumlahTerlambat = 0;
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql.toString())) {
            while (rs.next()) {
                int hari = rs.getInt(8);
                model.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getDouble(5)+" kg",
                    rs.getString(6), rs.getString(7), hari
                });
                if (hari > 0) jumlahTerlambat++;
            }
        } catch (Exception e) { e.printStackTrace(); }

        perbaruiRingkasan(jumlahTerlambat);
    }

    private void updateStatus() {
        int row = tbl.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(app,"Pilih order terlebih dahulu!"); return; }
        int    id   = (int)    model.getValueAt(row, 0);
        String kode = (String) model.getValueAt(row, 1);
        String curr = (String) model.getValueAt(row, 6);
        String next = "";
        for (int i = 0; i < URUTAN.length - 1; i++) {
            if (URUTAN[i].equals(curr)) { next = URUTAN[i+1]; break; }
        }
        if (next.isEmpty()) { JOptionPane.showMessageDialog(app,"Status sudah di tahap akhir!"); return; }

        int ok = JOptionPane.showConfirmDialog(app,
            "Update status order " + kode + "\n\"" + curr + "\"  →  \"" + next + "\"?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        // Jika status sekarang Siap Diambil, cek dulu apakah sudah dibayar
        if ("Siap Diambil".equals(curr)) {

            try (Connection con = KoneksiDB.get();
                 PreparedStatement cek = con.prepareStatement(
                     "SELECT COUNT(*) FROM tb_pembayaran WHERE id_order=?")) {

                cek.setInt(1, id);

                ResultSet rs = cek.executeQuery();

                if (rs.next() && rs.getInt(1) == 0) {

                    JOptionPane.showMessageDialog(app,
                        "Order belum dibayar!\nSilakan lakukan pembayaran terlebih dahulu.");

                    app.kePembayaran();
                    app.getPanelPembayaran().refresh();

                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(app, ex.getMessage());
                return;
            }
        }

                try (Connection con = KoneksiDB.get();
                     PreparedStatement ps = con.prepareStatement(
                         "UPDATE tb_order SET status=? WHERE id_order=?")) {
                    ps.setString(1, next); ps.setInt(2, id);
                    ps.executeUpdate();

        // Order baru saja mencapai "Siap Diambil" → ini titik order selesai
        // dikerjakan, jadi hitung apakah telat dari estimasi_selesai dan
        // simpan kompensasi (potongan harga) otomatis jika berlaku.
        String infoKompensasi = "";
        if ("Siap Diambil".equals(next)) {
            infoKompensasi = hitungDanSimpanKompensasi(id);
        }

        muatData();

        if ("Siap Diambil".equals(next)) {
            JOptionPane.showMessageDialog(app, "Order siap dibayar!" + infoKompensasi);

            app.kePembayaran();                  // pindah panel
            app.getPanelPembayaran().refresh(); // refresh data pembayaran
        }
                    JOptionPane.showMessageDialog(app,"Status berhasil diupdate ke: " + next);
                } catch (Exception e) { JOptionPane.showMessageDialog(app,"Gagal: "+e.getMessage()); }
            }

    /**
     * Hitung jumlah hari keterlambatan (estimasi_selesai vs saat ini) untuk
     * order yang baru mencapai "Siap Diambil", lalu simpan hasil kompensasi
     * (diskon_persen, potongan_rp, total_akhir) ke tb_order sesuai aturan
     * yang diatur staff di Pengaturan > Kompensasi Keterlambatan.
     *
     * @return teks tambahan (kosong jika tidak telat / kompensasi nonaktif)
     *         untuk ditampilkan pada dialog info ke staff.
     */
    private String hitungDanSimpanKompensasi(int idOrder) {
        try (Connection con = KoneksiDB.get()) {
            double totalHarga    = 0;
            int    hariTerlambat = 0;

            try (PreparedStatement cek = con.prepareStatement(
                    "SELECT total_harga, GREATEST(DATEDIFF(CURDATE(), estimasi_selesai), 0) " +
                    "FROM tb_order WHERE id_order=?")) {
                cek.setInt(1, idOrder);
                ResultSet rs = cek.executeQuery();
                if (rs.next()) {
                    totalHarga    = rs.getDouble(1);
                    hariTerlambat = rs.getInt(2);
                }
            }

            double diskonPersen = Pengaturan.hitungDiskonPersen(hariTerlambat);
            double potongan     = totalHarga * diskonPersen / 100.0;
            double totalAkhir   = totalHarga - potongan;

            try (PreparedStatement up = con.prepareStatement(
                    "UPDATE tb_order SET hari_terlambat=?, diskon_persen=?, potongan_rp=?, total_akhir=? " +
                    "WHERE id_order=?")) {
                up.setInt(1, hariTerlambat);
                up.setDouble(2, diskonPersen);
                up.setDouble(3, potongan);
                up.setDouble(4, totalAkhir);
                up.setInt(5, idOrder);
                up.executeUpdate();
            }

            if (diskonPersen > 0) {
                return "\n\n\u26A0 Order ini terlambat " + hariTerlambat +
                       (hariTerlambat == 1 ? " hari" : " hari") + " dari estimasi.\n" +
                       "Pelanggan otomatis mendapat kompensasi potongan " +
                       String.format("%.0f", diskonPersen) + "% (Rp " +
                       String.format("%,.0f", potongan) + ") dari total tagihan.";
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "";
    }
}
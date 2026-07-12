import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PanelPembayaran extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;

    // Detail order (read-only)
    private JLabel lblKode, lblPelanggan, lblLayanan, lblBerat, lblTotal;
    private JLabel lblDiskonInfo;
    private int    idOrderDipilih = 0;
    private double totalTagihan   = 0;
    // Info kompensasi keterlambatan order yang sedang dipilih (0 jika tidak telat)
    private double totalSebelumDiskon = 0;
    private double potonganRp         = 0;
    private double diskonPersenOrder  = 0;

    // Input pembayaran
    private JComboBox<String> cmbMetode;
    private JTextField        fNominal;
    private JLabel            lblKembalian;
    private JButton           btnBayar;
    private JButton           btnLihatNota;

    // ── Snapshot nota transaksi TERAKHIR yang berhasil dibayar ──
    // Dipakai oleh tombol "Lihat Nota Terakhir" supaya kasir tetap bisa
    // membuka struk kapan saja, terlepas dari toggle cetakOtomatis.
    private boolean adaNotaTerakhir = false;
    private String  lnKode, lnPelanggan, lnLayanan, lnBerat, lnMetode;
    private double  lnTotal, lnBayar, lnKembalian;
    private double  lnTotalSebelum, lnPotongan, lnDiskonPersen;

    public PanelPembayaran(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        // Header
        JPanel hdr = Theme.pageHeader("Proses Pembayaran", "Pembayaran / Pilih Order");
        add(hdr, BorderLayout.NORTH);

        // Split: daftar order kiri | form kanan
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(480);
        split.setDividerSize(1);
        split.setBorder(null);

        split.setLeftComponent(buatDaftarPanel());

        // Bungkus form kanan dengan BorderLayout.NORTH supaya kontennya
        // selalu menempel di ATAS scroll pane, tidak "mengambang" di
        // tengah ketika tinggi window lebih besar dari tinggi form.
        JPanel wrapKanan = new JPanel(new BorderLayout());
        wrapKanan.setBackground(Theme.WHITE);
        wrapKanan.add(buatFormPanel(), BorderLayout.NORTH);
        JScrollPane scrollKanan = new JScrollPane(wrapKanan);
        scrollKanan.setBorder(null);
        scrollKanan.getViewport().setBackground(Theme.WHITE);
        scrollKanan.getVerticalScrollBar().setUnitIncrement(12);
        split.setRightComponent(scrollKanan);
        add(split, BorderLayout.CENTER);
    }

    // ── Kiri: daftar order siap diambil ──────────────────────────────────
    private JPanel buatDaftarPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(14, 16, 14, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.PAGE_BG);
        top.setBorder(new EmptyBorder(0, 0, 8, 0));
        JLabel lbl = new JLabel("Order Siap Diambil / Dibayar");
        lbl.setFont(Theme.F_HEAD); lbl.setForeground(Theme.NAVY);
        top.add(lbl, BorderLayout.WEST);

        String[] col = {"ID","No Order","Pelanggan","Layanan","Total Tagihan"};
        model = new DefaultTableModel(col, 0) { public boolean isCellEditable(int r,int c){return false;} };
        tbl   = new JTable(model);
        Theme.styleTable(tbl);
        Theme.hideCol(tbl, 0);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(100);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tbl.getSelectedRow() >= 0)
                isiDetail((int) model.getValueAt(tbl.getSelectedRow(), 0));
        });

        p.add(top, BorderLayout.NORTH);
        p.add(Theme.scroll(tbl), BorderLayout.CENTER);
        return p;
    }

    // ── Kanan: form pembayaran ────────────────────────────────────────────
    private JPanel buatFormPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER),
            new EmptyBorder(20, 20, 20, 20)
        ));

        Dimension d = new Dimension(Integer.MAX_VALUE, 34);

        // ── Detail order (read-only) ──
        JLabel lDetailHdr = new JLabel("DETAIL ORDER");
        lDetailHdr.setFont(Theme.F_HEAD); lDetailHdr.setForeground(Theme.NAVY);
        lDetailHdr.setAlignmentX(LEFT_ALIGNMENT);

        lblKode      = infoLabel("—");
        lblPelanggan = infoLabel("—");
        lblLayanan   = infoLabel("—");
        lblBerat     = infoLabel("—");

        JPanel gridDetail = new JPanel(new GridLayout(2, 2, 8, 6));
        gridDetail.setBackground(Theme.WHITE);
        gridDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        gridDetail.setAlignmentX(LEFT_ALIGNMENT);
        gridDetail.add(pairPanel("No. Order", lblKode));
        gridDetail.add(pairPanel("Pelanggan", lblPelanggan));
        gridDetail.add(pairPanel("Layanan",   lblLayanan));
        gridDetail.add(pairPanel("Berat",     lblBerat));

        // Info kompensasi keterlambatan — tampil hanya kalau order yang
        // dipilih terlambat dan mendapat potongan otomatis.
        lblDiskonInfo = new JLabel(" ");
        lblDiskonInfo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        lblDiskonInfo.setForeground(Theme.ORANGE);
        lblDiskonInfo.setOpaque(true);
        lblDiskonInfo.setBackground(Theme.ORANGE_BG);
        lblDiskonInfo.setBorder(new EmptyBorder(6, 10, 6, 10));
        lblDiskonInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        lblDiskonInfo.setAlignmentX(LEFT_ALIGNMENT);
        lblDiskonInfo.setVisible(false);

        // Total tagihan box
        JPanel totalBox = new JPanel(new BorderLayout());
        totalBox.setBackground(Theme.LIGHT_BLUE);
        totalBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        totalBox.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lTotLbl = new JLabel("TOTAL TAGIHAN");
        lTotLbl.setFont(new Font("Arial", Font.BOLD, 12)); lTotLbl.setForeground(Theme.NAVY);
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 20)); lblTotal.setForeground(Theme.NAVY);
        totalBox.add(lTotLbl, BorderLayout.WEST); totalBox.add(lblTotal, BorderLayout.EAST);

        // ── Pembayaran ──
        JLabel lByrHdr = new JLabel("PEMBAYARAN");
        lByrHdr.setFont(Theme.F_HEAD); lByrHdr.setForeground(Theme.NAVY);
        lByrHdr.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lMetode = Theme.formLabel("Metode Pembayaran"); lMetode.setAlignmentX(LEFT_ALIGNMENT);
        cmbMetode = Theme.comboBox(); cmbMetode.addItem("Tunai"); cmbMetode.addItem("Transfer");
        cmbMetode.setMaximumSize(d); cmbMetode.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lNominal = Theme.formLabel("Nominal Bayar (Rp) *"); lNominal.setAlignmentX(LEFT_ALIGNMENT);
        fNominal = Theme.inputField(); fNominal.setMaximumSize(d); fNominal.setAlignmentX(LEFT_ALIGNMENT);
        fNominal.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { hitungKembalian(); }
            public void removeUpdate(DocumentEvent e)  { hitungKembalian(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        JLabel lKemb = Theme.formLabel("Kembalian"); lKemb.setAlignmentX(LEFT_ALIGNMENT);
        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("Arial", Font.BOLD, 16));
        lblKembalian.setForeground(Theme.GREEN);
        lblKembalian.setOpaque(true);
        lblKembalian.setBackground(Theme.GREEN_BG);
        lblKembalian.setBorder(new EmptyBorder(6, 10, 6, 10));
        lblKembalian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        lblKembalian.setAlignmentX(LEFT_ALIGNMENT);

        // Tombol
        btnBayar = Theme.btnPrimer("✔  Proses Pembayaran");
        btnBayar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnBayar.setBackground(Theme.GREEN);
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); btnBayar.setAlignmentX(LEFT_ALIGNMENT);
        btnBayar.setEnabled(false);
        btnBayar.addActionListener(e -> prosesBayar());

        JButton btnBatal = Theme.btnSekunder("Batal");
        btnBatal.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnBatal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34)); btnBatal.setAlignmentX(LEFT_ALIGNMENT);
        btnBatal.addActionListener(e -> bersihkan());

        // Tombol "Lihat Nota Terakhir" — selalu ada, aktif begitu ada
        // minimal satu transaksi sukses di sesi ini (terlepas dari toggle
        // cetakOtomatis di Pengaturan Umum)
        btnLihatNota = Theme.btnSekunder("🧾  Lihat Nota Terakhir");
        btnLihatNota.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnLihatNota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34)); btnLihatNota.setAlignmentX(LEFT_ALIGNMENT);
        btnLihatNota.setEnabled(false);
        btnLihatNota.addActionListener(e -> bukaNotaTerakhir());

        // Assemble
        p.add(lDetailHdr);    p.add(Box.createVerticalStrut(12));
        p.add(gridDetail);    p.add(Box.createVerticalStrut(8));
        p.add(lblDiskonInfo); p.add(Box.createVerticalStrut(8));
        p.add(totalBox);      p.add(Box.createVerticalStrut(16));
        p.add(Theme.sep());   p.add(Box.createVerticalStrut(16));
        p.add(lByrHdr);       p.add(Box.createVerticalStrut(12));
        p.add(lMetode);       p.add(Box.createVerticalStrut(4)); p.add(cmbMetode);   p.add(Box.createVerticalStrut(12));
        p.add(lNominal);      p.add(Box.createVerticalStrut(4)); p.add(fNominal);    p.add(Box.createVerticalStrut(12));
        p.add(lKemb);         p.add(Box.createVerticalStrut(4)); p.add(lblKembalian);p.add(Box.createVerticalStrut(20));
        p.add(btnBayar);      p.add(Box.createVerticalStrut(8)); p.add(btnBatal);
        p.add(Box.createVerticalStrut(8)); p.add(btnLihatNota);
        p.add(Box.createVerticalGlue());
        return p;
    }

    // Dipanggil setiap kali halaman Pembayaran dibuka dari navbar. Selain
    // memuat ulang daftar order, panel detail ikut dibersihkan supaya
    // tidak ada info order/kompensasi "basi" yang masih nyangkut dari
    // kunjungan sebelumnya — kasir wajib pilih ulang order setiap kali
    // halaman ini dibuka, sehingga data yang tampil selalu segar.
    public void refresh() {
        bersihkan();
        muatDaftar();
    }

    private void muatDaftar() {
        model.setRowCount(0);
        // Ambil total_harga & total_akhir sekaligus — keputusan mana yang
        // ditampilkan diputuskan di Java berdasarkan toggle
        // Pengaturan.kompensasiAktif SAAT INI, bukan dibekukan dari nilai
        // yang kebetulan tersimpan di database. Dengan begitu, mematikan
        // toggle "Aktifkan kompensasi keterlambatan" langsung menyembunyikan
        // potongan pada SEMUA order yang belum dibayar, walau potongan itu
        // sudah sempat dihitung & disimpan sebelumnya saat toggle masih ON.
        String sql = "SELECT o.id_order,o.kode_order,p.nama,l.nama_layanan," +
                     "o.total_harga,o.total_akhir " +
                     "FROM tb_order o JOIN tb_pelanggan p ON o.id_pelanggan=p.id_pelanggan " +
                     "JOIN tb_layanan l ON o.id_layanan=l.id_layanan " +
                     "WHERE o.status='Siap Diambil' ORDER BY o.id_order DESC";
        try (Connection con = KoneksiDB.get(); ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                double totalHarga    = rs.getDouble("total_harga");
                double totalAkhir    = rs.getDouble("total_akhir");
                boolean adaTotalAkhir = !rs.wasNull();
                double totalTampil = (Pengaturan.kompensasiAktif && adaTotalAkhir) ? totalAkhir : totalHarga;
                model.addRow(new Object[]{
                    rs.getInt("id_order"), rs.getString("kode_order"), rs.getString("nama"),
                    rs.getString("nama_layanan"), "Rp "+String.format("%,.0f", totalTampil)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void isiDetail(int idOrder) {
        idOrderDipilih = idOrder;
        String sql = "SELECT o.kode_order,p.nama,l.nama_layanan,o.berat_kg,o.total_harga," +
                     "o.total_akhir,o.diskon_persen,o.potongan_rp,o.hari_terlambat " +
                     "FROM tb_order o JOIN tb_pelanggan p ON o.id_pelanggan=p.id_pelanggan " +
                     "JOIN tb_layanan l ON o.id_layanan=l.id_layanan WHERE o.id_order=?";
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrder);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblKode.setText(rs.getString("kode_order"));
                lblPelanggan.setText(rs.getString("nama"));
                lblLayanan.setText(rs.getString("nama_layanan"));
                lblBerat.setText(rs.getDouble("berat_kg")+" kg");

                totalSebelumDiskon = rs.getDouble("total_harga");
                double totalAkhirDb   = rs.getDouble("total_akhir");
                boolean adaTotalAkhir = !rs.wasNull();
                double diskonPersenDb = rs.getDouble("diskon_persen");
                double potonganDb     = rs.getDouble("potongan_rp");
                int hariTerlambat     = rs.getInt("hari_terlambat");

                // Gerbang utama: kalau toggle "Aktifkan kompensasi
                // keterlambatan" SEDANG mati, order ini dianggap TIDAK
                // dapat potongan sama sekali di halaman ini — walaupun
                // potongannya dulu sempat dihitung & disimpan waktu
                // togglenya masih aktif. Toggle jadi kill-switch yang
                // benar-benar langsung berlaku ke semua order yang belum
                // dibayar, tanpa perlu order-nya diproses ulang.
                boolean tampilkanDiskon = Pengaturan.kompensasiAktif && adaTotalAkhir && potonganDb > 0;

                if (tampilkanDiskon) {
                    diskonPersenOrder = diskonPersenDb;
                    potonganRp        = potonganDb;
                    totalTagihan      = totalAkhirDb;
                    lblDiskonInfo.setText("<html>\u26A0 Order telat " + hariTerlambat +
                        " hari dari estimasi — kompensasi otomatis: " +
                        "-" + String.format("%.0f", diskonPersenOrder) + "% (Rp " +
                        String.format("%,.0f", potonganRp) + ")</html>");
                    lblDiskonInfo.setVisible(true);
                } else {
                    diskonPersenOrder = 0;
                    potonganRp        = 0;
                    totalTagihan      = totalSebelumDiskon;
                    lblDiskonInfo.setVisible(false);
                }

                lblTotal.setText("Rp "+String.format("%,.0f",totalTagihan));
                btnBayar.setEnabled(true);
            }
        } catch (Exception e) { e.printStackTrace(); }
        fNominal.setText(""); hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            double nominal = Double.parseDouble(fNominal.getText().trim().replace(",","").replace(".",""));
            double kemb    = nominal - totalTagihan;
            if (kemb >= 0) {
                lblKembalian.setText("Rp "+String.format("%,.0f",kemb));
                lblKembalian.setForeground(Theme.GREEN);
                lblKembalian.setBackground(Theme.GREEN_BG);
            } else {
                lblKembalian.setText("Kurang Rp "+String.format("%,.0f",Math.abs(kemb)));
                lblKembalian.setForeground(Theme.RED);
                lblKembalian.setBackground(Theme.RED_BG);
            }
        } catch (NumberFormatException e) {
            lblKembalian.setText("Rp 0");
            lblKembalian.setForeground(Theme.GREEN);
            lblKembalian.setBackground(Theme.GREEN_BG);
        }
    }

    private void prosesBayar() {
        if (idOrderDipilih == 0) { JOptionPane.showMessageDialog(app,"Pilih order terlebih dahulu!"); return; }
        double nominal;
        try { nominal = Double.parseDouble(fNominal.getText().trim().replace(",","")); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(app,"Masukkan nominal yang valid!"); return; }
        if (nominal < totalTagihan) {
            JOptionPane.showMessageDialog(app,"Nominal bayar kurang dari total tagihan!","Validasi",JOptionPane.WARNING_MESSAGE);
            return;
        }
        double kembalian = nominal - totalTagihan;
        String metode    = ((String)cmbMetode.getSelectedItem()).toLowerCase();

        int ok = JOptionPane.showConfirmDialog(app,
            "Konfirmasi Pembayaran:\n" +
            "Total    : Rp "+String.format("%,.0f",totalTagihan)+"\n"+
            "Bayar    : Rp "+String.format("%,.0f",nominal)+"\n"+
            "Kembali  : Rp "+String.format("%,.0f",kembalian)+"\n"+
            "Metode   : "+metode.toUpperCase(),
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        // Snapshot data nota SEBELUM form dibersihkan oleh bersihkan()
        String snapKode = lblKode.getText();
        String snapPlg  = lblPelanggan.getText();
        String snapLay  = lblLayanan.getText();
        String snapBrt  = lblBerat.getText();
        double snapTotal         = totalTagihan;
        double snapTotalSebelum  = totalSebelumDiskon;
        double snapPotongan      = potonganRp;
        double snapDiskonPersen  = diskonPersenOrder;

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement ps1 = con.prepareStatement(
                "INSERT INTO tb_pembayaran(id_order,nominal_bayar,kembalian,metode,tgl_bayar,id_pengguna) VALUES(?,?,?,?,NOW(),?)");
            ps1.setInt(1,idOrderDipilih); ps1.setDouble(2,nominal);
            ps1.setDouble(3,kembalian);   ps1.setString(4,metode);
            ps1.setInt(5,app.getIdPengguna()); ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement("UPDATE tb_order SET status='Selesai' WHERE id_order=?");
            ps2.setInt(1,idOrderDipilih); ps2.executeUpdate();

            JOptionPane.showMessageDialog(app,
                "Pembayaran berhasil!\nKembalian: Rp "+String.format("%,.0f",kembalian));

            // Simpan snapshot sebagai "nota terakhir" — berlaku selalu,
            // terlepas dari toggle cetakOtomatis, supaya tombol
            // "Lihat Nota Terakhir" selalu bisa membuka transaksi ini.
            lnKode = snapKode; lnPelanggan = snapPlg; lnLayanan = snapLay; lnBerat = snapBrt;
            lnTotal = snapTotal; lnBayar = nominal; lnKembalian = kembalian; lnMetode = metode;
            lnTotalSebelum = snapTotalSebelum; lnPotongan = snapPotongan; lnDiskonPersen = snapDiskonPersen;
            adaNotaTerakhir = true;
            btnLihatNota.setEnabled(true);

            // Toggle "Cetak nota otomatis" di Pengaturan Umum sekarang
            // mengatur KAPAN dialog struk ditampilkan, bukan kapan dicetak
            // ke printer. Cetak ke printer tetap murni manual lewat tombol
            // "🖨 Cetak ke Printer" di dalam dialog struk.
            if (Pengaturan.cetakOtomatis) {
                tampilDialogStruk(snapKode, snapPlg, snapLay, snapBrt, snapTotal, nominal, kembalian, metode,
                    snapTotalSebelum, snapPotongan, snapDiskonPersen);
            }

            bersihkan(); muatDaftar();
        } catch (Exception e) { JOptionPane.showMessageDialog(app,"Gagal: "+e.getMessage()); }
    }

    /** Dipanggil tombol "🧾 Lihat Nota Terakhir" — buka ulang struk transaksi terakhir */
    private void bukaNotaTerakhir() {
        if (!adaNotaTerakhir) {
            JOptionPane.showMessageDialog(app, "Belum ada transaksi pada sesi ini.");
            return;
        }
        tampilDialogStruk(lnKode, lnPelanggan, lnLayanan, lnBerat, lnTotal, lnBayar, lnKembalian, lnMetode,
            lnTotalSebelum, lnPotongan, lnDiskonPersen);
    }

    // ══════════════════════════════════════════════════════════════════════
    // DIALOG STRUK — Preview + Cetak Printer + Export PDF
    // ══════════════════════════════════════════════════════════════════════
    private void tampilDialogStruk(String kode, String pelanggan, String layanan, String berat,
            double total, double bayar, double kembalian, String metode,
            double totalSebelum, double potongan, double diskonPersen) {

        NotaPanel nota = new NotaPanel(kode, pelanggan, layanan, berat, total, bayar, kembalian, metode,
            totalSebelum, potongan, diskonPersen);

        // Dialog struk ini bisa dipicu dari 2 tempat: otomatis setelah bayar
        // (kalau Pengaturan.cetakOtomatis = ON) atau manual lewat tombol
        // "Lihat Nota Terakhir". Proses cetak ke printer TETAP hanya
        // berjalan kalau kasir menekan tombol "Cetak ke Printer" di dalam
        // dialog ini — tidak ada pemicu otomatis apapun.
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Struk Pembayaran — " + kode, true);
        dlg.setSize(400, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JScrollPane scroll = new JScrollPane(nota);
        scroll.setBorder(null);
        dlg.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(Theme.PAGE_BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        JButton btnCetak = Theme.btnSekunder("🖨  Cetak ke Printer");
        JButton btnPDF   = Theme.btnSekunder("📄  Export PDF");
        JButton btnTutup = Theme.btnBahaya("Tutup");

        btnCetak.addActionListener(e -> cetakKePrinter(nota));
        btnPDF.addActionListener(e -> exportPDF(kode, nota, dlg));
        btnTutup.addActionListener(e -> dlg.dispose());

        footer.add(btnCetak); footer.add(btnPDF); footer.add(btnTutup);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════
    // PANEL PREVIEW STRUK (bisa di-print) — pakai warna Theme.java LaundryPro
    // ══════════════════════════════════════════════════════════════════════
    private class NotaPanel extends JPanel implements Printable {

        private final String kode, pelanggan, layanan, berat, metode, tgl;
        private final double total, bayar, kembalian;
        private final double totalSebelumDiskon, potongan, diskonPersen;
        private final String namaUsaha, alamatUsaha, teleponUsaha;

        NotaPanel(String kode, String pelanggan, String layanan, String berat,
                  double total, double bayar, double kembalian, String metode,
                  double totalSebelumDiskon, double potongan, double diskonPersen) {
            this.kode      = kode;
            this.pelanggan = pelanggan;
            this.layanan   = layanan;
            this.berat     = berat;
            this.total     = total;
            this.bayar     = bayar;
            this.kembalian = kembalian;
            this.metode    = metode;
            this.totalSebelumDiskon = totalSebelumDiskon;
            this.potongan           = potongan;
            this.diskonPersen       = diskonPersen;
            this.tgl       = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());

            // Ambil profil usaha dari tb_pengaturan supaya struk selalu
            // sinkron dengan data di menu Pengaturan > Profil Usaha
            String nm = "LaundryPro", al = "", tp = "";
            try (Connection con = KoneksiDB.get();
                 ResultSet rs = con.createStatement().executeQuery(
                     "SELECT nama_usaha, alamat, telepon FROM tb_pengaturan WHERE id=1")) {
                if (rs.next()) {
                    nm = rs.getString(1);
                    al = rs.getString(2) == null ? "" : rs.getString(2);
                    tp = rs.getString(3) == null ? "" : rs.getString(3);
                }
            } catch (Exception e) { e.printStackTrace(); }
            this.namaUsaha    = nm;
            this.alamatUsaha  = al;
            this.teleponUsaha = tp;

            setBackground(Theme.WHITE);
            setPreferredSize(new Dimension(340, potongan > 0 ? 415 : 380));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            gambarStruk((Graphics2D) g, getWidth());
        }

        /** Printable — dipanggil saat cetak ke printer */
        @Override
        public int print(Graphics graphics, PageFormat pf, int pageIndex) {
            if (pageIndex > 0) return NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            double scale = Math.min(
                pf.getImageableWidth()  / 340.0,
                pf.getImageableHeight() / getPreferredSize().height);
            g2.scale(scale, scale);
            gambarStruk(g2, 340);
            return PAGE_EXISTS;
        }

        /** Satu method menggambar struk — dipakai untuk preview, print, dan PDF */
        void gambarStruk(Graphics2D g2, int pageW) {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int cx = pageW / 2;
            int y  = 24;
            int lx = 18, rx = pageW - 18;

            // ── Header toko ──
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            g2.setColor(Theme.NAVY);
            drawCenter(g2, namaUsaha, cx, y); y += 18;

            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_SEC);
            if (!alamatUsaha.isEmpty())  { drawCenter(g2, alamatUsaha, cx, y); y += 13; }
            if (!teleponUsaha.isEmpty()) { drawCenter(g2, "Telp: " + teleponUsaha, cx, y); y += 13; }
            y += 6;

            g2.setColor(Theme.BORDER);
            g2.drawLine(lx, y, rx, y); y += 12;

            // ── Info transaksi ──
            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_PRI);
            g2.drawString("No. Order : " + kode, lx, y); y += 15;
            g2.drawString("Tanggal   : " + tgl, lx, y); y += 15;
            g2.drawString("Kasir     : " + app.getNamaUser(), lx, y); y += 15;
            g2.drawString("Metode    : " + Theme.capitalize(metode), lx, y); y += 15;

            g2.setColor(Theme.BORDER);
            g2.drawLine(lx, y, rx, y); y += 12;

            // ── Detail order ──
            g2.setColor(Theme.TEXT_PRI);
            g2.drawString("Pelanggan : " + pelanggan, lx, y); y += 15;
            g2.drawString("Layanan   : " + layanan, lx, y); y += 15;
            g2.drawString("Berat     : " + berat, lx, y); y += 15;

            g2.setColor(Theme.BORDER);
            g2.drawLine(lx, y, rx, y); y += 14;

            // ── Ringkasan pembayaran ──
            // Kalau order kena potongan kompensasi keterlambatan, tampilkan
            // rincian Subtotal + Diskon Telat sebelum baris TOTAL akhir,
            // supaya pelanggan tahu persis alasan potongan harganya.
            if (potongan > 0) {
                g2.setFont(new Font("Courier New", Font.PLAIN, 10));
                g2.setColor(Theme.TEXT_SEC);
                drawLabelValue(g2, "Subtotal", "Rp " + String.format("%,.0f", totalSebelumDiskon), lx, rx, y); y += 15;

                g2.setColor(Theme.ORANGE);
                drawLabelValue(g2, "Diskon Telat (" + String.format("%.0f", diskonPersen) + "%)",
                    "-Rp " + String.format("%,.0f", potongan), lx, rx, y); y += 15;
            }

            g2.setColor(Theme.NAVY);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            drawLabelValue(g2, "TOTAL", "Rp " + String.format("%,.0f", total), lx, rx, y); y += 18;

            g2.setFont(new Font("Courier New", Font.PLAIN, 10));
            g2.setColor(Theme.TEXT_SEC);
            drawLabelValue(g2, "Bayar", "Rp " + String.format("%,.0f", bayar), lx, rx, y); y += 15;

            g2.setColor(Theme.GREEN);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            drawLabelValue(g2, "KEMBALIAN", "Rp " + String.format("%,.0f", kembalian), lx, rx, y); y += 20;

            g2.setColor(Theme.BORDER);
            g2.drawLine(lx, y, rx, y); y += 16;

            // ── Footer ──
            g2.setFont(new Font("Arial", Font.PLAIN, 9));
            g2.setColor(Theme.TEXT_HINT);
            drawCenter(g2, "Terima kasih telah menggunakan jasa laundry kami!", cx, y); y += 13;
            drawCenter(g2, "Simpan struk ini sebagai bukti pembayaran", cx, y);
        }

        private void drawCenter(Graphics2D g, String txt, int cx, int y) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(txt, cx - fm.stringWidth(txt) / 2, y);
        }

        private void drawRight(Graphics2D g, String txt, int rx, int y) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(txt, rx - fm.stringWidth(txt), y);
        }

        private void drawLabelValue(Graphics2D g, String label, String val, int lx, int rx, int y) {
            g.drawString(label, lx, y);
            drawRight(g, val, rx, y);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // CETAK KE PRINTER (kertas thermal 80mm, bawaan Java tanpa library tambahan)
    // ══════════════════════════════════════════════════════════════════════
    private void cetakKePrinter(NotaPanel nota) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Nota " + nota.kode);

        PageFormat pf = job.defaultPage();
        Paper paper = new Paper();
        double w = 80  / 25.4 * 72;  // 80mm dalam poin
        double h = 200 / 25.4 * 72;
        paper.setSize(w, h);
        paper.setImageableArea(4, 4, w - 8, h - 8);
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);

        job.setPrintable(nota, pf);
        if (job.printDialog()) {
            try { job.print(); }
            catch (PrinterException ex) {
                JOptionPane.showMessageDialog(app, "Gagal mencetak: " + ex.getMessage());
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // EXPORT PDF — murni Java SE, tanpa library eksternal (mengikuti pola
    // yang sama dengan fitur cetak struk di modul Kasir)
    // ══════════════════════════════════════════════════════════════════════
    private void exportPDF(String kode, NotaPanel nota, JDialog parent) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Nota sebagai PDF");
        fc.setSelectedFile(new File("nota_" + kode.replace("-", "_") + ".pdf"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));

        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf"))
            file = new File(file.getAbsolutePath() + ".pdf");

        try {
            int sw = nota.getPreferredSize().width;
            int sh = nota.getPreferredSize().height;

            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                sw * 2, sh * 2, java.awt.image.BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, sw * 2, sh * 2);
            g2.scale(2.0, 2.0);
            nota.gambarStruk(g2, sw);
            g2.dispose();

            tulisImageKePDF(file, img);

            JOptionPane.showMessageDialog(parent,
                "PDF berhasil disimpan!\n" + file.getAbsolutePath(),
                "Export Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                "Gagal export PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Membuat file PDF minimal (PDF 1.4) berisi satu gambar, murni Java SE
     * tanpa dependency tambahan (mis. Apache PDFBox / iText).
     */
    private void tulisImageKePDF(File file, java.awt.image.BufferedImage img) throws Exception {
        java.io.ByteArrayOutputStream jpgOut = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(img, "jpeg", jpgOut);
        byte[] jpgBytes = jpgOut.toByteArray();

        int imgW = img.getWidth();
        int imgH = img.getHeight();

        double pageW = 226.77; // 80mm dalam poin
        double pageH = pageW * imgH / imgW;

        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        java.io.PrintStream out = new java.io.PrintStream(buf, false, "ISO-8859-1");

        int[] offsets = new int[6];

        out.print("%PDF-1.4\n");

        offsets[0] = buf.size();
        out.print("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets[1] = buf.size();
        out.print("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets[2] = buf.size();
        out.printf("3 0 obj\n<< /Type /Page /Parent 2 0 R\n" +
            "/MediaBox [0 0 %.2f %.2f]\n" +
            "/Contents 4 0 R\n" +
            "/Resources << /XObject << /Im1 5 0 R >> >> >>\nendobj\n",
            pageW, pageH);

        String content = String.format("q %.2f 0 0 %.2f 0 0 cm /Im1 Do Q\n", pageW, pageH);
        offsets[3] = buf.size();
        out.printf("4 0 obj\n<< /Length %d >>\nstream\n%sendstream\nendobj\n",
            content.length(), content);

        offsets[4] = buf.size();
        out.printf("5 0 obj\n<< /Type /XObject /Subtype /Image\n" +
            "/Width %d /Height %d\n" +
            "/ColorSpace /DeviceRGB /BitsPerComponent 8\n" +
            "/Filter /DCTDecode /Length %d >>\nstream\n",
            imgW, imgH, jpgBytes.length);
        out.flush();
        buf.write(jpgBytes);
        out = new java.io.PrintStream(buf, false, "ISO-8859-1");
        out.print("\nendstream\nendobj\n");

        int xrefOffset = buf.size();
        out.printf("xref\n0 6\n0000000000 65535 f \n");
        for (int i = 0; i < 5; i++) out.printf("%010d 00000 n \n", offsets[i]);
        out.printf("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n", xrefOffset);
        out.flush();

        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(file)) {
            buf.writeTo(fos);
        }
    }

    private void bersihkan() {
        idOrderDipilih = 0; totalTagihan = 0;
        totalSebelumDiskon = 0; potonganRp = 0; diskonPersenOrder = 0;
        lblKode.setText("—"); lblPelanggan.setText("—");
        lblLayanan.setText("—"); lblBerat.setText("—");
        lblTotal.setText("Rp 0"); fNominal.setText("");
        lblDiskonInfo.setVisible(false);
        lblKembalian.setText("Rp 0");
        lblKembalian.setForeground(Theme.GREEN); lblKembalian.setBackground(Theme.GREEN_BG);
        btnBayar.setEnabled(false); tbl.clearSelection();
    }

    private JLabel infoLabel(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Arial",Font.BOLD,12)); return l;
    }
    private JPanel pairPanel(String label, JLabel nilai) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.setBackground(Theme.WHITE);
        JLabel l = Theme.formLabel(label); l.setAlignmentX(LEFT_ALIGNMENT);
        nilai.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(2)); p.add(nilai); return p;
    }
}
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PanelOrder extends JPanel {

    private final AppFrame app;

    // Form kiri
    private JLabel lblKode, lblTotal;
    private JComboBox<String> cmbPlg, cmbLay;
    private JLabel lblNamaPlg, lblHpPlg, lblHargaKg;
    private JTextField fBerat, fEstimasi, fCatatan;

    // Tabel kanan
    private DefaultTableModel model;
    private JTable tbl;

    private Map<String,Integer> mapPlg  = new LinkedHashMap<>();
    private Map<String,Integer> mapLay  = new LinkedHashMap<>();
    private Map<Integer,Double> mapHrg  = new HashMap<>();
    // BARU — simpan estimasi_waktu (mis. "1-2 hari") per id layanan, dipakai
    // untuk menghitung otomatis field "Estimasi Selesai" saat layanan dipilih
    private Map<Integer,String> mapEst  = new HashMap<>();

    public PanelOrder(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        // Header
        JPanel hdr = Theme.pageHeader("Form Order Baru", "Order / Tambah Order Baru");
        add(hdr, BorderLayout.NORTH);

        // Split: form kiri | tabel kanan
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(500);
        split.setDividerSize(1);
        split.setBorder(null);

        split.setLeftComponent(new JScrollPane(buatFormPanel()));
        split.setRightComponent(buatTabelPanel());
        add(split, BorderLayout.CENTER);
    }

    // ── Form kiri ──────────────────────────────────────────────────────────
    private JPanel buatFormPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.WHITE);
        p.setBorder(new EmptyBorder(18, 20, 18, 20));

        Dimension d = new Dimension(Integer.MAX_VALUE, 34);

        // No Order & Tanggal
        JPanel rowKode = new JPanel(new GridLayout(1,2,10,0));
        rowKode.setBackground(Theme.WHITE);
        rowKode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        rowKode.setAlignmentX(LEFT_ALIGNMENT);
        lblKode = new JLabel("—");
        lblKode.setFont(new Font("Courier New", Font.BOLD, 13));
        lblKode.setForeground(Theme.NAVY);
        JLabel lblTgl = new JLabel(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        lblTgl.setFont(Theme.F_BODY); lblTgl.setForeground(Theme.TEXT_SEC);
        rowKode.add(buatInfoPair("No. Order (otomatis)", lblKode));
        rowKode.add(buatInfoPair("Tgl Masuk (otomatis)", lblTgl));

        // Pelanggan
        JLabel lPlg = Theme.formLabel("Pelanggan *"); lPlg.setAlignmentX(LEFT_ALIGNMENT);
        cmbPlg = Theme.comboBox(); cmbPlg.setMaximumSize(d); cmbPlg.setAlignmentX(LEFT_ALIGNMENT);
        cmbPlg.addActionListener(e -> onPilihPelanggan());

        lblNamaPlg = new JLabel("—"); lblNamaPlg.setFont(Theme.F_SMALL); lblNamaPlg.setForeground(Theme.TEXT_SEC);
        lblHpPlg   = new JLabel("—"); lblHpPlg.setFont(Theme.F_SMALL);   lblHpPlg.setForeground(Theme.TEXT_SEC);
        JPanel rowInfoPlg = new JPanel(new GridLayout(1,2,6,0));
        rowInfoPlg.setBackground(Theme.WHITE);
        rowInfoPlg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        rowInfoPlg.setAlignmentX(LEFT_ALIGNMENT);
        rowInfoPlg.add(lblNamaPlg); rowInfoPlg.add(lblHpPlg);

        // Layanan & harga
        JLabel lLay = Theme.formLabel("Jenis Layanan *"); lLay.setAlignmentX(LEFT_ALIGNMENT);
        cmbLay = Theme.comboBox(); cmbLay.setMaximumSize(d); cmbLay.setAlignmentX(LEFT_ALIGNMENT);
        cmbLay.addActionListener(e -> onPilihLayanan());
        lblHargaKg = new JLabel("Harga/kg: —");
        lblHargaKg.setFont(Theme.F_SMALL); lblHargaKg.setForeground(Theme.TEXT_SEC);
        lblHargaKg.setAlignmentX(LEFT_ALIGNMENT);

        // Berat & estimasi (2 kolom)
        JPanel rowBerat = new JPanel(new GridLayout(1,2,10,0));
        rowBerat.setBackground(Theme.WHITE);
        rowBerat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        rowBerat.setAlignmentX(LEFT_ALIGNMENT);
        fBerat     = Theme.inputField(); fBerat.setAlignmentX(LEFT_ALIGNMENT);
        fEstimasi  = Theme.inputField();
        // Nilai awal default sebelum layanan dipilih (akan ditimpa otomatis
        // oleh onPilihLayanan() begitu combo Layanan diisi)
        fEstimasi.setText(new SimpleDateFormat("dd/MM/yyyy").format(
            new Date(System.currentTimeMillis() + 2L*24*3600*1000)));
        fBerat.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { hitungTotal(); }
            public void removeUpdate(DocumentEvent e)  { hitungTotal(); }
            public void changedUpdate(DocumentEvent e) {}
        });
        JPanel pBerat = new JPanel(); pBerat.setLayout(new BoxLayout(pBerat, BoxLayout.Y_AXIS)); pBerat.setBackground(Theme.WHITE);
        JLabel lBrt = Theme.formLabel("Berat (kg) *"); lBrt.setAlignmentX(LEFT_ALIGNMENT);
        pBerat.add(lBrt); pBerat.add(Box.createVerticalStrut(4)); pBerat.add(fBerat);
        JPanel pEst = new JPanel(); pEst.setLayout(new BoxLayout(pEst, BoxLayout.Y_AXIS)); pEst.setBackground(Theme.WHITE);
        JLabel lEst = Theme.formLabel("Est. Selesai (otomatis sesuai layanan)"); lEst.setAlignmentX(LEFT_ALIGNMENT);
        pEst.add(lEst); pEst.add(Box.createVerticalStrut(4)); pEst.add(fEstimasi);
        rowBerat.add(pBerat); rowBerat.add(pEst);

        // Catatan
        JLabel lCat = Theme.formLabel("Catatan (opsional)"); lCat.setAlignmentX(LEFT_ALIGNMENT);
        fCatatan = Theme.inputField(); fCatatan.setMaximumSize(d); fCatatan.setAlignmentX(LEFT_ALIGNMENT);

        // Total tagihan box
        JPanel totalBox = new JPanel(new BorderLayout());
        totalBox.setBackground(Theme.LIGHT_BLUE);
        totalBox.setBorder(new EmptyBorder(12,14,12,14));
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        totalBox.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lTotLbl = new JLabel("TOTAL TAGIHAN");
        lTotLbl.setFont(new Font("Arial", Font.BOLD, 12)); lTotLbl.setForeground(Theme.NAVY);
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 20)); lblTotal.setForeground(Theme.NAVY);
        totalBox.add(lTotLbl, BorderLayout.WEST); totalBox.add(lblTotal, BorderLayout.EAST);

        // Tombol
        JButton btnSimpan = Theme.btnPrimer("💾  Simpan Order");
        btnSimpan.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        JButton btnReset  = Theme.btnSekunder("Reset Form");
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38)); btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));  btnReset.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanOrder());
        btnReset.addActionListener(e  -> resetForm());

        // Assemble
        p.add(rowKode);        p.add(Box.createVerticalStrut(10));
        p.add(lPlg);           p.add(Box.createVerticalStrut(4));
        p.add(cmbPlg);         p.add(Box.createVerticalStrut(4));
        p.add(rowInfoPlg);     p.add(Box.createVerticalStrut(10));
        p.add(lLay);           p.add(Box.createVerticalStrut(4));
        p.add(cmbLay);         p.add(Box.createVerticalStrut(4));
        p.add(lblHargaKg);     p.add(Box.createVerticalStrut(10));
        p.add(rowBerat);       p.add(Box.createVerticalStrut(10));
        p.add(lCat);           p.add(Box.createVerticalStrut(4));
        p.add(fCatatan);       p.add(Box.createVerticalStrut(14));
        p.add(totalBox);       p.add(Box.createVerticalStrut(12));
        p.add(btnSimpan);      p.add(Box.createVerticalStrut(8));
        p.add(btnReset);
        return p;
    }

    // ── Tabel kanan ────────────────────────────────────────────────────────
    private JPanel buatTabelPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(14, 8, 14, 16));

        JLabel lbl = new JLabel("Order Aktif");
        lbl.setFont(Theme.F_HEAD); lbl.setForeground(Theme.NAVY);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.PAGE_BG);
        

        String[] col = {"No Order","Pelanggan","Layanan","Berat","Status"};
        model = new DefaultTableModel(col,0) { public boolean isCellEditable(int r,int c){return false;} };
        tbl   = new JTable(model);
        Theme.styleTable(tbl);
        tbl.getColumnModel().getColumn(4).setCellRenderer((table,val,sel,foc,row,c) -> {
            JLabel lb = Theme.badge(val==null?"":val.toString());
            if(sel){lb.setBackground(Theme.ROW_SELECT);lb.setForeground(Theme.TEXT_PRI);}
            return lb;
        });

        p.add(top, BorderLayout.NORTH);
        p.add(Theme.scroll(tbl), BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        muatKombo();
        muatTabel();
        lblKode.setText(generateKode());
    }

    private void muatKombo() {
        mapPlg.clear(); mapLay.clear(); mapHrg.clear(); mapEst.clear();
        cmbPlg.removeAllItems(); cmbLay.removeAllItems();
        cmbPlg.addItem("-- Pilih Pelanggan --");
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT id_pelanggan,nama,no_hp FROM tb_pelanggan ORDER BY nama")) {
            while (rs.next()) {
                String key = rs.getString("nama")+" ("+rs.getString("no_hp")+")";
                mapPlg.put(key, rs.getInt("id_pelanggan"));
                cmbPlg.addItem(key);
            }
        } catch (Exception e) { e.printStackTrace(); }

        cmbLay.addItem("-- Pilih Layanan --");
        // DIUBAH — ikut ambil estimasi_waktu supaya bisa dipakai menghitung
        // otomatis tanggal Estimasi Selesai begitu layanan dipilih
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT id_layanan,nama_layanan,harga_per_kg,estimasi_waktu " +
                 "FROM tb_layanan WHERE status='aktif' ORDER BY nama_layanan")) {
            while (rs.next()) {
                String key = rs.getString("nama_layanan");
                int id = rs.getInt("id_layanan");
                mapLay.put(key, id);
                mapHrg.put(id, rs.getDouble("harga_per_kg"));
                mapEst.put(id, rs.getString("estimasi_waktu"));
                cmbLay.addItem(key);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void muatTabel() {
        model.setRowCount(0);
        String sql = "SELECT o.kode_order,p.nama,l.nama_layanan,o.berat_kg,o.status " +
            "FROM tb_order o JOIN tb_pelanggan p ON o.id_pelanggan=p.id_pelanggan " +
            "JOIN tb_layanan l ON o.id_layanan=l.id_layanan " +
            "WHERE o.status!='Selesai' ORDER BY o.id_order DESC LIMIT 25";
        try (Connection con = KoneksiDB.get(); ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(1),rs.getString(2),rs.getString(3),
                    rs.getDouble(4)+" kg",rs.getString(5)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void onPilihPelanggan() {
        String sel = (String) cmbPlg.getSelectedItem();
        if (sel == null || sel.startsWith("--")) { lblNamaPlg.setText("—"); lblHpPlg.setText("—"); return; }
        int idx = sel.lastIndexOf("(");
        if (idx > 0) {
            lblNamaPlg.setText(sel.substring(0, idx).trim());
            lblHpPlg.setText(sel.substring(idx+1, sel.length()-1));
        }
    }

    // DIUBAH — sekarang juga menghitung & mengisi Estimasi Selesai otomatis
    // berdasarkan estimasi_waktu milik layanan yang dipilih (mis. "1-2 hari")
    private void onPilihLayanan() {
        String sel = (String) cmbLay.getSelectedItem();
        if (sel == null || sel.startsWith("--")) {
            lblHargaKg.setText("Harga/kg: —");
            fEstimasi.setText(new SimpleDateFormat("dd/MM/yyyy").format(
                new Date(System.currentTimeMillis() + 2L*24*3600*1000)));
            hitungTotal();
            return;
        }
        Integer id = mapLay.get(sel);
        if (id != null) {
            lblHargaKg.setText("Harga/kg: Rp " + String.format("%,.0f", mapHrg.getOrDefault(id, 0.0)));
            String estWaktu = mapEst.getOrDefault(id, "");
            Date tglEstimasi = hitungEstimasiSelesai(estWaktu);
            fEstimasi.setText(new SimpleDateFormat("dd/MM/yyyy").format(tglEstimasi));
        }
        hitungTotal();
    }

    /**
     * Konversi teks estimasi_waktu dari tb_layanan (mis. "6 jam", "1 hari",
     * "1-2 hari", "1 minggu") menjadi tanggal estimasi selesai dari sekarang.
     * Untuk rentang (mis. "1-2 hari"), dipakai angka TERBESAR agar estimasi
     * tidak meleset (lebih baik janji sedikit lebih lama daripada kurang).
     */
    private Date hitungEstimasiSelesai(String estWaktu) {
        long DEFAULT_MS = 2L * 24 * 3600 * 1000; // fallback: 2 hari
        if (estWaktu == null || estWaktu.isBlank()) {
            return new Date(System.currentTimeMillis() + DEFAULT_MS);
        }
        String s = estWaktu.toLowerCase().trim();
        try {
            if (s.contains("jam")) {
                int jam = Integer.parseInt(s.replaceAll("[^0-9]", ""));
                return new Date(System.currentTimeMillis() + jam * 3600_000L);
            }
            if (s.contains("minggu")) {
                int minggu = Integer.parseInt(s.replaceAll("[^0-9]", ""));
                return new Date(System.currentTimeMillis() + minggu * 7L * 24 * 3600_000L);
            }
            if (s.contains("hari")) {
                String angka = s.replaceAll("[^0-9-]", "");
                String[] parts = angka.split("-");
                int hari = Integer.parseInt(parts[parts.length - 1]); // ambil angka terbesar pada rentang
                return new Date(System.currentTimeMillis() + hari * 24L * 3600_000L);
            }
        } catch (Exception ignored) { /* jatuh ke default di bawah */ }
        return new Date(System.currentTimeMillis() + DEFAULT_MS);
    }

    private void hitungTotal() {
        try {
            double berat = Double.parseDouble(fBerat.getText().trim());
            String sel   = (String) cmbLay.getSelectedItem();
            Integer id   = (sel != null && !sel.startsWith("--")) ? mapLay.get(sel) : null;
            double harga = id != null ? mapHrg.getOrDefault(id, 0.0) : 0;
            lblTotal.setText("Rp " + String.format("%,.0f", berat * harga));
        } catch (NumberFormatException ex) { lblTotal.setText("Rp 0"); }
    }

    private String generateKode() {
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*)+1 AS n FROM tb_order")) {
            if (rs.next()) return String.format("LD-%03d", rs.getInt("n"));
        } catch (Exception e) { e.printStackTrace(); }
        return "LD-001";
    }

    private void simpanOrder() {
        String plgSel = (String) cmbPlg.getSelectedItem();
        String laySel = (String) cmbLay.getSelectedItem();
        if (plgSel == null || plgSel.startsWith("--")) { JOptionPane.showMessageDialog(app,"Pilih pelanggan!"); return; }
        if (laySel == null || laySel.startsWith("--")) { JOptionPane.showMessageDialog(app,"Pilih layanan!"); return; }
        if (fBerat.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(app,"Isi berat cucian!"); return; }

        double berat;
        try { berat = Double.parseDouble(fBerat.getText().trim()); if(berat<=0) throw new Exception(); }
        catch (Exception e) { JOptionPane.showMessageDialog(app,"Berat harus lebih dari 0!"); return; }

        int    idPlg  = mapPlg.get(plgSel);
        int    idLay  = mapLay.get(laySel);
        double harga  = mapHrg.getOrDefault(idLay, 0.0);
        double total  = berat * harga;
        String kode   = lblKode.getText();
        String est    = fEstimasi.getText().trim();
        String cat    = fCatatan.getText().trim();

        String sql = "INSERT INTO tb_order(kode_order,id_pelanggan,id_layanan,berat_kg,total_harga," +
                     "status,catatan,tgl_masuk,estimasi_selesai) " +
                     "VALUES(?,?,?,?,?,'Diterima',?,NOW(),STR_TO_DATE(?,'%d/%m/%Y'))";
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,kode); ps.setInt(2,idPlg); ps.setInt(3,idLay);
            ps.setDouble(4,berat); ps.setDouble(5,total);
            ps.setString(6,cat); ps.setString(7,est);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(app,
                "Order " + kode + " berhasil disimpan!\nTotal: Rp " + String.format("%,.0f",total) +
                "\nEstimasi Selesai: " + est);
            resetForm(); muatTabel();
        } catch (Exception e) { JOptionPane.showMessageDialog(app,"Gagal: "+e.getMessage()); }
    }

    private void resetForm() {
        cmbPlg.setSelectedIndex(0); cmbLay.setSelectedIndex(0);
        fBerat.setText(""); fCatatan.setText("");
        lblNamaPlg.setText("—"); lblHpPlg.setText("—");
        lblHargaKg.setText("Harga/kg: —"); lblTotal.setText("Rp 0");
        lblKode.setText(generateKode());
        // fEstimasi otomatis ikut ter-reset karena cmbLay.setSelectedIndex(0)
        // memicu onPilihLayanan() di atas
    }

    private JPanel buatInfoPair(String label, JLabel nilai) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.WHITE);
        JLabel l = Theme.formLabel(label); l.setAlignmentX(LEFT_ALIGNMENT);
        nilai.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(nilai);
        return p;
    }
}
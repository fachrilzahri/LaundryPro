import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class PanelLayanan extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;

    // Form kanan
    private JLabel      lblFormJudul;
    private JTextField  fNama, fHarga;
    private JTextArea   fDeskripsi;
    private JComboBox<String> cmbEstimasi;
    private JRadioButton rbAktif, rbNonaktif;
    private int         idEdit = 0;

    // Split & form panel
    private JPanel mainPanel;
    private JPanel      formPanel;
    private JScrollPane formScroll;

    // Konstanta tombol di kolom Aksi (sama pola PanelPelanggan)
    private static final int COL_AKSI  = 5;
    private static final int BTN_W     = 28;
    private static final int BTN_H     = 26;
    private static final int BTN_GAP   = 4;
    private static final int MARGIN_X  = 6;

    // Pilihan estimasi waktu
    private static final String[] ESTIMASI_OPTS = {
        "6 jam", "1 hari", "1-2 hari", "2-3 hari", "3-4 hari", "4-5 hari", "1 minggu"
    };

    public PanelLayanan(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    // ══════════════════════════════════════════════════════════════════════
    // BUILD UTAMA
    // ══════════════════════════════════════════════════════════════════════
    private void build() {
        // ── Header ────────────────────────────────────────────────────────
        JPanel hdr = Theme.pageHeader("Layanan & Harga", "Layanan / Daftar Layanan");

        JButton btnTambah = new JButton("+ Tambah Layanan");
        btnTambah.setFont(new Font("Arial", Font.BOLD, 12));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setBackground(Theme.NAVY);
        btnTambah.setFocusPainted(false);
        btnTambah.setBorderPainted(false);
        btnTambah.setOpaque(true);
        btnTambah.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTambah.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnTambah.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnTambah.setBackground(new Color(0x162B47)); }
            public void mouseExited(MouseEvent e)  { btnTambah.setBackground(Theme.NAVY); }
        });
        btnTambah.addActionListener(e -> bukaForm(0));
        hdr.add(btnTambah, BorderLayout.EAST);
        add(hdr, BorderLayout.NORTH);

        // ── Kiri: tabel ───────────────────────────────────────────────────
        JPanel leftPanel = buatTabelPanel();

        // ── Kanan: form (awalnya tersembunyi) ─────────────────────────────
        formPanel  = buatFormPanel();
        formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER));
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        formScroll.setPreferredSize(new Dimension(380, 0));
        formScroll.setMinimumSize(new Dimension(380, 0));
        formScroll.setMaximumSize(new Dimension(380, Integer.MAX_VALUE));
        formScroll.setVisible(false);

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.PAGE_BG);
        mainPanel.add(leftPanel,  BorderLayout.CENTER);
        mainPanel.add(formScroll, BorderLayout.EAST);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ══════════════════════════════════════════════════════════════════════
    // TABEL PANEL (kiri)
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatTabelPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(Theme.PAGE_BG);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        // Tabel
        String[] col = {"No", "Nama Layanan", "Harga/kg", "Est. Waktu", "Status", "Aksi", "ID"};
        model = new DefaultTableModel(col, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tbl = new JTable(model);
        tbl.setFont(Theme.F_BODY);
        tbl.setRowHeight(40);
        tbl.setShowGrid(false);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setFillsViewportHeight(true);
        tbl.setSelectionBackground(Theme.ROW_SELECT);
        tbl.setSelectionForeground(Theme.TEXT_PRI);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Header
        tbl.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tbl.getTableHeader().setBackground(Theme.NAVY);
        tbl.getTableHeader().setForeground(Color.WHITE);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tbl.getTableHeader().setReorderingAllowed(false);

        // Sembunyikan kolom ID
        Theme.hideCol(tbl, 6);

        // Lebar kolom
        tbl.getColumnModel().getColumn(0).setPreferredWidth(42);
        tbl.getColumnModel().getColumn(0).setMaxWidth(52);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(260);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(90);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(5).setMaxWidth(100);

        // Renderer No (center, abu)
        tbl.getColumnModel().getColumn(0).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
            lb.setFont(Theme.F_BODY);
            lb.setForeground(Theme.TEXT_SEC);
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Renderer Nama Layanan (nama + deskripsi)
        tbl.getColumnModel().getColumn(1).setCellRenderer(new NamaRenderer());

        // Renderer default kolom Harga & Est. Waktu
        tbl.setDefaultRenderer(Object.class, (t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString());
            lb.setFont(Theme.F_BODY);
            lb.setForeground(Theme.TEXT_PRI);
            lb.setBorder(new EmptyBorder(0, 12, 0, 12));
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Renderer badge Status
        tbl.getColumnModel().getColumn(4).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = Theme.badge(v == null ? "" : v.toString());
            if (s) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        // Renderer Aksi (ikon edit + hapus)
        tbl.getColumnModel().getColumn(5).setCellRenderer(new AksiRenderer());

        // Mouse listener untuk klik tombol Edit / Hapus
        tbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;

                Rectangle cellRect = tbl.getCellRect(row, col, true);
                int xInCell = e.getX() - cellRect.x;

                int editStart  = MARGIN_X;
                int editEnd    = editStart + BTN_W;
                int hapusStart = editEnd + BTN_GAP;
                int hapusEnd   = hapusStart + BTN_W;

                if (xInCell >= editStart && xInCell <= editEnd) {
                    editLayanan(row);
                } else if (xInCell >= hapusStart && xInCell <= hapusEnd) {
                    hapusLayanan(row);
                }
            }
        });

        // Kursor hand saat hover di kolom Aksi
        tbl.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = tbl.columnAtPoint(e.getPoint());
                tbl.setCursor(col == COL_AKSI
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            }
        });

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        // Info box bawah
        

        p.add(scroll,  BorderLayout.CENTER);
        
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════
    // FORM PANEL (kanan)
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatFormPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 20, 20, 16));

        Dimension d = new Dimension(Integer.MAX_VALUE, 36);

        // ── Judul form ────────────────────────────────────────────────────
        JPanel judulRow = new JPanel(new BorderLayout());
        judulRow.setBackground(Color.WHITE);
        judulRow.setAlignmentX(LEFT_ALIGNMENT);
        judulRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        lblFormJudul = new JLabel("✎  TAMBAH / EDIT LAYANAN");
        lblFormJudul.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13));
        lblFormJudul.setForeground(Theme.NAVY);

        // Tombol X tutup form
        JButton btnX = new JButton("");
        btnX.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        btnX.setForeground(new Color(0x888888));
        btnX.setBackground(Color.WHITE);
        btnX.setContentAreaFilled(false);
        btnX.setBorderPainted(false);
        btnX.setFocusPainted(false);
        btnX.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnX.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnX.setForeground(Theme.RED); }
            public void mouseExited(MouseEvent e)  { btnX.setForeground(new Color(0x888888)); }
        });
        btnX.addActionListener(e -> tutupForm());

        judulRow.add(lblFormJudul, BorderLayout.WEST);
        judulRow.add(btnX,         BorderLayout.EAST);

        // ── Separator ─────────────────────────────────────────────────────
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(Theme.BORDER);
        sep1.setAlignmentX(LEFT_ALIGNMENT);
        sep1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // ── Nama Layanan ──────────────────────────────────────────────────
        JLabel lNama = Theme.formLabel("Nama Layanan *");
        lNama.setFont(new Font("Arial", Font.BOLD, 11));
        lNama.setForeground(Theme.TEXT_PRI);
        lNama.setAlignmentX(LEFT_ALIGNMENT);

        fNama = Theme.inputField();
        fNama.setMaximumSize(d);
        fNama.setAlignmentX(LEFT_ALIGNMENT);
        fokusHighlight(fNama);

        // ── Deskripsi ───────────────────────────────────────────────────
JLabel lDesk = Theme.formLabel("Deskripsi");
lDesk.setFont(new Font("Arial", Font.BOLD, 11));
lDesk.setForeground(Theme.TEXT_PRI);
lDesk.setAlignmentX(LEFT_ALIGNMENT);

fDeskripsi = new JTextArea(3, 20);
fDeskripsi.setFont(Theme.F_BODY);
fDeskripsi.setLineWrap(true);
fDeskripsi.setWrapStyleWord(true);

JScrollPane spDesk = new JScrollPane(fDeskripsi);
spDesk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
spDesk.setAlignmentX(LEFT_ALIGNMENT);
        
        // ── Harga per kg ──────────────────────────────────────────────────
        JLabel lHarga = Theme.formLabel("Harga per kg (Rp) *");
        lHarga.setFont(new Font("Arial", Font.BOLD, 11));
        lHarga.setForeground(Theme.TEXT_PRI);
        lHarga.setAlignmentX(LEFT_ALIGNMENT);

        fHarga = Theme.inputField();
        fHarga.setMaximumSize(d);
        fHarga.setAlignmentX(LEFT_ALIGNMENT);
        fokusHighlight(fHarga);

        // ── Estimasi Waktu (ComboBox) ─────────────────────────────────────
        JLabel lEst = Theme.formLabel("Estimasi Waktu");
        lEst.setFont(new Font("Arial", Font.BOLD, 11));
        lEst.setForeground(Theme.TEXT_PRI);
        lEst.setAlignmentX(LEFT_ALIGNMENT);

        cmbEstimasi = new JComboBox<>(ESTIMASI_OPTS);
        cmbEstimasi.setFont(Theme.F_BODY);
        cmbEstimasi.setBackground(Color.WHITE);
        cmbEstimasi.setMaximumSize(d);
        cmbEstimasi.setAlignmentX(LEFT_ALIGNMENT);
        cmbEstimasi.setSelectedItem("1-2 hari");

        // ── Status ────────────────────────────────────────────────────────
        JLabel lStat = Theme.formLabel("Status");
        lStat.setFont(new Font("Arial", Font.BOLD, 11));
        lStat.setForeground(Theme.TEXT_PRI);
        lStat.setAlignmentX(LEFT_ALIGNMENT);

        rbAktif    = new JRadioButton("Aktif", true);
        rbNonaktif = new JRadioButton("Nonaktif");
        rbAktif.setBackground(Color.WHITE);
        rbNonaktif.setBackground(Color.WHITE);
        rbAktif.setFont(Theme.F_BODY);
        rbNonaktif.setFont(Theme.F_BODY);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbAktif);
        bg.add(rbNonaktif);

        JPanel rbRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rbRow.setBackground(Color.WHITE);
        rbRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        rbRow.setAlignmentX(LEFT_ALIGNMENT);
        rbRow.add(rbAktif);
        rbRow.add(Box.createHorizontalStrut(16));
        rbRow.add(rbNonaktif);

        // ── Tombol Simpan + Batal ─────────────────────────────────────────
        JPanel btnRow = new JPanel(new BorderLayout(8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnRow.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setFont(new Font("Arial", Font.BOLD, 12));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setBackground(Theme.NAVY);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setBorderPainted(false);
        btnSimpan.setOpaque(true);
        btnSimpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimpan.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnSimpan.setBackground(new Color(0x162B47)); }
            public void mouseExited(MouseEvent e)  { btnSimpan.setBackground(Theme.NAVY); }
        });
        btnSimpan.addActionListener(e -> simpan());

        JButton btnBatal = new JButton("✕");
        btnBatal.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        btnBatal.setForeground(Theme.TEXT_PRI);
        btnBatal.setBackground(Color.WHITE);
        btnBatal.setFocusPainted(false);
        btnBatal.setPreferredSize(new Dimension(38, 38));
        btnBatal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(4, 4, 4, 4)
        ));
        btnBatal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBatal.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnBatal.setBackground(new Color(0xF5F5F5)); }
            public void mouseExited(MouseEvent e)  { btnBatal.setBackground(Color.WHITE); }
        });
        btnBatal.addActionListener(e -> tutupForm());

        btnRow.add(btnSimpan, BorderLayout.CENTER);
        btnRow.add(btnBatal,  BorderLayout.EAST);

        // ── Keterangan bawah ──────────────────────────────────────────────
        JPanel keteranganBox = new JPanel(new BorderLayout(8, 0));
        keteranganBox.setBackground(new Color(0xEAF3DE));
        keteranganBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xB8D4A8), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        keteranganBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        keteranganBox.setAlignmentX(LEFT_ALIGNMENT);

        JLabel icoInfo = new JLabel("ⓘ");
        icoInfo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 16));
        icoInfo.setForeground(Theme.GREEN);
        icoInfo.setVerticalAlignment(SwingConstants.TOP);

        JLabel txtInfo = new JLabel(
            "<html><b>Keterangan</b><br>" +
            "Layanan <b>Nonaktif</b> tidak tampil di form order,namun data<br>" +
            "historis tetap tersimpan.</html>");
        txtInfo.setFont(Theme.F_SMALL);
        txtInfo.setForeground(new Color(0x2D6A1F));

        keteranganBox.add(icoInfo, BorderLayout.WEST);
        keteranganBox.add(txtInfo, BorderLayout.CENTER);

        // ── Susun semua ke panel ──────────────────────────────────────────
        p.add(judulRow);                        p.add(Box.createVerticalStrut(10));
        p.add(sep1);                            p.add(Box.createVerticalStrut(16));
        p.add(lNama);
        p.add(Box.createVerticalStrut(6));
        p.add(fNama);
        p.add(Box.createVerticalStrut(14));

        p.add(lDesk);
        p.add(Box.createVerticalStrut(6));
        p.add(spDesk);
        p.add(Box.createVerticalStrut(14));

        p.add(lHarga);                          p.add(Box.createVerticalStrut(6));
        p.add(fHarga);                          p.add(Box.createVerticalStrut(14));
        p.add(lEst);                            p.add(Box.createVerticalStrut(6));
        p.add(cmbEstimasi);                     p.add(Box.createVerticalStrut(14));
        p.add(lStat);                           p.add(Box.createVerticalStrut(6));
        p.add(rbRow);                           p.add(Box.createVerticalStrut(20));
        p.add(btnRow);                          p.add(Box.createVerticalStrut(16));
        p.add(keteranganBox);
        p.add(Box.createVerticalGlue());

        return p;
    }

    // ══════════════════════════════════════════════════════════════════════
    // RENDERER: NAMA LAYANAN + DESKRIPSI (baris kedua abu kecil)
    // ══════════════════════════════════════════════════════════════════════
    private class NamaRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object val, boolean sel, boolean foc, int row, int col) {
            String[] parts = val == null ? new String[]{"", ""} : parsNama(val.toString());

            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setOpaque(true);
            p.setBackground(bgRow(sel, row));
            p.setBorder(new EmptyBorder(6, 12, 6, 12));

            JLabel lNama = new JLabel(parts[0]);
            lNama.setFont(new Font("Arial", Font.BOLD, 12));
            lNama.setForeground(Theme.TEXT_PRI);

            JLabel lDesc = new JLabel(parts[1]);
            lDesc.setFont(Theme.F_SMALL);
            lDesc.setForeground(Theme.TEXT_SEC);

            p.add(lNama);
            if (!parts[1].isEmpty()) p.add(lDesc);
            return p;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // RENDERER: TOMBOL AKSI (ikon pensil + tong sampah)
    // ══════════════════════════════════════════════════════════════════════
    private class AksiRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object val, boolean sel, boolean foc, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, BTN_GAP,
                (tbl.getRowHeight() - BTN_H) / 2));
            p.setOpaque(true);
            p.setBackground(bgRow(sel, row));
            p.setBorder(new EmptyBorder(0, MARGIN_X - BTN_GAP, 0, 0));

            p.add(renderIkonBtn("✎", new Color(0x2E75B6), new Color(0xE8F1FA)));
            p.add(renderIkonBtn("🗑", new Color(0xA32D2D), new Color(0xFCEBEB)));
            return p;
        }

        private JButton renderIkonBtn(String ikon, Color fg, Color bg) {
            JButton b = new JButton(ikon);
            b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
            b.setForeground(fg);
            b.setBackground(bg);
            b.setOpaque(true);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fg, 1),
                new EmptyBorder(4, 4, 0, 4)
            ));
            b.setPreferredSize(new Dimension(BTN_W, BTN_H));
            return b;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // LOGIKA FORM
    // ══════════════════════════════════════════════════════════════════════

    /** Buka form (0 = tambah baru, >0 = edit) */
    private void bukaForm(int idLayanan) {
        idEdit = idLayanan;
        if (idLayanan == 0) {
            lblFormJudul.setText("✎  TAMBAH / EDIT LAYANAN");
            fNama.setText("");
        fDeskripsi.setText("");
        fHarga.setText("");
            cmbEstimasi.setSelectedItem("1-2 hari");
            rbAktif.setSelected(true);
        }
        formScroll.setVisible(true);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /** Tutup form */
    private void tutupForm() {
        formScroll.setVisible(false);
        mainPanel.revalidate();
        mainPanel.repaint();
        idEdit = 0;
    }

    private void simpan() {
        String nm   = fNama.getText().trim();
        String desk = fDeskripsi.getText().trim();
        String hrg  = fHarga.getText().trim().replace(",", "").replace(".", "").replace("Rp", "").trim();
                String est = (String) cmbEstimasi.getSelectedItem();
                String st  = rbAktif.isSelected() ? "Aktif" : "Nonaktif";

        if (nm.isEmpty() || hrg.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Nama dan Harga wajib diisi!",
                "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double harga;
        try { harga = Double.parseDouble(hrg); if (harga <= 0) throw new Exception(); }
        catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Harga harus berupa angka positif!",
                "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = KoneksiDB.get()) {
            String sql = idEdit == 0
                ? "INSERT INTO tb_layanan(nama_layanan, deskripsi, harga_per_kg, estimasi_waktu, status) VALUES(?,?,?,?,?)"
                : "UPDATE tb_layanan SET nama_layanan=?, deskripsi=?, harga_per_kg=?, estimasi_waktu=?, status=? WHERE id_layanan=" + idEdit;
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, nm);
            ps.setString(2, desk);
            ps.setDouble(3, harga);
            ps.setString(4, est);
            ps.setString(5, st);
            ps.executeUpdate();
            boolean editMode = idEdit != 0;

        muatData();
        tutupForm();

        JOptionPane.showMessageDialog(app,
            editMode
        ? "Data layanan berhasil diperbarui."
        : "Layanan berhasil ditambahkan!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void editLayanan(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int id = (int) model.getValueAt(row, 6);
        bukaForm(id);

        // Isi field dari DB
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT nama_layanan, deskripsi, harga_per_kg, estimasi_waktu, status FROM tb_layanan WHERE id_layanan=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                fNama.setText(rs.getString("nama_layanan"));
                fDeskripsi.setText(rs.getString("deskripsi"));
                fHarga.setText(String.format("%.0f", rs.getDouble("harga_per_kg")));
                String est = rs.getString("estimasi_waktu");
                // Cek apakah ada di combo; kalau tidak, tetap pilih item pertama
                boolean found = false;
                for (String opt : ESTIMASI_OPTS) {
                    if (opt.equalsIgnoreCase(est)) { cmbEstimasi.setSelectedItem(opt); found = true; break; }
                }
                if (!found) cmbEstimasi.setSelectedIndex(2); // default 1-2 hari
                if ("aktif".equalsIgnoreCase(rs.getString("status"))) rbAktif.setSelected(true);
                else rbNonaktif.setSelected(true);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Hapus layanan — konfirmasi sekarang tunduk pada Pengaturan.konfirmasiHapus */
    private void hapusLayanan(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int    id   = (int)    model.getValueAt(row, 6);
        String nama = (String) model.getValueAt(row, 1);
        // Ambil nama asli (tanpa deskripsi) dari field pertama
        String namaAsli = parsNama(nama)[0];

        if (Pengaturan.konfirmasiHapus) {
            int ok = JOptionPane.showConfirmDialog(app,
                "Hapus layanan \"" + namaAsli + "\"?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
        }

        try (Connection con = KoneksiDB.get()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_order WHERE id_layanan=" + id);
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(app,
                    "Layanan ini sudah pernah digunakan.\nUbah statusnya ke Nonaktif saja.",
                    "Tidak Bisa Hapus", JOptionPane.WARNING_MESSAGE);
                return;
            }
            con.createStatement().executeUpdate("DELETE FROM tb_layanan WHERE id_layanan=" + id);
            muatData();
            if (idEdit == id) tutupForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal menghapus: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // MUAT DATA
    // ══════════════════════════════════════════════════════════════════════
    public void refresh() { muatData(); }

    private void muatData() {
        model.setRowCount(0);
        String sql = "SELECT id_layanan, nama_layanan, deskripsi, harga_per_kg, estimasi_waktu, status " +
             "FROM tb_layanan ORDER BY id_layanan";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            int no = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
            no++,
            rs.getString("nama_layanan") + "|" +
                (rs.getString("deskripsi") == null ? "" : rs.getString("deskripsi")),
            "Rp " + String.format("%,.0f", rs.getDouble("harga_per_kg")),
            rs.getString("estimasi_waktu"),
            rs.getString("status"),
            "",
            rs.getInt("id_layanan")
        });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ══════════════════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════════════════

    private Color bgRow(boolean sel, int row) {
        return sel ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));
    }

    /** Pisahkan nama layanan dan deskripsi ("|" sebagai delimiter di DB, atau auto-generate) */
    private String[] parsNama(String raw) {
        if (raw == null) return new String[]{"", ""};
        if (raw.contains("|")) {
    String[] parts = raw.split("\\|", 2);
    String nama = parts[0].trim();
    String desk = parts.length > 1 ? parts[1].trim() : "";
    if ("null".equalsIgnoreCase(desk)) desk = "";
    return new String[]{nama, desk};
}
        // Auto-generate deskripsi singkat berdasarkan nama layanan
        String desc = "";
        String lower = raw.toLowerCase();
        if (lower.contains("cuci") && lower.contains("setrika")) desc = "Cuci & setrika lengkap";
        else if (lower.contains("express"))                       desc = "Selesai dalam 6 jam";
        else if (lower.contains("kering"))                        desc = "Cuci tanpa setrika";
        else if (lower.contains("setrika"))                       desc = "Tanpa cuci";
        else if (lower.contains("karpet"))                        desc = "Layanan khusus karpet";
        return new String[]{raw, desc};
    }

    /** Highlight border saat field difokus */
    private void fokusHighlight(JTextField f) {
        Border normal = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(6, 10, 6, 10));
        Border focus = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x4A90D9), 2),
            new EmptyBorder(5, 9, 5, 9));
        f.setBorder(normal);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { f.setBorder(focus); }
            public void focusLost(FocusEvent e)   { f.setBorder(normal); }
        });
    }
}
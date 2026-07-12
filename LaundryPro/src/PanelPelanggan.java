import java.awt.*;
import java.awt.event.*;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class PanelPelanggan extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField txtCari;
    private JComboBox<String> cmbFilter;

    // Pagination
    private int halamanSaat  = 1;
    private int totalHalaman = 1;
    private static final int PER_HALAMAN = 12;
    private JLabel lblInfo;
    private JPanel paginasiPanel;

    // Konstanta posisi tombol di kolom Aksi (dipakai MouseListener)
    private static final int COL_AKSI = 5;
    private static final int BTN_W    = 28;
    private static final int BTN_H    = 26;
    private static final int BTN_GAP  = 4;
    private static final int MARGIN_X = 6;

    public PanelPelanggan(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    // ══════════════════════════════════════════════════════════════════════
    // BUILD UI
    // ══════════════════════════════════════════════════════════════════════
    private void build() {
        // ── Header ────────────────────────────────────────────────────────
        JPanel hdr = Theme.pageHeader("Manajemen Pelanggan", "Pelanggan / Daftar Pelanggan");
        
        JButton btnTambah = new JButton("+ Tambah Pelanggan");
        btnTambah.setFont(new Font("Arial", Font.BOLD, 12));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setBackground(Theme.NAVY);
        btnTambah.setFocusPainted(false);
        btnTambah.setBorderPainted(false);
        btnTambah.setOpaque(true);
        btnTambah.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTambah.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnTambah.addActionListener(e -> modalPelanggan(0));

        
        hdr.add(btnTambah, BorderLayout.EAST);
        add(hdr, BorderLayout.NORTH);

        // ── Konten ────────────────────────────────────────────────────────
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(0, 18, 12, 18));

        content.add(buatFilterBar(),  BorderLayout.NORTH);
        content.add(buatTabel(),      BorderLayout.CENTER);
        content.add(buatFooter(),     BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    // ── Tombol outline ───────────────────────────────────────────────────
    private JButton buatBtnOutline(String teks, Color warna) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setForeground(warna);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
            new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(0xF0F4F8)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
        });
        return btn;
    }

    // ── Filter Bar ───────────────────────────────────────────────────────
    private JPanel buatFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(Theme.PAGE_BG);
        bar.setBorder(new EmptyBorder(0, 0, 6, 0));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setBackground(Theme.PAGE_BG);

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(Color.WHITE);
        searchWrap.setBorder(BorderFactory.createLineBorder(new Color(0xCCCCCC), 1));
        searchWrap.setPreferredSize(new Dimension(230, 36));

        JLabel icoSearch = new JLabel("  \uD83D\uDD0D ");
        icoSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        icoSearch.setForeground(new Color(0x999999));

        txtCari = new JTextField();
        txtCari.setFont(Theme.F_BODY);
        txtCari.setBorder(new EmptyBorder(4, 2, 4, 8));
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama / no. HP...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { halamanSaat = 1; muatData(); }
            public void removeUpdate(DocumentEvent e)  { halamanSaat = 1; muatData(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        searchWrap.add(icoSearch, BorderLayout.WEST);
        searchWrap.add(txtCari,   BorderLayout.CENTER);

        cmbFilter = new JComboBox<>(new String[]{
            "Nama A-Z",
            "Nama Z-A",
            "Order Terbanyak",
            "Order Tersedikit"
        });
        cmbFilter.setFont(Theme.F_BODY);
        cmbFilter.setBackground(Color.WHITE);
        cmbFilter.setPreferredSize(new Dimension(140, 36));
        cmbFilter.addActionListener(e -> { halamanSaat = 1; muatData(); });

        kiri.add(searchWrap);
        kiri.add(cmbFilter);

        JButton btnExport = buatBtnOutline("Export CSV", Theme.NAVY);
        btnExport.addActionListener(e -> exportCSV());

        bar.add(kiri,      BorderLayout.WEST);
        bar.add(btnExport, BorderLayout.EAST);
        return bar;
    }

    // ── Tabel ────────────────────────────────────────────────────────────
    private JScrollPane buatTabel() {
        String[] kolom = {"No", "Nama", "No. HP", "Alamat", "Total Order", "Aksi"};

        // Model — TIDAK ADA kolom yang editable
        model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tbl = new JTable(model);
        tbl.setFont(Theme.F_BODY);
        tbl.setRowHeight(45);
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
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 42));
        tbl.getTableHeader().setReorderingAllowed(false);

        // Lebar kolom
        tbl.getColumnModel().getColumn(0).setPreferredWidth(42);
        tbl.getColumnModel().getColumn(0).setMaxWidth(52);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(240);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(240);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(5).setMaxWidth(100);

        // Renderer kolom No
        tbl.getColumnModel().getColumn(0).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
            lb.setFont(Theme.F_BODY);
            lb.setForeground(Theme.TEXT_SEC);
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Renderer kolom Nama (avatar bulat)
        tbl.getColumnModel().getColumn(1).setCellRenderer(new AvatarRenderer());

        // Renderer default kolom 2, 3
        tbl.setDefaultRenderer(Object.class, (t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString());
            lb.setFont(Theme.F_BODY);
            lb.setForeground(Theme.TEXT_PRI);
            lb.setBorder(new EmptyBorder(0, 12, 0, 12));
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Renderer kolom Total Order
        tbl.getColumnModel().getColumn(4).setCellRenderer((t, v, s, f, row, c) -> {
            JLabel lb = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
            lb.setFont(new Font("Arial", Font.BOLD, 12));
            lb.setForeground(new Color(0x2E75B6));
            lb.setBorder(new EmptyBorder(0, 0, 0, 16));
            lb.setOpaque(true);
            lb.setBackground(bgRow(s, row));
            return lb;
        });

        // Renderer kolom Aksi — gambar dua tombol sebagai panel
        tbl.getColumnModel().getColumn(COL_AKSI).setCellRenderer(new AksiRenderer());

        // ── MOUSE LISTENER — deteksi klik tombol Edit / Hapus ──────────────
        tbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tbl.rowAtPoint(e.getPoint());
                int col = tbl.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;

                // Koordinat X relatif terhadap kiri kolom Aksi
                Rectangle cellRect = tbl.getCellRect(row, col, true);
                int xInCell = e.getX() - cellRect.x;

                // Tombol Edit: dari MARGIN_X sampai MARGIN_X + BTN_W
                int editStart = MARGIN_X;
                int editEnd   = editStart + BTN_W;

                // Tombol Hapus: setelah gap
                int hapusStart = editEnd + BTN_GAP;
                int hapusEnd   = hapusStart + BTN_W;

                if (xInCell >= editStart && xInCell <= editEnd) {
                    editPelanggan(row);
                } else if (xInCell >= hapusStart && xInCell <= hapusEnd) {
                    hapusPelanggan(row);
                }
            }

            // Ubah kursor jadi HAND saat hover di atas kolom Aksi
            @Override
            public void mouseMoved(MouseEvent e) {}
        });

        // Ubah kursor saat di atas kolom Aksi
        tbl.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = tbl.columnAtPoint(e.getPoint());
                if (col == COL_AKSI) {
                    tbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    tbl.setCursor(Cursor.getDefaultCursor());
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        int tinggi = tbl.getTableHeader().getPreferredSize().height
            + (tbl.getRowHeight() * PER_HALAMAN);

scroll.setPreferredSize(new Dimension(0, tinggi));
        return scroll;
    }

    // ── Footer ───────────────────────────────────────────────────────────
    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.PAGE_BG);
        footer.setBorder(new EmptyBorder(8, 0, 4, 0));

        lblInfo = new JLabel("Menampilkan 0 dari 0 pelanggan");
        lblInfo.setFont(Theme.F_SMALL);
        lblInfo.setForeground(Theme.TEXT_SEC);

        paginasiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        paginasiPanel.setBackground(Theme.PAGE_BG);

        footer.add(lblInfo,       BorderLayout.WEST);
        footer.add(paginasiPanel, BorderLayout.EAST);
        return footer;
    }

    // Helper warna baris (zebra)
    private Color bgRow(boolean sel, int row) {
        return sel ? Theme.ROW_SELECT : (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD));
    }

    // ══════════════════════════════════════════════════════════════════════
    // RENDERER: AVATAR + NAMA
    // ══════════════════════════════════════════════════════════════════════
    private class AvatarRenderer implements TableCellRenderer {
        private final Color[] BG_LIST = {
            new Color(0xE3F2FD), new Color(0xE8F5E9),
            new Color(0xFFF3E0), new Color(0xFCE4EC), new Color(0xF3E5F5)
        };
        private final Color[] FG_LIST = {
            new Color(0x1565C0), new Color(0x2E7D32),
            new Color(0xE65100), new Color(0xC62828), new Color(0x6A1B9A)
        };

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object val, boolean sel, boolean foc, int row, int col) {
            String nama = val == null ? "" : val.toString();
            int idx = Math.abs(nama.hashCode()) % BG_LIST.length;

            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 7));
            p.setOpaque(true);
            p.setBackground(bgRow(sel, row));

            JLabel avatar = new JLabel(ambilInisial(nama), SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BG_LIST[idx]);
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            avatar.setPreferredSize(new Dimension(32, 32));
            avatar.setFont(new Font("Arial", Font.BOLD, 11));
            avatar.setForeground(FG_LIST[idx]);
            avatar.setOpaque(false);

            JLabel lNama = new JLabel(nama);
            lNama.setFont(new Font("Arial", Font.PLAIN, 12));
            lNama.setForeground(Theme.TEXT_PRI);

            p.add(avatar);
            p.add(lNama);
            return p;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // RENDERER: TOMBOL AKSI (digambar sebagai panel statis)
    // ══════════════════════════════════════════════════════════════════════
    private class AksiRenderer implements TableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object val, boolean sel, boolean foc, int row, int col) {

        JPanel p = new JPanel(new FlowLayout(
                FlowLayout.CENTER,
                BTN_GAP,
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
    // MODAL TAMBAH / EDIT PELANGGAN
    // ══════════════════════════════════════════════════════════════════════
    private void modalPelanggan(int idEdit) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dlg.setUndecorated(true);
        dlg.setSize(460, 430);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBBBBB), 1),
            new EmptyBorder(28, 32, 26, 32)
        ));

        // Header dialog
        JPanel hdrDlg = new JPanel(new BorderLayout());
        hdrDlg.setBackground(Color.WHITE);
        hdrDlg.setBorder(new EmptyBorder(0, 0, 22, 0));

        JLabel lJudul = new JLabel(idEdit == 0 ? "Tambah Pelanggan Baru" : "Edit Pelanggan");
        lJudul.setFont(new Font("Arial", Font.BOLD, 16));
        lJudul.setForeground(new Color(0x1A1A2E));

        JButton btnX = new JButton("✕");
        btnX.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        btnX.setForeground(new Color(0x888888));
        btnX.setBackground(Color.WHITE);
        btnX.setContentAreaFilled(false);
        btnX.setBorderPainted(false);
        btnX.setFocusPainted(false);
        btnX.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnX.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnX.setForeground(new Color(0x333333)); }
            public void mouseExited(MouseEvent e)  { btnX.setForeground(new Color(0x888888)); }
        });
        btnX.addActionListener(e -> dlg.dispose());

        hdrDlg.add(lJudul, BorderLayout.WEST);
        hdrDlg.add(btnX,   BorderLayout.EAST);

        // Body form
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);

        Border bNormal = BorderFactory.createLineBorder(new Color(0xCCCCCC), 1);
        Border bFokus  = BorderFactory.createLineBorder(new Color(0x4A90D9), 2);

        JLabel    lNama   = modalLabel("Nama Lengkap *");
        JTextField fNama  = modalField("Masukkan nama pelanggan...", bNormal, bFokus);

        JLabel    lHp     = modalLabel("No. HP *");
        JTextField fHp = modalFieldTelepon("08xx-xxxx-xxxx", bNormal, bFokus);

        JLabel    lAlamat = modalLabel("Alamat");
        JTextArea fAlamat = new JTextArea(3, 1);
        fAlamat.setFont(Theme.F_BODY);
        fAlamat.setLineWrap(true);
        fAlamat.setWrapStyleWord(true);
        fAlamat.setBorder(new EmptyBorder(6, 10, 6, 10));

        JScrollPane scrollAlamat = new JScrollPane(fAlamat);
        scrollAlamat.setAlignmentX(LEFT_ALIGNMENT);
        scrollAlamat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        scrollAlamat.setBorder(bNormal);
        fAlamat.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { scrollAlamat.setBorder(bFokus); }
            public void focusLost(FocusEvent e)   { scrollAlamat.setBorder(bNormal); }
        });

        // Isi data jika mode edit
        if (idEdit > 0) {
            try (Connection con = KoneksiDB.get();
                 PreparedStatement ps = con.prepareStatement(
                     "SELECT nama, no_hp, IFNULL(alamat,'') FROM tb_pelanggan WHERE id_pelanggan=?")) {
                ps.setInt(1, idEdit);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    fNama.setText(rs.getString(1));
                    fHp.setText(rs.getString(2));
                    fAlamat.setText(rs.getString(3));
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        body.add(lNama);       body.add(Box.createVerticalStrut(6));
        body.add(fNama);       body.add(Box.createVerticalStrut(16));
        body.add(lHp);         body.add(Box.createVerticalStrut(6));
        body.add(fHp);         body.add(Box.createVerticalStrut(16));
        body.add(lAlamat);     body.add(Box.createVerticalStrut(6));
        body.add(scrollAlamat);

        // Footer dialog
        JPanel ftrDlg = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        ftrDlg.setBackground(Color.WHITE);
        ftrDlg.setBorder(new EmptyBorder(22, 0, 0, 0));

        JButton btnBatal = new JButton("Batal");
        btnBatal.setFont(new Font("Arial", Font.PLAIN, 12));
        btnBatal.setForeground(Theme.TEXT_PRI);
        btnBatal.setBackground(Color.WHITE);
        btnBatal.setFocusPainted(false);
        btnBatal.setOpaque(true);
        btnBatal.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(8, 20, 8, 20)
        ));
        btnBatal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBatal.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnBatal.setBackground(new Color(0xF5F5F5)); }
            public void mouseExited(MouseEvent e)  { btnBatal.setBackground(Color.WHITE); }
        });
        btnBatal.addActionListener(e -> dlg.dispose());

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setFont(new Font("Arial", Font.BOLD, 12));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setBackground(Theme.NAVY);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setOpaque(true);
        btnSimpan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.NAVY, 1),
            new EmptyBorder(8, 20, 8, 20)
        ));
        btnSimpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimpan.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnSimpan.setBackground(new Color(0x162B47)); }
            public void mouseExited(MouseEvent e)  { btnSimpan.setBackground(Theme.NAVY); }
        });
        btnSimpan.addActionListener(e -> {
            String nm = fNama.getText().trim();
            String hp = fHp.getText().trim();
            String al = fAlamat.getText().trim();
            if (nm.isEmpty() || hp.isEmpty()) {
                JOptionPane.showMessageDialog(dlg,
                    "Nama dan No. HP wajib diisi!", "Validasi",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection con = KoneksiDB.get()) {
                String sql = idEdit == 0
                    ? "INSERT INTO tb_pelanggan(nama, no_hp, alamat) VALUES(?,?,?)"
                    : "UPDATE tb_pelanggan SET nama=?, no_hp=?, alamat=? WHERE id_pelanggan=" + idEdit;
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, nm);
                ps.setString(2, hp);
                ps.setString(3, al);
                ps.executeUpdate();
                dlg.dispose();
                muatData();
                JOptionPane.showMessageDialog(app,
                    idEdit == 0 ? "Pelanggan berhasil ditambahkan!"
                                : "Data pelanggan berhasil diperbarui!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Gagal menyimpan: " + ex.getMessage());
            }
        });

        ftrDlg.add(btnBatal);
        ftrDlg.add(btnSimpan);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(Color.WHITE);
        bodyWrap.add(hdrDlg, BorderLayout.NORTH);
        bodyWrap.add(body,   BorderLayout.CENTER);
        bodyWrap.add(ftrDlg, BorderLayout.SOUTH);

        card.add(bodyWrap, BorderLayout.CENTER);
        dlg.add(card, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private JLabel modalLabel(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        l.setForeground(new Color(0x333333));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField modalField(String placeholder, Border bNormal, Border bFokus) {
        JTextField f = new JTextField();
        f.setFont(Theme.F_BODY);
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(bFokus, new EmptyBorder(5, 9, 5, 9)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(bNormal, new EmptyBorder(6, 10, 6, 10)));
            }
        });
        return f;
    }
    
    private JTextField modalFieldTelepon(String placeholder, Border bNormal, Border bFokus) {
    JTextField f = new JTextField();
    f.setFont(Theme.F_BODY);
    f.setAlignmentX(LEFT_ALIGNMENT);
    f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    f.setBorder(BorderFactory.createCompoundBorder(
        bNormal,
        new EmptyBorder(6, 10, 6, 10)
    ));
    f.putClientProperty("JTextField.placeholderText", placeholder);

    // Hanya mengizinkan angka, spasi, +, -, (, )
    ((javax.swing.text.AbstractDocument) f.getDocument())
        .setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset,
                    String text, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {

                if (text != null && text.matches("[0-9\\s\\+\\-\\(\\)]*")) {
                    super.insertString(fb, offset, text, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length,
                    String text, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {

                if (text != null && text.matches("[0-9\\s\\+\\-\\(\\)]*")) {
                    super.replace(fb, offset, length, text, attr);
                }
            }
        });

    f.addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            f.setBorder(BorderFactory.createCompoundBorder(
                bFokus,
                new EmptyBorder(5, 9, 5, 9)
            ));
        }

        @Override
        public void focusLost(FocusEvent e) {
            f.setBorder(BorderFactory.createCompoundBorder(
                bNormal,
                new EmptyBorder(6, 10, 6, 10)
            ));
        }
    });

    return f;
}

    // ══════════════════════════════════════════════════════════════════════
    // LOAD DATA
    // ══════════════════════════════════════════════════════════════════════
    public void refresh() { muatData(); }

    private void muatData() {
        String orderBy;

switch (cmbFilter.getSelectedIndex()) {
    case 0:
        orderBy = "p.nama ASC";
        break;

    case 1:
        orderBy = "p.nama DESC";
        break;

    case 2:
        orderBy = "COUNT(o.id_order) DESC";
        break;

    case 3:
        orderBy = "COUNT(o.id_order) ASC";
        break;

    default:
        orderBy = "p.nama ASC";
}
        model.setRowCount(0);
        String kw = (txtCari == null) ? "" : txtCari.getText().trim();

        int total = 0;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM tb_pelanggan WHERE nama LIKE ? OR no_hp LIKE ?")) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }

        totalHalaman = Math.max(1, (int) Math.ceil((double) total / PER_HALAMAN));
        if (halamanSaat > totalHalaman) halamanSaat = totalHalaman;
        int offset = (halamanSaat - 1) * PER_HALAMAN;

        String sql =
            "SELECT p.id_pelanggan, p.nama, p.no_hp, IFNULL(p.alamat,'—'), COUNT(o.id_order) " +
            "FROM tb_pelanggan p " +
            "LEFT JOIN tb_order o ON p.id_pelanggan = o.id_pelanggan " +
            "WHERE (p.nama LIKE ? OR p.no_hp LIKE ?) " +
            "GROUP BY p.id_pelanggan " +
            "ORDER BY " + orderBy + " " +
            "LIMIT " + PER_HALAMAN + " OFFSET " + offset;

        int no = offset + 1;
        try (Connection con = KoneksiDB.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    no++,
                    rs.getString(2),           // nama
                    rs.getString(3),           // no_hp
                    rs.getString(4),           // alamat
                    rs.getInt(5) + " order",   // total order
                    rs.getInt(1)               // id_pelanggan (kolom 5, untuk edit/hapus)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }

        if (lblInfo != null)
            lblInfo.setText("Menampilkan " + model.getRowCount() + " dari " + total + " pelanggan");
        buatPaginasi(total);
    }

    // ── Paginasi ─────────────────────────────────────────────────────────
    private void buatPaginasi(int total) {
        if (paginasiPanel == null) return;
        paginasiPanel.removeAll();

        JButton btnPrev = buatBtnPage("<");
        btnPrev.setEnabled(halamanSaat > 1);
        btnPrev.addActionListener(e -> { if (halamanSaat > 1) { halamanSaat--; muatData(); } });
        paginasiPanel.add(btnPrev);

        for (int i = 1; i <= totalHalaman; i++) {
            final int pg = i;
            JButton btn = buatBtnPage(String.valueOf(i));
            if (i == halamanSaat) {
                btn.setBackground(Theme.NAVY);
                btn.setForeground(Color.WHITE);
                btn.setBorder(BorderFactory.createLineBorder(Theme.NAVY, 1));
            }
            btn.addActionListener(e -> { halamanSaat = pg; muatData(); });
            paginasiPanel.add(btn);
        }

        JButton btnNext = buatBtnPage(">");
        btnNext.setEnabled(halamanSaat < totalHalaman);
        btnNext.addActionListener(e -> { if (halamanSaat < totalHalaman) { halamanSaat++; muatData(); } });
        paginasiPanel.add(btnNext);

        paginasiPanel.revalidate();
        paginasiPanel.repaint();
    }

    private JButton buatBtnPage(String label) {
        JButton b = new JButton(label);
        b.setFont(new Font("Arial", Font.PLAIN, 12));
        b.setForeground(Theme.NAVY);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xDDDDDD), 1),
            new EmptyBorder(3, 9, 3, 9)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(34, 28));
        return b;
    }

    // ══════════════════════════════════════════════════════════════════════
    // EDIT PELANGGAN
    // ══════════════════════════════════════════════════════════════════════
    private void editPelanggan(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int id = (int) model.getValueAt(row, 5);
        modalPelanggan(id);
    }

    // ══════════════════════════════════════════════════════════════════════
    // HAPUS PELANGGAN — konfirmasi sekarang tunduk pada Pengaturan.konfirmasiHapus
    // ══════════════════════════════════════════════════════════════════════
    private void hapusPelanggan(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        int    id = (int)    model.getValueAt(row, 5);
        String nm = (String) model.getValueAt(row, 1);

        if (Pengaturan.konfirmasiHapus) {
            int ok = JOptionPane.showConfirmDialog(app,
                "Hapus pelanggan \"" + nm + "\"?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
        }

        try (Connection con = KoneksiDB.get()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_order WHERE id_pelanggan=" + id + " AND status!='Selesai'");
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(app,
                    "Pelanggan masih punya order aktif!", "Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }
            con.createStatement().executeUpdate(
                "DELETE FROM tb_pelanggan WHERE id_pelanggan=" + id);
            muatData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(app, "Gagal menghapus: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // EXPORT CSV
    // ══════════════════════════════════════════════════════════════════════
    private void exportCSV() {
    JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new java.io.File("pelanggan.csv"));

    if (fc.showSaveDialog(app) != JFileChooser.APPROVE_OPTION)
        return;

    try (java.io.OutputStreamWriter os =
             new java.io.OutputStreamWriter(
                     new java.io.FileOutputStream(fc.getSelectedFile()),
                     "UTF-8");
         PrintWriter pw = new PrintWriter(os)) {

        // UTF-8 BOM agar Excel membaca encoding dengan benar
        pw.write('\uFEFF');

        // Header
        pw.println("\"No\";\"Nama\";\"No. HP\";\"Alamat\";\"Total Order\"");

        for (int r = 0; r < model.getRowCount(); r++) {

            String no      = csv(model.getValueAt(r,0));
            String nama    = csv(model.getValueAt(r,1));
            String hp      = csv(model.getValueAt(r,2));
            String alamat  = csv(model.getValueAt(r,3));
            String order   = csv(model.getValueAt(r,4));

            pw.println(no + ";" + nama + ";" + hp + ";" + alamat + ";" + order);
        }

        JOptionPane.showMessageDialog(app,
                "Export berhasil!\n" + fc.getSelectedFile().getAbsolutePath());

    } catch (Exception e) {
        JOptionPane.showMessageDialog(app,
                "Gagal export: " + e.getMessage());
    }
}

private String csv(Object value) {
    if (value == null)
        return "\"\"";

    String text = value.toString().replace("\"", "\"\"");
    return "\"" + text + "\"";
}

    // ══════════════════════════════════════════════════════════════════════
    // HELPER
    // ══════════════════════════════════════════════════════════════════════
    private String ambilInisial(String nama) {
        if (nama == null || nama.isEmpty()) return "?";
        String[] parts = nama.trim().split("\\s+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return nama.substring(0, Math.min(2, nama.length())).toUpperCase();
    }
}
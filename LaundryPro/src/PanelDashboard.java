import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelDashboard extends JPanel {

    private final AppFrame app;
    private JLabel lblOrder, lblBelum, lblPendapatan, lblOrderTerlambat;
    private JLabel lblSubOrder, lblSubBelum, lblSubPendapatan, lblSubOrderTerlambat;
    private DefaultTableModel model;
    private JTable tbl;

    public PanelDashboard(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        // ── Header ──
        String tgl = new SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        new Locale("id", "ID"))
        .format(new Date());

        JPanel hdr = Theme.pageHeader(
        "Dashboard", tgl);

        add(hdr, BorderLayout.NORTH);
        

        // ── Konten ──
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(0, 16, 16, 16));

        // ── Stat Cards ──
        lblOrder          = new JLabel("0");
        lblBelum          = new JLabel("0");
        lblPendapatan      = new JLabel("0");
        lblOrderTerlambat  = new JLabel("0");
        lblSubOrder           = new JLabel("+0 dari kemarin");
        lblSubBelum            = new JLabel("perlu diproses");
        lblSubPendapatan       = new JLabel("Rp 0 hari ini");
        lblSubOrderTerlambat   = new JLabel("perlu perhatian segera");

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setBackground(Theme.PAGE_BG);
        cards.add(buatStatCard("Order Hari Ini",   "\uD83D\uDCCB", lblOrder,          lblSubOrder,          Theme.NAVY));
        cards.add(buatStatCard("Belum Dibayar",    "\u23F0",       lblBelum,          lblSubBelum,          Theme.ORANGE));
        cards.add(buatStatCard("Pendapatan",       "\uD83D\uDCB0", lblPendapatan,     lblSubPendapatan,     Theme.GREEN));
        cards.add(buatStatCard("Order Terlambat",  "\u26A0",       lblOrderTerlambat, lblSubOrderTerlambat, Theme.RED));

        // ── Tabel Order Terbaru ──
        JPanel tblPanel = new JPanel(new BorderLayout(0, 8));
        tblPanel.setBackground(Theme.PAGE_BG);

        // Header tabel
        JPanel tblHdr = new JPanel(new BorderLayout());
        tblHdr.setBackground(Theme.PAGE_BG);
        tblHdr.setBorder(new EmptyBorder(0, 0, 6, 0));
        JLabel lTbl = new JLabel("Order Terbaru");
        lTbl.setFont(new Font("Arial", Font.BOLD, 14));
        lTbl.setForeground(Theme.NAVY);

        JButton btnLihatSemua = new JButton("Lihat semua");
        btnLihatSemua.setFont(new Font("Arial", Font.PLAIN, 12));
        btnLihatSemua.setForeground(Theme.NAVY);
        btnLihatSemua.setBackground(Color.WHITE);
        btnLihatSemua.setFocusPainted(false);
        btnLihatSemua.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(4, 12, 4, 12)
        ));
        btnLihatSemua.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLihatSemua.addActionListener(e -> lihatSemuaOrder());

        tblHdr.add(lTbl, BorderLayout.WEST);
        tblHdr.add(btnLihatSemua, BorderLayout.EAST);

        // Tabel
        String[] kolom = {"No Order", "Pelanggan", "Layanan", "Berat", "Status", "Aksi"};
        model = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        tbl = new JTable(model);
        Theme.styleTable(tbl);
        tbl.setRowHeight(32);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(180);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(60);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(110);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(70);

        // Renderer + Editor kolom Pelanggan (biru link)
        tbl.getColumnModel().getColumn(1).setCellRenderer((table, val, sel, foc, row, col) -> {
            JLabel lb = new JLabel(val == null ? "" : val.toString());
            lb.setFont(Theme.F_BODY);
            lb.setForeground(new Color(0x2E75B6));
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            if (sel) lb.setBackground(Theme.ROW_SELECT);
            lb.setOpaque(true);
            lb.setBackground(sel ? Theme.ROW_SELECT :
                (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD)));
            return lb;
        });

        // Renderer + Editor kolom Layanan (biru link)
        tbl.getColumnModel().getColumn(2).setCellRenderer((table, val, sel, foc, row, col) -> {
            JLabel lb = new JLabel(val == null ? "" : val.toString());
            lb.setFont(Theme.F_BODY);
            lb.setForeground(new Color(0x2E75B6));
            lb.setBorder(new EmptyBorder(0, 10, 0, 10));
            lb.setOpaque(true);
            lb.setBackground(sel ? Theme.ROW_SELECT :
                (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD)));
            return lb;
        });

        // Renderer badge status
        tbl.getColumnModel().getColumn(4).setCellRenderer((table, val, sel, foc, row, col) -> {
            JLabel lb = Theme.badge(val == null ? "" : val.toString());
            if (sel) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        // Renderer + Editor kolom Aksi (tombol Detail)
        tbl.getColumnModel().getColumn(5).setCellRenderer((table, val, sel, foc, row, col) -> {
            JButton btn = new JButton("Detail");
            btn.setFont(new Font("Arial", Font.PLAIN, 11));
            btn.setForeground(Theme.NAVY);
            btn.setBackground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
                new EmptyBorder(3, 8, 3, 8)
            ));
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
            wrap.setBackground(sel ? Theme.ROW_SELECT :
                (row % 2 == 0 ? Color.WHITE : new Color(0xF7FAFD)));
            wrap.add(btn);
            return wrap;
        });

        tbl.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private int editRow;
            @Override
            public Component getTableCellEditorComponent(JTable t, Object val,
                    boolean sel, int row, int col) {
                editRow = row;
                JButton btn = new JButton("Detail");
                btn.setFont(new Font("Arial", Font.PLAIN, 11));
                btn.setForeground(Theme.NAVY);
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
                    new EmptyBorder(3, 8, 3, 8)
                ));
                btn.addActionListener(e -> {
                    fireEditingStopped();
                    tampilDetailOrder(editRow);
                });
                JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
                wrap.setBackground(Color.WHITE);
                wrap.add(btn);
                return wrap;
            }
            @Override public Object getCellEditorValue() { return ""; }
        });

        tblPanel.add(tblHdr, BorderLayout.NORTH);
        tblPanel.add(Theme.scroll(tbl), BorderLayout.CENTER);

        content.add(cards, BorderLayout.NORTH);
        content.add(tblPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    // ── Stat Card ──────────────────────────────────────────────────────────
    private JPanel buatStatCard(String label, String ikon,
                                JLabel lblNilai, JLabel lblSub, Color warna) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)
        ));

        // Baris atas: ikon + label
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.setBackground(Color.WHITE);
        JLabel lIkon = new JLabel(ikon);
        lIkon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        lIkon.setForeground(warna);
        JLabel lLabel = new JLabel(label);
        lLabel.setFont(Theme.F_SMALL);
        lLabel.setForeground(Theme.TEXT_SEC);
        top.add(lIkon); top.add(lLabel);

        // Nilai besar
        lblNilai.setFont(new Font("Arial", Font.BOLD, 28));
        lblNilai.setForeground(warna);

        // Sub-label kecil
        lblSub.setFont(new Font("Arial", Font.PLAIN, 11));
        lblSub.setForeground(Theme.TEXT_SEC);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(Color.WHITE);
        bottom.add(lblNilai);
        bottom.add(lblSub);

        card.add(top,    BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);
        return card;
    }

    // ── Refresh data ───────────────────────────────────────────────────────
    public void refresh() {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        try (Connection con = KoneksiDB.get()) {
            // Order hari ini + selisih kemarin
            ResultSet r1 = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_order WHERE DATE(tgl_masuk)='" + today + "'");
            int cntHariIni = 0;
            if (r1.next()) cntHariIni = r1.getInt(1);
            lblOrder.setText(String.valueOf(cntHariIni));

            String kemarin = new SimpleDateFormat("yyyy-MM-dd")
                .format(new Date(System.currentTimeMillis() - 86400000L));
            ResultSet r1b = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_order WHERE DATE(tgl_masuk)='" + kemarin + "'");
            int cntKemarin = 0;
            if (r1b.next()) cntKemarin = r1b.getInt(1);
            int selisih = cntHariIni - cntKemarin;
            lblSubOrder.setText((selisih >= 0 ? "+" : "") + selisih + " dari kemarin");

            // Belum dibayar
            ResultSet r2 = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM tb_order WHERE status != 'Selesai'");
            if (r2.next()) lblBelum.setText(r2.getString(1));
            lblSubBelum.setText("perlu diproses");

            // Pendapatan hari ini — pakai COALESCE ke total_akhir supaya
            // pendapatan yang tercatat sudah memperhitungkan potongan
            // kompensasi keterlambatan (bukan harga sebelum diskon).
            ResultSet r3 = con.createStatement().executeQuery(
                "SELECT IFNULL(SUM(COALESCE(total_akhir,total_harga)),0) FROM tb_order " +
                "WHERE DATE(tgl_masuk)='" + today + "' AND status='Selesai'");
            double pend = 0;
            if (r3.next()) pend = r3.getDouble(1);
            // Format singkat: 245K atau 1.2M
            lblPendapatan.setText(formatSingkat(pend));
            lblSubPendapatan.setText("Rp " + String.format("%,.0f", pend) + " hari ini");

            // Order terlambat — hanya dihitung/tampil kalau toggle
            // "Notifikasi order terlambat" di Pengaturan Umum aktif, supaya
            // konsisten dengan perilaku highlight di PanelMonitoring.
            if (Pengaturan.notifikasiTerlambat) {
                ResultSet r4 = con.createStatement().executeQuery(
                    "SELECT COUNT(*) FROM tb_order " +
                    "WHERE status != 'Selesai' AND estimasi_selesai < CURDATE()");
                int cntTerlambat = 0;
                if (r4.next()) cntTerlambat = r4.getInt(1);
                lblOrderTerlambat.setText(String.valueOf(cntTerlambat));
                lblSubOrderTerlambat.setText(cntTerlambat > 0
                    ? "perlu perhatian segera" : "tidak ada yang terlambat");
            } else {
                lblOrderTerlambat.setText("-");
                lblSubOrderTerlambat.setText("notifikasi nonaktif");
            }

        } catch (Exception e) { e.printStackTrace(); }

        // Muat 10 order terbaru
        muatTabel(0);
    }

    private void muatTabel(int limit) {
        model.setRowCount(0);
        String sql =
            "SELECT o.kode_order, p.nama, l.nama_layanan, o.berat_kg, o.status " +
            "FROM tb_order o " +
            "JOIN tb_pelanggan p ON o.id_pelanggan = p.id_pelanggan " +
            "JOIN tb_layanan l   ON o.id_layanan   = l.id_layanan " +
            "ORDER BY o.id_order DESC" +
            (limit > 0 ? " LIMIT " + limit : "");
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getDouble(4) + " kg", rs.getString(5), ""
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ── Lihat Semua Order ──────────────────────────────────────────────────
    private void lihatSemuaOrder() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Semua Order", true);
        dlg.setSize(900, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // Header dialog
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.LIGHT_BLUE);
        hdr.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel lbl = new JLabel("Semua Data Order");
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setForeground(Theme.NAVY);
        hdr.add(lbl, BorderLayout.WEST);
        dlg.add(hdr, BorderLayout.NORTH);

        // Tabel semua order
        String[] kolom = {"No Order", "Pelanggan", "Layanan", "Berat", "Status", "Tgl Masuk"};
        DefaultTableModel mdlSemua = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblSemua = new JTable(mdlSemua);
        Theme.styleTable(tblSemua);
        tblSemua.setRowHeight(30);
        tblSemua.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblSemua.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblSemua.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblSemua.getColumnModel().getColumn(3).setPreferredWidth(60);
        tblSemua.getColumnModel().getColumn(4).setPreferredWidth(120);
        tblSemua.getColumnModel().getColumn(5).setPreferredWidth(100);
        tblSemua.getColumnModel().getColumn(4).setCellRenderer((table, val, sel, foc, row, col) -> {
            JLabel lb = Theme.badge(val == null ? "" : val.toString());
            if (sel) { lb.setBackground(Theme.ROW_SELECT); lb.setForeground(Theme.TEXT_PRI); }
            return lb;
        });

        // Muat semua data
        String sql =
            "SELECT o.kode_order, p.nama, l.nama_layanan, o.berat_kg, o.status, " +
            "DATE_FORMAT(o.tgl_masuk,'%d/%m/%Y') " +
            "FROM tb_order o " +
            "JOIN tb_pelanggan p ON o.id_pelanggan = p.id_pelanggan " +
            "JOIN tb_layanan l   ON o.id_layanan   = l.id_layanan " +
            "ORDER BY o.id_order DESC";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                mdlSemua.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getDouble(4) + " kg", rs.getString(5), rs.getString(6)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }

        dlg.add(Theme.scroll(tblSemua), BorderLayout.CENTER);

        // Footer dialog
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel lTotal = new JLabel("Total: " + mdlSemua.getRowCount() + " order");
        lTotal.setFont(Theme.F_SMALL);
        lTotal.setForeground(Theme.TEXT_SEC);
        JButton btnTutup = Theme.btnSekunder("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        footer.add(lTotal);
        footer.add(btnTutup);
        dlg.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // ── Detail Order ───────────────────────────────────────────────────────
    private void tampilDetailOrder(int row) {
        if (row < 0 || row >= model.getRowCount()) return;
        String kode    = model.getValueAt(row, 0).toString();
        String plg     = model.getValueAt(row, 1).toString();
        String lay     = model.getValueAt(row, 2).toString();
        String berat   = model.getValueAt(row, 3).toString();
        String status  = model.getValueAt(row, 4).toString();

        // Ambil data lengkap dari DB
        String[] extra = {"—", "—", "—", "—"};
        try (Connection con = KoneksiDB.get()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT o.total_harga, o.catatan, " +
                "DATE_FORMAT(o.tgl_masuk,'%d/%m/%Y HH:mm'), " +
                "DATE_FORMAT(o.estimasi_selesai,'%d/%m/%Y') " +
                "FROM tb_order o WHERE o.kode_order='" + kode + "'");
            if (rs.next()) {
                extra[0] = "Rp " + String.format("%,.0f", rs.getDouble(1));
                extra[1] = rs.getString(2) == null || rs.getString(2).isEmpty() ? "—" : rs.getString(2);
                extra[2] = rs.getString(3);
                extra[3] = rs.getString(4);
            }
        } catch (Exception e) { e.printStackTrace(); }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Detail Order — " + kode, true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.LIGHT_BLUE);
        hdr.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel lHdr = new JLabel("Detail Order");
        lHdr.setFont(new Font("Arial", Font.BOLD, 14));
        lHdr.setForeground(Theme.NAVY);
        hdr.add(lHdr, BorderLayout.WEST);
        dlg.add(hdr, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(9, 2, 8, 8));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        String[][] rows = {
            {"No Order",   kode},
            {"Pelanggan",  plg},
            {"Layanan",    lay},
            {"Berat",      berat},
            {"Total",      extra[0]},
            {"Status",     status},
            {"Tgl Masuk",  extra[2]},
            {"Est. Selesai", extra[3]},
            {"Catatan",    extra[1]},
        };
        for (String[] r : rows) {
            JLabel lKey = new JLabel(r[0]);
            lKey.setFont(new Font("Arial", Font.BOLD, 12));
            lKey.setForeground(Theme.TEXT_SEC);
            JLabel lVal = new JLabel(r[1]);
            lVal.setFont(Theme.F_BODY);
            lVal.setForeground(Theme.TEXT_PRI);
            body.add(lKey); body.add(lVal);
        }
        dlg.add(body, BorderLayout.CENTER);

        JPanel ftr = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ftr.setBackground(Color.WHITE);
        ftr.setBorder(new EmptyBorder(6, 16, 10, 16));
        JButton btnTutup = Theme.btnSekunder("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        ftr.add(btnTutup);
        dlg.add(ftr, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // ── Helper format angka singkat ────────────────────────────────────────
    private String formatSingkat(double val) {
        if (val >= 1_000_000) return String.format("%.1fM", val / 1_000_000);
        if (val >= 1_000)     return String.format("%.0fK", val / 1_000);
        return String.format("%.0f", val);
    }
}
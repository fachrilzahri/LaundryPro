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
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

public class PanelLaporan extends JPanel {

    private final AppFrame app;
    private DefaultTableModel model;
    private JTable tbl;
    private JTextField fDari, fSampai;
    private JLabel lblTotalOrder;
    private JLabel lblPendapatan;
    private JLabel lblPendapatanFooter;
    private JLabel lblRataHari;

    public PanelLaporan(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        // Header
        JPanel hdr = Theme.pageHeader("Laporan Pendapatan", "Laporan / Periode");
        add(hdr, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.PAGE_BG);
        content.setBorder(new EmptyBorder(14, 16, 14, 16));

        // ── Stat cards ──
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setBackground(Theme.PAGE_BG);
        lblTotalOrder = new JLabel("0");
        lblPendapatan = new JLabel("Rp 0");
        lblPendapatanFooter = new JLabel("Rp 0");
        lblRataHari = new JLabel("Rp 0");
        cards.add(buatCard("Total Order",         lblTotalOrder,  Theme.NAVY));
        cards.add(buatCard("Total Pendapatan",    lblPendapatan,  Theme.GREEN));
        cards.add(buatCard("Rata-rata / Hari",    lblRataHari,    Theme.BLUE));

        // ── Filter bar ──
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filter.setBackground(Theme.WHITE);
        filter.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));

        fDari   = Theme.inputField(); fDari.setPreferredSize(new Dimension(110,34));
        fSampai = Theme.inputField(); fSampai.setPreferredSize(new Dimension(110,34));
        // Default: bulan ini
        fDari.setText(new SimpleDateFormat("01/MM/yyyy").format(new Date()));
        fSampai.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));

        JButton btnTampil = new JButton("Tampilkan");
        btnTampil.setFont(new Font("Arial", Font.PLAIN, 12));
        btnTampil.setForeground(Color.WHITE);
        btnTampil.setBackground(Theme.NAVY);
        btnTampil.setFocusPainted(false);
        btnTampil.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x1F3A5F), 1),
            new EmptyBorder(9, 12, 9, 12)
        ));
        
        JButton btnExport = new JButton("Export CSV");
        btnExport.setFont(new Font("Arial", Font.PLAIN, 12));
        btnExport.setForeground(Theme.NAVY);
        btnExport.setBackground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(9, 12, 9, 12)
        ));
        
        btnTampil.addActionListener(e  -> muatData());
        btnExport.addActionListener(e  -> exportCSV());

        filter.add(new JLabel("Dari :")); filter.add(fDari);
        filter.add(new JLabel("Sampai :")); filter.add(fSampai);
        filter.add(btnTampil);
        
        filter.add(btnExport);

        // ── Tabel ──
        String[] col = {"No","Tgl Bayar","No Order","Pelanggan","Layanan","Berat","Metode","Total"};
        model = new DefaultTableModel(col, 0) { public boolean isCellEditable(int r,int c){return false;} };
        tbl   = new JTable(model);
        Theme.styleTable(tbl);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(35);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(80);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(150);
        tbl.getColumnModel().getColumn(4).setPreferredWidth(120);
        tbl.getColumnModel().getColumn(5).setPreferredWidth(60);
        tbl.getColumnModel().getColumn(6).setPreferredWidth(70);
        tbl.getColumnModel().getColumn(7).setPreferredWidth(100);

        // ── Total bawah ──
        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setBackground(Theme.LIGHT_BLUE);
        totalBar.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lTotLbl = new JLabel("TOTAL PENDAPATAN PERIODE");
        lTotLbl.setFont(new Font("Arial",Font.BOLD,12)); lTotLbl.setForeground(Theme.NAVY);
        totalBar.add(lTotLbl, BorderLayout.WEST);
        lblPendapatanFooter.setFont(new Font("Arial", Font.BOLD, 14));
        lblPendapatanFooter.setForeground(Theme.GREEN);

        totalBar.add(lblPendapatanFooter, BorderLayout.EAST);

        JPanel tblArea = new JPanel(new BorderLayout(0, 0));
        tblArea.setBackground(Theme.PAGE_BG);
        tblArea.add(filter, BorderLayout.NORTH);
        tblArea.add(Theme.scroll(tbl), BorderLayout.CENTER);
        tblArea.add(totalBar, BorderLayout.SOUTH);

        content.add(cards, BorderLayout.NORTH);
        content.add(tblArea, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buatCard(String label, JLabel lblNilai, Color warna) {
        JPanel card = new JPanel(new BorderLayout(0,4));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER,1),
            new EmptyBorder(12,14,12,14)
        ));
        JLabel l = new JLabel(label); l.setFont(Theme.F_SMALL); l.setForeground(Theme.TEXT_SEC);
        lblNilai.setFont(new Font("Arial",Font.BOLD,20)); lblNilai.setForeground(warna);
        card.add(l,BorderLayout.NORTH); card.add(lblNilai,BorderLayout.CENTER);
        return card;
    }
    
    public void refresh() { muatData(); }

    private void muatData() {
        String dari   = fDari.getText().trim();
        String sampai = fSampai.getText().trim();
        if (dari.isEmpty() || sampai.isEmpty()) {
            JOptionPane.showMessageDialog(app,"Filter tanggal wajib diisi!"); return;
        }
        model.setRowCount(0);
        double total = 0; int cnt = 0;
        String sql =
            "SELECT b.tgl_bayar,o.kode_order,p.nama,l.nama_layanan,o.berat_kg,b.metode," +
            "COALESCE(o.total_akhir,o.total_harga) AS total_bayar " +
            "FROM tb_pembayaran b " +
            "JOIN tb_order o ON b.id_order=o.id_order " +
            "JOIN tb_pelanggan p ON o.id_pelanggan=p.id_pelanggan " +
            "JOIN tb_layanan l ON o.id_layanan=l.id_layanan " +
            "WHERE DATE(b.tgl_bayar) BETWEEN STR_TO_DATE(?,'%d/%m/%Y') AND STR_TO_DATE(?,'%d/%m/%Y') " +
            "ORDER BY b.tgl_bayar DESC";
        try (Connection con = KoneksiDB.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,dari); ps.setString(2,sampai);
            ResultSet rs = ps.executeQuery();
            int no = 1;
            while (rs.next()) {
                double t = rs.getDouble("total_bayar"); total += t; cnt++;
                model.addRow(new Object[]{
                    no++,
                    new SimpleDateFormat("dd/MM/yyyy HH:mm").format(rs.getTimestamp("tgl_bayar")),
                    rs.getString("kode_order"), rs.getString("nama"),
                    rs.getString("nama_layanan"), rs.getDouble("berat_kg")+" kg",
                    rs.getString("metode").toUpperCase(),
                    "Rp "+String.format("%,.0f",t)
                });
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(app,"Gagal: "+e.getMessage()); return; }

        lblTotalOrder.setText(String.valueOf(cnt));
        String totalPendapatan = "Rp " + String.format("%,.0f", total);

        lblPendapatan.setText(totalPendapatan);
        lblPendapatanFooter.setText(totalPendapatan);
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            long diff = Math.max(1,(sdf.parse(sampai).getTime()-sdf.parse(dari).getTime())/(86400000L)+1);
            lblRataHari.setText("Rp "+String.format("%,.0f",total/diff));
        } catch (Exception ignored) {}
    }

    private void exportCSV() {

    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(app, "Tidak ada data!");
        return;
    }

    JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new java.io.File(
            "laporan_" +
            new SimpleDateFormat("yyyyMMdd").format(new Date()) +
            ".csv"));

    if (fc.showSaveDialog(app) != JFileChooser.APPROVE_OPTION)
        return;

    try (java.io.OutputStreamWriter os =
             new java.io.OutputStreamWriter(
                     new java.io.FileOutputStream(fc.getSelectedFile()),
                     "UTF-8");
         PrintWriter pw = new PrintWriter(os)) {

        // UTF-8 BOM
        pw.write('\uFEFF');

        // Header
        for (int c = 0; c < model.getColumnCount(); c++) {
            if (c > 0) pw.print(";");
            pw.print(csv(model.getColumnName(c)));
        }
        pw.println();

        // Isi data
        for (int r = 0; r < model.getRowCount(); r++) {

    for (int c = 0; c < model.getColumnCount(); c++) {

        if (c > 0) pw.print(";");

        Object value = model.getValueAt(r, c);
        String text = value == null ? "" : value.toString();

        // Kolom ke-1 = Tgl Bayar
        if (c == 1) {
            text = "'" + text;
        }

        pw.print(csv(text));
    }

    pw.println();
}

        JOptionPane.showMessageDialog(app,
                "Berhasil diekspor ke:\n" +
                fc.getSelectedFile().getAbsolutePath());

    } catch (Exception e) {
        JOptionPane.showMessageDialog(app,
                "Gagal ekspor: " + e.getMessage());
    }
}

private String csv(Object value) {
    if (value == null)
        return "\"\"";

    String text = value.toString().replace("\"", "\"\"");
    return "\"" + text + "\"";
}
}

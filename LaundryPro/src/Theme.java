import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * Theme — Semua warna, font, dan helper UI terpusat di sini.
 * Ikuti wireframe Figma LaundryPro.
 */
public class Theme {

    // ── Warna ────────────────────────────────────────────────────────────────
    public static final Color YELLOW     = Color.decode("#F7D87F");
    public static final Color NAVY       = new Color(0x1F3A5F);
    public static final Color BLUE       = new Color(0x2E75B6);
    public static final Color LIGHT_BLUE = new Color(0xEBF3FB);
    public static final Color PAGE_BG    = new Color(0xF5F7FA);
    public static final Color WHITE      = Color.WHITE;
    public static final Color BORDER     = new Color(0xDDDDDD);
    public static final Color TEXT_PRI   = new Color(0x1A1A2E);
    public static final Color TEXT_SEC   = new Color(0x666666);
    public static final Color TEXT_HINT  = new Color(0xAAAAAA);
    public static final Color GREEN      = new Color(0x1D6B3E);
    public static final Color GREEN_BG   = new Color(0xEAF3DE);
    public static final Color ORANGE     = new Color(0xC55A11);
    public static final Color ORANGE_BG  = new Color(0xFCE4D6);
    public static final Color RED        = new Color(0xA32D2D);
    public static final Color RED_BG     = new Color(0xFCEBEB);
    public static final Color TEAL       = new Color(0x005A5B);
    public static final Color ROW_EVEN   = new Color(0xF7FAFD);
    public static final Color ROW_SELECT = new Color(0xC0D8F0);

    // ── Font ─────────────────────────────────────────────────────────────────
    public static final Font F_TITLE  = new Font("Arial", Font.BOLD,  15);
    public static final Font F_HEAD   = new Font("Arial", Font.BOLD,  13);
    public static final Font F_BODY   = new Font("Arial", Font.PLAIN, 12);
    public static final Font F_SMALL  = new Font("Arial", Font.PLAIN, 11);
    public static final Font F_LABEL  = new Font("Arial", Font.PLAIN, 11);
    public static final Font F_NODY   = new Font("Segoe UI Emoji", Font.PLAIN, 12);

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Tombol primer (navy) */
    public static JButton btnPrimer(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(NAVY); b.setForeground(WHITE);
        b.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        return b;
    }

    /** Tombol sekunder (outline) */
    public static JButton btnSekunder(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(WHITE); b.setForeground(NAVY);
        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xBBCCDD), 1),
            new EmptyBorder(10, 14, 7, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Tombol bahaya (merah outline) */
    public static JButton btnBahaya(String teks) {
        JButton b = new JButton(teks);
        b.setBackground(WHITE); b.setForeground(RED);
        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xDDA0A0), 1),
            new EmptyBorder(10, 14, 7, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Input field standar */
    public static JTextField inputField() {
        JTextField f = new JTextField();
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        f.setPreferredSize(new Dimension(0, 34));
        return f;
    }

    /** Password field standar */
    public static JPasswordField passField() {
        JPasswordField f = new JPasswordField();
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        f.setPreferredSize(new Dimension(0, 34));
        return f;
    }

    /** Label form (kiri, abu) */
    public static JLabel formLabel(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(F_LABEL); l.setForeground(TEXT_SEC);
        return l;
    }

    /** Page header (judul + breadcrumb) */
    public static JPanel pageHeader(String judul, String breadcrumb) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(LIGHT_BLUE);
        p.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(F_TITLE); lJudul.setForeground(NAVY);
        JLabel lBread = new JLabel(breadcrumb);
        lBread.setFont(F_SMALL); lBread.setForeground(new Color(0x2E75B6));
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(LIGHT_BLUE);
        left.add(lJudul); left.add(lBread);
        p.add(left, BorderLayout.WEST);
        return p;
    }
    
    public static JPanel pageHeader(String judul, String breadcrumb, String tanggal) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBackground(LIGHT_BLUE);
    p.setBorder(new EmptyBorder(10, 16, 10, 16));

    JPanel left = new JPanel();
    left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
    left.setBackground(LIGHT_BLUE);

    JLabel lJudul = new JLabel(judul);
    lJudul.setFont(F_TITLE);
    lJudul.setForeground(NAVY);

    JLabel lTanggal = new JLabel(tanggal);
    lTanggal.setFont(F_SMALL);
    lTanggal.setForeground(new Color(0x4A90D9));

    left.add(lJudul);
    left.add(Box.createVerticalStrut(2));
    left.add(lTanggal);

    JLabel lBread = new JLabel(breadcrumb);
    lBread.setFont(F_SMALL);
    lBread.setForeground(new Color(0x7FA8CC));

    p.add(left, BorderLayout.WEST);
    p.add(lBread, BorderLayout.EAST);

    return p;
}

    /** Panel konten dengan padding standar */
    public static JPanel contentPanel() {
        JPanel p = new JPanel();
        p.setBackground(PAGE_BG);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        return p;
    }

    /** Stat card (dashboard) */
    public static JPanel statCard(String label, String nilai, Color warnaAngka) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lLabel = new JLabel(label);
        lLabel.setFont(F_SMALL); lLabel.setForeground(TEXT_SEC);
        JLabel lNilai = new JLabel(nilai, SwingConstants.LEFT);
        lNilai.setFont(new Font("Arial", Font.BOLD, 22));
        lNilai.setForeground(warnaAngka);
        card.add(lLabel, BorderLayout.NORTH);
        card.add(lNilai, BorderLayout.CENTER);
        return card;
    }

    /** JTable dengan zebra stripe dan header navy */
    public static void styleTable(JTable t) {
        t.setFont(F_BODY);
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(ROW_SELECT);
        t.setSelectionForeground(TEXT_PRI);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Arial", Font.BOLD, 12));
        h.setBackground(NAVY); h.setForeground(WHITE);
        h.setPreferredSize(new Dimension(0, 32));
        h.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (sel) { setBackground(ROW_SELECT); setForeground(TEXT_PRI); }
                else { setBackground(row % 2 == 0 ? WHITE : ROW_EVEN); setForeground(TEXT_PRI); }
                return this;
            }
        });
    }

    /** Sembunyikan kolom (biasanya kolom ID) */
    public static void hideCol(JTable t, int col) {
        t.getColumnModel().getColumn(col).setMaxWidth(0);
        t.getColumnModel().getColumn(col).setMinWidth(0);
        t.getColumnModel().getColumn(col).setPreferredWidth(0);
    }

    /** JComboBox standar */
    public static <T> JComboBox<T> comboBox() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(F_BODY);
        c.setBackground(WHITE);
        c.setPreferredSize(new Dimension(0, 34));
        return c;
    }

    /** Wrapper JScrollPane tanpa border tebal */
    public static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(WHITE);
        return sp;
    }

    /** Badge status berwarna */
    public static JLabel badge(String status) {

    String teks = status;

    JLabel l = new JLabel(teks, SwingConstants.CENTER);
    l.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
    l.setOpaque(true);
    l.setBorder(new EmptyBorder(2, 8, 2, 8));
    l.setPreferredSize(new Dimension(70, 24));

    switch (status.toLowerCase()) {

        case "diterima" -> {
            l.setBackground(new Color(0xF1EFE8));
            l.setForeground(new Color(0x5F5E5A));
        }

        case "dicuci" -> {
            l.setBackground(new Color(0xE6F1FB));
            l.setForeground(new Color(0x185FA5));
        }

        case "disetrika" -> {
            l.setBackground(new Color(0xFAEEDA));
            l.setForeground(new Color(0x854F0B));
        }

        case "siap diambil" -> {
            l.setBackground(GREEN_BG);
            l.setForeground(GREEN);
        }

        case "selesai" -> {
            l.setBackground(new Color(0xD6EAE8));
            l.setForeground(TEAL);
        }

        case "aktif" -> {
            l.setText("Aktif");
            l.setBackground(GREEN_BG);
            l.setForeground(GREEN);
        }

        case "nonaktif" -> {
            l.setText("Nonaktif");
            l.setBackground(RED_BG);
            l.setForeground(RED);
        }

        default -> {
            l.setBackground(new Color(0xEEEEEE));
            l.setForeground(TEXT_SEC);
        }
    }

    return l;
}

    /** Separator tipis */
    public static JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        return s;
    }
    
    public static String capitalize(String s) {
    if (s == null || s.isEmpty()) return s;
    String[] kata = s.trim().split("\\s+");
    StringBuilder sb = new StringBuilder();
    for (String k : kata) {
        if (k.isEmpty()) continue;
        sb.append(Character.toUpperCase(k.charAt(0)))
          .append(k.substring(1).toLowerCase())
          .append(" ");
    }
    return sb.toString().trim();
}
}

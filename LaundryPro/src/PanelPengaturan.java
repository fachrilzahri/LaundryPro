import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class PanelPengaturan extends JPanel {

    private JButton menuAktif = null;
    private final AppFrame app;
    private CardLayout cardSub;
    private JPanel     panelSub;
    private DefaultTableModel modelUser;
    private JTable tblUser;

    // Profil field
    private JTextField fNamaUsaha, fTelepon, fAlamat, fJamBuka, fJamTutup;
    // Toggle
    private JToggleButton togCetak, togKonfirmasi, togNotif, togKompensasi;
    // Kompensasi keterlambatan
    private JTextField fDiskonPerHari, fDiskonMaksimal;

    public PanelPengaturan(AppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE_BG);
        build();
    }

    private void build() {
        JPanel hdr = Theme.pageHeader("Pengaturan Aplikasi", "Pengaturan");
        add(hdr, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(180);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setLeftComponent(buatSidebar());

        cardSub  = new CardLayout();
        panelSub = new JPanel(cardSub);
        panelSub.add(buatPanelProfil(),   "profil");
        panelSub.add(buatPanelUser(),     "user");
        panelSub.add(buatPanelUmum(),     "umum");
        panelSub.add(buatPanelTentang(),  "tentang");
        split.setRightComponent(new JScrollPane(panelSub));
        add(split, BorderLayout.CENTER);

        // Muat data awal begitu panel pertama kali dibuat
        muatProfil();
        muatUmum();
    }

    private JPanel buatSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(new Color(0xF0F4F8));
        sb.setBorder(new EmptyBorder(10, 0, 10, 0));

        String[][] items = {
            {"profil",  "🏪  Profil Usaha"},
            {"user",    "👥  Manajemen User"},
            {"umum",    "⚙  Pengaturan Umum"},
            {"tentang", "ℹ️  Tentang Aplikasi"},
        };
        for (String[] item : items) {

    JButton btn = new JButton(item[1]);

    btn.setFont(Theme.F_NODY);
    btn.setForeground(Theme.TEXT_PRI);
    btn.setBackground(new Color(0xF0F4F8));
    btn.setBorder(new EmptyBorder(10,18,7,18));
    btn.setBorderPainted(false);
    btn.setFocusPainted(false);
    btn.setContentAreaFilled(true);

    btn.setHorizontalAlignment(SwingConstants.LEFT);

    btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    final String key = item[0];

    btn.addActionListener(e -> {

        if(menuAktif != null){
            menuAktif.setFont(Theme.F_NODY);
            menuAktif.setBackground(new Color(0xF0F4F8));
            menuAktif.setBorder(new EmptyBorder(10,18,7,18));
        }

        btn.setFont(Theme.F_NODY.deriveFont(Font.BOLD));
        btn.setBackground(new Color(0xE8ECEF));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,4,0,0,new Color(0x0078D4)),
                new EmptyBorder(10,18,7,18)
        ));

        menuAktif = btn;

        cardSub.show(panelSub,key);

        if (key.equals("user"))   muatUser();
        if (key.equals("profil")) muatProfil();
        if (key.equals("umum"))   muatUmum();

    });

    sb.add(btn);
    sb.add(Box.createVerticalStrut(3));
}
        SwingUtilities.invokeLater(() -> {
    ((JButton) sb.getComponent(0)).doClick();
});
        return sb;
    }

    // ── Profil Usaha ─────────────────────────────────────────────────────
    private JPanel buatPanelProfil() {
        JPanel p = panelKonten();
        Dimension d = new Dimension(Integer.MAX_VALUE, 34);

        JLabel judul = new JLabel("Profil Usaha");
        judul.setFont(Theme.F_HEAD); judul.setForeground(Theme.NAVY);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        fNamaUsaha = Theme.inputField(); fNamaUsaha.setMaximumSize(d); fNamaUsaha.setText("Laundry Bersih Jaya"); fNamaUsaha.setAlignmentX(LEFT_ALIGNMENT);
        fTelepon   = Theme.inputField(); fTelepon.setMaximumSize(d);   fTelepon.setText("022-1234567");          fTelepon.setAlignmentX(LEFT_ALIGNMENT);
        fAlamat    = Theme.inputField(); fAlamat.setMaximumSize(d);    fAlamat.setText("Jl. Merdeka No. 10");    fAlamat.setAlignmentX(LEFT_ALIGNMENT);
        fJamBuka   = Theme.inputField(); fJamBuka.setMaximumSize(d);   fJamBuka.setText("07:00");                fJamBuka.setAlignmentX(LEFT_ALIGNMENT);
        fJamTutup  = Theme.inputField(); fJamTutup.setMaximumSize(d);  fJamTutup.setText("21:00");               fJamTutup.setAlignmentX(LEFT_ALIGNMENT);

        JPanel rowJam = new JPanel(new GridLayout(1,2,10,0));
        rowJam.setBackground(Theme.WHITE); rowJam.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        rowJam.setAlignmentX(LEFT_ALIGNMENT);
        rowJam.add(pairField("Jam Buka", fJamBuka));
        rowJam.add(pairField("Jam Tutup", fJamTutup));

        JButton btnSimpan = Theme.btnPrimer("💾  Simpan Profil");
        btnSimpan.setMaximumSize(new Dimension(220, 36)); btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanProfil());

        p.add(judul); p.add(Box.createVerticalStrut(18));
        tambahField(p, "Nama Usaha *", fNamaUsaha);
        tambahField(p, "No. Telepon",  fTelepon);
        tambahField(p, "Alamat Lengkap", fAlamat);
        p.add(rowJam); p.add(Box.createVerticalStrut(20));
        p.add(btnSimpan); p.add(Box.createVerticalGlue());
        return p;
    }

    /** Ambil profil usaha dari tb_pengaturan (baris id=1) */
    private void muatProfil() {
        if (fNamaUsaha == null) return; // panel belum selesai dibangun
        String sql = "SELECT nama_usaha, telepon, alamat, jam_buka, jam_tutup FROM tb_pengaturan WHERE id=1";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            if (rs.next()) {
                fNamaUsaha.setText(rs.getString(1));
                fTelepon.setText(nullKosong(rs.getString(2)));
                fAlamat.setText(nullKosong(rs.getString(3)));
                fJamBuka.setText(nullKosong(rs.getString(4)));
                fJamTutup.setText(nullKosong(rs.getString(5)));
            }
            // Jika baris id=1 belum ada, biarkan nilai default di form
            // (akan otomatis dibuat saat pertama kali klik Simpan)
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Simpan profil usaha ke tb_pengaturan (insert jika belum ada baris id=1) */
    private void simpanProfil() {
        String nm  = fNamaUsaha.getText().trim();
        String tlp = fTelepon.getText().trim();
        String al  = fAlamat.getText().trim();
        String jb  = fJamBuka.getText().trim();
        String jt  = fJamTutup.getText().trim();

        if (nm.isEmpty()) {
            JOptionPane.showMessageDialog(app, "Nama Usaha wajib diisi!");
            return;
        }

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement psUpdate = con.prepareStatement(
                "UPDATE tb_pengaturan SET nama_usaha=?, telepon=?, alamat=?, jam_buka=?, jam_tutup=? WHERE id=1");
            psUpdate.setString(1, nm);
            psUpdate.setString(2, tlp);
            psUpdate.setString(3, al);
            psUpdate.setString(4, jb);
            psUpdate.setString(5, jt);
            int baris = psUpdate.executeUpdate();

            if (baris == 0) {
                PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO tb_pengaturan(id, nama_usaha, telepon, alamat, jam_buka, jam_tutup) " +
                    "VALUES(1, ?, ?, ?, ?, ?)");
                psInsert.setString(1, nm);
                psInsert.setString(2, tlp);
                psInsert.setString(3, al);
                psInsert.setString(4, jb);
                psInsert.setString(5, jt);
                psInsert.executeUpdate();
            }
            JOptionPane.showMessageDialog(app, "Profil usaha berhasil disimpan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal menyimpan profil: " + ex.getMessage());
        }
    }

    // ── Manajemen User ───────────────────────────────────────────────────
    private JPanel buatPanelUser() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(Theme.WHITE); p.setBorder(new EmptyBorder(20,24,20,24));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.WHITE);
        JLabel judul = new JLabel("Manajemen Akun Pengguna");
        judul.setFont(Theme.F_HEAD); judul.setForeground(Theme.NAVY);
        JButton btnAdd = Theme.btnPrimer("+ Tambah User");
        btnAdd.addActionListener(e -> dialogTambahUser());
        top.add(judul,BorderLayout.WEST); top.add(btnAdd,BorderLayout.EAST);
        p.add(top,BorderLayout.NORTH);

        String[] col = {"ID","Nama","Username","Role","Status"};
        modelUser = new DefaultTableModel(col,0) { public boolean isCellEditable(int r,int c){return false;} };
        tblUser   = new JTable(modelUser);
        Theme.styleTable(tblUser);
        Theme.hideCol(tblUser, 0);
        tblUser.getColumnModel().getColumn(3).setCellRenderer((t,v,s,f,r,c) -> {
            JLabel lb = Theme.badge(v==null?"":v.toString()); if(s){lb.setBackground(Theme.ROW_SELECT);lb.setForeground(Theme.TEXT_PRI);} return lb;
        });
        tblUser.getColumnModel().getColumn(4).setCellRenderer((t,v,s,f,r,c) -> {
            JLabel lb = Theme.badge(v==null?"":v.toString()); if(s){lb.setBackground(Theme.ROW_SELECT);lb.setForeground(Theme.TEXT_PRI);} return lb;
        });
        p.add(Theme.scroll(tblUser),BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT,8,4));
        aksi.setBackground(Theme.WHITE);
        JButton btnEdit  = Theme.btnSekunder("✏ Edit");
        JButton btnHapus = Theme.btnBahaya("🗑 Hapus");
        JButton btnReset = Theme.btnSekunder("🔑 Reset Password");
        btnEdit.addActionListener(e  -> editUser());
        btnHapus.addActionListener(e -> hapusUser());
        btnReset.addActionListener(e -> resetPw());
        aksi.add(btnEdit); aksi.add(btnHapus); aksi.add(btnReset);
        p.add(aksi,BorderLayout.SOUTH);
        return p;
    }

    private void muatUser() {
        if (modelUser == null) return;
        modelUser.setRowCount(0);
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT id_pengguna,nama,username,role,status FROM tb_pengguna ORDER BY id_pengguna")) {
            while (rs.next()) {

    String role = rs.getString(4);

    if (role.equalsIgnoreCase("admin"))
        role = "Admin";
    else if (role.equalsIgnoreCase("kasir"))
        role = "Kasir";

    modelUser.addRow(new Object[]{
        rs.getInt(1),
        rs.getString(2),
        rs.getString(3),
        role,
        rs.getString(5)
    });
}
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void dialogTambahUser() {
        JTextField fN = new JTextField(18); JTextField fU = new JTextField(18);
        JPasswordField fP = new JPasswordField(18); JComboBox<String> fR = new JComboBox<>(new String[]{"Kasir","Admin"});
        JPanel f = new JPanel(new GridLayout(4,2,8,8));
        f.add(new JLabel("Nama *:")); f.add(fN); f.add(new JLabel("Username *:")); f.add(fU);
        f.add(new JLabel("Password *:")); f.add(fP); f.add(new JLabel("Role:")); f.add(fR);
        if (JOptionPane.showConfirmDialog(app,f,"Tambah User",JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String nm=fN.getText().trim(),us=fU.getText().trim(),pw=new String(fP.getPassword()).trim(),rl=(String)fR.getSelectedItem();
        rl = rl.toLowerCase();
        if (nm.isEmpty()||us.isEmpty()||pw.isEmpty()) { JOptionPane.showMessageDialog(app,"Semua field wajib diisi!"); return; }
        try (Connection con = KoneksiDB.get()) {
            PreparedStatement ps = con.prepareStatement("INSERT INTO tb_pengguna(nama,username,password,role,status) VALUES(?,?,MD5(?),?,'aktif')");
            ps.setString(1,nm); ps.setString(2,us); ps.setString(3,pw); ps.setString(4,rl);
            ps.executeUpdate(); muatUser(); JOptionPane.showMessageDialog(app,"User berhasil ditambahkan!");
        } catch (SQLIntegrityConstraintViolationException ex) { JOptionPane.showMessageDialog(app,"Username sudah digunakan!"); }
        catch (Exception ex) { JOptionPane.showMessageDialog(app,"Gagal: "+ex.getMessage()); }
    }

    private void editUser() {
        int row=tblUser.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(app,"Pilih user terlebih dahulu!");return;}
        int id=(int)modelUser.getValueAt(row,0);
        JTextField fN=new JTextField((String)modelUser.getValueAt(row,1),18);
        JComboBox<String> fR=new JComboBox<>(new String[]{"Kasir","Admin"}); fR.setSelectedItem(modelUser.getValueAt(row,3));
        JComboBox<String> fS=new JComboBox<>(new String[]{"Aktif","Nonaktif"}); fS.setSelectedItem(modelUser.getValueAt(row,4));
        JPanel f=new JPanel(new GridLayout(3,2,8,8));
        f.add(new JLabel("Nama *:")); f.add(fN); f.add(new JLabel("Role:")); f.add(fR); f.add(new JLabel("Status:")); f.add(fS);
        if(JOptionPane.showConfirmDialog(app,f,"Edit User",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        try(Connection con=KoneksiDB.get()){
            PreparedStatement ps=con.prepareStatement("UPDATE tb_pengguna SET nama=?,role=?,status=? WHERE id_pengguna=?");
            ps.setString(1,fN.getText().trim()); ps.setString(2, ((String) fR.getSelectedItem()).toLowerCase());
            ps.setString(3,(String)fS.getSelectedItem()); ps.setInt(4,id);
            ps.executeUpdate(); muatUser(); JOptionPane.showMessageDialog(app,"User berhasil diperbarui!");
        } catch(Exception ex){JOptionPane.showMessageDialog(app,"Gagal: "+ex.getMessage());}
    }

    /** Hapus user — konfirmasi tunduk pada Pengaturan.konfirmasiHapus */
    private void hapusUser() {
        int row=tblUser.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(app,"Pilih user terlebih dahulu!");return;}
        int id=(int)modelUser.getValueAt(row,0);
        if(id==app.getIdPengguna()){JOptionPane.showMessageDialog(app,"Tidak bisa hapus akun yang sedang login!");return;}

        if (Pengaturan.konfirmasiHapus) {
            if(JOptionPane.showConfirmDialog(app,"Hapus user ini?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        }

        try(Connection con=KoneksiDB.get()){con.createStatement().executeUpdate("DELETE FROM tb_pengguna WHERE id_pengguna="+id); muatUser();}
        catch(Exception ex){JOptionPane.showMessageDialog(app,"Gagal: "+ex.getMessage());}
    }

    private void resetPw() {
        int row=tblUser.getSelectedRow();
        if(row<0){JOptionPane.showMessageDialog(app,"Pilih user terlebih dahulu!");return;}
        int id=(int)modelUser.getValueAt(row,0);
        JPasswordField fp=new JPasswordField(18);
        if(JOptionPane.showConfirmDialog(app,fp,"Password Baru:",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        String pw=new String(fp.getPassword()).trim();
        if(pw.isEmpty()){JOptionPane.showMessageDialog(app,"Password tidak boleh kosong!");return;}
        try(Connection con=KoneksiDB.get()){
            PreparedStatement ps=con.prepareStatement("UPDATE tb_pengguna SET password=MD5(?) WHERE id_pengguna=?");
            ps.setString(1,pw); ps.setInt(2,id); ps.executeUpdate();
            JOptionPane.showMessageDialog(app,"Password berhasil direset!");
        } catch(Exception ex){JOptionPane.showMessageDialog(app,"Gagal: "+ex.getMessage());}
    }

    // ── Pengaturan Umum ──────────────────────────────────────────────────
    private JPanel buatPanelUmum() {
        JPanel p = panelKonten();
        JLabel judul = new JLabel("Pengaturan Umum");
        judul.setFont(Theme.F_HEAD); judul.setForeground(Theme.NAVY); judul.setAlignmentX(LEFT_ALIGNMENT);

        togCetak      = buatToggle("ON",  true);
        togKonfirmasi = buatToggle("ON",  true);
        togNotif      = buatToggle("ON",  true);
        togKompensasi = buatToggle("ON",  true);

        p.add(judul); p.add(Box.createVerticalStrut(16));
        p.add(togRow("Cetak nota otomatis setelah bayar",       "Nota langsung tercetak setelah transaksi selesai.", togCetak));
        p.add(Box.createVerticalStrut(8));
        p.add(togRow("Konfirmasi sebelum hapus data",           "Tampilkan dialog konfirmasi sebelum menghapus.",    togKonfirmasi));
        p.add(Box.createVerticalStrut(8));
        p.add(togRow("Notifikasi order terlambat",              "Beri tanda pada order yang melewati estimasi.",     togNotif));
        p.add(Box.createVerticalStrut(8));

        p.add(togRow("Aktifkan kompensasi keterlambatan",
            "Pelanggan otomatis dapat potongan harga jika cucian selesai melewati estimasi.", togKompensasi));
        p.add(Box.createVerticalStrut(10));

        Dimension dSmall = new Dimension(160, 34);
        fDiskonPerHari  = Theme.inputField(); fDiskonPerHari.setMaximumSize(dSmall);  fDiskonPerHari.setAlignmentX(LEFT_ALIGNMENT);
        fDiskonMaksimal = Theme.inputField(); fDiskonMaksimal.setMaximumSize(dSmall); fDiskonMaksimal.setAlignmentX(LEFT_ALIGNMENT);

        JPanel rowDiskon = new JPanel(new GridLayout(1,2,10,0));
        rowDiskon.setBackground(Theme.WHITE); rowDiskon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        rowDiskon.setAlignmentX(LEFT_ALIGNMENT);
        rowDiskon.add(pairField("Potongan per hari telat (%)", fDiskonPerHari));
        rowDiskon.add(pairField("Batas maksimal potongan (%)", fDiskonMaksimal));
        p.add(rowDiskon); p.add(Box.createVerticalStrut(6));

        JLabel hint = new JLabel("Contoh: telat 2 hari, potongan 5%/hari, maks 20% → pelanggan dapat potongan 10% dari total tagihan.");
        hint.setFont(Theme.F_SMALL); hint.setForeground(Theme.TEXT_SEC); hint.setAlignmentX(LEFT_ALIGNMENT);
        p.add(hint);

        p.add(Box.createVerticalStrut(24));

        JButton btnSimpan = Theme.btnPrimer("💾  Simpan Pengaturan");
        btnSimpan.setMaximumSize(new Dimension(220,36)); btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanUmum());
        p.add(btnSimpan); p.add(Box.createVerticalGlue());
        return p;
    }

    /** Ambil pengaturan umum (toggle + kompensasi keterlambatan) dari tb_pengaturan (baris id=1) */
    private void muatUmum() {
        if (togCetak == null) return; // panel belum selesai dibangun
        String sql = "SELECT cetak_otomatis, konfirmasi_hapus, notifikasi_terlambat, " +
                     "kompensasi_aktif, diskon_per_hari, diskon_maksimal FROM tb_pengaturan WHERE id=1";
        try (Connection con = KoneksiDB.get();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            if (rs.next()) {
                setToggle(togCetak,      rs.getBoolean(1));
                setToggle(togKonfirmasi, rs.getBoolean(2));
                setToggle(togNotif,      rs.getBoolean(3));
                setToggle(togKompensasi, rs.getBoolean(4));
                fDiskonPerHari.setText(formatPersen(rs.getDouble(5)));
                fDiskonMaksimal.setText(formatPersen(rs.getDouble(6)));
            } else {
                // Baris id=1 belum ada — pakai nilai default form
                fDiskonPerHari.setText("5");
                fDiskonMaksimal.setText("20");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Format angka persen tanpa desimal ".0" yang tidak perlu (mis. 5.0 → "5") */
    private String formatPersen(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v)) return String.valueOf((long) v);
        return String.valueOf(v);
    }

    /** Simpan pengaturan umum + kompensasi keterlambatan ke tb_pengaturan (insert jika belum ada baris id=1) */
    private void simpanUmum() {
        boolean cetak      = togCetak.isSelected();
        boolean konfirmasi = togKonfirmasi.isSelected();
        boolean notif      = togNotif.isSelected();
        boolean kompensasi = togKompensasi.isSelected();

        double diskonHari, diskonMax;
        try {
            diskonHari = Double.parseDouble(fDiskonPerHari.getText().trim().replace(",", "."));
            diskonMax  = Double.parseDouble(fDiskonMaksimal.getText().trim().replace(",", "."));
            if (diskonHari < 0 || diskonMax < 0 || diskonMax > 100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(app, "Isi persentase potongan dengan angka 0-100 yang valid!");
            return;
        }

        try (Connection con = KoneksiDB.get()) {
            PreparedStatement psUpdate = con.prepareStatement(
                "UPDATE tb_pengaturan SET cetak_otomatis=?, konfirmasi_hapus=?, notifikasi_terlambat=?, " +
                "kompensasi_aktif=?, diskon_per_hari=?, diskon_maksimal=? WHERE id=1");
            psUpdate.setBoolean(1, cetak);
            psUpdate.setBoolean(2, konfirmasi);
            psUpdate.setBoolean(3, notif);
            psUpdate.setBoolean(4, kompensasi);
            psUpdate.setDouble(5, diskonHari);
            psUpdate.setDouble(6, diskonMax);
            int baris = psUpdate.executeUpdate();

            if (baris == 0) {
                PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO tb_pengaturan(id, nama_usaha, cetak_otomatis, konfirmasi_hapus, notifikasi_terlambat, " +
                    "kompensasi_aktif, diskon_per_hari, diskon_maksimal) VALUES(1, 'Laundry Bersih Jaya', ?, ?, ?, ?, ?, ?)");
                psInsert.setBoolean(1, cetak);
                psInsert.setBoolean(2, konfirmasi);
                psInsert.setBoolean(3, notif);
                psInsert.setBoolean(4, kompensasi);
                psInsert.setDouble(5, diskonHari);
                psInsert.setDouble(6, diskonMax);
                psInsert.executeUpdate();
            }

            Pengaturan.muat(); // segarkan cache supaya langsung berlaku tanpa perlu logout
            JOptionPane.showMessageDialog(app, "Pengaturan berhasil disimpan!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(app, "Gagal menyimpan pengaturan: " + ex.getMessage());
        }
    }

    private JToggleButton buatToggle(String label, boolean on) {
        JToggleButton t = new JToggleButton(label, on);
        t.setFont(new Font("Arial",Font.BOLD,10));
        t.setPreferredSize(new Dimension(54,26));
        t.setBackground(on ? Theme.GREEN : new Color(0xAAAAAA));
        t.setForeground(Color.WHITE); t.setFocusPainted(false);
        t.addActionListener(e -> { t.setText(t.isSelected()?"ON":"OFF"); t.setBackground(t.isSelected()?Theme.GREEN:new Color(0xAAAAAA)); });
        return t;
    }

    /** Set tampilan toggle (ON/OFF) sesuai nilai boolean dari DB */
    private void setToggle(JToggleButton t, boolean on) {
        t.setSelected(on);
        t.setText(on ? "ON" : "OFF");
        t.setBackground(on ? Theme.GREEN : new Color(0xAAAAAA));
    }

    private JPanel togRow(String label, String desc, JToggleButton tog) {
        JPanel row = new JPanel(new BorderLayout(12,0));
        row.setBackground(Theme.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            new EmptyBorder(10,0,10,0)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JPanel txt = new JPanel(); txt.setLayout(new BoxLayout(txt,BoxLayout.Y_AXIS)); txt.setBackground(Theme.WHITE);
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Arial",Font.BOLD,12));
        JLabel dsc = new JLabel(desc);  dsc.setFont(Theme.F_SMALL); dsc.setForeground(Theme.TEXT_SEC);
        txt.add(lbl); txt.add(dsc);
        row.add(txt,BorderLayout.CENTER); row.add(tog,BorderLayout.EAST);
        return row;
    }

    // ══════════════════════════════════════════════════════════════════════
    // TENTANG APLIKASI — gaya AlfaERP: logo teks/emoji (tanpa PNG) + baris
    // informasi key-value, tetap konsisten dengan identitas LaundryPro
    // ══════════════════════════════════════════════════════════════════════
    private JPanel buatPanelTentang() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.WHITE);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Theme.WHITE);

        // Logo — teks + emoji keranjang laundry (sama seperti di navbar/login),
        // tanpa gambar/PNG supaya tidak bergantung file eksternal
        JLabel lLogo = new JLabel("🌀 LaundryPro", SwingConstants.CENTER);
        lLogo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        lLogo.setForeground(Theme.NAVY);
        lLogo.setAlignmentX(CENTER_ALIGNMENT);
        lLogo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE),
                new EmptyBorder(4, 4, 0, 4)));

        JLabel lVer = new JLabel("Versi 1.0.0", SwingConstants.CENTER);
        lVer.setFont(Theme.F_BODY); lVer.setForeground(Theme.TEXT_SEC);
        lVer.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(lLogo); inner.add(Box.createVerticalStrut(4)); inner.add(lVer);
        inner.add(Box.createVerticalStrut(16));
        inner.add(new JSeparator());
        inner.add(Box.createVerticalStrut(16));

        String[][] info = {
            {"Sistem Informasi Manajemen", "Usaha Laundry"},
            {"Mata Kuliah", "Pemrograman Visual"},
            {"Dosen", "Risna Sari, S.Kom., M.Kom."},
            {"Kelompok", "2 — 4 GAB 3 RPL"},
            {"Universitas", "Cokroaminoto Palopo"},
            {"Tahun", "2026"},
        };

        for (String[] row : info) {
            JPanel rowPanel = new JPanel(new GridLayout(1, 2, 10, 0));
            rowPanel.setBackground(Theme.WHITE);
            rowPanel.setMaximumSize(new Dimension(460, 28));
            rowPanel.setAlignmentX(CENTER_ALIGNMENT);
            JLabel lKey = new JLabel(row[0]);
            lKey.setFont(new Font("Arial", Font.BOLD, 12)); lKey.setForeground(Theme.TEXT_SEC);
            JLabel lVal = new JLabel(row[1]);
            lVal.setFont(Theme.F_BODY); lVal.setForeground(Theme.TEXT_PRI);
            rowPanel.add(lKey); rowPanel.add(lVal);
            inner.add(rowPanel);
            inner.add(Box.createVerticalStrut(6));
        }

        inner.add(Box.createVerticalStrut(16));
        JLabel lCopy = new JLabel("\u00A9 2026 — LaundryPro, All Rights Reserved", SwingConstants.CENTER);
        lCopy.setFont(Theme.F_SMALL); lCopy.setForeground(Theme.TEXT_HINT);
        lCopy.setAlignmentX(CENTER_ALIGNMENT);
        inner.add(lCopy);

        p.add(inner);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private JPanel panelKonten() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(Theme.WHITE); p.setBorder(new EmptyBorder(20,24,20,24));
        return p;
    }
    private void tambahField(JPanel p, String label, JTextField field) {
        JLabel l = Theme.formLabel(label); l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(field); p.add(Box.createVerticalStrut(12));
    }
    private JPanel pairField(String label, JTextField field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.setBackground(Theme.WHITE);
        JLabel l = Theme.formLabel(label); l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(field);
        return p;
    }

    private String nullKosong(String s) {
        return s == null ? "" : s;
    }

    // Dipanggil AppFrame setiap kali halaman "Pengaturan" dibuka dari navbar.
    // Reload profil & pengaturan umum supaya selalu sinkron dengan DB.
    public void refresh() {
        muatProfil();
        muatUmum();
    }
}
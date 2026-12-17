
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;

public class MainGUI extends JFrame {

    private static final int MIN_ROWS = 7;
    private static final String FILE_NHI_PHAN = "nganhang.dat";
    private static final String FILE_VAN_BAN = "nganhang.txt";

    private final Management ql;
    private final DecimalFormat dfTien;

    // Thành phần nhập liệu bên trái
    private JRadioButton rdoNHTM, rdoNHNN;
    private JTextField txtMaNH, txtTenNH, txtDiaChi, txtChiSo1, txtChiSo2;
    private JLabel lblChiSo1, lblChiSo2;

    // Bảng danh sách bên phải
    private JTextField txtSoTien;
    private JTable tblNganHang;
    private DefaultTableModel tableModel;

    // Các nút chức năng
    private JButton btnTinhLai, btnThem, btnXoa, btnLamMoi;
    private JButton btnGhiNhiPhan, btnDocNhiPhan, btnGhiVanBan, btnDocVanBan;

    public MainGUI() {
        ql = new Management();

        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        dfTien = new DecimalFormat("#,###.##", symbols);

        initComponents();
        ganSuKien();
        hienThiLenBang(false);
    }

    private void initComponents() {
        setTitle("Quản Lý Hệ Thống Ngân Hàng");
        setSize(1200, 640);
        setMinimumSize(new Dimension(980, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        setContentPane(root);

        // 1. TIÊU ĐỀ TRÊN CÙNG
        JLabel lblTitle = new JLabel("CHƯƠNG TRÌNH QUẢN LÝ NGÂN HÀNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 30));
        lblTitle.setForeground(Color.BLACK);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        root.add(lblTitle, BorderLayout.NORTH);

        // 2. KHU VỰC GIỮA GỒM 2 KHUNG SONG SONG
        JPanel pnlCenterWrap = new JPanel(new GridBagLayout());
        pnlCenterWrap.setBackground(Color.WHITE);
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.fill = GridBagConstraints.BOTH;
        mainGbc.gridy = 0;
        mainGbc.weighty = 1.0;

        // --- Khung trái: Thông tin ngân hàng ---
        JPanel pnlLeft = taoKhungVien(" Thông tin ngân hàng ");
        pnlLeft.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        rdoNHTM = taoRadio("Ngân hàng Thương mại", true);
        rdoNHNN = taoRadio("Ngân hàng Nhà nước", false);
        ButtonGroup bgLoai = new ButtonGroup();
        bgLoai.add(rdoNHTM);
        bgLoai.add(rdoNHNN);

        JPanel pnlRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlRadio.setBackground(Color.WHITE);
        pnlRadio.add(rdoNHTM);
        pnlRadio.add(Box.createHorizontalStrut(18));
        pnlRadio.add(rdoNHNN);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 4, 20, 4);
        pnlLeft.add(pnlRadio, gbc);
        gbc.gridwidth = 1;

        txtMaNH = taoTextField();
        txtTenNH = taoTextField();
        txtDiaChi = taoTextField();
        txtChiSo1 = taoTextField();
        txtChiSo2 = taoTextField();

        lblChiSo1 = taoLabel("Lãi suất huy động (%):");
        lblChiSo2 = taoLabel("Số chi nhánh:");

        themDongNhap(pnlLeft, gbc, 1, taoLabel("Mã ngân hàng:"), txtMaNH);
        themDongNhap(pnlLeft, gbc, 2, taoLabel("Tên ngân hàng:"), txtTenNH);
        themDongNhap(pnlLeft, gbc, 3, taoLabel("Địa chỉ:"), txtDiaChi);
        themDongNhap(pnlLeft, gbc, 4, lblChiSo1, txtChiSo1);
        themDongNhap(pnlLeft, gbc, 5, lblChiSo2, txtChiSo2);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        pnlLeft.add(Box.createVerticalGlue(), gbc);

        mainGbc.gridx = 0;
        mainGbc.weightx = 0.34;
        mainGbc.insets = new Insets(0, 0, 0, 22);
        pnlCenterWrap.add(pnlLeft, mainGbc);

        // --- Khung phải: Danh sách ngân hàng ---
        JPanel pnlRight = taoKhungVien(" Danh sách ngân hàng ");
        pnlRight.setLayout(new BorderLayout(0, 14));

        JPanel pnlVon = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlVon.setBackground(Color.WHITE);
        JLabel lblVon = new JLabel("Số tiền tính lãi (VNĐ):");
        lblVon.setFont(new Font("Arial", Font.PLAIN, 14));
        lblVon.setForeground(Color.BLACK);

        txtSoTien = new JTextField();
        txtSoTien.setFont(new Font("Arial", Font.PLAIN, 14));
        txtSoTien.setForeground(Color.BLACK);
        txtSoTien.setBackground(Color.WHITE);
        txtSoTien.setPreferredSize(new Dimension(125, 34));
        txtSoTien.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));

        btnTinhLai = taoNut("Tính lại lãi");
        btnTinhLai.setPreferredSize(new Dimension(btnTinhLai.getPreferredSize().width, 34));

        pnlVon.add(lblVon);
        pnlVon.add(txtSoTien);
        pnlVon.add(btnTinhLai);
        pnlRight.add(pnlVon, BorderLayout.NORTH);

        String[] columns = {
            "STT", "Loại NH", "Mã NH", "Tên Ngân Hàng",
            "Địa Chỉ", "Thông số riêng", "Tiền lãi 1 năm (VNĐ)"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblNganHang = new JTable(tableModel);
        tblNganHang.setFont(new Font("Arial", Font.PLAIN, 13));
        tblNganHang.setForeground(Color.BLACK);
        tblNganHang.setBackground(Color.WHITE);
        tblNganHang.setGridColor(Color.BLACK);
        tblNganHang.setShowGrid(true);
        tblNganHang.setIntercellSpacing(new Dimension(1, 1));
        tblNganHang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNganHang.setSelectionBackground(new Color(235, 235, 235));
        tblNganHang.setSelectionForeground(Color.BLACK);
        tblNganHang.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = tblNganHang.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Color.WHITE);
        header.setForeground(Color.BLACK);
        header.setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setForeground(Color.BLACK);
                lbl.setBackground(Color.WHITE);
                lbl.setOpaque(true);
                lbl.setPreferredSize(new Dimension(lbl.getPreferredSize().width, 32));
                int rightBorder = (column == table.getColumnCount() - 1) ? 0 : 1;
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, rightBorder, Color.BLACK));
                return lbl;
            }
        });

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setFont(new Font("Arial", Font.PLAIN, 13));
        centerRenderer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        WrappedCellRenderer wrappedRenderer = new WrappedCellRenderer();

        int[] widths = {42, 84, 68, 120, 66, 152, 138};
        for (int i = 0; i < widths.length; i++) {
            TableColumn col = tblNganHang.getColumnModel().getColumn(i);
            col.setPreferredWidth(widths[i]);
            if (i == 0 || i == 6) {
                col.setCellRenderer(centerRenderer);
            } else {
                col.setCellRenderer(wrappedRenderer);
            }
        }

        JScrollPane scrollPane = new JScrollPane(tblNganHang);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        pnlRight.add(scrollPane, BorderLayout.CENTER);

        mainGbc.gridx = 1;
        mainGbc.weightx = 0.66;
        mainGbc.insets = new Insets(0, 0, 0, 0);
        pnlCenterWrap.add(pnlRight, mainGbc);

        root.add(pnlCenterWrap, BorderLayout.CENTER);

        // 3. KHU VỰC NÚT CHỨC NĂNG PHÍA DƯỚI
        JPanel pnlBottom = new JPanel(new GridLayout(2, 1, 0, 12));
        pnlBottom.setBackground(Color.WHITE);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel pnlRow1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        pnlRow1.setBackground(Color.WHITE);
        btnThem = taoNut("Thêm ngân hàng");
        btnXoa = taoNut("Xóa theo mã");
        btnLamMoi = taoNut("Làm mới danh sách");
        pnlRow1.add(btnThem);
        pnlRow1.add(btnXoa);
        pnlRow1.add(btnLamMoi);

        JPanel pnlRow2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        pnlRow2.setBackground(Color.WHITE);
        btnGhiNhiPhan = taoNut("Ghi file nhị phân");
        btnDocNhiPhan = taoNut("Đọc file nhị phân");
        btnGhiVanBan = taoNut("Ghi file văn bản");
        btnDocVanBan = taoNut("Đọc file văn bản");
        pnlRow2.add(btnGhiNhiPhan);
        pnlRow2.add(btnDocNhiPhan);
        pnlRow2.add(btnGhiVanBan);
        pnlRow2.add(btnDocVanBan);

        pnlBottom.add(pnlRow1);
        pnlBottom.add(pnlRow2);
        root.add(pnlBottom, BorderLayout.SOUTH);
    }

    private JPanel taoKhungVien(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 15),
                Color.BLACK
        );
        panel.setBorder(BorderFactory.createCompoundBorder(
                tb,
                BorderFactory.createEmptyBorder(14, 16, 16, 16)
        ));
        return panel;
    }

    private JRadioButton taoRadio(String text, boolean selected) {
        JRadioButton rdo = new JRadioButton(text, selected);
        rdo.setFont(new Font("Arial", Font.PLAIN, 14));
        rdo.setForeground(Color.BLACK);
        rdo.setBackground(Color.WHITE);
        rdo.setFocusPainted(false);
        rdo.setIcon(new MonochromeRadioIcon(false));
        rdo.setSelectedIcon(new MonochromeRadioIcon(true));
        rdo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return rdo;
    }

    private JLabel taoLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        lbl.setForeground(Color.BLACK);
        lbl.setPreferredSize(new Dimension(180, 34));
        return lbl;
    }

    private JTextField taoTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Arial", Font.PLAIN, 14));
        tf.setForeground(Color.BLACK);
        tf.setBackground(Color.WHITE);
        tf.setPreferredSize(new Dimension(180, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));
        return tf;
    }

    private JButton taoNut(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setForeground(Color.BLACK);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 1),
                BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(240, 240, 240));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(new Color(224, 224, 224));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(btn.contains(e.getPoint()) ? new Color(240, 240, 240) : Color.WHITE);
            }
        });
        return btn;
    }

    private void themDongNhap(JPanel panel, GridBagConstraints gbc, int row, JLabel label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 4, 14, 10);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 14, 4);
        panel.add(field, gbc);
    }

    private void ganSuKien() {
        rdoNHTM.addActionListener(e -> capNhatNhanLoaiNH());
        rdoNHNN.addActionListener(e -> capNhatNhanLoaiNH());

        tblNganHang.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                dieuChinhChieuCaoDong();
            }
        });

        tblNganHang.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = tblNganHang.getSelectedRow();
            List<NganHang> ds = ql.getDanhSach();
            if (row >= 0 && row < ds.size()) {
                NganHang nh = ds.get(row);
                txtMaNH.setText(nh.getMaNH());
                txtTenNH.setText(nh.getTenNganHang());
                txtDiaChi.setText(nh.getDiaChi());
                if (nh instanceof NganHangThuongMai) {
                    NganHangThuongMai nhtm = (NganHangThuongMai) nh;
                    rdoNHTM.setSelected(true);
                    capNhatNhanLoaiNH();
                    txtChiSo1.setText(formatSo(nhtm.getLaiSuatHuyDong()));
                    txtChiSo2.setText(String.valueOf(nhtm.getSoChiNhanh()));
                } else if (nh instanceof NganHangNhaNuoc) {
                    NganHangNhaNuoc nhnn = (NganHangNhaNuoc) nh;
                    rdoNHNN.setSelected(true);
                    capNhatNhanLoaiNH();
                    txtChiSo1.setText(formatSo(nhnn.getLaiSuatCoBan()));
                    txtChiSo2.setText(formatSo(nhnn.getDuTruNgoaiHoi()));
                }
            }
        });

        btnThem.addActionListener(e -> {
            try {
                if (rdoNHTM.isSelected()) {
                    NganHangThuongMai nhtm = new NganHangThuongMai();
                    nhtm.setMaNH(txtMaNH.getText());
                    nhtm.setTenNganHang(txtTenNH.getText());
                    nhtm.setDiaChi(txtDiaChi.getText());
                    nhtm.setLaiSuatHuyDong(Double.parseDouble(txtChiSo1.getText().trim()));
                    nhtm.setSoChiNhanh(Integer.parseInt(txtChiSo2.getText().trim()));
                    ql.themNganHang(nhtm);
                } else {
                    NganHangNhaNuoc nhnn = new NganHangNhaNuoc();
                    nhnn.setMaNH(txtMaNH.getText());
                    nhnn.setTenNganHang(txtTenNH.getText());
                    nhnn.setDiaChi(txtDiaChi.getText());
                    nhnn.setLaiSuatCoBan(Double.parseDouble(txtChiSo1.getText().trim()));
                    nhnn.setDuTruNgoaiHoi(Double.parseDouble(txtChiSo2.getText().trim()));
                    ql.themNganHang(nhnn);
                }
                hienThiLenBang(false);
                xoaTrangForm();
                JOptionPane.showMessageDialog(this, "Thêm ngân hàng thành công!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi: Lãi suất, số chi nhánh hoặc dự trữ ngoại hối phải là số hợp lệ!",
                        "Lỗi định dạng", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnXoa.addActionListener(e -> {
            String maXoa = txtMaNH.getText().trim();
            if (maXoa.isEmpty()) {
                maXoa = JOptionPane.showInputDialog(this, "Nhập mã ngân hàng cần xóa:");
            }
            if (maXoa != null && !maXoa.trim().isEmpty()) {
                if (ql.xoaNganHang(maXoa)) {
                    hienThiLenBang(false);
                    xoaTrangForm();
                    JOptionPane.showMessageDialog(this, "Đã xóa ngân hàng có mã: " + maXoa.trim());
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Không tìm thấy ngân hàng có mã: " + maXoa.trim(),
                            "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        btnLamMoi.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn xóa toàn bộ danh sách hiện tại?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                ql.xoaTatCa();
                hienThiLenBang(false);
                xoaTrangForm();
            }
        });

        btnTinhLai.addActionListener(e -> hienThiLenBang(true));

        btnGhiNhiPhan.addActionListener(e -> {
            ql.ghiFileNhiPhan(FILE_NHI_PHAN);
            JOptionPane.showMessageDialog(this, "Đã ghi danh sách ra file nhị phân: " + FILE_NHI_PHAN);
        });

        btnDocNhiPhan.addActionListener(e -> {
            if (!new File(FILE_NHI_PHAN).exists()) {
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy file nhị phân: " + FILE_NHI_PHAN,
                        "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ql.docFileNhiPhan(FILE_NHI_PHAN);
            hienThiLenBang(false);
            JOptionPane.showMessageDialog(this, "Đã đọc danh sách từ file nhị phân: " + FILE_NHI_PHAN);
        });

        btnGhiVanBan.addActionListener(e -> {
            ql.ghiFileVanBan(FILE_VAN_BAN);
            JOptionPane.showMessageDialog(this, "Đã ghi danh sách ra file văn bản: " + FILE_VAN_BAN);
        });

        btnDocVanBan.addActionListener(e -> {
            if (!new File(FILE_VAN_BAN).exists()) {
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy file văn bản: " + FILE_VAN_BAN,
                        "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ql.docFileVanBan(FILE_VAN_BAN);
            hienThiLenBang(false);
            JOptionPane.showMessageDialog(this, "Đã đọc danh sách từ file văn bản: " + FILE_VAN_BAN);
        });
    }

    private void capNhatNhanLoaiNH() {
        if (rdoNHTM.isSelected()) {
            lblChiSo1.setText("Lãi suất huy động (%):");
            lblChiSo2.setText("Số chi nhánh:");
        } else {
            lblChiSo1.setText("Lãi suất cơ bản (%):");
            lblChiSo2.setText("Dự trữ ngoại hối (tỷ USD):");
        }
    }

    private void hienThiLenBang(boolean baoLoiSoTien) {
        tableModel.setRowCount(0);

        Double soTien = null;
        String textSoTien = txtSoTien.getText().trim();
        if (textSoTien.isEmpty()) {
            if (baoLoiSoTien) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập số tiền cần tính lãi!",
                        "Thông báo", JOptionPane.WARNING_MESSAGE);
                txtSoTien.requestFocus();
            }
        } else {
            try {
                double val = Double.parseDouble(textSoTien);
                if (val < 0) {
                    throw new NumberFormatException();
                }
                soTien = val;
            } catch (NumberFormatException e) {
                if (baoLoiSoTien) {
                    JOptionPane.showMessageDialog(this,
                            "Số tiền tính lãi phải là số không âm!",
                            "Lỗi định dạng", JOptionPane.ERROR_MESSAGE);
                    txtSoTien.requestFocus();
                }
            }
        }

        List<NganHang> ds = ql.getDanhSach();
        int stt = 1;
        for (NganHang nh : ds) {
            String loai = "";
            String chiTiet = "";
            if (nh instanceof NganHangThuongMai) {
                NganHangThuongMai nhtm = (NganHangThuongMai) nh;
                loai = "Thương mại";
                chiTiet = "LS: " + formatSo(nhtm.getLaiSuatHuyDong()) + "% | " + nhtm.getSoChiNhanh() + " CN";
            } else if (nh instanceof NganHangNhaNuoc) {
                NganHangNhaNuoc nhnn = (NganHangNhaNuoc) nh;
                loai = "Nhà nước";
                chiTiet = "LSCB: " + formatSo(nhnn.getLaiSuatCoBan()) + "% | Dự trữ: " + formatSo(nhnn.getDuTruNgoaiHoi()) + " tỷ$";
            }
            String tienLaiText = (soTien != null) ? dfTien.format(nh.tinhTienLai(soTien)) : "";
            tableModel.addRow(new Object[]{
                stt++, loai, nh.getMaNH(), nh.getTenNganHang(), nh.getDiaChi(), chiTiet, tienLaiText
            });
        }

        // Giữ tối thiểu 7 hàng kẻ ô cho bảng
        int emptyRows = Math.max(0, MIN_ROWS - ds.size());
        for (int i = 0; i < emptyRows; i++) {
            tableModel.addRow(new Object[]{"", "", "", "", "", "", ""});
        }

        SwingUtilities.invokeLater(this::dieuChinhChieuCaoDong);
    }

    private void dieuChinhChieuCaoDong() {
        TableColumnModel columnModel = tblNganHang.getColumnModel();
        int dataSize = ql.getDanhSach().size();

        for (int row = 0; row < tblNganHang.getRowCount(); row++) {
            if (row >= dataSize) {
                tblNganHang.setRowHeight(row, 28);
                continue;
            }
            int maxHeight = 32;
            for (int col = 1; col <= 5; col++) {
                int colWidth = columnModel.getColumn(col).getWidth();
                if (colWidth <= 0) {
                    colWidth = columnModel.getColumn(col).getPreferredWidth();
                }
                TableCellRenderer renderer = tblNganHang.getCellRenderer(row, col);
                Component comp = tblNganHang.prepareRenderer(renderer, row, col);
                comp.setSize(new Dimension(colWidth, 1000));
                maxHeight = Math.max(maxHeight, comp.getPreferredSize().height);
            }
            tblNganHang.setRowHeight(row, maxHeight + 2);
        }
    }

    private String formatSo(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private void xoaTrangForm() {
        txtMaNH.setText("");
        txtTenNH.setText("");
        txtDiaChi.setText("");
        txtChiSo1.setText("");
        txtChiSo2.setText("");
        tblNganHang.clearSelection();
        txtMaNH.requestFocus();
    }

    private static class MonochromeRadioIcon implements Icon {

        private final boolean selected;
        private static final int SIZE = 16;

        public MonochromeRadioIcon(boolean selected) {
            this.selected = selected;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(x + 1, y + 1, 14, 14);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawOval(x + 1, y + 1, 14, 14);
            if (selected) {
                g2.fillOval(x + 4, y + 4, 8, 8);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }

    private static class WrappedCellRenderer extends JTextArea implements TableCellRenderer {

        public WrappedCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Arial", Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
            }
            return this;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new MainGUI().setVisible(true));
    }
}

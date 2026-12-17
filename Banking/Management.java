
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Management implements IManagement {

    private List<NganHang> danhSach;
    private Scanner sc;

    public Management() {
        danhSach = new ArrayList<>();
        sc = new Scanner(System.in);
    }

    private NganHang nhapMotNganHang() {
        while (true) {
            try {
                System.out.print("Chọn loại ngân hàng (1 - Thương mại | 2 - Nhà nước): ");
                int loai = Integer.parseInt(sc.nextLine().trim());

                if (loai != 1 && loai != 2) {
                    System.out.println("Vui lòng chỉ chọn 1 hoặc 2!");
                    continue;
                }

                System.out.print("Nhập mã ngân hàng: ");
                String ma = sc.nextLine();
                System.out.print("Nhập tên ngân hàng: ");
                String ten = sc.nextLine();
                System.out.print("Nhập địa chỉ: ");
                String diaChi = sc.nextLine();

                if (loai == 1) {
                    NganHangThuongMai nhtm = new NganHangThuongMai();
                    nhtm.setMaNH(ma);
                    nhtm.setTenNganHang(ten);
                    nhtm.setDiaChi(diaChi);

                    System.out.print("Nhập lãi suất huy động (%/năm): ");
                    nhtm.setLaiSuatHuyDong(Double.parseDouble(sc.nextLine().trim()));

                    System.out.print("Nhập số chi nhánh: ");
                    nhtm.setSoChiNhanh(Integer.parseInt(sc.nextLine().trim()));

                    return nhtm;
                } else {
                    NganHangNhaNuoc nhnn = new NganHangNhaNuoc();
                    nhnn.setMaNH(ma);
                    nhnn.setTenNganHang(ten);
                    nhnn.setDiaChi(diaChi);

                    System.out.print("Nhập lãi suất cơ bản (%/năm): ");
                    nhnn.setLaiSuatCoBan(Double.parseDouble(sc.nextLine().trim()));

                    System.out.print("Nhập dự trữ ngoại hối (tỷ USD): ");
                    nhnn.setDuTruNgoaiHoi(Double.parseDouble(sc.nextLine().trim()));

                    return nhnn;
                }
            } catch (NumberFormatException e) {
                System.out.println("Lỗi định dạng số! Vui lòng nhập lại từ đầu đối tượng này.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Vui lòng nhập lại.");
            }
        }
    }

    @Override
    public void nhapMoiDanhSach() {
        danhSach.clear();
        try {
            System.out.print("Nhập số lượng ngân hàng muốn tạo mới: ");
            int n = Integer.parseInt(sc.nextLine().trim());
            for (int i = 0; i < n; i++) {
                System.out.println("--- Nhập thông tin ngân hàng thứ " + (i + 1) + " ---");
                danhSach.add(nhapMotNganHang());
            }
            System.out.println("Đã nhập mới danh sách thành công!");
        } catch (NumberFormatException e) {
            System.out.println("Số lượng không hợp lệ!");
        }
    }

    @Override
    public void themPhanTu() {
        System.out.println("--- Thêm mới 1 ngân hàng ---");
        danhSach.add(nhapMotNganHang());
        System.out.println("Đã thêm vào danh sách!");
    }

    @Override
    public void xoaPhanTu(String maNH) {
        boolean daXoa = danhSach.removeIf(nh -> nh.getMaNH().equalsIgnoreCase(maNH.trim()));
        if (daXoa) {
            System.out.println("Đã xóa ngân hàng có mã: " + maNH);
        } else {
            System.out.println("Không tìm thấy ngân hàng có mã: " + maNH);
        }
    }

    @Override
    public void inDanhSach() {
        if (danhSach.isEmpty()) {
            System.out.println("Danh sách ngân hàng hiện đang trống!");
            return;
        }
        double vonMau = 100000000; // Vốn mẫu 100 triệu VNĐ để minh họa tính lãi
        System.out.println("\n=== DANH SÁCH NGÂN HÀNG (" + danhSach.size() + ") ===");
        for (int i = 0; i < danhSach.size(); i++) {
            NganHang nh = danhSach.get(i);
            System.out.print((i + 1) + ". ");
            nh.hienThiThongTin();
            System.out.printf("   -> Tiền lãi 1 năm (với vốn 100.000.000 VNĐ): %,.0f VNĐ%n", nh.tinhTienLai(vonMau));
        }
    }

    // --- ĐỌC & GHI FILE NHỊ PHÂN ---
    @Override
    public void ghiFileNhiPhan(String tenFile) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tenFile))) {
            oos.writeObject(danhSach);
            System.out.println("Đã ghi danh sách ra file nhị phân [" + tenFile + "] thành công!");
        } catch (IOException e) {
            System.out.println("Lỗi khi ghi file nhị phân: " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void docFileNhiPhan(String tenFile) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tenFile))) {
            danhSach = (List<NganHang>) ois.readObject();
            System.out.println("Dữ liệu đọc từ file nhị phân [" + tenFile + "]:");
            inDanhSach(); // Hiển thị ngay danh sách vừa đọc được ra màn hình
        } catch (FileNotFoundException e) {
            System.out.println("Không tìm thấy file nhị phân: " + tenFile);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Lỗi khi đọc file nhị phân: " + e.getMessage());
        }
    }

    // --- ĐỌC & GHI FILE VĂN BẢN ---
    @Override
    public void ghiFileVanBan(String tenFile) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(tenFile), StandardCharsets.UTF_8))) {
            for (NganHang nh : danhSach) {
                bw.write(nh.toFileString());
                bw.newLine();
            }
            System.out.println("Đã ghi danh sách ra file văn bản [" + tenFile + "] thành công!");
        } catch (IOException e) {
            System.out.println("Lỗi khi ghi file văn bản: " + e.getMessage());
        }
    }

    @Override
    public void docFileVanBan(String tenFile) {
        List<NganHang> dsTam = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(tenFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts[0].equals("NHTM") && parts.length == 6) {
                    NganHangThuongMai nhtm = new NganHangThuongMai();
                    nhtm.setMaNH(parts[1]);
                    nhtm.setTenNganHang(parts[2]);
                    nhtm.setDiaChi(parts[3]);
                    nhtm.setLaiSuatHuyDong(Double.parseDouble(parts[4]));
                    nhtm.setSoChiNhanh(Integer.parseInt(parts[5]));
                    dsTam.add(nhtm);
                } else if (parts[0].equals("NHNN") && parts.length == 6) {
                    NganHangNhaNuoc nhnn = new NganHangNhaNuoc();
                    nhnn.setMaNH(parts[1]);
                    nhnn.setTenNganHang(parts[2]);
                    nhnn.setDiaChi(parts[3]);
                    nhnn.setLaiSuatCoBan(Double.parseDouble(parts[4]));
                    nhnn.setDuTruNgoaiHoi(Double.parseDouble(parts[5]));
                    dsTam.add(nhnn);
                }
            }
            danhSach = dsTam;
            System.out.println("Dữ liệu đọc từ file văn bản [" + tenFile + "]:");
            inDanhSach(); // Hiển thị ngay danh sách vừa đọc được ra màn hình
        } catch (FileNotFoundException e) {
            System.out.println("Không tìm thấy file văn bản: " + tenFile);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Lỗi khi đọc file văn bản: " + e.getMessage());
        }
    }

// --- CÁC PHƯƠNG THỨC HỖ TRỢ CHO GIAO DIỆN SWING (TH4) ---
    public List<NganHang> getDanhSach() {
        return danhSach;
    }

    public void themNganHang(NganHang nh) {
        danhSach.add(nh);
    }

    public boolean xoaNganHang(String maNH) {
        return danhSach.removeIf(nh -> nh.getMaNH().equalsIgnoreCase(maNH.trim()));
    }

    public void xoaTatCa() {
        danhSach.clear();
    }
}

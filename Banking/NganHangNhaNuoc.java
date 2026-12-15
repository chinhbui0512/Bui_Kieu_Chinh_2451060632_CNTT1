
public class NganHangNhaNuoc extends NganHang {

    private static final long serialVersionUID = 1L;

    private double laiSuatCoBan;
    private double duTruNgoaiHoi;

    public NganHangNhaNuoc() {
        super();
        laiSuatCoBan = 0;
        duTruNgoaiHoi = 0;
    }

    public double getLaiSuatCoBan() {
        return laiSuatCoBan;
    }

    public void setLaiSuatCoBan(double newLaiSuatCoBan) {
        if (newLaiSuatCoBan < 0 || newLaiSuatCoBan > 100) {
            throw new IllegalArgumentException("Lỗi: Lãi suất cơ bản phải từ 0% đến 100%!");
        }
        laiSuatCoBan = newLaiSuatCoBan;
    }

    public double getDuTruNgoaiHoi() {
        return duTruNgoaiHoi;
    }

    public void setDuTruNgoaiHoi(double newDuTruNgoaiHoi) {
        if (newDuTruNgoaiHoi < 0) {
            throw new IllegalArgumentException("Lỗi: Dự trữ ngoại hối không được âm!");
        }
        duTruNgoaiHoi = newDuTruNgoaiHoi;
    }

    public void dieuHanhChinhSach() {
        if (getTenNganHang().isEmpty()) {
            throw new IllegalStateException("Lỗi: Chưa cập nhật tên Ngân hàng Nhà nước!");
        }
        System.out.println("   -> [NHNN] Điều hành chính sách tiền tệ | Lãi suất cơ bản: " + laiSuatCoBan + "% | Dự trữ ngoại hối: " + duTruNgoaiHoi + " tỷ USD");
    }

    @Override
    public double tinhTienLai(double soTien) {
        if (soTien < 0) {
            throw new IllegalArgumentException("Lỗi: Số tiền tính lãi không được âm!");
        }
        // Tính tiền lãi tái cấp vốn 1 năm theo lãi suất cơ bản của NHNN
        return soTien * (laiSuatCoBan / 100.0);
    }

    @Override
    public String toFileString() {
        return "NHNN;" + getMaNH() + ";" + getTenNganHang() + ";" + getDiaChi() + ";" + laiSuatCoBan + ";" + duTruNgoaiHoi;
    }
}

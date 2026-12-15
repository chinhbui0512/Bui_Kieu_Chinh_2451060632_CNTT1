
public class NganHangThuongMai extends NganHang {

    private static final long serialVersionUID = 1L;

    private double laiSuatHuyDong;
    private int soChiNhanh;

    public NganHangThuongMai() {
        super();
        laiSuatHuyDong = 0;
        soChiNhanh = 0;
    }

    public double getLaiSuatHuyDong() {
        return laiSuatHuyDong;
    }

    public void setLaiSuatHuyDong(double newLaiSuatHuyDong) {
        if (newLaiSuatHuyDong < 0 || newLaiSuatHuyDong > 100) {
            throw new IllegalArgumentException("Lỗi: Lãi suất huy động phải từ 0% đến 100%!");
        }
        laiSuatHuyDong = newLaiSuatHuyDong;
    }

    public int getSoChiNhanh() {
        return soChiNhanh;
    }

    public void setSoChiNhanh(int newSoChiNhanh) {
        if (newSoChiNhanh <= 0) {
            throw new IllegalArgumentException("Lỗi: Số chi nhánh phải lớn hơn 0!");
        }
        soChiNhanh = newSoChiNhanh;
    }

    public void choVay(double soTien) {
        if (soTien <= 0) {
            throw new IllegalArgumentException("Lỗi: Số tiền cho vay phải lớn hơn 0!");
        }
        System.out.println(getTenNganHang() + " giải ngân khoản vay: " + soTien + " VNĐ (Lãi suất: " + laiSuatHuyDong + "%/năm)");
    }

    @Override
    public double tinhTienLai(double soTien) {
        if (soTien < 0) {
            throw new IllegalArgumentException("Lỗi: Số tiền tính lãi không được âm!");
        }
        // Tính tiền lãi huy động 1 năm tại Ngân hàng Thương mại
        return soTien * (laiSuatHuyDong / 100.0);
    }

    @Override
    public String toFileString() {
        return "NHTM;" + getMaNH() + ";" + getTenNganHang() + ";" + getDiaChi() + ";" + laiSuatHuyDong + ";" + soChiNhanh;
    }
}

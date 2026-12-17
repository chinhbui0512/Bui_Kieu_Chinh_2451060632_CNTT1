
import java.io.Serializable;

public abstract class NganHang implements IAction, Serializable {

    private static final long serialVersionUID = 1L;

    private String maNH;
    private String tenNganHang;
    private String diaChi;

    public NganHang() {
        maNH = "";
        tenNganHang = "";
        diaChi = "";
    }

    public String getMaNH() {
        return maNH;
    }

    public void setMaNH(String newMaNH) {
        if (newMaNH == null || newMaNH.trim().isEmpty()) {
            throw new IllegalArgumentException("Lỗi: Mã ngân hàng không được để trống!");
        }
        maNH = newMaNH.trim();
    }

    public String getTenNganHang() {
        return tenNganHang;
    }

    public void setTenNganHang(String newTenNganHang) {
        if (newTenNganHang == null || newTenNganHang.trim().isEmpty()) {
            throw new IllegalArgumentException("Lỗi: Tên ngân hàng không được để trống!");
        }
        tenNganHang = newTenNganHang.trim();
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String newDiaChi) {
        if (newDiaChi == null || newDiaChi.trim().isEmpty()) {
            throw new IllegalArgumentException("Lỗi: Địa chỉ không được để trống!");
        }
        diaChi = newDiaChi.trim();
    }

    @Override
    public void hienThiThongTin() {
        System.out.println("Mã NH: " + maNH + " | Tên: " + tenNganHang + " | Địa chỉ: " + diaChi);
    }

    @Override
    public abstract double tinhTienLai(double soTien);

    public abstract String toFileString();
}

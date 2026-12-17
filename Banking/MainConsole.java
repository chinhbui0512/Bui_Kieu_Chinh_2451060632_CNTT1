
import java.util.Scanner;

public class MainConsole {

    private Management ql;
    private Scanner sc;

    public MainConsole() {
        ql = new Management();
        sc = new Scanner(System.in);
    }

    public void hienThiMenu() {
        String fileNhiPhan = "nganhang.dat";
        String fileVanBan = "nganhang.txt";

        while (true) {
            System.out.println("\n================ MENU QUẢN LÝ NGÂN HÀNG ================");
            System.out.println("1. Nhập mới danh sách ngân hàng");
            System.out.println("2. Thêm một ngân hàng vào danh sách");
            System.out.println("3. Xóa ngân hàng theo mã");
            System.out.println("4. In danh sách ngân hàng ra màn hình");
            System.out.println("5. Ghi danh sách ra file nhị phân (" + fileNhiPhan + ")");
            System.out.println("6. Đọc danh sách từ file nhị phân (" + fileNhiPhan + ")");
            System.out.println("7. Ghi danh sách ra file văn bản (" + fileVanBan + ")");
            System.out.println("8. Đọc danh sách từ file văn bản (" + fileVanBan + ")");
            System.out.println("0. Thoát chương trình");
            System.out.println("========================================================");
            System.out.print("Chọn chức năng (0-8): ");

            String chon = sc.nextLine().trim();

            switch (chon) {
                case "1":
                    ql.nhapMoiDanhSach();
                    break;
                case "2":
                    ql.themPhanTu();
                    break;
                case "3":
                    System.out.print("Nhập mã ngân hàng cần xóa: ");
                    String maXoa = sc.nextLine();
                    ql.xoaPhanTu(maXoa);
                    break;
                case "4":
                    ql.inDanhSach();
                    break;
                case "5":
                    ql.ghiFileNhiPhan(fileNhiPhan);
                    break;
                case "6":
                    ql.docFileNhiPhan(fileNhiPhan);
                    break;
                case "7":
                    ql.ghiFileVanBan(fileVanBan);
                    break;
                case "8":
                    ql.docFileVanBan(fileVanBan);
                    break;
                case "0":
                    System.out.println("Đã thoát chương trình!");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn từ 0 đến 8!");
            }
        }
    }

    public static void main(String[] args) {
        MainConsole app = new MainConsole();
        app.hienThiMenu();
    }
}

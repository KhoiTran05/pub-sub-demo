import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class HocPhi {

    private static final long DON_GIA = 500_000;

    private static final Path SO_THU = Path.of("data", "hocphi.jsonl");

    private static final Set<String> daXuLy = new HashSet<>();
    private static final Map<String, Long> tongTien = new TreeMap<>();

    public static void main(String[] args) throws Exception {
        boolean locTrung = !List.of(args).contains("--khong-loc-trung");

        System.out.println("=== HỌC PHÍ ===");
        Files.createDirectories(SO_THU.getParent());
        if (Files.exists(SO_THU)) {
            Files.readAllLines(SO_THU).stream().map(ThongBao::tuJson).forEach(HocPhi::congTien);
            tongTien.forEach((sv, tien) -> System.out.printf("Tổng đã ghi sổ của %s: %,d đ%n", sv, tien));
        }

        Broker.theoDoi("hoc-phi", args, tb -> {
            if (locTrung && daXuLy.contains(tb.maThongBao())) {
                System.out.printf("Thông báo %s đã xử lý rồi, bỏ qua. Tổng của %s vẫn là %,d đ%n",
                        tb.maThongBao(), tb.maSV(), tongTien.get(tb.maSV()));
                return;
            }
            ghiSo(tb);
            congTien(tb);
            System.out.printf("%s học %s: +%d x %,d đ. Tổng của %s: %,d đ%n",
                    tb.maSV(), tb.maMon(), tb.soTinChi(), DON_GIA, tb.maSV(), tongTien.get(tb.maSV()));
        });
    }

    private static void congTien(ThongBao tb) {
        daXuLy.add(tb.maThongBao());
        tongTien.merge(tb.maSV(), tb.soTinChi() * DON_GIA, Long::sum);
    }

    private static void ghiSo(ThongBao tb) throws IOException {
        Files.writeString(SO_THU, tb.toJson() + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class ThongKe {

    public static void main(String[] args) throws Exception {
        System.out.println("=== THỐNG KÊ SĨ SỐ ===");
        Map<String, Set<String>> svTheoMon = new TreeMap<>();
        Broker.theoDoi("thong-ke", args, tb -> {
            svTheoMon.computeIfAbsent(tb.maMon(), k -> new HashSet<>()).add(tb.maSV());
            System.out.print("Sĩ số:");
            svTheoMon.forEach((mon, dsSV) -> System.out.printf("  %s = %d", mon, dsSV.size()));
            System.out.println();
        });
    }
}

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class ThoiKhoaBieu {

    public static void main(String[] args) throws Exception {
        System.out.println("=== THỜI KHÓA BIỂU ===");
        Map<String, Set<String>> monTheoSV = new TreeMap<>();
        Broker.theoDoi("thoi-khoa-bieu", args, tb -> {
            Set<String> dsMon = monTheoSV.computeIfAbsent(tb.maSV(), k -> new LinkedHashSet<>());
            dsMon.add(tb.maMon());
            System.out.printf("Thêm %s. Danh sách môn của %s: %s%n", tb.maMon(), tb.maSV(), dsMon);
        });
    }
}

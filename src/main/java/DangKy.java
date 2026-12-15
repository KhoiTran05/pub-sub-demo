import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DangKy {

    private static final Path LICH_SU = Path.of("data", "dangky.jsonl");

    public static void main(String[] args) throws Exception {
        if (args.length >= 1 && args.length <= 2 && args[0].equals("gui-lai")) {
            guiLai(args.length == 2 ? args[1] : null);
        } else if (args.length >= 2) {
            dangKy(args);
        } else {
            System.out.println("""
                    Cách dùng:
                      DangKy <mã SV> <mã môn>:<số tín chỉ> ...   đăng ký một hoặc nhiều môn
                      DangKy gui-lai [mã thông báo]              gửi lại thông báo cũ (mặc định: cái mới nhất)""");
        }
    }

    private static void dangKy(String[] args) throws Exception {
        String maSV = args[0];
        List<ThongBao> lichSu = docLichSu();
        List<ThongBao> moi = new ArrayList<>();
        for (int i = 1; i < args.length; i++) {
            String[] mon = args[i].split(":");
            if (mon.length != 2 || !mon[1].matches("[1-9]\\d?")) {
                System.err.println("Sai dạng <mã môn>:<số tín chỉ>: " + args[i]);
                return;
            }
            String maMon = mon[0];
            if (lichSu.stream().anyMatch(tb -> tb.maSV().equals(maSV) && tb.maMon().equals(maMon))) {
                System.out.println(maSV + " đã đăng ký " + maMon + " rồi. Muốn gửi lại thông báo thì dùng gui-lai.");
                continue;
            }
            ThongBao tb = new ThongBao(UUID.randomUUID().toString(), maSV, maMon, Integer.parseInt(mon[1]));
            lichSu.add(tb);
            moi.add(tb);
        }
        if (moi.isEmpty()) {
            return;
        }
        Files.createDirectories(LICH_SU.getParent());
        Files.write(LICH_SU, moi.stream().map(ThongBao::toJson).toList(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        gui(moi, "Đã gửi");
    }

    private static void guiLai(String maThongBao) throws Exception {
        List<ThongBao> lichSu = docLichSu();
        if (maThongBao == null && !lichSu.isEmpty()) {
            gui(List.of(lichSu.getLast()), "Đã gửi LẠI");
            return;
        }
        List<ThongBao> tim = lichSu.stream().filter(tb -> tb.maThongBao().equals(maThongBao)).toList();
        if (tim.isEmpty()) {
            System.err.println("Không có thông báo nào để gửi lại.");
            return;
        }
        gui(tim, "Đã gửi LẠI");
    }

    private static void gui(List<ThongBao> danhSach, String nhan) throws Exception {
        AMQP.BasicProperties persistent = new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .deliveryMode(2)
                .build();
        try (Connection connection = Broker.ketNoi(); Channel channel = connection.createChannel()) {
            Broker.khaiBaoExchange(channel);
            channel.confirmSelect();
            for (ThongBao tb : danhSach) {
                channel.basicPublish(Broker.EXCHANGE, "", persistent, tb.toJson().getBytes(StandardCharsets.UTF_8));
                channel.waitForConfirmsOrDie(5000);
                System.out.printf("%s: %s đăng ký %s (%d tín chỉ), mã thông báo %s%n",
                        nhan, tb.maSV(), tb.maMon(), tb.soTinChi(), tb.maThongBao());
            }
        }
    }

    private static List<ThongBao> docLichSu() throws Exception {
        if (!Files.exists(LICH_SU)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Files.readAllLines(LICH_SU).stream().map(ThongBao::tuJson).toList());
    }
}

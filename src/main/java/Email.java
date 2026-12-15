public class Email {

    public static void main(String[] args) throws Exception {
        System.out.println("=== EMAIL ===");
        Broker.theoDoi("email", args, tb ->
                System.out.printf("Đã gửi email cho %s: đăng ký thành công môn %s%n", tb.maSV(), tb.maMon()));
    }
}

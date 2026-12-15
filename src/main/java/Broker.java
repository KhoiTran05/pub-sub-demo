import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.List;

final class Broker {

    static final String EXCHANGE = "dang-ky-mon";
    private static final String QUEUE_CHUNG = "hang-doi-chung";

    interface XuLy {
        void nhan(ThongBao tb) throws IOException;
    }

    static Connection ketNoi() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        try {
            return factory.newConnection();
        } catch (ConnectException e) {
            System.err.println("Không kết nối được RabbitMQ ở localhost:5672. Đã chạy container rabbit chưa?");
            System.exit(1);
            throw e;
        }
    }

    static void khaiBaoExchange(Channel channel) throws IOException {
        channel.exchangeDeclare(EXCHANGE, BuiltinExchangeType.FANOUT, true);
    }

    static void theoDoi(String tenQueue, String[] args, XuLy xuLy) throws Exception {
        List<String> tuyChon = List.of(args);
        Channel channel = ketNoi().createChannel();
        khaiBaoExchange(channel);

        String queue;
        if (tuyChon.contains("--tam")) {
            queue = channel.queueDeclare().getQueue();
        } else {
            queue = tuyChon.contains("--chung") ? QUEUE_CHUNG : tenQueue;
            channel.queueDeclare(queue, true, false, false, null);
        }
        channel.queueBind(queue, EXCHANGE, "");
        channel.basicQos(1);

        DeliverCallback khiCoMessage = (tag, message) -> {
            long deliveryTag = message.getEnvelope().getDeliveryTag();
            ThongBao tb;
            try {
                tb = ThongBao.tuJson(new String(message.getBody(), StandardCharsets.UTF_8));
            } catch (RuntimeException e) {
                System.err.println("Bỏ qua message hỏng: " + e.getMessage());
                channel.basicReject(deliveryTag, false);
                return;
            }
            try {
                xuLy.nhan(tb);
            } catch (IOException | RuntimeException e) {
                e.printStackTrace();
                System.exit(1);
            }
            channel.basicAck(deliveryTag, false);
        };
        channel.basicConsume(queue, false, khiCoMessage, tag -> { });
        System.out.println("Đang chờ thông báo ở queue \"" + queue + "\" (Ctrl+C để tắt)");
    }

    private Broker() { }
}

package week_04;

import java.net.ServerSocket;
import java.net.Socket;

/** Bài 4.2 - Server chạy dòng lệnh (CLI). Chạy TRƯỚC client. Dừng: bấm nút Stop đỏ trong cửa sổ Output. */
public class socket_Server {

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : SocketProtocol.DEFAULT_PORT;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("SERVER: đang lắng nghe cổng TCP " + port + " ...");
            while (true) { // phục vụ lần lượt từng client
                try (Socket socket = server.accept();
                     SocketProtocol.Channel ch = SocketProtocol.server(socket)) {
                    System.out.println("Client kết nối từ " + socket.getRemoteSocketAddress()
                            + " | vân tay khóa AES = " + ch.keyFingerprint());
                    while (true) {
                        String plain = ch.receive();
                        System.out.println("  Bản mã nhận được: " + ch.lastCiphertext);
                        System.out.println("  Bản rõ giải mã  : " + plain);
                    }
                } catch (java.io.EOFException ex) {
                    System.out.println("Client đã ngắt kết nối. Đang chờ client mới...");
                } catch (Exception ex) {
                    System.out.println("Lỗi kết nối: " + ex);
                }
            }
        }
    }
}

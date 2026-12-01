package week_04;

import java.net.Socket;
import java.util.Scanner;

/** Bài 4.2 - Client dòng lệnh: kết nối server, mỗi dòng gõ vào được mã hóa và gửi đi; gõ "exit" để thoát. */
public class socket_Client {

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : SocketProtocol.DEFAULT_PORT;
        try (Socket socket = new Socket(host, port);
             SocketProtocol.Channel ch = SocketProtocol.client(socket)) {
            System.out.println("CLIENT: đã kết nối " + host + ":" + port + " | vân tay khóa AES = " + ch.keyFingerprint());
            Scanner sc = new Scanner(System.in, "UTF-8");
            while (true) {
                System.out.print("Nhập thông điệp (gõ 'exit' để thoát): ");
                if (!sc.hasNextLine()) {
                    break;
                }
                String text = sc.nextLine();
                if (text.equalsIgnoreCase("exit")) {
                    break;
                }
                System.out.println("  Đã gửi bản mã: " + ch.send(text));
            }
        }
        System.out.println("CLIENT: đã ngắt kết nối.");
    }
}

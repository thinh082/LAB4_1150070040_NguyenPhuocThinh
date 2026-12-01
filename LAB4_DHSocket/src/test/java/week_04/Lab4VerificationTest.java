package week_04;

import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.table.DefaultTableModel;

/**
 * Chương trình kiểm thử tự động toàn bộ chức năng Lab 4:
 *   1. Diffie-Hellman (Alice & Bob) + LocalExchange
 *   2. DES-CBC với khóa dẫn xuất từ bí mật chung
 *   3. TCP Socket kết hợp Diffie-Hellman + AES-GCM
 *   4. Kết nối SQL Server & ghi/đọc lịch sử dbo.EventHistory (khi truyền tham số DB)
 */
public class Lab4VerificationTest {

    public static void main(String[] args) throws Exception {
        System.out.println("=== 1. KIEM THU DIFFIE-HELLMAN (ALICE - BOB) ===");
        KeyPair aliceKeys = CryptoUtil.generateDhKeyPair();
        LocalExchange.savePublicKey("A.pub", aliceKeys.getPublic());

        PublicKey alicePubLoaded = LocalExchange.loadPublicKey("A.pub");
        KeyPair bobKeys = CryptoUtil.generateDhKeyPair(alicePubLoaded);
        LocalExchange.savePublicKey("B.pub", bobKeys.getPublic());

        PublicKey bobPubLoaded = LocalExchange.loadPublicKey("B.pub");
        byte[] aliceSecret = CryptoUtil.sharedSecret(aliceKeys.getPrivate(), bobPubLoaded);
        byte[] bobSecret = CryptoUtil.sharedSecret(bobKeys.getPrivate(), alicePubLoaded);

        assertTrue(Arrays.equals(aliceSecret, bobSecret), "Shared secret của Alice và Bob phải giống nhau");
        String fpAlice = CryptoUtil.fingerprint(aliceSecret);
        String fpBob = CryptoUtil.fingerprint(bobSecret);
        assertTrue(fpAlice.equals(fpBob) && fpAlice.length() == 16, "Vân tay SHA-256 phải trùng nhau (16 ký tự HEX)");

        String desAlice = CryptoUtil.toHex(CryptoUtil.deriveDesKey(aliceSecret));
        String desBob = CryptoUtil.toHex(CryptoUtil.deriveDesKey(bobSecret));
        assertTrue(desAlice.equals(desBob) && desAlice.length() == 16, "Khóa DES (HEX) phải trùng nhau (16 ký tự)");
        LocalExchange.saveText("A.txt", desAlice);
        LocalExchange.saveText("B.txt", desBob);
        System.out.println("  [PASS] Shared secret (" + aliceSecret.length + " bytes), fingerprint=" + fpAlice + ", DES key=" + desAlice);

        System.out.println("=== 2. KIEM THU DES-CBC (ALICE MA HOA, BOB GIAI MA) ===");
        String samplePlain = "Thông điệp bí mật của Alice gửi Bob - Lab 4 ✓";
        String desCipher = CryptoUtil.encryptDes(samplePlain, LocalExchange.loadText("A.txt"));
        String desDecrypted = CryptoUtil.decryptDes(desCipher, LocalExchange.loadText("B.txt"));
        assertTrue(samplePlain.equals(desDecrypted), "Giải mã DES bằng khóa Bob phải khớp plaintext gốc");

        boolean wrongKeyFailed = false;
        try {
            String wrongKey = (desBob.startsWith("0") ? "1" : "0") + desBob.substring(1);
            CryptoUtil.decryptDes(desCipher, wrongKey);
        } catch (Exception expected) {
            wrongKeyFailed = true;
        }
        assertTrue(wrongKeyFailed, "Giải mã DES với sai khóa phải báo lỗi");
        System.out.println("  [PASS] DES-CBC encrypt/decrypt UTF-8 và kiểm tra sai khóa thành công.");

        System.out.println("=== 3. KIEM THU TCP SOCKET (DIFFIE-HELLMAN + AES-GCM) ===");
        String fpSession1;
        String fpSession2;
        try (ServerSocket ss = new ServerSocket(0)) {
            int port = ss.getLocalPort();
            fpSession1 = runSocketRound(ss, port, "Xin chào Server! Tiếng Việt có dấu ✓");
            fpSession2 = runSocketRound(ss, port, "Kết nối lại lần 2 - khóa phiên mới");
        }
        assertTrue(!fpSession1.equals(fpSession2), "Mỗi phiên kết nối phải sinh khóa AES mới khác nhau");

        // Kiểm tra tính toàn vẹn AES-GCM khi bản mã bị sửa
        byte[] aesKey = CryptoUtil.deriveAesKey(aliceSecret);
        String gcmCipher = CryptoUtil.encryptAesGcm("Kiểm tra toàn vẹn GCM", aesKey);
        byte[] raw = CryptoUtil.fromBase64(gcmCipher);
        raw[raw.length - 1] ^= 0x01;
        boolean tamperDetected = false;
        try {
            CryptoUtil.decryptAesGcm(CryptoUtil.toBase64(raw), aesKey);
        } catch (Exception expected) {
            tamperDetected = true;
        }
        assertTrue(tamperDetected, "AES-GCM phải phát hiện bản mã bị sửa đổi");
        System.out.println("  [PASS] TCP Socket DH + AES-GCM (2 phiên fp1=" + fpSession1 + ", fp2=" + fpSession2 + ") + phát hiện sửa bản mã.");

        // Dọn thư mục data_lab4 tạm sau khi test
        Files.deleteIfExists(LocalExchange.DIR.resolve("A.pub"));
        Files.deleteIfExists(LocalExchange.DIR.resolve("B.pub"));
        Files.deleteIfExists(LocalExchange.DIR.resolve("A.txt"));
        Files.deleteIfExists(LocalExchange.DIR.resolve("B.txt"));
        Files.deleteIfExists(LocalExchange.DIR);

        if (args.length >= 5) {
            System.out.println("=== 4. KIEM THU SQL SERVER (DbConfig & HistoryDao) ===");
            DbConfig.set(args[0], Integer.parseInt(args[1]), args[2], args[3], args[4].toCharArray());
            String info = DbConfig.test();
            System.out.println("  [PASS] " + info);

            assertTrue(HistoryDao.tryInsert("Alice", "Tạo cặp khóa DH", "THÀNH CÔNG").contains("Đã lưu"), "Ghi sự kiện Alice");
            assertTrue(HistoryDao.tryInsert("Bob", "Tính bí mật chung", "THÀNH CÔNG").contains("Đã lưu"), "Ghi sự kiện Bob");
            assertTrue(HistoryDao.tryInsert("DESCS", "Mã hóa DES", "THÀNH CÔNG").contains("Đã lưu"), "Ghi sự kiện DESCS");
            assertTrue(HistoryDao.tryInsert("Server", "Nhận và giải mã AES-GCM", "THÀNH CÔNG").contains("Đã lưu"), "Ghi sự kiện Server");
            assertTrue(HistoryDao.tryInsert("Client", "Mã hóa và gửi AES-GCM", "THÀNH CÔNG").contains("Đã lưu"), "Ghi sự kiện Client");

            DefaultTableModel model = HistoryDao.loadLatest(10);
            assertTrue(model.getRowCount() >= 5, "Phải đọc được tối thiểu 5 dòng lịch sử");
            System.out.println("  [PASS] Đã ghi và đọc " + model.getRowCount() + " dòng từ dbo.EventHistory.");
        }

        System.out.println("ALL LAB 4 VERIFICATION TESTS PASSED!");
    }

    private static String runSocketRound(ServerSocket ss, int port, String msg) throws Exception {
        AtomicReference<String> serverPlain = new AtomicReference<>();
        AtomicReference<String> serverFp = new AtomicReference<>();
        AtomicReference<Throwable> serverErr = new AtomicReference<>();

        Thread serverThread = new Thread(() -> {
            try (Socket s = ss.accept(); SocketProtocol.Channel ch = SocketProtocol.server(s)) {
                serverFp.set(ch.keyFingerprint());
                serverPlain.set(ch.receive());
            } catch (Throwable t) {
                serverErr.set(t);
            }
        });
        serverThread.start();

        String clientFp;
        try (Socket cs = new Socket("127.0.0.1", port); SocketProtocol.Channel ch = SocketProtocol.client(cs)) {
            clientFp = ch.keyFingerprint();
            String cipher = ch.send(msg);
            assertTrue(cipher != null && !cipher.contains(msg), "Ciphertext không được chứa plaintext");
        }
        serverThread.join(10000);
        if (serverErr.get() != null) {
            throw new AssertionError("Lỗi phía server", serverErr.get());
        }
        assertTrue(clientFp.equals(serverFp.get()), "Vân tay khóa AES giữa Client và Server phải trùng nhau");
        assertTrue(msg.equals(serverPlain.get()), "Server phải giải mã đúng thông điệp UTF-8");
        return clientFp;
    }

    private static void assertTrue(boolean cond, String message) {
        if (!cond) {
            throw new AssertionError("FAILED: " + message);
        }
    }
}

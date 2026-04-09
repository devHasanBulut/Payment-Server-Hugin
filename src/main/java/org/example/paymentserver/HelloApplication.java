package org.example.paymentserver;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.*;
import java.net.*;

public class HelloApplication extends Application {

    private HelloController controller;
    // Butona basılana kadar thread'i bekletmek için kullanılan kilit nesnesi
    private final Object lock = new Object();

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 300); // Boyutu biraz genişlettik
        controller = fxmlLoader.getController();

        stage.setTitle("Hugin Payment Server - Faz 2");
        stage.setScene(scene);
        stage.show();

        // Sunucuyu ana arayüzü dondurmamak için ayrı bir Thread'de başlatıyoruz
        new Thread(this::TCPServer).start();
    }

    public void TCPServer() {
        int port = 5000;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Sunucu " + port + " portunda hazır. Bağlantı bekleniyor...");

            while (true) {
                // Client (PaymentApp) bağlandığında bu satır ilerler
                try (Socket socket = serverSocket.accept()) {
                    System.out.println("İstemci bağlandı: " + socket.getInetAddress());

                    BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

                    // 1. Client'dan gelen veriyi oku (Örn: "type=credit,price=87.0")
                    String requestData = reader.readLine();
                    if (requestData == null) continue;

                    System.out.println("Gelen İstek: " + requestData);

                    // 2. Arayüzü güncelle (Fiyatı yaz veya QR kod oluştur)
                    controller.updateUI(requestData);

                    // 3. Controller'a buton tıklandığında ne yapacağını söyle
                    controller.setOnSubmit(() -> {
                        synchronized (lock) {
                            lock.notify(); // Bekleyen TCPServer thread'ini uyandır
                        }
                    });

                    // 4. Thread'i burada durdur (Kullanıcı "Onayla" butonuna basana kadar)
                    synchronized (lock) {
                        try {
                            lock.wait();
                        } catch (InterruptedException e) {
                            System.out.println("Bekleme thread'i kesildi.");
                        }
                    }

                    // 5. Butona basıldı! Client'a dökümanda istenen onay kodunu gönder
                    // Not: Tırnak işaretleri dökümandaki gibi özel karakter içerebilir
                    writer.println("{ResponseCode:”00”}");
                    System.out.println("Client'a onay mesajı gönderildi: {ResponseCode:00}");

                    // Bağlantıyı temiz bir şekilde sonlandırmak için ek mesaj (opsiyonel)
                    writer.println("RESULT:SUCCESS");

                } catch (IOException e) {
                    System.out.println("Bağlantı işleme hatası: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Port hatası (Port 5000 muhtemelen dolu): " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
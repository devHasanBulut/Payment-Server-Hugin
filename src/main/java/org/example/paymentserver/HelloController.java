package org.example.paymentserver;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

public class HelloController {

    @FXML private Label amountText;
    @FXML private Button submitBtn;
    @FXML private ImageView paymentImage;

    private Runnable submitCallback;

    public void updateUI(String requestData) {
        Platform.runLater(() -> {
            submitBtn.setDisable(false);

            if (requestData.toLowerCase().contains("qrcode")) {
                // QR Kod Senaryosu
                try {
                    // "type=qrcode,product id=..." formatından veri kısmını al
                    String qrContent = requestData.substring(requestData.indexOf(",") + 1);
                    paymentImage.setImage(generateQRCodeImage(qrContent));
                    amountText.setText(""); // QR ekranında fiyatı temizle veya üstüne yazma
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                // Credit Card Senaryosu
                // Mevcut testImage.png'yi (kart görseli) geri yükle
                paymentImage.setImage(new Image(getClass().getResourceAsStream("testImage.png")));

                // Fiyatı beyaz kutuya yaz
                if (requestData.contains("price=")) {
                    String price = requestData.substring(requestData.indexOf("price=") + 6);
                    amountText.setText(price + " TL");
                }
            }
        });
    }

    // QR Kod üreten yardımcı metod
    private Image generateQRCodeImage(String text) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 200, 200);
        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", out);
        return new Image(new ByteArrayInputStream(out.toByteArray()));
    }

    public void setOnSubmit(Runnable callback) {
        this.submitCallback = callback;
    }

    @FXML
    protected void onSubmitButtonClick() {
        if (submitCallback != null) {
            submitCallback.run();
            submitBtn.setDisable(true);
            amountText.setText("DONE");
        }
    }
}
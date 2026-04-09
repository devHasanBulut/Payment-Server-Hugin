module org.example.paymentserver {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;
    requires com.google.zxing;
    requires com.google.zxing.javase;
    requires java.desktop;

    opens org.example.paymentserver to javafx.fxml;
    exports org.example.paymentserver;
}
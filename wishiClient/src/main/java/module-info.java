module com.mycompany.wishiclient {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires jakarta.json.bind;
    requires jakarta.json;
    requires org.eclipse.yasson;
    requires org.eclipse.parsson;
    requires javafx.media;

    opens com.mycompany.wishiclient.controller to javafx.fxml;
    opens com.mycompany.wishiclient.model to org.eclipse.yasson;
    opens com.mycompany.wishiclient.network to org.eclipse.yasson;
    opens com.mycompany.wishiclient to javafx.fxml;
    exports com.mycompany.wishiclient;
    exports com.mycompany.wishiclient.model;
    exports com.mycompany.wishiclient.network;
}

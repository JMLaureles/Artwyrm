module com.example.finalprojectoop {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;
    requires javafx.graphics;
    requires java.sql;          // 🔴 THIS LINE FIXES IT
    requires mysql.connector.j;
    requires jbcrypt;
    requires javafx.base;
    //requires com.example.finalprojectoop;
    //requires com.example.finalprojectoop;
    //requires com.example.finalprojectoop;// 🔴 REQUIRED for MySQL Connector 9+


    opens com.example.finalprojectoop to javafx.fxml;
    exports com.example.finalprojectoop;
    exports com.example.finalprojectoop.dao;
    opens com.example.finalprojectoop.dao to javafx.fxml;
    exports com.example.finalprojectoop.model;
    opens com.example.finalprojectoop.model to javafx.fxml;
    exports com.example.finalprojectoop.controller;
    opens com.example.finalprojectoop.controller to javafx.fxml;

}
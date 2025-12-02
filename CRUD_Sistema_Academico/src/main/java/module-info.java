module br.com.seuapp.crud_sistema_academico {
    requires javafx.controls;
    requires javafx.fxml;

    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;
    requires static lombok;

    // JavaFX
    opens br.com.seuapp.crud_sistema_academico to javafx.fxml;
    opens br.com.seuapp.crud_sistema_academico.controller to javafx.fxml;

    // JPA + TableView
    opens br.com.seuapp.crud_sistema_academico.model
            to org.hibernate.orm.core, javafx.base;

    exports br.com.seuapp.crud_sistema_academico;
    exports br.com.seuapp.crud_sistema_academico.controller;
    exports br.com.seuapp.crud_sistema_academico.model;
}

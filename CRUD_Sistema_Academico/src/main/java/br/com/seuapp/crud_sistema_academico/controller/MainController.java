package br.com.seuapp.crud_sistema_academico.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private void abrirTelaCursos(ActionEvent event) throws IOException {
        abrirTela("/view/curso.fxml", "Cadastro de Cursos");
    }

    @FXML
    private void abrirTelaDisciplinas(ActionEvent event) throws IOException {
        abrirTela("/view/disciplina.fxml", "Cadastro de Disciplinas");
        // ATENÇÃO: aqui tem que bater com o nome REAL do arquivo:
        //   - se o arquivo chama "disciplicna.fxml" (com esse erro mesmo), deixe assim
        //   - se você renomeou para "disciplina.fxml", troque a linha acima para:
        // abrirTela("/view/disciplina.fxml", "Cadastro de Disciplinas");
    }

    @FXML
    private void abrirTelaProfessores(ActionEvent event) throws IOException {
        abrirTela("/view/professor.fxml", "Cadastro de Professores");
    }

    @FXML
    private void abrirTelaTurmas(ActionEvent event) throws IOException {
        abrirTela("/view/turma.fxml", "Cadastro de Turmas");
    }

    private void abrirTela(String caminhoFxml, String titulo) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(caminhoFxml));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle(titulo);
        stage.setScene(new Scene(root));
        stage.show();
    }
}

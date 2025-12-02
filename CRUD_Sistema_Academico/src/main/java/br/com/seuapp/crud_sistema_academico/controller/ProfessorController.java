package br.com.seuapp.crud_sistema_academico.controller;

import br.com.seuapp.crud_sistema_academico.dao.ProfessorDAO;
import br.com.seuapp.crud_sistema_academico.model.Professor;
import br.com.seuapp.crud_sistema_academico.utils.AlertaUtil;
import br.com.seuapp.crud_sistema_academico.utils.Validador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class ProfessorController {

    // Campos de formulário
    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtFormacao;

    // Tabela
    @FXML
    private TableView<Professor> tabelaProfessores;

    @FXML
    private TableColumn<Professor, String> colNomeProfessor;

    @FXML
    private TableColumn<Professor, String> colEmail;

    @FXML
    private TableColumn<Professor, String> colFormacao;

    // Botões
    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    // DAO
    private final ProfessorDAO professorDAO = new ProfessorDAO();

    // Lista observável
    private final ObservableList<Professor> listaProfessores = FXCollections.observableArrayList();

    // Professor em edição (null quando for novo)
    private Professor professorSelecionado;

    @FXML
    public void initialize() {
        // Configurar colunas
        colNomeProfessor.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colFormacao.setCellValueFactory(new PropertyValueFactory<>("formacao"));

        // Ligar lista à tabela
        tabelaProfessores.setItems(listaProfessores);

        // Listener para seleção na tabela
        tabelaProfessores.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, novaSelecao) -> {
                    if (novaSelecao != null) {
                        professorSelecionado = novaSelecao;
                    }
                }
        );

        // Carregar dados iniciais
        atualizarListaProfessores();
    }

    private void preencherCamposComProfessorSelecionado() {
        txtNome.setText(professorSelecionado.getNome());
        txtEmail.setText(professorSelecionado.getEmail());
        txtFormacao.setText(professorSelecionado.getFormacao());
    }

    @FXML
    private void salvarProfessor() {
        String nome = txtNome.getText();
        String email = txtEmail.getText();
        String formacao = txtFormacao.getText();

        if (Validador.isVazio(nome) || Validador.isVazio(email) || Validador.isVazio(formacao)) {
            AlertaUtil.erro("Validação", "Preencha nome, e-mail e formação.");
            return;
        }

        if (professorSelecionado == null) {  // Novo cadastro
            Professor p = Professor.builder()
                    .nome(nome)
                    .email(email)
                    .formacao(formacao)
                    .build();

            professorDAO.create(p);
            AlertaUtil.info("Sucesso", "Professor cadastrado com sucesso!");

            // Adiciona o novo professor diretamente à tabela
            listaProfessores.add(p);
        } else {  // Edição
            professorSelecionado.setNome(nome);
            professorSelecionado.setEmail(email);
            professorSelecionado.setFormacao(formacao);

            professorDAO.update(professorSelecionado);
            AlertaUtil.info("Sucesso", "Professor atualizado com sucesso!");
        }

        limparCampos();
    }

    @FXML
    private void editarProfessor() {
        Professor selecionado = tabelaProfessores.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            AlertaUtil.erro("Erro", "Selecione um professor na tabela para editar.");
            return;
        }

        professorSelecionado = selecionado;
        preencherCamposComProfessorSelecionado();
    }

    @FXML
    private void excluirProfessor() {
        Professor selecionado = tabelaProfessores.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            AlertaUtil.erro("Erro", "Selecione um professor na tabela para excluir.");
            return;
        }

        if (AlertaUtil.confirmar("Confirmação", "Deseja realmente excluir este professor?")) {
            professorDAO.delete(selecionado);
            AlertaUtil.info("Sucesso", "Professor excluído com sucesso!");
            limparCampos();
            atualizarListaProfessores();
        }
    }

    @FXML
    private void atualizarListaProfessores() {
        listaProfessores.setAll(professorDAO.findAll());
    }

    private void limparCampos() {
        txtNome.clear();
        txtEmail.clear();
        txtFormacao.clear();
        professorSelecionado = null;
        tabelaProfessores.getSelectionModel().clearSelection();
    }

    // NAVEGAÇÃO ENTRE TELAS

    @FXML
    private void abrirTelaCursos(ActionEvent event) throws IOException {
        abrirTela("/view/curso.fxml", "Cadastro de Cursos");
    }

    @FXML
    private void abrirTelaDisciplinas(ActionEvent event) throws IOException {
        abrirTela("/view/disciplicna.fxml", "Cadastro de Disciplinas");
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

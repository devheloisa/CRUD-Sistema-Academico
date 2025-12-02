package br.com.seuapp.crud_sistema_academico.controller;

import br.com.seuapp.crud_sistema_academico.dao.CursoDAO;
import br.com.seuapp.crud_sistema_academico.dao.DisciplinaDAO;
import br.com.seuapp.crud_sistema_academico.model.Curso;
import br.com.seuapp.crud_sistema_academico.model.Disciplina;
import br.com.seuapp.crud_sistema_academico.utils.AlertaUtil;
import br.com.seuapp.crud_sistema_academico.utils.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class DisciplinaController {

    // Campos de formulário
    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtDescricao;

    @FXML
    private ComboBox<Curso> comboCurso;

    // Tabela
    @FXML
    private TableView<Disciplina> tabelaDisciplinas;

    @FXML
    private TableColumn<Disciplina, String> colNome;

    @FXML
    private TableColumn<Disciplina, String> colDescricao;

    @FXML
    private TableColumn<Disciplina, String> colCurso;

    // Botões (não é obrigatório usar no código, mas pode referenciar se quiser)
    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnExcluir;

    // DAOs
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();
    private final CursoDAO cursoDAO = new CursoDAO();

    // Listas observáveis para tabela e combo
    private final ObservableList<Disciplina> listaDisciplinas = FXCollections.observableArrayList();
    private final ObservableList<Curso> listaCursos = FXCollections.observableArrayList();

    // Disciplina em edição (null quando é novo cadastro)
    private Disciplina disciplinaSelecionada;

    @FXML
    public void initialize() {
        // Configura colunas da tabela
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        // Coluna curso mostra o nome do curso
        colCurso.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getCurso() != null
                                ? cellData.getValue().getCurso().getNome()
                                : ""
                )
        );

        // Liga lista à tabela
        tabelaDisciplinas.setItems(listaDisciplinas);

        // Listener para seleção na tabela
        tabelaDisciplinas.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, novaSelecao) -> {
                    if (novaSelecao != null) {
                        disciplinaSelecionada = novaSelecao;
                    }
                }
        );

        // Carregar dados iniciais
        carregarCursos();
        atualizarListaDisciplinas();
    }

    private void carregarCursos() {
        listaCursos.setAll(cursoDAO.findAll());
        comboCurso.setItems(listaCursos);
    }

    private void preencherCamposComDisciplinaSelecionada() {
        txtNome.setText(disciplinaSelecionada.getNome());
        txtDescricao.setText(disciplinaSelecionada.getDescricao());

        if (disciplinaSelecionada.getCurso() != null) {
            comboCurso.getSelectionModel().select(disciplinaSelecionada.getCurso());
        } else {
            comboCurso.getSelectionModel().clearSelection();
        }
    }

    @FXML
    private void salvarDisciplina() {
        String nome = txtNome.getText();
        String descricao = txtDescricao.getText();
        Curso cursoSelecionado = comboCurso.getValue();

        if (Validador.isVazio(nome) || Validador.isVazio(descricao) || cursoSelecionado == null) {
            AlertaUtil.erro("Validação", "Preencha nome, descrição e selecione um curso.");
            return;
        }

        if (disciplinaSelecionada == null) {  // Novo cadastro
            Disciplina d = Disciplina.builder()
                    .nome(nome)
                    .descricao(descricao)
                    .curso(cursoSelecionado)
                    .build();

            disciplinaDAO.create(d);
            AlertaUtil.info("Sucesso", "Disciplina cadastrada com sucesso!");

            // Adiciona à tabela diretamente
            listaDisciplinas.add(d);
        } else {  // Edição
            disciplinaSelecionada.setNome(nome);
            disciplinaSelecionada.setDescricao(descricao);
            disciplinaSelecionada.setCurso(cursoSelecionado);

            disciplinaDAO.update(disciplinaSelecionada);
            AlertaUtil.info("Sucesso", "Disciplina atualizada com sucesso!");
        }

        limparCampos();
    }

    @FXML
    private void editarDisciplina() {
        Disciplina selecionada = tabelaDisciplinas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            AlertaUtil.erro("Erro", "Selecione uma disciplina na tabela para editar.");
            return;
        }

        disciplinaSelecionada = selecionada;
        preencherCamposComDisciplinaSelecionada();
    }

    @FXML
    private void excluirDisciplina() {
        Disciplina selecionada = tabelaDisciplinas.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            AlertaUtil.erro("Erro", "Selecione uma disciplina na tabela para excluir.");
            return;
        }

        if (AlertaUtil.confirmar("Confirmação", "Deseja realmente excluir esta disciplina?")) {
            disciplinaDAO.delete(selecionada);
            AlertaUtil.info("Sucesso", "Disciplina excluída com sucesso!");
            limparCampos();
            atualizarListaDisciplinas();
        }
    }

    @FXML
    private void atualizarListaDisciplinas() {
        listaDisciplinas.setAll(disciplinaDAO.findAll());
    }

    private void limparCampos() {
        txtNome.clear();
        txtDescricao.clear();
        comboCurso.getSelectionModel().clearSelection();
        disciplinaSelecionada = null;
        tabelaDisciplinas.getSelectionModel().clearSelection();
    }

    // NAVEGAÇÃO ENTRE TELAS

    @FXML
    private void abrirTelaCursos(ActionEvent event) throws IOException {
        abrirTela("/view/curso.fxml", "Cadastro de Cursos");
    }

    @FXML
    private void abrirTelaDisciplinas(ActionEvent event) throws IOException {
        abrirTela("/view/disciplina.fxml", "Cadastro de Disciplinas");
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

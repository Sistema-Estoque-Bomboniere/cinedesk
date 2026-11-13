package br.com.cinedesk.service;

import br.com.cinedesk.dao.FuncionarioDAO;
import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.model.Funcionario;
import br.com.cinedesk.util.SenhaUtil;
import br.com.cinedesk.util.Sessao;
import br.com.cinedesk.util.ValidadorUtil;

import java.util.Arrays;
import java.util.Optional;

public class AutenticacaoService {

    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

    public void autenticar(String login, char[] senha) {

        if (ValidadorUtil.vazio(login) || senha == null || senha.length == 0) {
            throw new NegocioException("Preencha usuário e senha.");
        }

        Optional<Funcionario> encontrado = funcionarioDAO.buscarPorLogin(login.trim());

        if (encontrado.isEmpty()){
            throw new NegocioException("Usuário ou senha inválidos.");
        }

        Funcionario funcionario = encontrado.get();

        if (!funcionario.isAtivo() || !SenhaUtil.verificar(senha, funcionario.getSenhaHash())){
            throw new NegocioException("Usuário ou senha inválidos.");
        }
        Sessao.iniciar(funcionario);
    }

    public boolean precisaCadastrarAdmin(){
        return !funcionarioDAO.existeFuncionario();
    }

    public void cadastrarAdministrador(String nome, String login, char[] senha ,char[] confirmacao){
        if (ValidadorUtil.vazio(nome) || ValidadorUtil.vazio(login) || senha == null || senha.length == 0 || confirmacao == null || confirmacao.length == 0){
            throw new NegocioException("Preencha todos os campos.");
        }

        if (login.trim().contains(" ")){
            throw new NegocioException("O usuário não pode conter espaços.");
        }

        if (senha.length < 4){
            throw new NegocioException("A senha deve ter pelo menos 4 caracteres.");
        }

        if (!Arrays.equals(senha, confirmacao)){
            throw new NegocioException("As senhas não coincidem.");
        }

        if (funcionarioDAO.buscarPorLogin(login.trim()).isPresent()) {
            throw new NegocioException("Já existe um funcionário com esse usuário.");
        }

        Funcionario funcionario = new Funcionario();
        funcionario.setNome(nome.trim());
        funcionario.setLogin(login.trim());
        funcionario.setSenhaHash(SenhaUtil.gerarHash(senha));
        funcionarioDAO.inserir(funcionario);
    }
}

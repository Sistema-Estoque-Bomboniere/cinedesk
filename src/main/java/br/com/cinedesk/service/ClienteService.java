package br.com.cinedesk.service;

import br.com.cinedesk.dao.ClienteDAO;
import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.model.Cliente;
import br.com.cinedesk.util.ValidadorUtil;

import java.util.List;

public class ClienteService {
    private final ClienteDAO clienteDAO = new ClienteDAO();

    private void validar(Cliente c){
        if (ValidadorUtil.vazio(c.getNome())){
            throw new NegocioException("Informe o nome do cliente.");
        }
        c.setNome(c.getNome().trim());

        if (c.getNome().length() > 100){
            throw new NegocioException("O nome deve ter no máximo 100 caracteres.");
        }

        if (ValidadorUtil.vazio(c.getCpf())){
            throw new NegocioException("Informe o CPF do cliente.");
        }
        c.setCpf(ValidadorUtil.somenteDigitos(c.getCpf()));

        if (!ValidadorUtil.cpfValido(c.getCpf())){
            throw new NegocioException("CPF inválido.");
        }

        if (ValidadorUtil.vazio(c.getTelefone())){
            throw new NegocioException("Informe o telefone do cliente.");
        }
        c.setTelefone(ValidadorUtil.somenteDigitos(c.getTelefone()));

        if (!ValidadorUtil.telefoneValido(c.getTelefone())){
            throw new NegocioException("Telefone inválido. Informe DDD + número (10 ou 11 dígitos).");
        }

        if (ValidadorUtil.vazio(c.getEmail())){
            throw new NegocioException("Informe o e-mail do cliente.");
        }
        c.setEmail(c.getEmail().trim());

        if (c.getEmail().length() > 120){
            throw new NegocioException("O e-mail deve ter no máximo 120 caracteres.");
        }

        if (!ValidadorUtil.emailValido(c.getEmail())){
            throw new NegocioException("E-mail inválido.");
        }

        if (clienteDAO.existePorCpf(c.getCpf(), c.getId())) {
            throw new NegocioException("Já existe um cliente com esse CPF.");
        }

        if (clienteDAO.existePorEmail(c.getEmail(), c.getId())) {
            throw new NegocioException("Já existe um cliente com esse e-mail.");
        }
    }

    public void cadastrar(Cliente c){
        validar(c);
        c.setAtivo(true);
        clienteDAO.inserir(c);
    }

    public void atualizar(Cliente c){
        Cliente atual = clienteDAO.buscarPorId(c.getId());
        if (atual == null){
            throw new NegocioException("Cliente não encontrado.");
        }
        validar(c);
        c.setAtivo(atual.isAtivo());
        clienteDAO.atualizar(c);
    }

    public void excluir(int id){
        clienteDAO.excluir(id);
    }

    public List<Cliente> listar(){
        return clienteDAO.listar();
    }
}

package br.com.cinedesk.util;

import br.com.cinedesk.model.Funcionario;

public final class Sessao {
    private static Funcionario funcionarioLogado;

    private Sessao(){

    }

    public static void iniciar(Funcionario funcionario){
        funcionarioLogado = funcionario;
    }

    public static Funcionario getFuncionarioLogado(){
        return funcionarioLogado;
    }

    public static void encerrar(){
        funcionarioLogado = null;
    }

    public static boolean isLogado(){
        if (funcionarioLogado != null){
            return true;
        }else {
            return false;
        }
    }

}

package br.unitins.lojaguitarra.service;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import java.util.List;

import br.unitins.lojaguitarra.exception.BusinessValidationException;
import br.unitins.lojaguitarra.exception.ViolationDetail;
import br.unitins.lojaguitarra.model.Cliente;
import br.unitins.lojaguitarra.model.Luthier;
import br.unitins.lojaguitarra.model.Perfil;
import br.unitins.lojaguitarra.model.Pessoa;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.repository.PessoaRepository;
import br.unitins.lojaguitarra.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PessoaRepository pessoaRepository;

    @Inject
    ClienteService clienteService;

    @Inject
    TokenService tokenService;

    public Usuario autenticar(String login, String senha) {
        // mesma mensagem para login inexistente e senha errada (nao revela qual falhou)
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new WebApplicationException("Login ou senha inválidos", Response.Status.UNAUTHORIZED));

        if (!Usuario.validarSenha(senha, usuario.getSenha())) {
            throw new WebApplicationException("Login ou senha inválidos", Response.Status.UNAUTHORIZED);
        }
        return usuario;
    }

    public String gerarToken(Usuario usuario) {
        Set<String> papeis = usuario.getPerfis().stream()
                .map(Perfil::name)
                .collect(Collectors.toSet());
        return tokenService.gerarToken(usuario.getId(), usuario.getLogin(), papeis);
    }

    public Usuario obterUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }

    @Transactional
    public Usuario criarUsuario(String login, String senha, Long pessoaId, Set<String> perfisSolicitados) {
        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new WebApplicationException("Login já existe", Response.Status.CONFLICT);
        }

        Pessoa pessoa = pessoaRepository.findById(pessoaId);
        if (pessoa == null) {
            throw new NotFoundException("Pessoa não encontrada");
        }

        EnumSet<Perfil> perfis = EnumSet.noneOf(Perfil.class);
        for (String solicitado : perfisSolicitados) {
            if (solicitado == null || solicitado.isBlank()) {
                throw new BadRequestException("Perfil inválido");
            }
            try {
                perfis.add(Perfil.valueOf(solicitado.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Perfil inválido: " + solicitado);
            }
        }

        // Cliente e Luthier herdam de Pessoa: o perfil precisa combinar com o tipo da pessoa
        if (perfis.contains(Perfil.CLIENTE) && !(pessoa instanceof Cliente)) {
            throw new BadRequestException("A pessoa informada não é um cliente");
        }
        if (perfis.contains(Perfil.LUTHIER) && !(pessoa instanceof Luthier)) {
            throw new BadRequestException("A pessoa informada não é um luthier");
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(Usuario.gerarHash(senha));
        usuario.setPessoa(pessoa);
        usuario.setPerfis(perfis);
        usuarioRepository.persist(usuario);
        return usuario;
    }

    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = obterUsuarioById(usuarioId);
        if (!Usuario.validarSenha(senhaAtual, usuario.getSenha())) {
            throw new BadRequestException("Senha atual incorreta");
        }
        usuario.setSenha(Usuario.gerarHash(novaSenha));
    }

    // cadastro publico: cria o Cliente e o Usuario (perfil CLIENTE) na mesma transacao.
    // O e-mail do cliente e usado como login.
    @Transactional
    public Usuario cadastrarCliente(Cliente cliente, String senha) {
        String email = cliente.getEmail().trim().toLowerCase(Locale.ROOT);
        cliente.setEmail(email);

        if (usuarioRepository.findByLogin(email).isPresent() || pessoaRepository.existsByEmail(email)) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("email", "Ja existe um cadastro com o email informado.")));
        }

        clienteService.create(cliente); // valida CPF duplicado

        Usuario usuario = new Usuario();
        usuario.setLogin(email);
        usuario.setSenha(Usuario.gerarHash(senha));
        usuario.setPessoa(cliente);
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuarioRepository.persist(usuario);
        return usuario;
    }

    // edicao dos proprios dados: o id vem do token, nunca do cliente
    @Transactional
    public Usuario atualizarPerfil(Long usuarioId, String nome, String email, String telefone) {
        Usuario usuario = obterUsuarioById(usuarioId);
        Pessoa pessoa = usuario.getPessoa();
        String novoEmail = email.trim().toLowerCase(Locale.ROOT);

        boolean loginEmUso = usuarioRepository.findByLogin(novoEmail)
                .map(outro -> !outro.getId().equals(usuarioId))
                .orElse(false);
        if (loginEmUso || pessoaRepository.existsByEmailAndIdNot(novoEmail, pessoa.getId())) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Um ou mais campos da requisicao sao invalidos.",
                    List.of(new ViolationDetail("email", "Ja existe um cadastro com o email informado.")));
        }

        // no e-commerce o e-mail e o login: acompanha a troca
        if (usuario.getLogin().equalsIgnoreCase(pessoa.getEmail())) {
            usuario.setLogin(novoEmail);
        }
        pessoa.setNome(nome);
        pessoa.setEmail(novoEmail);
        if (telefone != null && pessoa instanceof Cliente cliente) {
            cliente.setTelefone(telefone);
        }
        return usuario;
    }
}

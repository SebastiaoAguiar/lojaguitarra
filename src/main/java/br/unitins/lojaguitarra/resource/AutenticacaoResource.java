package br.unitins.lojaguitarra.resource;

import br.unitins.lojaguitarra.dto.LoginDTO;
import br.unitins.lojaguitarra.dto.TokenResponseDTO;
import br.unitins.lojaguitarra.dto.UsuarioResponseDTO;
import java.util.ArrayList;
import java.util.List;

import br.unitins.lojaguitarra.dto.AlterarSenhaDTO;
import br.unitins.lojaguitarra.dto.AtualizarPerfilDTO;
import br.unitins.lojaguitarra.dto.EsqueciSenhaDTO;
import br.unitins.lojaguitarra.dto.RedefinirSenhaDTO;
import br.unitins.lojaguitarra.service.RecuperacaoSenhaService;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;
import br.unitins.lojaguitarra.dto.CadastroCompletoDTO;
import br.unitins.lojaguitarra.dto.CadastroSimplesDTO;
import br.unitins.lojaguitarra.dto.EnderecoDTO;
import br.unitins.lojaguitarra.model.Cliente;
import br.unitins.lojaguitarra.model.Endereco;
import br.unitins.lojaguitarra.service.MunicipioService;
import br.unitins.lojaguitarra.dto.CriarUsuarioDTO;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.model.Pessoa;
import br.unitins.lojaguitarra.service.UsuarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    private static final Logger LOG = Logger.getLogger(AutenticacaoResource.class);
    
    @Inject
    UsuarioService usuarioService;

    @Inject
    MunicipioService municipioService;

    @Inject
    RecuperacaoSenhaService recuperacaoSenhaService;

    @Inject
    JsonWebToken jwt;

    @ConfigProperty(name = "app.recuperacao.logar-token", defaultValue = "false")
    boolean logarToken;

    @POST
    @Path("/login")
    @PermitAll
    public Response login(@Valid LoginDTO loginDTO) {
        Usuario usuario;
        try {
            usuario = usuarioService.autenticar(loginDTO.login(), loginDTO.senha());
        } catch (WebApplicationException e) {
            LOG.warnf("Falha de login para o usuario %s", mascarar(loginDTO.login()));
            throw e;
        }
        String token = usuarioService.gerarToken(usuario);
        LOG.infof("Login realizado: usuario id=%d", usuario.getId());
        
        TokenResponseDTO response = new TokenResponseDTO(
            token,
            usuario.getLogin(),
            usuario.getPerfis(),
            usuario.getId()
        );
        
        return Response.ok(response).build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({"ADM", "LUTHIER", "CLIENTE"})
    public Response obterDadosUsuario() {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        LOG.debugf("Consultando dados do usuario id=%d", usuarioId);
        Usuario usuario = usuarioService.obterUsuarioById(usuarioId);
        
        Pessoa pessoa = usuario.getPessoa();
        UsuarioResponseDTO response = new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getLogin(),
            pessoa != null ? pessoa.getNome() : "",
            pessoa != null ? pessoa.getEmail() : "",
            pessoa != null ? pessoa.getCpf() : "",
            usuario.getPerfis()
        );
        
        return Response.ok(response).build();
    }
    @PUT
    @Path("/alterar-senha")
    @RolesAllowed({"ADM", "LUTHIER", "CLIENTE"})
    public Response alterarSenha(@Valid AlterarSenhaDTO dto) {
        Long usuarioId = Long.valueOf(jwt.getSubject());

        LOG.infof("Usuario id=%d alterando a propria senha", usuarioId);
        usuarioService.alterarSenha(usuarioId, dto.senhaAtual(), dto.novaSenha());
        return Response.noContent().build();
    }

    @PUT
    @Path("/me")
    @RolesAllowed({"ADM", "LUTHIER", "CLIENTE"})
    public Response atualizarPerfil(@Valid AtualizarPerfilDTO dto) {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        LOG.infof("Usuario id=%d atualizando os proprios dados", usuarioId);
        Usuario usuario = usuarioService.atualizarPerfil(usuarioId, dto.nome(), dto.email(), dto.telefone());
        return Response.ok(toResponse(usuario)).build();
    }

    @POST
    @Path("/esqueci-senha")
    @PermitAll
    public Response esqueciSenha(@Valid EsqueciSenhaDTO dto) {
        recuperacaoSenhaService.solicitar(dto.email()).ifPresent(token -> {
            if (logarToken) {
                LOG.debugf("[DEV] token de recuperacao gerado: %s", token);
            }
        });
        LOG.info("Solicitacao de recuperacao de senha recebida");
        return Response.ok(java.util.Map.of("mensagem",
                "Se o e-mail estiver cadastrado, enviaremos as instrucoes de recuperacao.")).build();
    }

    @POST
    @Path("/redefinir-senha")
    @PermitAll
    public Response redefinirSenha(@Valid RedefinirSenhaDTO dto) {
        try {
            recuperacaoSenhaService.redefinir(dto.token(), dto.novaSenha());
        } catch (RuntimeException e) {
            LOG.warn("Tentativa de redefinicao de senha com token invalido ou expirado");
            throw e;
        }
        LOG.info("Senha redefinida por token de recuperacao");
        return Response.noContent().build();
    }

    @POST
    @Path("/usuarios")
    @RolesAllowed("ADM")
    public Response criarUsuario(@Valid CriarUsuarioDTO dto) {
        LOG.infof("ADM criando usuario com perfis %s", dto.perfis());
        Usuario usuario = usuarioService.criarUsuario(
                dto.login(),
                dto.senha(),
                dto.pessoaId(),
                dto.perfis());

        Pessoa pessoa = usuario.getPessoa();
        UsuarioResponseDTO response = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                usuario.getPerfis());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @POST
    @Path("/cadastro")
    @PermitAll
    public Response cadastroSimples(@Valid CadastroSimplesDTO dto) {
        LOG.info("Cadastro simples de cliente recebido");
        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setEmail(dto.email());
        return cadastrar(cliente, dto.senha());
    }

    @POST
    @Path("/cadastro-completo")
    @PermitAll
    public Response cadastroCompleto(@Valid CadastroCompletoDTO dto) {
        LOG.info("Cadastro completo de cliente recebido");
        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setCpf(dto.cpf());
        cliente.setEmail(dto.email());
        cliente.setTelefone(dto.telefone());

        List<Endereco> enderecos = new ArrayList<>();
        for (EnderecoDTO e : dto.enderecos()) {
            Endereco endereco = new Endereco();
            endereco.setLogradouro(e.logradouro());
            endereco.setNumero(e.numero());
            endereco.setComplemento(e.complemento());
            endereco.setBairro(e.bairro());
            endereco.setCep(e.cep());
            endereco.setMunicipio(municipioService.findById(e.idMunicipio()));
            enderecos.add(endereco);
        }
        cliente.setEnderecos(enderecos);
        return cadastrar(cliente, dto.senha());
    }

    private Response cadastrar(Cliente cliente, String senha) {
        Usuario usuario = usuarioService.cadastrarCliente(cliente, senha);
        LOG.infof("Cliente cadastrado: usuario id=%d", usuario.getId());
        Pessoa pessoa = usuario.getPessoa();
        UsuarioResponseDTO response = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                usuario.getPerfis());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    private UsuarioResponseDTO toResponse(Usuario usuario) {
        Pessoa pessoa = usuario.getPessoa();
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                usuario.getPerfis());
    }

    private static String mascarar(String valor) {
        if (valor == null || valor.length() <= 2) {
            return "***";
        }
        return valor.substring(0, 2) + "***";
    }
}

package com.marce_lemos.usuario.business;

import com.marce_lemos.usuario.business.Dtos.EnderecoDTO;
import com.marce_lemos.usuario.business.Dtos.TelefoneDTO;
import com.marce_lemos.usuario.business.Dtos.UsuarioDTO;
import com.marce_lemos.usuario.business.converter.UsuarioConverter;
import com.marce_lemos.usuario.infrastructure.Entity.Endereco;
import com.marce_lemos.usuario.infrastructure.Entity.Telefone;
import com.marce_lemos.usuario.infrastructure.Entity.Usuario;
import com.marce_lemos.usuario.infrastructure.Exceptions.ConflictException;
import com.marce_lemos.usuario.infrastructure.Exceptions.ResourceNotFoundException;
import com.marce_lemos.usuario.infrastructure.Repository.EnderecoRepository;
import com.marce_lemos.usuario.infrastructure.Repository.TelefoneRepository;
import com.marce_lemos.usuario.infrastructure.Repository.UsuarioRepository;
import com.marce_lemos.usuario.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final EnderecoRepository enderecoRepository;
    private final TelefoneRepository telefoneRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UsuarioDTO salvarUsuario(UsuarioDTO usuarioDTO) {

        emailExiste(usuarioDTO.getEmail());
        usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);

        return usuarioConverter.paraUsuarioDTO(
                usuarioRepository.save(usuario)
        );
    }

    public void emailExiste(String email){
        try {
            boolean existe = verificarEmailExistente(email);
            if (existe) {
                throw new ConflictException("Email: %s já cadastrado!".formatted(email));
            }
        } catch (ConflictException e){
            throw new ConflictException("Email já cadastrado! %s".formatted(e.getCause()));
        }
    }

    public boolean verificarEmailExistente(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public UsuarioDTO buscaPorEmail(String email) {
        try{
            return usuarioConverter.paraUsuarioDTO(
                    usuarioRepository.findByEmail(email).orElseThrow(
                            () -> new ResourceNotFoundException("Email não encontrado: " + email)
        ));
        } catch(ResourceNotFoundException e){
            throw new ResourceNotFoundException("Email não encontrado " + email);
        }
    }

    public void deletaPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
    }

    public UsuarioDTO atualizaDadosUsuario(String token, UsuarioDTO usuarioDTO) {
        //retira email do token
        String email = jwtUtil.extractUsername(token.substring(7));

        //criptografia de senha caso precise
        usuarioDTO.setSenha(usuarioDTO.getSenha() != null ? passwordEncoder.encode(usuarioDTO.getSenha()) : null);

        //pega dados no banco
        Usuario usuarioEntity = usuarioRepository.findByEmail(email).orElseThrow(
            () -> new ResourceNotFoundException("Email não encontrado!")
        );

        //atualiza os dados passados com os do banco
        Usuario usuario = usuarioConverter.updateUsuario(usuarioDTO, usuarioEntity);

        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario)) ;
    }

    public EnderecoDTO atualizaEndereco(Long idEndereco, EnderecoDTO enderecoDTO){

        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(
            () -> new ResourceNotFoundException("Id não encontrado! " + idEndereco)
        );

        Endereco endereco = usuarioConverter.updateEndereco(enderecoDTO, entity);

        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }

    public TelefoneDTO atualizaTelefone(Long idTelefone, TelefoneDTO dto) {

        Telefone entity = telefoneRepository.findById(idTelefone).orElseThrow(
                () -> new ResourceNotFoundException("Id não encontrado! " + idTelefone)
        );

        Telefone telefone = usuarioConverter.updateTelefone(dto, entity);

        return usuarioConverter.paraTelefoneDTO(telefoneRepository.save(telefone));
    }
}

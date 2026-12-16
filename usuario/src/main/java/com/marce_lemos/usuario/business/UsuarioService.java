package com.marce_lemos.usuario.business;

import com.marce_lemos.usuario.business.converter.UsuarioConverter;
import com.marce_lemos.usuario.business.Dtos.UsuarioDTO;
import com.marce_lemos.usuario.infrastructure.Entity.Usuario;
import com.marce_lemos.usuario.infrastructure.Repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;

    public UsuarioDTO salvarUsuario(UsuarioDTO usuarioDTO) {
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);

        return usuarioConverter.paraUsuarioDTO(
                usuarioRepository.save(usuario)
        );
    }


}

package io.github.lucasbarbosarocha.parking.core.service;

import io.github.lucasbarbosarocha.parking.core.exception.EntityNotFoundException;
import io.github.lucasbarbosarocha.parking.core.exception.NewPasswordInvalidException;
import io.github.lucasbarbosarocha.parking.core.exception.PasswordInvalidException;
import io.github.lucasbarbosarocha.parking.core.exception.UsernameUniqueViolationException;
import io.github.lucasbarbosarocha.parking.dataprovider.database.repository.UsuarioRepository;
import io.github.lucasbarbosarocha.parking.domain.entity.Usuario;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario salvar(Usuario usuario) {
        try {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            return usuarioRepository.save(usuario);
        } catch (DataIntegrityViolationException ex) {
            throw new UsernameUniqueViolationException(usuario.getUsername());
        }
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Usuário", String.valueOf(id)));
    }

    @Transactional
    public Usuario editarSenha(Long id, String senhaAtual, String novaSenha, String confirmaSenha) {
        if (!novaSenha.equals(confirmaSenha)) {
            throw new NewPasswordInvalidException();
        } else {
            Usuario user = buscarPorId(id);
            if (!passwordEncoder.matches(senhaAtual, user.getPassword())) {
                throw new PasswordInvalidException();
            } else {
                user.setPassword(passwordEncoder.encode(novaSenha));
                return user;
            }
        }
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscarTodos() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("Usuario", username));
    }

    @Transactional(readOnly = true)
    public Usuario.Role buscarRolePorUsername(String username) {
        return usuarioRepository.findRoleByUsername(username);
    }
}

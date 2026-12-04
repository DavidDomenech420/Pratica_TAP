package com.acme.salas.service;

import com.acme.salas.model.Usuario;
import com.acme.salas.repo.CsvUsuarioRepository;

import java.util.List;

public class UsuarioService {

    private CsvUsuarioRepository usuarioRepo;

    public UsuarioService(CsvUsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    public List<Usuario> listar() {
        return usuarioRepo.findAll();
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepo.buscarPorEmail(email);
    }
}

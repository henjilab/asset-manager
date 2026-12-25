package br.com.henjilab.ativosestudo.controller;

import br.com.henjilab.ativosestudo.Ativo;
import br.com.henjilab.ativosestudo.repository.AtivoRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/ativos")
public class AtivoController {
    private final AtivoRepository repository;

    public AtivoController(AtivoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Ativo cadastrar(@RequestBody Ativo ativo) {
        return repository.save(ativo);
    }

    @GetMapping
    public List<Ativo> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Ativo buscarAtivoPorID(@PathVariable Long id) {
        return repository.findById(id).orElseThrow();
    }

    @PatchMapping("/{id}")
    public Ativo atualizar(@PathVariable Long id, @RequestBody Ativo dados) {
        Ativo currentActive = repository.findById(id).orElseThrow();
        if(dados.getPatrimonio() != null) {
            currentActive.setPatrimonio(dados.getPatrimonio());
        }
        if(dados.getCategoria() != null) {
            currentActive.setCategoria(dados.getCategoria());
        }
        if(dados.getMarca() != null) {
            currentActive.setMarca(dados.getMarca());
        }
        if(dados.getModelo() != null) {
            currentActive.setModelo(dados.getModelo());
        }
        if(dados.getLocal() != null) {
            currentActive.setLocal(dados.getLocal());
        }
        if(dados.getResponsavel() != null) {
            currentActive.setResponsavel(dados.getResponsavel());
        }
        return repository.save(currentActive);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }

}

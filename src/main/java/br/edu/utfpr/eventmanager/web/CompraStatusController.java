package br.edu.utfpr.eventmanager.web;

import br.edu.utfpr.eventmanager.domain.Compra;
import br.edu.utfpr.eventmanager.repository.CompraRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/compras")
public class CompraStatusController {

    private final CompraRepository repository;

    public CompraStatusController(CompraRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Compra> todas() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Compra> porId(@PathVariable String id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

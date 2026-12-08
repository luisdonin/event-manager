package br.edu.utfpr.eventmanager.repository;

import br.edu.utfpr.eventmanager.domain.Compra;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CompraRepository extends MongoRepository<Compra, String> {
}

package br.edu.utfpr.eventmanager.service;

import br.edu.utfpr.eventmanager.domain.StatusCompra;
import br.edu.utfpr.eventmanager.repository.CompraRepository;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class CompraStatusService {

    private final CompraRepository repository;
    private final ConcurrentMap<String, Set<String>> etapasPorCompra = new ConcurrentHashMap<>();

    public CompraStatusService(CompraRepository repository) {
        this.repository = repository;
    }

    public void atualizarStatus(String compraId, StatusCompra status) {
        repository.findById(compraId).ifPresent(compra -> {
            compra.setStatus(status);
            repository.save(compra);
        });
    }

    public void registrarEtapa(String compraId, String etapa) {
        etapasPorCompra.computeIfAbsent(compraId, id -> ConcurrentHashMap.newKeySet()).add(etapa);
    }

    public boolean compraCompleta(String compraId) {
        Set<String> etapas = etapasPorCompra.get(compraId);
        return etapas != null && etapas.contains("ESTOQUE") && etapas.contains("FISCAL");
    }
}

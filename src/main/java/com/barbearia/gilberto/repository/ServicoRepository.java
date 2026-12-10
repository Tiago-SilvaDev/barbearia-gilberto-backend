package com.barbearia.gilberto.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.barbearia.gilberto.model.Servico;
import java.util.List;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Integer> {

     List<Servico> findByAtivoTrue();

}

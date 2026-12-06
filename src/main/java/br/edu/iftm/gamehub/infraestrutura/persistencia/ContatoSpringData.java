package br.edu.iftm.gamehub.infraestrutura.persistencia;

import br.edu.iftm.gamehub.dominio.Contato;
import org.springframework.data.jpa.repository.JpaRepository;

interface ContatoSpringData extends JpaRepository<Contato, Long> {
}
